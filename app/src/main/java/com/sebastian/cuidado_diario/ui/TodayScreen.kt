package com.sebastian.cuidado_diario.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.DoseStatus
import com.sebastian.cuidado_diario.domain.canTake
import com.sebastian.cuidado_diario.domain.clockText
import com.sebastian.cuidado_diario.domain.clockTextWithArticle
import com.sebastian.cuidado_diario.ui.theme.CareColors
import com.sebastian.cuidado_diario.ui.theme.CareDimens
import com.sebastian.cuidado_diario.ui.theme.CareType
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DAY_FORMAT = DateTimeFormatter.ofPattern("EEEE d", Locale.forLanguageTag("es"))

/** Answers one question: have I taken it already? */
@Composable
fun TodayScreen(
    doses: List<Dose>,
    now: ZonedDateTime,
    blocker: AlarmBlocker?,
    onFixBlocker: (AlarmBlocker) -> Unit,
    onTake: (Dose) -> Unit,
    onUndo: (Dose) -> Unit,
    onOpenMedications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var undoing by remember { mutableStateOf<Dose?>(null) }

    CarePage(
        modifier = modifier,
        bottom = {
            CareButton(stringResource(R.string.medications_title), ButtonKind.SECONDARY, onOpenMedications)
        },
    ) {
        if (blocker != null) BlockerWarning(blocker, onFix = { onFixBlocker(blocker) })
        Column {
            PageTitle(stringResource(R.string.today_title, now.format(DAY_FORMAT)))
            Text(summary(doses), style = CareType.Cuerpo.copy(color = CareColors.TintaSuave))
        }
        if (doses.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio2)) {
                doses.forEach { dose ->
                    DoseRow(dose, now, onTake = { onTake(dose) }, onAskUndo = { undoing = dose })
                }
            }
        }
    }

    undoing?.let { dose ->
        ConfirmDialog(
            title = stringResource(R.string.undo_title),
            text = stringResource(R.string.undo_text, dose.medicationName),
            confirmText = stringResource(R.string.undo_confirm),
            dismissText = stringResource(R.string.undo_dismiss),
            onConfirm = {
                onUndo(dose)
                undoing = null
            },
            onDismiss = { undoing = null },
        )
    }
}

@Composable
private fun summary(doses: List<Dose>): String {
    val unconfirmed = doses.count { it.status == DoseStatus.UNCONFIRMED }
    val missing = doses.count { it.status != DoseStatus.TAKEN } - unconfirmed
    return when {
        doses.isEmpty() -> stringResource(R.string.today_empty)
        missing > 0 -> pluralStringResource(R.plurals.today_missing, missing, missing)
        unconfirmed > 0 -> pluralStringResource(R.plurals.today_unconfirmed, unconfirmed, unconfirmed)
        else -> stringResource(R.string.today_done)
    }
}

private class DoseLook(
    val outline: Color,
    val background: Color = CareColors.Superficie,
    @param:DrawableRes val icon: Int? = null,
    val iconBackground: Color = CareColors.Superficie,
    val iconOutline: Color = iconBackground,
    val iconColor: Color = CareColors.Superficie,
)

private fun lookOf(status: DoseStatus) = when (status) {
    DoseStatus.TAKEN -> DoseLook(
        outline = CareColors.Tomada,
        background = CareColors.TomadaTenue,
        icon = R.drawable.ic_check,
        iconBackground = CareColors.Tomada,
    )

    DoseStatus.SNOOZED, DoseStatus.RINGING -> DoseLook(
        outline = CareColors.Borde,
        icon = R.drawable.ic_clock_hands,
        iconBackground = CareColors.Posponer,
        iconOutline = CareColors.Tinta,
        iconColor = CareColors.Tinta,
    )

    DoseStatus.UNCONFIRMED -> DoseLook(
        outline = CareColors.SinConfirmar,
        icon = R.drawable.ic_question,
        iconBackground = CareColors.SinConfirmar,
    )

    DoseStatus.PENDING -> DoseLook(outline = CareColors.Borde, iconOutline = CareColors.Borde)
}

@Composable
private fun DoseRow(dose: Dose, now: ZonedDateTime, onTake: () -> Unit, onAskUndo: () -> Unit) {
    val look = lookOf(dose.status)
    val shape = RoundedCornerShape(CareDimens.RadioCampo)
    Surface(shape = shape, color = look.background, border = BorderStroke(2.dp, look.outline)) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(CareDimens.Espacio2)
                    // TalkBack reads the row as one sentence.
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(CareDimens.Espacio2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusIcon(look)
                Column {
                    val time = dose.scheduledAt.toLocalTime().clockText()
                    Text(stringResource(R.string.dose_name_time, dose.medicationName, time), style = CareType.Fila)
                    StatusText(dose, now)
                }
            }
            val buttonModifier = Modifier.padding(
                start = CareDimens.Espacio2,
                end = CareDimens.Espacio2,
                bottom = CareDimens.Espacio2,
            )
            if (dose.status == DoseStatus.TAKEN) {
                CareButton(
                    text = stringResource(R.string.undo_action),
                    kind = ButtonKind.SECONDARY,
                    onClick = onAskUndo,
                    modifier = buttonModifier,
                    minHeight = CareDimens.AltoControl,
                    style = CareType.Fila,
                    spokenText = stringResource(R.string.undo_named, dose.medicationName),
                )
            }
            // A ringing dose is answered on the alarm, which is the only place that can silence it.
            if (dose.status != DoseStatus.RINGING && dose.canTake(now)) {
                CareButton(
                    text = stringResource(R.string.alarm_taken),
                    kind = ButtonKind.TAKEN,
                    onClick = onTake,
                    modifier = buttonModifier,
                    icon = R.drawable.ic_check,
                    spokenText = stringResource(R.string.taken_named, dose.medicationName),
                )
            }
        }
    }
}

@Composable
private fun StatusIcon(look: DoseLook) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(look.iconBackground, CircleShape)
            .border(3.dp, look.iconOutline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (look.icon != null) {
            Icon(painterResource(look.icon), null, Modifier.size(28.dp), tint = look.iconColor)
        }
    }
}

@Composable
private fun StatusText(dose: Dose, now: ZonedDateTime) {
    fun clock(instant: Instant?) = (instant ?: now.toInstant()).atZone(now.zone).toLocalTime().clockTextWithArticle()
    val text = when (dose.status) {
        DoseStatus.PENDING -> stringResource(R.string.status_pending)
        DoseStatus.RINGING -> stringResource(R.string.status_ringing)
        DoseStatus.SNOOZED -> stringResource(R.string.status_snoozed, clock(dose.ringAt))
        DoseStatus.TAKEN -> stringResource(R.string.status_taken, clock(dose.answeredAt))
        DoseStatus.UNCONFIRMED -> stringResource(R.string.status_unconfirmed)
    }
    val style = if (dose.status == DoseStatus.UNCONFIRMED) {
        CareType.Etiqueta.copy(color = CareColors.SinConfirmar)
    } else {
        CareType.Cuerpo.copy(color = CareColors.TintaSuave)
    }
    Text(text, style = style)
}

@Composable
private fun BlockerWarning(blocker: AlarmBlocker, onFix: () -> Unit) {
    Surface(shape = RoundedCornerShape(CareDimens.RadioCampo), color = CareColors.SinConfirmar) {
        Column(
            modifier = Modifier.padding(CareDimens.Espacio2),
            verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio2),
        ) {
            Text(stringResource(R.string.blocker_title), style = CareType.Fila.copy(color = CareColors.Superficie))
            Text(stringResource(blocker.message), style = CareType.Cuerpo.copy(color = CareColors.Superficie))
            CareButton(stringResource(R.string.blocker_fix), ButtonKind.SECONDARY, onFix)
        }
    }
}
