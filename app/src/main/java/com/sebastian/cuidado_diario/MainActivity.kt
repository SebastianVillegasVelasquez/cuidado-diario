package com.sebastian.cuidado_diario

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.sebastian.cuidado_diario.alarm.AlarmActivity
import com.sebastian.cuidado_diario.alarm.AlarmService
import com.sebastian.cuidado_diario.ui.CareApp
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always light, so the system icons must always be dark.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent { CuidadodiarioTheme { CareApp() } }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // With the app open, the alarm takes the whole screen instead of showing a heads-up.
                AlarmService.current.filterNotNull().collect {
                    startActivity(Intent(this@MainActivity, AlarmActivity::class.java))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.scope.launch { app.repository.refresh() }
    }
}
