package com.sebastian.cuidado_diario.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.io.File
import java.io.IOException

/**
 * Says a phrase in Spanish, over and over. If there is no usable voice it stays silent.
 *
 * [TextToSpeech.speak] plays audio from the speech engine's process, which does not hold our exact alarm
 * permission and so may be muted by Android 17. Writing the phrase to a file lets the app play it itself.
 */
class AlarmVoice(private val context: Context, private val onSpeakingChange: (Boolean) -> Unit) {
    private val handler = Handler(Looper.getMainLooper())
    private val file = File(context.createDeviceProtectedStorageContext().cacheDir, "alarm_voice.wav")
    private var tts: TextToSpeech? = null
    private var player: MediaPlayer? = null

    fun start(phrase: String) {
        tts = TextToSpeech(context) { status ->
            // Posted because the engine may answer before the constructor returns.
            handler.post {
                if (status == TextToSpeech.SUCCESS) synthesize(phrase) else Log.w(TAG, "No speech engine: $status")
            }
        }
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        tts?.shutdown()
        tts = null
        player?.release()
        player = null
    }

    private fun synthesize(phrase: String) {
        val engine = tts ?: return
        if (!selectSpanish(engine)) {
            Log.w(TAG, "No Spanish voice installed")
            return
        }
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) = Unit

                override fun onDone(utteranceId: String) {
                    handler.post(::play)
                }

                @Deprecated("Required by the base class")
                override fun onError(utteranceId: String) = Unit

                override fun onError(utteranceId: String, errorCode: Int) {
                    Log.w(TAG, "The phrase could not be synthesized: $errorCode")
                }
            },
        )
        engine.synthesizeToFile(phrase, null, file, UTTERANCE_ID)
    }

    /** Online voices are ruled out: they would send the name of the medication out of the phone (RNF-09). */
    private fun selectSpanish(engine: TextToSpeech): Boolean {
        val voice = engine.voices.orEmpty()
            .filter { it.isInstalledSpanish() }
            .maxByOrNull { it.quality }
        return voice != null && engine.setVoice(voice) == TextToSpeech.SUCCESS
    }

    private fun Voice.isInstalledSpanish() = locale.language == SPANISH &&
        !isNetworkConnectionRequired &&
        TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features.orEmpty()

    private fun play() {
        if (tts == null) return
        val newPlayer = MediaPlayer()
        player = newPlayer
        try {
            newPlayer.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            newPlayer.setDataSource(file.path)
            newPlayer.prepare()
        } catch (e: IOException) {
            Log.w(TAG, "The phrase could not be played", e)
            return
        }
        newPlayer.setOnCompletionListener {
            onSpeakingChange(false)
            handler.postDelayed(::speak, REPEAT_DELAY_MILLIS)
        }
        speak()
    }

    private fun speak() {
        onSpeakingChange(true)
        player?.start()
    }

    private companion object {
        const val TAG = "AlarmVoice"
        const val SPANISH = "es"
        const val UTTERANCE_ID = "alarm"
        const val REPEAT_DELAY_MILLIS = 5_000L
    }
}
