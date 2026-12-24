package com.sebastian.cuidado_diario.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime

/** The doses of [date] in order, including those that have not rung yet. */
fun dosesOfDay(medications: List<Medication>, doses: List<Dose>, date: LocalDate): List<Dose> {
    val recorded = doses.filter { it.scheduledAt.toLocalDate() == date }
    val planned = medications.filter { it.active && !doses.covers(it, date) }
        .map { it.doseOn(date) }
        .filter { dose -> medications.first { it.id == dose.medicationId }.isEffectiveAt(dose.scheduledAt) }
    return (recorded + planned).sortedWith(compareBy({ it.scheduledAt }, { it.medicationName }))
}

/** When a changed hour takes effect. A dose already answered or missed today is never asked for again. */
fun startAfterChange(medicationId: Long, doses: List<Dose>, now: ZonedDateTime): LocalDateTime {
    val lastDay = doses.filter { it.medicationId == medicationId && it.status != DoseStatus.PENDING }
        .map { it.scheduledAt.toLocalDate() }
        .filter { it >= now.toLocalDate() }
        .maxOrNull()
    return lastDay?.plusDays(1)?.atStartOfDay() ?: now.toLocalDateTime()
}

/**
 * A start in the future is only valid right after a day already answered. Otherwise the clock was ahead when the
 * medication was saved, and its alarms would stay silent until that date.
 */
internal fun Medication.withValidStart(doses: List<Dose>, now: ZonedDateTime): Medication {
    val dayBefore = effectiveFrom.toLocalDate().minusDays(1)
    val isDeferred = doses.any {
        it.medicationId == id && it.scheduledAt.toLocalDate() == dayBefore && it.status != DoseStatus.PENDING
    }
    val isValid = effectiveFrom <= now.toLocalDateTime() || isDeferred
    return if (isValid) this else copy(effectiveFrom = now.toLocalDateTime())
}

private fun Medication.isEffectiveAt(time: LocalDateTime) = time >= effectiveFrom

private fun Medication.doseOn(date: LocalDate) =
    Dose(medicationId = id, medicationName = name, scheduledAt = date.atTime(time))

private fun List<Dose>.covers(medication: Medication, date: LocalDate) =
    any { it.medicationId == medication.id && it.scheduledAt.toLocalDate() == date }

internal fun Medication.unrecordedDoses(doses: List<Dose>, now: ZonedDateTime): List<Dose> =
    (0..PLANNING_DAYS).map { now.toLocalDate().minusDays(it) }
        .filterNot { doses.covers(this, it) }
        .map { doseOn(it) }
        .filter { isEffectiveAt(it.scheduledAt) && it.scheduledAt <= now.toLocalDateTime() }

internal fun Medication.nextOccurrence(doses: List<Dose>, now: ZonedDateTime): Instant =
    generateSequence(now.toLocalDate()) { it.plusDays(1) }
        .filterNot { doses.covers(this, it) }
        .map { doseOn(it).scheduledAt }
        .first { isEffectiveAt(it) && it > now.toLocalDateTime() }
        .atZone(now.zone)
        .toInstant()
