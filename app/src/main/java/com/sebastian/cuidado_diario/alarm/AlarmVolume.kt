package com.sebastian.cuidado_diario.alarm

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

// RNF-04.
private const val INITIAL_VOLUME = 0.3f
val VOLUME_RAMP = 30.seconds

/** Player volume, from 0 to 1, once the alarm has been ringing for [elapsed]. */
fun alarmVolumeAt(elapsed: Duration): Float {
    val progress = (elapsed / VOLUME_RAMP).toFloat().coerceIn(0f, 1f)
    return INITIAL_VOLUME + (1f - INITIAL_VOLUME) * progress
}
