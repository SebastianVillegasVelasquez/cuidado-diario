package com.sebastian.cuidado_diario.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The system only keeps the CPU awake until this method returns.
        AlarmWakeLock.acquire(context)
        val scheduledAt = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, System.currentTimeMillis())
        context.startForegroundService(AlarmService.ringIntent(context, scheduledAt))
    }
}
