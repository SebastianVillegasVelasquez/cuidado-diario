package com.sebastian.cuidado_diario.alarm

import android.app.AlarmManager
import android.app.Application
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import java.time.Duration
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager

@RunWith(AndroidJUnit4::class)
class AlarmFlowTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    @After
    fun tearDown() = unmockkAll()

    @Test
    fun schedule_setsAnAlarmClockAtTheGivenTime() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)

        assertThat(AlarmScheduler(context).schedule(TRIGGER_AT)).isTrue()

        assertThat(alarmManager.nextAlarmClock.triggerTime).isEqualTo(TRIGGER_AT)
    }

    @Test
    fun schedule_withoutPermission_reportsFailure() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)

        assertThat(AlarmScheduler(context).schedule(TRIGGER_AT)).isFalse()

        assertThat(alarmManager.nextAlarmClock).isNull()
    }

    @Test
    fun receiver_startsTheAlarmService() {
        AlarmReceiver().onReceive(context, Intent().putExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, TRIGGER_AT))

        val started = shadowOf(context).nextStartedService
        assertThat(started.component?.className).isEqualTo(AlarmService::class.java.name)
        assertThat(started.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, 0)).isEqualTo(TRIGGER_AT)
    }

    @Test
    fun snooze_schedulesTheAlarmTenMinutesLater() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val before = System.currentTimeMillis()

        answer(AlarmService.ACTION_SNOOZE)

        val delay = alarmManager.nextAlarmClock.triggerTime - before
        assertThat(delay).isAtLeast(TEN_MINUTES_MILLIS)
        assertThat(delay).isLessThan(TEN_MINUTES_MILLIS + 5_000)
    }

    @Test
    fun taken_doesNotScheduleAnotherAlarm() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)

        answer(AlarmService.ACTION_TAKEN)

        assertThat(alarmManager.nextAlarmClock).isNull()
    }

    @Test
    fun unansweredAlarm_ringsForThreeMinutesAndStops() {
        // Robolectric spins forever on a looping MediaPlayer.
        mockkConstructor(AlarmSound::class)
        every { anyConstructed<AlarmSound>().start() } just Runs
        val service = Robolectric.buildService(AlarmService::class.java, AlarmService.ringIntent(context, TRIGGER_AT))
            .create()
            .startCommand(0, 1)

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(179))
        assertThat(AlarmService.ringing.value).isTrue()
        assertThat(shadowOf(service.get()).isStoppedBySelf).isFalse()

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertThat(shadowOf(service.get()).isStoppedBySelf).isTrue()

        service.destroy()
        assertThat(AlarmService.ringing.value).isFalse()
    }

    private fun answer(action: String) {
        Robolectric.buildService(AlarmService::class.java, AlarmService.answerIntent(context, action))
            .create()
            .startCommand(0, 1)
            .destroy()
    }

    private companion object {
        const val TRIGGER_AT = 4_000_000_000_000L
        const val TEN_MINUTES_MILLIS = 600_000L
    }
}
