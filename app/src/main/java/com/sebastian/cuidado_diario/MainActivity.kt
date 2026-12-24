package com.sebastian.cuidado_diario

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sebastian.cuidado_diario.alarm.AlarmActivity
import com.sebastian.cuidado_diario.alarm.AlarmService
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme
import kotlinx.coroutines.launch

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
        app.scope.launch { app.repository.refresh() }
        // A way back to the alarm if its notification was swiped away.
        if (AlarmService.current.value != null) startActivity(Intent(this, AlarmActivity::class.java))
    }
}
