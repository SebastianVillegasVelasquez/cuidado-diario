package com.sebastian.cuidado_diario

import android.app.Application
import android.content.Context
import com.sebastian.cuidado_diario.alarm.AlarmScheduler
import com.sebastian.cuidado_diario.data.CareDatabase
import com.sebastian.cuidado_diario.data.CareRepository
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Holds the objects that live as long as the process. */
class CuidadoDiarioApp : Application() {
    /** For work that must finish even if the screen or service that started it goes away. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val repository by lazy {
        CareRepository(CareDatabase.open(this), ZonedDateTime::now, AlarmScheduler(this)::scheduleDoses)
    }
}

val Context.app: CuidadoDiarioApp get() = applicationContext as CuidadoDiarioApp
