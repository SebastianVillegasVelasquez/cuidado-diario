package com.sebastian.cuidado_diario.domain

import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime

/** How many past days are checked for doses that never rang, for example with the phone off. */
const val PLANNING_DAYS = 7L

/** The service stops an unanswered alarm. If the process died, this extra time lets an alarm do it instead. */
private val WATCHDOG_DELAY = Duration.ofSeconds(30)

/** What must be saved, what must be ringing now and when to wake up next. */
data class AlarmPlan(
    val changedMedications: List<Medication>,
    val changedDoses: List<Dose>,
    val ringing: Dose?,
    val nextAlarm: Instant?,
)

/**
 * Works out the whole alarm state from the saved data, so every event (an alarm, an answer, a restart, a clock
 * change) is handled the same way.
 *
 * [doses] must include the last [PLANNING_DAYS] days and any future dose. Nothing starts ringing unless
 * [firedFor] tells for what time an alarm went off. A late delivery is judged by that time, not by the clock.
 */
fun planAlarms(
    medications: List<Medication>,
    doses: List<Dose>,
    now: ZonedDateTime,
    firedFor: Instant? = null,
    snoozeDelay: Duration = CareRules.DEFAULT_SNOOZE,
): AlarmPlan {
    val active = medications.filter { it.active }.map { it.withValidStart(doses, now) }
    val known = doses.map { it.repaired(now, snoozeDelay) } + active.flatMap { it.unrecordedDoses(doses, now) }

    val reference = minOf(now.toInstant(), firedFor ?: now.toInstant())
    val missedBefore = reference.minus(CareRules.LATE_ALARM_GRACE)
    val settled = known.map { if (it.isWaiting && it.waitsFor(now) < missedBefore) it.unconfirmed() else it }

    val due = settled.filter { it.isWaiting && it.waitsFor(now) <= now.toInstant() }
        .sortedWith(compareBy({ it.scheduledAt }, { it.medicationName }, { it.medicationId }))
    val alreadyRinging = settled.firstOrNull { it.status == DoseStatus.RINGING }
    val ringing = alreadyRinging ?: due.firstOrNull()?.takeIf { firedFor != null }?.ring(now)
    val current = if (firedFor == null) settled else settled.map { it.ringOrQueue(ringing, due, now) }

    val upcoming = current.filter { it.isWaiting && (ringing == null || it.waitsFor(now) > now.toInstant()) }
        .map { it.waitsFor(now) }
    val nextOccurrences = active.map { it.nextOccurrence(current, now) }
    val watchdog = ringing?.ringAt?.plus(CareRules.UNANSWERED_TIMEOUT)?.plus(WATCHDOG_DELAY)

    return AlarmPlan(
        changedMedications = active - medications.toSet(),
        // A pending dose without a turn to ring is only the plan for today: there is nothing to save yet.
        changedDoses = (current - doses.toSet()).filterNot { it.id == 0L && it.isUntouched },
        ringing = ringing,
        nextAlarm = (upcoming + nextOccurrences + listOfNotNull(watchdog)).minOrNull(),
    )
}

private val Dose.isWaiting get() = status == DoseStatus.PENDING || status == DoseStatus.SNOOZED

private val Dose.isUntouched get() = status == DoseStatus.PENDING && ringAt == null

private fun Dose.waitsFor(now: ZonedDateTime): Instant = ringAt ?: scheduledAt.atZone(now.zone).toInstant()

private fun Dose.ringOrQueue(ringing: Dose?, due: List<Dose>, now: ZonedDateTime) = when {
    ringing != null && isSameDoseAs(ringing) -> ringing
    this in due -> copy(ringAt = now.toInstant())
    else -> this
}

private fun Dose.isSameDoseAs(other: Dose) = medicationId == other.medicationId && scheduledAt == other.scheduledAt

/** Fixes what a clock set back or a killed process leaves behind. */
private fun Dose.repaired(now: ZonedDateTime, snoozeDelay: Duration): Dose {
    val instant = now.toInstant()
    return when (status) {
        DoseStatus.UNCONFIRMED -> if (scheduledAt.atZone(now.zone).isAfter(now)) pending() else this

        DoseStatus.SNOOZED -> copy(ringAt = ringAt?.coerceAtMost(instant.plus(CareRules.SNOOZE_OPTIONS.max())))

        DoseStatus.RINGING -> {
            val start = (ringAt ?: instant).coerceAtMost(instant)
            val end = start.plus(CareRules.UNANSWERED_TIMEOUT)
            if (end.plus(WATCHDOG_DELAY) <=
                instant
            ) {
                noAnswer(end.atZone(now.zone), snoozeDelay)
            } else {
                copy(ringAt = start)
            }
        }

        DoseStatus.PENDING, DoseStatus.TAKEN -> this
    }
}
