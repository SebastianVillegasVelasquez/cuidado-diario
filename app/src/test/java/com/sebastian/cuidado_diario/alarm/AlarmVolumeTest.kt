package com.sebastian.cuidado_diario.alarm

import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.junit.Test

class AlarmVolumeTest {
    @Test
    fun startsAtThirtyPercent() {
        assertThat(alarmVolumeAt(0.seconds)).isWithin(TOLERANCE).of(0.3f)
    }

    @Test
    fun isHalfwayUpAfterFifteenSeconds() {
        assertThat(alarmVolumeAt(15.seconds)).isWithin(TOLERANCE).of(0.65f)
    }

    @Test
    fun reachesMaximumAtThirtySecondsAndStaysThere() {
        assertThat(alarmVolumeAt(30.seconds)).isWithin(TOLERANCE).of(1f)
        assertThat(alarmVolumeAt(3.minutes)).isWithin(TOLERANCE).of(1f)
    }

    private companion object {
        const val TOLERANCE = 0.001f
    }
}
