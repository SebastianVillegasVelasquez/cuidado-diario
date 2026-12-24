package com.sebastian.cuidado_diario.alarm

import android.content.Context
import android.os.PowerManager
import kotlin.time.Duration.Companion.minutes

/** Keeps the CPU awake from the alarm broadcast until the alarm stops. */
object AlarmWakeLock {
    private const val TAG = "cuidadodiario:alarm"
    private var wakeLock: PowerManager.WakeLock? = null

    fun acquire(context: Context) {
        release()
        wakeLock = context.getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG)
            .apply { acquire((AlarmRules.UNANSWERED_TIMEOUT + 1.minutes).inWholeMilliseconds) }
    }

    fun release() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }
}
