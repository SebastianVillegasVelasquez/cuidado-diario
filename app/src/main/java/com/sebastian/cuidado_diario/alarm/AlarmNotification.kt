package com.sebastian.cuidado_diario.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.domain.CareRules

object AlarmNotification {
    const val ID = 1
    private const val CHANNEL_ID = "alarm"

    fun build(context: Context, alarm: RingingAlarm): Notification {
        createChannel(context)
        val openAlarm = PendingIntent.getActivity(
            context,
            0,
            Intent(context, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(context.getString(R.string.alarm_heading))
            .setContentText(alarm.medicationName)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setOngoing(true)
            // Over the alarm screen, a heads-up would hide the name of the medication.
            .setOnlyAlertOnce(AlarmActivity.isVisible)
            .setContentIntent(openAlarm)
            .setFullScreenIntent(openAlarm, true)
            .addAction(0, context.getString(R.string.alarm_taken), answer(context, alarm, AlarmService.ACTION_TAKEN))
        if (alarm.canSnooze) {
            builder.addAction(0, snoozeLabel(context), answer(context, alarm, AlarmService.ACTION_SNOOZE))
        }
        return builder.build()
    }

    fun snoozeLabel(context: Context): String =
        context.getString(R.string.alarm_snooze, CareRules.SNOOZE_DELAY.toMinutes())

    private fun answer(context: Context, alarm: RingingAlarm, action: String) = PendingIntent.getService(
        context,
        0,
        AlarmService.answerIntent(context, alarm, action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Silent: the service plays the sound, so it can control the volume and use the alarm stream. */
    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.alarm_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
