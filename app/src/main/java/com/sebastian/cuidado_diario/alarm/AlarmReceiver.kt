package com.sebastian.cuidado_diario.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.app
import java.time.Instant
import kotlinx.coroutines.launch

/** Receives the system alarm and starts whatever must ring. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The system only keeps the CPU awake until the broadcast finishes.
        AlarmWakeLock.acquire(context)
        val scheduledAt = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, System.currentTimeMillis())
        if (intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false)) {
            val test = RingingAlarm(doseId = null, context.getString(R.string.alarm_test_medication), canSnooze = true)
            context.startForegroundService(AlarmService.ringIntent(context, test, scheduledAt))
            return
        }
        runAsync(context) {
            val dose = context.app.repository.alarmFired(Instant.ofEpochMilli(scheduledAt))
            if (dose != null) {
                context.startForegroundService(AlarmService.ringIntent(context, RingingAlarm.of(dose), scheduledAt))
            } else if (AlarmService.current.value == null) {
                AlarmWakeLock.release()
            }
        }
    }
}

/** Lets a receiver use the database, which cannot be read on the main thread. */
internal fun BroadcastReceiver.runAsync(context: Context, block: suspend () -> Unit) {
    val pending = goAsync()
    context.app.scope.launch {
        try {
            block()
        } finally {
            // Null when a test calls onReceive directly.
            pending?.finish()
        }
    }
}
