package com.sebastian.cuidado_diario

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import com.sebastian.cuidado_diario.alarm.AlarmNotification
import com.sebastian.cuidado_diario.alarm.AlarmScheduler
import com.sebastian.cuidado_diario.data.CareDatabase
import com.sebastian.cuidado_diario.data.CareRepository
import com.sebastian.cuidado_diario.data.CareSettings
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Holds the objects that live as long as the process. */
class CuidadoDiarioApp : Application() {
    /** For work that must finish even if the screen or service that started it goes away. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val settings by lazy { CareSettings(this) }

    val repository by lazy {
        CareRepository(
            database = CareDatabase.open(this),
            clock = ZonedDateTime::now,
            snoozeDelay = { settings.snoozeDelay },
            scheduleNext = AlarmScheduler(this)::scheduleDoses,
        )
    }

    private var startedActivities = 0

    /** Whether the person is looking at one of our screens. */
    val isVisible: Boolean get() = startedActivities > 0

    override fun onCreate() {
        super.onCreate()
        AlarmNotification.createChannel(this)
        registerActivityLifecycleCallbacks(
            object : ActivityLifecycleCallbacks {
                override fun onActivityStarted(activity: Activity) {
                    startedActivities++
                }

                override fun onActivityStopped(activity: Activity) {
                    startedActivities--
                }

                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

                override fun onActivityResumed(activity: Activity) = Unit

                override fun onActivityPaused(activity: Activity) = Unit

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

                override fun onActivityDestroyed(activity: Activity) = Unit
            },
        )
    }
}

val Context.app: CuidadoDiarioApp get() = applicationContext as CuidadoDiarioApp
