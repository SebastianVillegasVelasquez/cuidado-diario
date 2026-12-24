package com.sebastian.cuidado_diario.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.sebastian.cuidado_diario.MainActivity
import java.time.Instant

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun canSchedule(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** There is one system alarm for all the doses: the earliest. Null means that nothing is due. */
    fun scheduleDoses(at: Instant?) {
        if (at == null) {
            alarmManager.cancel(alarmIntent(DOSE_REQUEST, Intent(context, AlarmReceiver::class.java)))
        } else if (!schedule(DOSE_REQUEST, at, isTest = false)) {
            Log.e(TAG, "Exact alarm permission missing: the alarm at $at will not ring")
        }
    }

    /** Returns false if the exact alarm permission is missing. */
    fun scheduleTest(at: Instant): Boolean = schedule(TEST_REQUEST, at, isTest = true)

    private fun schedule(requestCode: Int, at: Instant, isTest: Boolean): Boolean {
        if (!canSchedule()) return false
        val showApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val ring = Intent(context, AlarmReceiver::class.java)
            .putExtra(EXTRA_SCHEDULED_AT, at.toEpochMilli())
            .putExtra(EXTRA_IS_TEST, isTest)
        alarmManager.setAlarmClock(
            AlarmManager.AlarmClockInfo(at.toEpochMilli(), showApp),
            alarmIntent(requestCode, ring),
        )
        return true
    }

    private fun alarmIntent(requestCode: Int, intent: Intent) = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val EXTRA_SCHEDULED_AT = "scheduled_at"
        const val EXTRA_IS_TEST = "is_test"
        private const val DOSE_REQUEST = 0
        private const val TEST_REQUEST = 1
        private const val TAG = "AlarmScheduler"
    }
}
