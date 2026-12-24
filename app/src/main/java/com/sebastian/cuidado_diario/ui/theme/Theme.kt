package com.sebastian.cuidado_diario.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorScheme = lightColorScheme(
    primary = CareColors.Tinta,
    onPrimary = CareColors.Superficie,
    background = CareColors.Fondo,
    onBackground = CareColors.Tinta,
    surface = CareColors.Superficie,
    onSurface = CareColors.Tinta,
    onSurfaceVariant = CareColors.TintaSuave,
    outline = CareColors.Borde,
    error = CareColors.SinConfirmar,
    onError = CareColors.Superficie,
)

/** Only light, and without dynamic color: it would replace colors that have a meaning. */
@Composable
fun CuidadodiarioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography(
            bodyLarge = CareType.Cuerpo,
            bodyMedium = CareType.Cuerpo,
            bodySmall = CareType.Cuerpo,
            labelLarge = CareType.Boton,
        ),
        content = content,
    )
}
