package com.sebastian.cuidado_diario.alarm

import android.content.Context
import android.util.Log
import androidx.core.content.edit

/** Timings of the last test alarm, to measure RNF-01 and RNF-02. Temporary: only for the alarm proof. */
class AlarmTestLog(context: Context) {
    private val preferences = context.createDeviceProtectedStorageContext()
        .getSharedPreferences("alarm_test", Context.MODE_PRIVATE)

    val scheduledAt: Long? get() = read(SCHEDULED)
    val soundAt: Long? get() = read(SOUND)
    val screenAt: Long? get() = read(SCREEN)
    val voiceAt: Long? get() = read(VOICE)

    fun start(scheduledAt: Long) = preferences.edit {
        clear()
        putLong(SCHEDULED, scheduledAt)
    }

    fun recordSound() = recordFirst(SOUND)

    fun recordScreen() = recordFirst(SCREEN)

    fun recordVoice() = recordFirst(VOICE)

    private fun recordFirst(key: String) {
        if (preferences.contains(key)) return
        val now = System.currentTimeMillis()
        preferences.edit { putLong(key, now) }
        Log.i("AlarmTestLog", "$key ${now - (scheduledAt ?: now)} ms after the scheduled time")
    }

    private fun read(key: String) = if (preferences.contains(key)) preferences.getLong(key, 0) else null

    private companion object {
        const val SCHEDULED = "scheduled"
        const val SOUND = "sound"
        const val SCREEN = "screen"
        const val VOICE = "voice"
    }
}
