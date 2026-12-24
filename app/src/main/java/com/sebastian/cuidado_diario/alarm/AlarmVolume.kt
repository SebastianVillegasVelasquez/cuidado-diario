package com.sebastian.cuidado_diario.alarm

import kotlin.time.Duration

/** Player volume, from 0 to 1, once the alarm has been ringing for [elapsed]. */
fun alarmVolumeAt(elapsed: Duration): Float {
    val progress = (elapsed / AlarmRules.VOLUME_RAMP).toFloat().coerceIn(0f, 1f)
    return AlarmRules.INITIAL_VOLUME + (1f - AlarmRules.INITIAL_VOLUME) * progress
}
