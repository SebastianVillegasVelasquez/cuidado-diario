package com.sebastian.cuidado_diario.domain

import java.time.LocalTime

private val HOURS = listOf(
    "doce", "una", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez", "once",
)

private val MINUTES = listOf(
    "", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
    "diez", "once", "doce", "trece", "catorce", "cuarto", "dieciséis", "diecisiete", "dieciocho", "diecinueve",
    "veinte", "veintiuno", "veintidós", "veintitrés", "veinticuatro",
    "veinticinco", "veintiséis", "veintisiete", "veintiocho", "veintinueve",
)

private val TENS = mapOf(3 to "treinta", 4 to "cuarenta", 5 to "cincuenta")

private const val HALF_HOUR = 30
private const val TEN = 10

/** What the voice says when a dose is due. It lives here, and not in strings.xml, because grammar is logic. */
fun spokenPhrase(time: LocalTime, medicationName: String): String =
    "${spokenTime(time)}. Es hora de la pastilla: $medicationName."

fun spokenTime(time: LocalTime): String {
    val hour = HOURS[time.hour % HOURS.size]
    val verb = if (hour == "una") "Es la" else "Son las"
    val minutes = if (time.minute == 0) "" else " y ${spokenMinutes(time.minute)}"
    return "$verb $hour$minutes ${partOfDay(time.hour)}"
}

private fun spokenMinutes(minute: Int): String {
    val units = minute % TEN
    return when {
        minute < HALF_HOUR -> MINUTES[minute]
        minute == HALF_HOUR -> "media"
        units == 0 -> TENS.getValue(minute / TEN)
        else -> "${TENS.getValue(minute / TEN)} y ${MINUTES[units]}"
    }
}

@Suppress("MagicNumber")
private fun partOfDay(hour: Int) = when (hour) {
    0 -> "de la noche"
    in 1..5 -> "de la madrugada"
    in 6..11 -> "de la mañana"
    12 -> "del mediodía"
    in 13..18 -> "de la tarde"
    else -> "de la noche"
}
