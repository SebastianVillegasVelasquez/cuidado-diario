package com.sebastian.cuidado_diario.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.domain.clockDigits
import com.sebastian.cuidado_diario.domain.halfDayMark
import com.sebastian.cuidado_diario.ui.ButtonKind
import com.sebastian.cuidado_diario.ui.CareButton
import com.sebastian.cuidado_diario.ui.FittingText
import com.sebastian.cuidado_diario.ui.theme.CareColors
import com.sebastian.cuidado_diario.ui.theme.CareDimens
import com.sebastian.cuidado_diario.ui.theme.CareType
import java.time.LocalTime
import kotlinx.coroutines.delay

/** A tap this soon was meant for whatever was on the screen before the alarm. */
private const val IGNORED_TOUCH_MILLIS = 1_000L

/** The message scrolls if it has to. The answers are always in sight. */
@Composable
fun AlarmScreen(
    alarm: RingingAlarm,
    time: LocalTime,
    snoozeMinutes: Long,
    onTake: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var acceptsTouch by remember(alarm) { mutableStateOf(false) }
    LaunchedEffect(alarm) {
        delay(IGNORED_TOUCH_MILLIS)
        acceptsTouch = true
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CareColors.Fondo)
            .safeDrawingPadding()
            .padding(CareDimens.Espacio3),
    ) {
        val answers = @Composable { answersModifier: Modifier ->
            Answers(
                alarm = alarm,
                snoozeMinutes = snoozeMinutes,
                onTake = { if (acceptsTouch) onTake() },
                onSnooze = { if (acceptsTouch) onSnooze() },
                modifier = answersModifier,
            )
        }
        if (maxWidth > maxHeight) {
            Row(horizontalArrangement = Arrangement.spacedBy(CareDimens.Espacio3)) {
                Message(alarm, time, Modifier.weight(1f).fillMaxHeight())
                answers(Modifier.weight(1f).verticalScroll(rememberScrollState()))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3)) {
                Message(alarm, time, Modifier.weight(1f).fillMaxWidth())
                answers(Modifier)
            }
        }
    }
}

@Composable
private fun Message(alarm: RingingAlarm, time: LocalTime, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio2, Alignment.CenterVertically),
    ) {
        val clock = buildAnnotatedString {
            append(time.clockDigits())
            withStyle(SpanStyle(fontSize = 0.47.em)) { append("\u00A0" + time.halfDayMark()) }
        }
        FittingText(clock, unbreakable = clock, style = CareType.HoraAlarma, minSize = 34.sp)
        Text(stringResource(R.string.alarm_heading), style = CareType.Titulo)
        val longestWord = alarm.medicationName.split(' ').maxBy { it.length }
        FittingText(
            text = AnnotatedString(alarm.medicationName),
            unbreakable = AnnotatedString(longestWord),
            style = CareType.Pastilla,
            minSize = 34.sp,
        )
    }
}

@Composable
private fun Answers(
    alarm: RingingAlarm,
    snoozeMinutes: Long,
    onTake: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3)) {
        if (!alarm.canSnooze) Text(stringResource(R.string.alarm_last_warning), style = CareType.Cuerpo)
        CareButton(
            text = stringResource(R.string.alarm_taken),
            kind = ButtonKind.TAKEN,
            onClick = onTake,
            icon = R.drawable.ic_check,
            minHeight = CareDimens.AltoBotonTomada,
        )
        if (alarm.canSnooze) {
            CareButton(
                text = stringResource(R.string.alarm_snooze, snoozeMinutes),
                kind = ButtonKind.SNOOZE,
                onClick = onSnooze,
                icon = R.drawable.ic_clock,
            )
        }
    }
}
