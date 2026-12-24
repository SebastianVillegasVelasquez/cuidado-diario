package com.sebastian.cuidado_diario.domain

import java.time.Duration

/** Product decisions, in one place. The D-n codes refer to docs/README.md. */
object CareRules {
    /** D-1. */
    const val MAX_SNOOZES = 3

    /** D-2. */
    val UNANSWERED_TIMEOUT: Duration = Duration.ofMinutes(3)

    /** D-3. */
    val EARLY_CONFIRMATION: Duration = Duration.ofMinutes(60)

    /** RF-11. */
    val SNOOZE_OPTIONS: List<Duration> = listOf(Duration.ofMinutes(10), Duration.ofMinutes(15))
    val DEFAULT_SNOOZE: Duration = SNOOZE_OPTIONS.first()

    /** D-6. A dose this late still rings, for example after a restart. Later than this it is unconfirmed. */
    val LATE_ALARM_GRACE: Duration = Duration.ofMinutes(15)
}
