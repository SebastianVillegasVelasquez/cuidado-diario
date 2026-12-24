package com.sebastian.cuidado_diario.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import com.sebastian.cuidado_diario.ui.theme.CareColors
import org.junit.Test

/** RNF-10: every text needs a contrast of 7:1 or more. */
class ContrastTest {
    @Test
    fun textColors_haveEnoughContrast() {
        val pairs = with(CareColors) {
            listOf(
                Tinta to Fondo, Tinta to Superficie, Tinta to TomadaTenue, Tinta to Posponer,
                TintaSuave to Fondo, TintaSuave to Superficie, TintaSuave to TomadaTenue,
                Superficie to Tomada, Superficie to Tinta, Superficie to SinConfirmar,
                SinConfirmar to Superficie, SinConfirmar to Fondo,
            )
        }

        pairs.forEach { (text, background) ->
            assertWithMessage("$text on $background").that(contrast(text, background)).isAtLeast(7f)
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
