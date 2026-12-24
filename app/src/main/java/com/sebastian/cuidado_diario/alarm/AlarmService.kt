package com.sebastian.cuidado_diario.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import com.sebastian.cuidado_diario.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Rings until the person answers. It owns the sound so the alarm is heard even if its screen cannot open. */
class AlarmService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var sound: AlarmSound
    private lateinit var voice: AlarmVoice
    private lateinit var testLog: AlarmTestLog

    override fun onCreate() {
        super.onCreate()
        sound = AlarmSound(this)
        testLog = AlarmTestLog(this)
        voice = AlarmVoice(this) { speaking ->
            sound.ducked = speaking
            if (speaking) testLog.recordVoice()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_RING -> ring(intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, 0))

            ACTION_SNOOZE -> {
                AlarmScheduler(this).schedule(
                    System.currentTimeMillis() + AlarmRules.SNOOZE_DELAY.inWholeMilliseconds,
                )
                stopSelf()
            }

            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        voice.stop()
        sound.stop()
        AlarmWakeLock.release()
        mutableRinging.value = false
        super.onDestroy()
    }

    private fun ring(scheduledAt: Long) {
        val alreadyRinging = mutableRinging.value
        mutableRinging.value = true
        startForeground(AlarmNotification.ID, AlarmNotification.build(this))
        if (alreadyRinging) return

        testLog.start(scheduledAt)
        sound.start()
        testLog.recordSound()
        voice.start(getString(R.string.alarm_voice_phrase, getString(R.string.alarm_test_medication)))
        handler.postDelayed(
            {
                Log.w(TAG, "Nobody answered the alarm")
                stopSelf()
            },
            AlarmRules.UNANSWERED_TIMEOUT.inWholeMilliseconds,
        )
    }

    companion object {
        const val ACTION_TAKEN = "com.sebastian.cuidado_diario.TAKEN"
        const val ACTION_SNOOZE = "com.sebastian.cuidado_diario.SNOOZE"
        private const val ACTION_RING = "com.sebastian.cuidado_diario.RING"
        private const val TAG = "AlarmService"

        private val mutableRinging = MutableStateFlow(false)
        val ringing: StateFlow<Boolean> = mutableRinging.asStateFlow()

        fun ringIntent(context: Context, scheduledAt: Long): Intent = Intent(context, AlarmService::class.java)
            .setAction(ACTION_RING)
            .putExtra(AlarmScheduler.EXTRA_SCHEDULED_AT, scheduledAt)

        fun answerIntent(context: Context, action: String): Intent =
            Intent(context, AlarmService::class.java).setAction(action)
    }
}
