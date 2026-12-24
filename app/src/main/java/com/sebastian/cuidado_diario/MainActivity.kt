package com.sebastian.cuidado_diario

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sebastian.cuidado_diario.alarm.AlarmActivity
import com.sebastian.cuidado_diario.alarm.AlarmService
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CuidadodiarioTheme {
                AlarmTestScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // A way back to the alarm if its notification was swiped away.
        if (AlarmService.ringing.value) startActivity(Intent(this, AlarmActivity::class.java))
    }
}
