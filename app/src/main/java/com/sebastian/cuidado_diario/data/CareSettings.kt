package com.sebastian.cuidado_diario.data

import android.content.Context
import androidx.core.content.edit
import com.sebastian.cuidado_diario.domain.CareRules
import java.time.Duration

/** The only setting is a number, so it does not justify a table. Readable before the first unlock, like the doses. */
class CareSettings(context: Context) {
    private val preferences = context.createDeviceProtectedStorageContext()
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    var snoozeDelay: Duration
        get() = Duration.ofMinutes(preferences.getLong(SNOOZE_MINUTES, CareRules.DEFAULT_SNOOZE.toMinutes()))
        set(value) {
            require(value in CareRules.SNOOZE_OPTIONS)
            preferences.edit { putLong(SNOOZE_MINUTES, value.toMinutes()) }
        }

    private companion object {
        const val SNOOZE_MINUTES = "snooze_minutes"
    }
}
