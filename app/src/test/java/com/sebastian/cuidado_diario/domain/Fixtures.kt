package com.sebastian.cuidado_diario.domain

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

val BOGOTA: ZoneId = ZoneId.of("America/Bogota")

/** A moment of the test day, 10 March 2026, unless another [day] is given. */
fun at(time: String, day: Int = 10): ZonedDateTime = local(time, day).atZone(BOGOTA)

fun local(time: String, day: Int = 10): LocalDateTime = LocalDateTime.of(2026, 3, day, 0, 0).with(LocalTime.parse(time))

fun medication(time: String, id: Long = 1, name: String = "Vitamina D", from: LocalDateTime = local("00:00", day = 1)) =
    Medication(id = id, name = name, time = LocalTime.parse(time), effectiveFrom = from)

fun dose(time: String, status: DoseStatus, id: Long = 1, medicationId: Long = 1, day: Int = 10) = Dose(
    id = id,
    medicationId = medicationId,
    medicationName = "Vitamina D",
    scheduledAt = local(time, day),
    status = status,
)

/** Past days already recorded, so tests only see what happens on the test day. */
fun recordedDays(vararg medicationIds: Long) = medicationIds.flatMap { id ->
    (1..9).map { day -> dose("00:00", DoseStatus.TAKEN, id = id * 100 + day, medicationId = id, day = day) }
}
