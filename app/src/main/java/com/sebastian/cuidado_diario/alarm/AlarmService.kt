package com.sebastian.cuidado_diario.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import com.sebastian.cuidado_diario.app
import com.sebastian.cuidado_diario.domain.CareRules
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.spokenPhrase
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Rings until the person answers. It owns the sound so the alarm is heard even if its screen cannot open. */
class AlarmService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var sound: AlarmSound
    private lateinit var voice: AlarmVoice

    override fun onCreate() {
        super.onCreate()
        sound = AlarmSound(this)
        voice = AlarmVoice(this) { speaking ->
            sound.ducked = speaking
            if (speaking) Log.i(TIMING_TAG, "Voice started")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarm = intent?.let(RingingAlarm::readFrom)
        when {
            alarm == null -> stopSelf()

            intent.action == ACTION_RING -> {
                // Real doses go before a test.
                val current = mutableCurrent.value
                val next = if (alarm.doseId == null && current != null) current else alarm
                ring(next, intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, 0))
            }

            mutableCurrent.value == null -> stopSelf()

            // A second tap on the previous dose must not answer the one that rings now.
            alarm.doseId == mutableCurrent.value?.doseId -> answer(alarm, intent.action)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        silence()
        AlarmWakeLock.release()
        mutableCurrent.value = null
        super.onDestroy()
    }

    private fun ring(alarm: RingingAlarm, scheduledAt: Long) {
        val isNew = alarm != mutableCurrent.value
        mutableCurrent.value = alarm
        startForeground(AlarmNotification.ID, AlarmNotification.build(this, alarm))
        if (!isNew) return

        silence()
        AlarmWakeLock.acquire(this)
        sound.start()
        Log.i(TIMING_TAG, "Sound ${System.currentTimeMillis() - scheduledAt} ms after the scheduled time")
        voice.start(spokenPhrase(LocalTime.now(), alarm.medicationName))
        handler.postDelayed({ answer(alarm, ACTION_NO_ANSWER) }, CareRules.UNANSWERED_TIMEOUT.toMillis())
    }

    private fun answer(alarm: RingingAlarm, action: String?) {
        if (alarm.doseId == null) {
            if (action == ACTION_SNOOZE) AlarmScheduler(this).scheduleTest(Instant.now().plus(app.settings.snoozeDelay))
            if (action == ACTION_NO_ANSWER) Log.w(TAG, "Nobody answered the test alarm")
            stopSelf()
            return
        }
        app.scope.launch {
            val next = record(alarm.doseId, action)
            if (next == null) stopSelf() else ring(RingingAlarm.of(next), System.currentTimeMillis())
        }
    }

    /** Saves the answer and returns the next dose that must ring. */
    private suspend fun record(doseId: Long, action: String?): Dose? = when (action) {
        ACTION_TAKEN -> app.repository.takeRinging(doseId)
        ACTION_SNOOZE -> app.repository.snoozeRinging(doseId)
        else -> app.repository.ringingUnanswered(doseId)
    }

    private fun silence() {
        handler.removeCallbacksAndMessages(null)
        voice.stop()
        sound.stop()
    }

    companion object {
        const val ACTION_TAKEN = "com.sebastian.cuidado_diario.TAKEN"
        const val ACTION_SNOOZE = "com.sebastian.cuidado_diario.SNOOZE"
        private const val ACTION_NO_ANSWER = "com.sebastian.cuidado_diario.NO_ANSWER"
        private const val ACTION_RING = "com.sebastian.cuidado_diario.RING"

        /** Filter the log by this tag to measure RNF-01 and RNF-02. */
        const val TIMING_TAG = "AlarmTiming"
        private const val TAG = "AlarmService"

        private val mutableCurrent = MutableStateFlow<RingingAlarm?>(null)
        val current: StateFlow<RingingAlarm?> = mutableCurrent.asStateFlow()

        fun ringIntent(context: Context, alarm: RingingAlarm, scheduledAt: Long): Intent =
            alarm.writeTo(Intent(context, AlarmService::class.java))
                .setAction(ACTION_RING)
                .putExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, scheduledAt)

        fun answerIntent(context: Context, alarm: RingingAlarm, action: String): Intent =
            alarm.writeTo(Intent(context, AlarmService::class.java)).setAction(action)
    }
}
