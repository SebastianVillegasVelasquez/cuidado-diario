package com.sebastian.cuidado_diario.ui

import android.app.Application
import android.app.NotificationManager
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.alarm.AlarmNotification
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

/**
 * RF-21 and RNF-07. It runs as Android 13 because Robolectric cannot simulate the full-screen permission, which
 * exists since Android 14.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class AlarmBlockerTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val notifications = context.getSystemService(NotificationManager::class.java)

    @Before
    fun allowEverything() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
    }

    @Test
    fun nothingMissing_noWarning() {
        assertThat(findAlarmBlocker(context)).isNull()
    }

    @Test
    fun exactAlarmsDenied_isTheFirstWarning() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        shadowOf(notifications).setNotificationsEnabled(false)

        assertThat(findAlarmBlocker(context)).isEqualTo(AlarmBlocker.EXACT_ALARM)
    }

    @Test
    fun notificationsDenied_isWarned() {
        shadowOf(notifications).setNotificationsEnabled(false)

        assertThat(findAlarmBlocker(context)).isEqualTo(AlarmBlocker.NOTIFICATIONS)
    }

    @Test
    fun mutedChannel_isWarned() {
        notifications.getNotificationChannel(AlarmNotification.CHANNEL_ID).importance =
            NotificationManager.IMPORTANCE_LOW

        assertThat(findAlarmBlocker(context)).isEqualTo(AlarmBlocker.CHANNEL)
    }

    @Test
    fun totalSilence_isWarned() {
        notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)

        assertThat(findAlarmBlocker(context)).isEqualTo(AlarmBlocker.TOTAL_SILENCE)
    }

    /** Checks the merged manifest, where a library could add the permission. */
    @Test
    fun app_cannotUseTheInternet() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)

        assertThat(info.requestedPermissions).asList().doesNotContain("android.permission.INTERNET")
    }
}
