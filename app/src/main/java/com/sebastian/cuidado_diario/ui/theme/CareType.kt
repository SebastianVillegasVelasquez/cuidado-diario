package com.sebastian.cuidado_diario.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sebastian.cuidado_diario.R

private val PlexSans = FontFamily(
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_bold, FontWeight.Bold),
)

private val Bold = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Bold, color = CareColors.Tinta)

/** Sizes from docs/diseno.md. Nothing in the app is smaller than [Cuerpo]. */
object CareType {
    // Line height in em, because this text may shrink to fit.
    val HoraAlarma = Bold.copy(fontSize = 72.sp, lineHeight = 1.06.em)
    val Pastilla = Bold.copy(fontSize = 44.sp, lineHeight = 1.09.em)
    val Titulo = Bold.copy(fontSize = 34.sp, lineHeight = 40.sp)
    val Boton = Bold.copy(fontSize = 30.sp, lineHeight = 36.sp)
    val Fila = Bold.copy(fontSize = 26.sp, lineHeight = 32.sp)
    val Etiqueta = Bold.copy(fontSize = 22.sp, lineHeight = 30.sp)
    val Cuerpo = Etiqueta.copy(fontWeight = FontWeight.Medium)
}
