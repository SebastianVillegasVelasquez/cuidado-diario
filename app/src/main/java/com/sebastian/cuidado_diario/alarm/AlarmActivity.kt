package com.sebastian.cuidado_diario.alarm

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sebastian.cuidado_diario.app
import com.sebastian.cuidado_diario.ui.rememberNow
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            val current by AlarmService.current.collectAsState()
            val now by rememberNow()
            LaunchedEffect(current) { if (current == null) finish() }
            // Back must not silence or hide the alarm.
            BackHandler {}
            CuidadodiarioTheme {
                current?.let { alarm ->
                    AlarmScreen(
                        alarm = alarm,
                        time = now.toLocalTime(),
                        snoozeMinutes = app.settings.snoozeDelay.toMinutes(),
                        onTake = { answer(alarm, AlarmService.ACTION_TAKEN) },
                        onSnooze = { answer(alarm, AlarmService.ACTION_SNOOZE) },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.i(AlarmService.TIMING_TAG, "Alarm on screen")
    }

    private fun answer(alarm: RingingAlarm, action: String) {
        startService(AlarmService.answerIntent(this, alarm, action))
    }

    private fun showOverLockScreen() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
    }
}
