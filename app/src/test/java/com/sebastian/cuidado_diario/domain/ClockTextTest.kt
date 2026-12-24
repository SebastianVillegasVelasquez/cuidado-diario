package com.sebastian.cuidado_diario.domain

import com.google.common.truth.Truth.assertThat
import java.time.LocalTime
import org.junit.Test

class ClockTextTest {
    @Test
    fun clockText_usesTwelveHoursAndNeverBreaks() {
        assertThat(LocalTime.of(14, 5).clockText()).isEqualTo("2:05\u00A0p.\u00A0m.")
        assertThat(LocalTime.MIDNIGHT.clockText()).isEqualTo("12:00\u00A0a.\u00A0m.")
        assertThat(LocalTime.NOON.clockText()).isEqualTo("12:00\u00A0p.\u00A0m.")
    }

    @Test
    fun article_agreesWithTheHour() {
        assertThat(LocalTime.of(13, 5).clockTextWithArticle()).startsWith("la 1:05")
        assertThat(LocalTime.of(14, 5).clockTextWithArticle()).startsWith("las 2:05")
    }

    @Test
    fun stepHour_staysInTheSameHalfOfTheDay() {
        assertThat(LocalTime.of(11, 0).stepHour(1)).isEqualTo(LocalTime.MIDNIGHT)
        assertThat(LocalTime.of(12, 0).stepHour(-1)).isEqualTo(LocalTime.of(23, 0))
        assertThat(LocalTime.of(14, 0).stepHour(1)).isEqualTo(LocalTime.of(15, 0))
    }

    @Test
    fun stepMinutes_movesFiveByFive() {
        assertThat(LocalTime.of(14, 0).stepMinutes(forward = true)).isEqualTo(LocalTime.of(14, 5))
        assertThat(LocalTime.of(14, 55).stepMinutes(forward = true)).isEqualTo(LocalTime.of(14, 0))
        assertThat(LocalTime.of(14, 0).stepMinutes(forward = false)).isEqualTo(LocalTime.of(14, 55))
        assertThat(LocalTime.of(14, 3).stepMinutes(forward = true)).isEqualTo(LocalTime.of(14, 5))
        assertThat(LocalTime.of(14, 3).stepMinutes(forward = false)).isEqualTo(LocalTime.of(14, 0))
    }

    @Test
    fun withAfternoon_keepsTheClockHour() {
        assertThat(LocalTime.of(2, 30).withAfternoon(true)).isEqualTo(LocalTime.of(14, 30))
        assertThat(LocalTime.NOON.withAfternoon(false)).isEqualTo(LocalTime.MIDNIGHT)
    }
}
