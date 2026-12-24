package com.sebastian.cuidado_diario.alarm

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        enableEdgeToEdge()
        setContent {
            val ringing by AlarmService.ringing.collectAsState()
            LaunchedEffect(ringing) { if (!ringing) finish() }
            // Back must not silence or hide the alarm.
            BackHandler {}
            CuidadodiarioTheme {
                AlarmScreen(
                    onTake = { answer(AlarmService.ACTION_TAKEN) },
                    onSnooze = { answer(AlarmService.ACTION_SNOOZE) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (AlarmService.ringing.value) AlarmTestLog(this).recordScreen()
    }

    private fun answer(action: String) {
        startService(AlarmService.answerIntent(this, action))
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

@Composable
fun AlarmScreen(onTake: () -> Unit, onSnooze: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(stringResource(R.string.alarm_heading), fontSize = 34.sp, lineHeight = 40.sp)
            Text(stringResource(R.string.alarm_test_medication), fontSize = 44.sp, lineHeight = 52.sp)
            Button(
                onClick = onTake,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 128.dp),
            ) {
                Text(stringResource(R.string.alarm_taken), fontSize = 30.sp, lineHeight = 36.sp)
            }
            OutlinedButton(
                onClick = onSnooze,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp),
            ) {
                Text(AlarmNotification.snoozeLabel(LocalContext.current), fontSize = 30.sp, lineHeight = 36.sp)
            }
        }
    }
}
