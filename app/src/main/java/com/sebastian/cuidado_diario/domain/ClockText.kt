package com.sebastian.cuidado_diario.domain

import java.time.LocalTime

private const val NO_BREAK_SPACE = '\u00A0'
private const val HALF_DAY_HOURS = 12
private const val HOUR_MINUTES = 60
private const val MINUTE_STEP = 5

val LocalTime.isAfternoon: Boolean get() = hour >= HALF_DAY_HOURS

/** The hour on a 12-hour clock, from 1 to 12. */
val LocalTime.clockHour: Int get() = if (hour % HALF_DAY_HOURS == 0) HALF_DAY_HOURS else hour % HALF_DAY_HOURS

/** For example 2:05. */
fun LocalTime.clockDigits(): String = "$clockHour:${minute.toString().padStart(2, '0')}"

/** With no-break spaces, so the time is never split between two lines. */
fun LocalTime.halfDayMark(): String = if (isAfternoon) "p.${NO_BREAK_SPACE}m." else "a.${NO_BREAK_SPACE}m."

/** For example 2:05 p. m. */
fun LocalTime.clockText(): String = clockDigits() + NO_BREAK_SPACE + halfDayMark()

/** For example "las 2:05 p. m." or "la 1:00 p. m.". */
fun LocalTime.clockTextWithArticle(): String = (if (clockHour == 1) "la " else "las ") + clockText()

/** Moves the hour without changing between morning and afternoon. */
fun LocalTime.stepHour(delta: Int): LocalTime =
    withHour(Math.floorMod(hour + delta, HALF_DAY_HOURS) + if (isAfternoon) HALF_DAY_HOURS else 0)

/** Moves to the next or previous multiple of five minutes without changing the hour. */
fun LocalTime.stepMinutes(forward: Boolean): LocalTime {
    val step = if (forward) minute / MINUTE_STEP + 1 else (minute + MINUTE_STEP - 1) / MINUTE_STEP - 1
    return withMinute(Math.floorMod(step * MINUTE_STEP, HOUR_MINUTES))
}

fun LocalTime.withAfternoon(afternoon: Boolean): LocalTime =
    withHour(hour % HALF_DAY_HOURS + if (afternoon) HALF_DAY_HOURS else 0)
