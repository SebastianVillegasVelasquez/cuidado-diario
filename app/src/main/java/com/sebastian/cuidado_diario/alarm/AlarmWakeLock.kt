package com.sebastian.cuidado_diario.alarm

import android.content.Context
import android.os.PowerManager
import com.sebastian.cuidado_diario.domain.CareRules

/** Keeps the CPU awake from the alarm broadcast until the alarm stops. */
object AlarmWakeLock {
    private const val TAG = "cuidadodiario:alarm"
    private var wakeLock: PowerManager.WakeLock? = null

    /** Covers one alarm. Call it again for the next one. */
    @Synchronized
    fun acquire(context: Context) {
        release()
        wakeLock = context.getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG)
            .apply { acquire(CareRules.UNANSWERED_TIMEOUT.plusMinutes(1).toMillis()) }
    }

    @Synchronized
    fun release() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }
}
