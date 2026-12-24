package com.sebastian.cuidado_diario.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.sebastian.cuidado_diario.MainActivity

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun canSchedule(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** Replaces any alarm already scheduled. Returns false if the exact alarm permission is missing. */
    fun schedule(atMillis: Long): Boolean {
        if (!canSchedule()) return false
        val showApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val ring = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, AlarmReceiver::class.java).putExtra(EXTRA_SCHEDULED_AT, atMillis),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(atMillis, showApp), ring)
        return true
    }

    companion object {
        const val EXTRA_SCHEDULED_AT = "scheduled_at"
    }
}
