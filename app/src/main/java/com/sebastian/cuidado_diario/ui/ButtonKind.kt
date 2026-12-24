package com.sebastian.cuidado_diario.ui

import androidx.compose.ui.graphics.Color
import com.sebastian.cuidado_diario.ui.theme.CareColors

enum class ButtonKind(val background: Color, val content: Color, val outline: Color) {
    /** Only for "Ya la tomé". */
    TAKEN(CareColors.Tomada, CareColors.Superficie, CareColors.Tomada),
    SNOOZE(CareColors.Posponer, CareColors.Tinta, CareColors.Tinta),
    PRIMARY(CareColors.Tinta, CareColors.Superficie, CareColors.Tinta),
    SECONDARY(CareColors.Superficie, CareColors.Tinta, CareColors.Tinta),
}
