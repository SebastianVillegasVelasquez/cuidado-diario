package com.sebastian.cuidado_diario.ui

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.net.toUri
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.alarm.AlarmNotification
import com.sebastian.cuidado_diario.alarm.AlarmScheduler

/** What Android can tell us that stops the alarm from being heard or seen (RF-21). */
enum class AlarmBlocker(@param:StringRes val message: Int) {
    EXACT_ALARM(R.string.blocker_exact_alarm),
    NOTIFICATIONS(R.string.blocker_notifications),
    CHANNEL(R.string.blocker_notifications),
    FULL_SCREEN(R.string.blocker_full_screen),
    TOTAL_SILENCE(R.string.blocker_total_silence),
}

/** The most serious problem, or null. One at a time, so there is only one thing to do. */
fun findAlarmBlocker(context: Context): AlarmBlocker? {
    val notifications = context.getSystemService(NotificationManager::class.java)
    val channel = notifications.getNotificationChannel(AlarmNotification.CHANNEL_ID)
    val canUseFullScreen =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || notifications.canUseFullScreenIntent()
    return when {
        !AlarmScheduler(context).canSchedule() -> AlarmBlocker.EXACT_ALARM

        !notifications.areNotificationsEnabled() -> AlarmBlocker.NOTIFICATIONS

        channel != null && channel.importance < NotificationManager.IMPORTANCE_HIGH -> AlarmBlocker.CHANNEL

        !canUseFullScreen -> AlarmBlocker.FULL_SCREEN

        notifications.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_NONE ->
            AlarmBlocker.TOTAL_SILENCE

        else -> null
    }
}

/** Opens the setting that removes [blocker]. */
fun openSettingsFor(context: Context, blocker: AlarmBlocker) {
    val appUri = "package:${context.packageName}".toUri()
    val appNotifications = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    val intent = when (blocker) {
        AlarmBlocker.EXACT_ALARM -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, appUri)
        } else {
            appNotifications
        }

        AlarmBlocker.NOTIFICATIONS -> appNotifications

        AlarmBlocker.CHANNEL -> Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, AlarmNotification.CHANNEL_ID)

        AlarmBlocker.FULL_SCREEN -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, appUri)
        } else {
            appNotifications
        }

        AlarmBlocker.TOTAL_SILENCE -> Intent(Settings.ACTION_SOUND_SETTINGS)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Some manufacturers remove these pages. The details of the app always exist.
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri))
    }
}
