package com.sebastian.cuidado_diario.alarm

import android.content.Intent
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.canSnooze

/** What the alarm shows and says. A test alarm (RF-20) has no [doseId], so nothing is recorded. */
data class RingingAlarm(val doseId: Long?, val medicationName: String, val canSnooze: Boolean) {
    fun writeTo(intent: Intent): Intent = intent
        .putExtra(EXTRA_DOSE_ID, doseId ?: NO_DOSE)
        .putExtra(EXTRA_NAME, medicationName)
        .putExtra(EXTRA_CAN_SNOOZE, canSnooze)

    companion object {
        private const val EXTRA_DOSE_ID = "dose_id"
        private const val EXTRA_NAME = "medication_name"
        private const val EXTRA_CAN_SNOOZE = "can_snooze"
        private const val NO_DOSE = -1L

        fun of(dose: Dose) = RingingAlarm(dose.id, dose.medicationName, dose.canSnooze)

        fun readFrom(intent: Intent) = RingingAlarm(
            doseId = intent.getLongExtra(EXTRA_DOSE_ID, NO_DOSE).takeIf { it != NO_DOSE },
            medicationName = intent.getStringExtra(EXTRA_NAME).orEmpty(),
            canSnooze = intent.getBooleanExtra(EXTRA_CAN_SNOOZE, true),
        )
    }
}
