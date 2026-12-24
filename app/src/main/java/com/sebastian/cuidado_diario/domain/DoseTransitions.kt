package com.sebastian.cuidado_diario.domain

import java.time.Duration
import java.time.ZonedDateTime

// Every transition returns the dose unchanged when it does not apply, so answering twice is harmless.

val Dose.canSnooze: Boolean get() = snoozeCount < CareRules.MAX_SNOOZES

fun Dose.canTake(now: ZonedDateTime): Boolean = when (status) {
    DoseStatus.TAKEN -> false
    DoseStatus.PENDING -> !now.isBefore(scheduledAt.atZone(now.zone).minus(CareRules.EARLY_CONFIRMATION))
    DoseStatus.RINGING, DoseStatus.SNOOZED, DoseStatus.UNCONFIRMED -> true
}

fun Dose.take(now: ZonedDateTime): Dose =
    if (canTake(now)) copy(status = DoseStatus.TAKEN, answeredAt = now.toInstant(), ringAt = null) else this

fun Dose.ring(now: ZonedDateTime): Dose = when (status) {
    DoseStatus.PENDING, DoseStatus.SNOOZED -> copy(status = DoseStatus.RINGING, ringAt = now.toInstant())
    else -> this
}

fun Dose.snooze(now: ZonedDateTime, delay: Duration = CareRules.DEFAULT_SNOOZE): Dose =
    if (status == DoseStatus.RINGING &&
        canSnooze
    ) {
        copy(
            status = DoseStatus.SNOOZED,
            snoozeCount = snoozeCount + 1,
            ringAt = now.toInstant().plus(delay),
        )
    } else {
        this
    }

fun Dose.noAnswer(now: ZonedDateTime, delay: Duration = CareRules.DEFAULT_SNOOZE): Dose = when {
    status != DoseStatus.RINGING -> this
    canSnooze -> snooze(now, delay)
    else -> unconfirmed()
}

fun Dose.undo(now: ZonedDateTime): Dose = when {
    status != DoseStatus.TAKEN -> this
    scheduledAt.atZone(now.zone).isAfter(now) -> pending()
    else -> unconfirmed()
}

internal fun Dose.pending() = copy(status = DoseStatus.PENDING, answeredAt = null, snoozeCount = 0, ringAt = null)

internal fun Dose.unconfirmed() = copy(status = DoseStatus.UNCONFIRMED, answeredAt = null, ringAt = null)
