package com.sebastian.cuidado_diario.data

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.domain.CareRules
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.DoseStatus
import com.sebastian.cuidado_diario.domain.at
import com.sebastian.cuidado_diario.domain.dosesOfDay
import com.sebastian.cuidado_diario.domain.local
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CareRepositoryTest {
    private val database =
        Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Application>(), CareDatabase::class.java)
            .build()
    private var now = at("09:00")
    private var nextAlarm: Instant? = null
    private var snoozeDelay = CareRules.DEFAULT_SNOOZE
    private val repository = CareRepository(database, { now }, { snoozeDelay }, { nextAlarm = it })

    @After
    fun tearDown() = database.close()

    @Test
    fun addedMedication_isScheduled() = runBlocking {
        repository.addMedication(" Vitamina D ", LocalTime.of(14, 0))

        assertThat(database.careDao().medications().single().name).isEqualTo("Vitamina D")
        assertThat(nextAlarm).isEqualTo(at("14:00").toInstant())
    }

    @Test
    fun blankName_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.addMedication("  ", LocalTime.of(14, 0)) }
        }
    }

    @Test
    fun alarm_isSavedBeforeItRings_andTheAnswerToo() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        val ringing = fire(at("14:00"))!!
        assertThat(ringing.id).isNotEqualTo(0)
        assertThat(saved().single().status).isEqualTo(DoseStatus.RINGING)

        now = at("14:05")
        assertThat(repository.takeRinging(ringing.id)).isNull()

        assertThat(saved().single().status).isEqualTo(DoseStatus.TAKEN)
        assertThat(saved().single().answeredAt).isEqualTo(at("14:05").toInstant())
        assertThat(nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())
    }

    @Test
    fun dosesAtTheSameHour_ringOneAfterTheOther() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        repository.addMedication("Calcio", LocalTime.of(14, 0))

        val first = fire(at("14:00"))!!
        val second = repository.takeRinging(first.id)!!

        assertThat(listOf(first, second).map { it.medicationName }).containsExactly("Calcio", "Vitamina D").inOrder()
        assertThat(repository.takeRinging(second.id)).isNull()
    }

    @Test
    fun threeMedications_ringIndependently() = runBlocking {
        listOf(18, 14, 16).forEach { repository.addMedication("Calcio", LocalTime.of(it, 0)) }

        listOf("14:00", "16:00", "18:00").forEach { hour ->
            assertThat(nextAlarm).isEqualTo(at(hour).toInstant())
            repository.takeRinging(fire(at(hour))!!.id)
        }

        assertThat(nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())
    }

    @Test
    fun snoozeDelay_comesFromTheSettings() = runBlocking {
        snoozeDelay = Duration.ofMinutes(15)
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        val ringing = fire(at("14:00"))!!

        repository.snoozeRinging(ringing.id)

        assertThat(nextAlarm).isEqualTo(at("14:15").toInstant())
    }

    @Test
    fun fourUnansweredWarnings_leaveTheDoseUnconfirmed() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        repeat(4) {
            val ringing = fire(nextAlarm!!.atZone(now.zone))!!
            now = now.plusMinutes(3)
            repository.ringingUnanswered(ringing.id)
        }

        assertThat(saved().single().status).isEqualTo(DoseStatus.UNCONFIRMED)
        assertThat(nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())
    }

    @Test
    fun doseTakenEarlyFromTheHistory_doesNotRing_untilItIsUndone() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        now = at("13:30")
        val planned = dosesOfDay(database.careDao().medications(), saved(), now.toLocalDate()).single()

        repository.take(planned)
        assertThat(nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())

        repository.undo(saved().single().id)
        assertThat(nextAlarm).isEqualTo(at("14:00").toInstant())
        assertThat(fire(at("14:00"))?.medicationName).isEqualTo("Vitamina D")
        assertThat(saved()).hasSize(1)
    }

    @Test
    fun changingTheHour_reschedules() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        val id = database.careDao().medications().single().id

        repository.changeMedication(id, "Calcio", LocalTime.of(16, 0))
        assertThat(nextAlarm).isEqualTo(at("16:00").toInstant())

        val ringing = fire(at("16:00"))!!
        repository.takeRinging(ringing.id)
        repository.changeMedication(id, "Calcio", LocalTime.of(18, 0))
        assertThat(nextAlarm).isEqualTo(at("18:00", day = 11).toInstant())
    }

    @Test
    fun removingAMedication_keepsItsDosesAndCancelsItsAlarms() = runBlocking {
        repository.addMedication("Vitamina D", LocalTime.of(14, 0))
        val ringing = fire(at("14:00"))!!
        repository.snoozeRinging(ringing.id)

        repository.removeMedication(ringing.medicationId)

        assertThat(nextAlarm).isNull()
        assertThat(saved().single().status).isEqualTo(DoseStatus.UNCONFIRMED)
    }

    @Test
    fun sameDoseCannotBeStoredTwice() {
        runBlocking { repository.addMedication("Vitamina D", LocalTime.of(14, 0)) }
        val insert = "INSERT INTO dose (medication_id, medication_name, scheduled_at, status, snooze_count) " +
            "VALUES (1, 'Vitamina D', '2026-03-10T14:00', 'TAKEN', 0)"
        val writable = database.openHelper.writableDatabase
        writable.execSQL(insert)

        assertThrows(android.database.sqlite.SQLiteConstraintException::class.java) { writable.execSQL(insert) }
    }

    private suspend fun fire(time: ZonedDateTime): Dose? {
        now = time
        return repository.alarmFired(time.toInstant())
    }

    private suspend fun saved() = database.careDao().dosesSince(local("00:00", day = 1))
}
