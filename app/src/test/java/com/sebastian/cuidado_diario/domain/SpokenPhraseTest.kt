package com.sebastian.cuidado_diario.domain

import com.google.common.truth.Truth.assertThat
import java.time.LocalTime
import org.junit.Test

class SpokenPhraseTest {
    @Test
    fun phrase_saysTheHourAndTheMedication() {
        assertThat(spokenPhrase(LocalTime.of(14, 0), "Vitamina D"))
            .isEqualTo("Son las dos de la tarde. Es hora de la pastilla: Vitamina D.")
    }

    @Test
    fun oneOClock_usesTheSingular() {
        assertThat(spokenTime(LocalTime.of(13, 0))).isEqualTo("Es la una de la tarde")
        assertThat(spokenTime(LocalTime.of(1, 10))).isEqualTo("Es la una y diez de la madrugada")
    }

    @Test
    fun minutes_areSpokenInWords() {
        assertThat(spokenTime(LocalTime.of(14, 13))).isEqualTo("Son las dos y trece de la tarde")
        assertThat(spokenTime(LocalTime.of(8, 15))).isEqualTo("Son las ocho y cuarto de la mañana")
        assertThat(spokenTime(LocalTime.of(20, 30))).isEqualTo("Son las ocho y media de la noche")
        assertThat(spokenTime(LocalTime.of(9, 21))).isEqualTo("Son las nueve y veintiuno de la mañana")
        assertThat(spokenTime(LocalTime.of(9, 45))).isEqualTo("Son las nueve y cuarenta y cinco de la mañana")
        assertThat(spokenTime(LocalTime.of(9, 50))).isEqualTo("Son las nueve y cincuenta de la mañana")
    }

    @Test
    fun partOfTheDay_followsTheHour() {
        assertThat(spokenTime(LocalTime.MIDNIGHT)).isEqualTo("Son las doce de la noche")
        assertThat(spokenTime(LocalTime.of(5, 0))).isEqualTo("Son las cinco de la madrugada")
        assertThat(spokenTime(LocalTime.of(6, 0))).isEqualTo("Son las seis de la mañana")
        assertThat(spokenTime(LocalTime.NOON)).isEqualTo("Son las doce del mediodía")
        assertThat(spokenTime(LocalTime.of(19, 0))).isEqualTo("Son las siete de la noche")
    }
}
