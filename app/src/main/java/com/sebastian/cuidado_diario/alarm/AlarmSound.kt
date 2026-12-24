package com.sebastian.cuidado_diario.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import com.sebastian.cuidado_diario.R
import kotlin.time.Duration.Companion.milliseconds

/** Tone and vibration of the alarm. Must be used from the main thread. */
class AlarmSound(private val context: Context) {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(attributes)
        .build()

    private var player: MediaPlayer? = null
    private var previousStreamVolume: Int? = null
    private var startedAt = 0L

    /** Lowers the tone while the voice speaks, so the words can be understood. */
    var ducked = false
        set(value) {
            field = value
            applyVolume()
        }

    fun start() {
        startedAt = SystemClock.elapsedRealtime()
        raiseAlarmStream()
        audioManager.requestAudioFocus(focusRequest)
        player = MediaPlayer.create(context, R.raw.alarm_tone, attributes, audioManager.generateAudioSessionId())
        if (player == null) Log.e(TAG, "The alarm tone could not be loaded")
        player?.isLooping = true
        rampVolume()
        player?.start()
        vibrate()
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        vibrator.cancel()
        player?.release()
        player = null
        audioManager.abandonAudioFocusRequest(focusRequest)
        previousStreamVolume?.let { audioManager.setStreamVolume(AudioManager.STREAM_ALARM, it, 0) }
        previousStreamVolume = null
    }

    /** The player volume is relative to the alarm stream, which the user may have set to zero. */
    private fun raiseAlarmStream() {
        previousStreamVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, max, 0)
    }

    private fun rampVolume() {
        applyVolume()
        if (elapsed() < AlarmRules.VOLUME_RAMP) handler.postDelayed(::rampVolume, RAMP_STEP_MILLIS)
    }

    private fun applyVolume() {
        val volume = alarmVolumeAt(elapsed()) * if (ducked) DUCK_FACTOR else 1f
        player?.setVolume(volume, volume)
    }

    private fun elapsed() = (SystemClock.elapsedRealtime() - startedAt).milliseconds

    private fun vibrate() {
        val effect = VibrationEffect.createWaveform(VIBRATION_PATTERN, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, attributes)
        }
    }

    private companion object {
        const val TAG = "AlarmSound"
        const val RAMP_STEP_MILLIS = 500L
        const val DUCK_FACTOR = 0.25f
        val VIBRATION_PATTERN = longArrayOf(0, 600, 400)
    }
}
