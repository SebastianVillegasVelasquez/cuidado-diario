package com.sebastian.cuidado_diario.alarm

import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Product decisions about the alarm. See docs/README.md and docs/requisitos-no-funcionales.md. */
object AlarmRules {
    val SNOOZE_DELAY = 10.minutes

    /** D-2. */
    val UNANSWERED_TIMEOUT = 3.minutes

    /** RNF-04. */
    const val INITIAL_VOLUME = 0.3f
    val VOLUME_RAMP = 30.seconds
}
