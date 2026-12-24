package com.sebastian.cuidado_diario.data

import androidx.room.withTransaction
import com.sebastian.cuidado_diario.domain.AlarmPlan
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.DoseStatus
import com.sebastian.cuidado_diario.domain.Medication
import com.sebastian.cuidado_diario.domain.PLANNING_DAYS
import com.sebastian.cuidado_diario.domain.noAnswer
import com.sebastian.cuidado_diario.domain.planAlarms
import com.sebastian.cuidado_diario.domain.snooze
import com.sebastian.cuidado_diario.domain.startAfterChange
import com.sebastian.cuidado_diario.domain.take
import com.sebastian.cuidado_diario.domain.unconfirmed
import com.sebastian.cuidado_diario.domain.undo
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Everything the screens need, including removed medications. */
data class CareData(val medications: List<Medication>, val doses: List<Dose>)

/**
 * The only way to change medications and doses. Every change saves first and then schedules the next alarm, so
 * the two cannot drift apart.
 */
@Suppress("TooManyFunctions") // One short function per thing the person can do.
class CareRepository(
    private val database: CareDatabase,
    private val clock: () -> ZonedDateTime,
    private val snoozeDelay: () -> Duration,
    private val scheduleNext: (Instant?) -> Unit,
) {
    private val dao = database.careDao()
    private val mutex = Mutex()

    fun observe(): Flow<CareData> =
        combine(dao.observeMedications(), dao.observeDosesSince(startOfPlanning(clock())), ::CareData)

    suspend fun addMedication(name: String, time: LocalTime) = change { now ->
        val medication = Medication(name = validName(name), time = time, effectiveFrom = now.toLocalDateTime())
        dao.saveMedications(listOf(medication))
    }

    suspend fun changeMedication(id: Long, name: String, time: LocalTime) = change { now ->
        val current = dao.medications().first { it.id == id }
        var changed = current.copy(name = validName(name), time = time)
        if (time != current.time) {
            dao.deletePendingDoses(id)
            changed = changed.copy(effectiveFrom = startAfterChange(id, recentDoses(now), now))
        }
        dao.saveMedications(listOf(changed))
    }

    /** The medication is hidden, not deleted, because its recorded doses are kept (RF-04). */
    suspend fun removeMedication(id: Long) = change { now ->
        val medication = dao.medications().first { it.id == id }
        dao.saveMedications(listOf(medication.copy(active = false)))
        dao.deletePendingDoses(id)
        val snoozed = recentDoses(now).filter { it.medicationId == id && it.status == DoseStatus.SNOOZED }
        dao.saveDoses(snoozed.map { it.unconfirmed() })
    }

    /** Brings the records up to date and schedules the next alarm. Safe to call at any time. */
    suspend fun refresh() = change {}

    /** Returns the dose that must be ringing now, if any. */
    suspend fun alarmFired(scheduledFor: Instant): Dose? = update(firedFor = { scheduledFor }) {}

    // The answers to a ringing dose return the next one that must ring, if any.

    suspend fun takeRinging(doseId: Long): Dose? = answer(doseId) { take(it) }

    suspend fun snoozeRinging(doseId: Long): Dose? = answer(doseId) { snooze(it, snoozeDelay()) }

    suspend fun ringingUnanswered(doseId: Long): Dose? = answer(doseId) { noAnswer(it, snoozeDelay()) }

    /** Marks a dose from the history. A dose that has not rung may not be saved yet, so it is not looked up by id. */
    suspend fun take(dose: Dose) = change { now ->
        val current = dao.dose(dose.medicationId, dose.scheduledAt) ?: dose
        dao.saveDoses(listOf(current.take(now)))
    }

    suspend fun undo(doseId: Long) = change { now ->
        dao.dose(doseId)?.let { dao.saveDoses(listOf(it.undo(now))) }
    }

    private suspend fun answer(doseId: Long, transition: Dose.(ZonedDateTime) -> Dose): Dose? =
        update(firedFor = { it.toInstant() }) { now ->
            // Before anything else, so a late answer is never lost.
            dao.dose(doseId)?.let { dao.saveDoses(listOf(it.transition(now))) }
        }

    private suspend fun change(block: suspend (ZonedDateTime) -> Unit) {
        update(firedFor = { null }) { now ->
            // First with the data as it was: a missed dose must be recorded with its original hour.
            save(plan(now, firedFor = null))
            block(now)
        }
    }

    private suspend fun update(
        firedFor: (ZonedDateTime) -> Instant?,
        block: suspend (now: ZonedDateTime) -> Unit,
    ): Dose? = mutex.withLock {
        val now = clock()
        val plan = database.withTransaction {
            block(now)
            save(plan(now, firedFor(now)))
        }
        scheduleNext(plan.nextAlarm)
        plan.ringing
    }

    private suspend fun plan(now: ZonedDateTime, firedFor: Instant?) =
        planAlarms(dao.medications(), recentDoses(now), now, firedFor, snoozeDelay())

    private suspend fun save(plan: AlarmPlan): AlarmPlan {
        dao.saveMedications(plan.changedMedications)
        dao.saveDoses(plan.changedDoses)
        // Read again because a new dose only gets its id when it is saved.
        return plan.copy(ringing = plan.ringing?.let { dao.dose(it.medicationId, it.scheduledAt) })
    }

    private suspend fun recentDoses(now: ZonedDateTime) = dao.dosesSince(startOfPlanning(now))

    private fun startOfPlanning(now: ZonedDateTime): LocalDateTime =
        now.toLocalDate().minusDays(PLANNING_DAYS).atStartOfDay()

    private fun validName(name: String): String = name.trim().also { require(it.isNotEmpty()) { "A name is required" } }
}
