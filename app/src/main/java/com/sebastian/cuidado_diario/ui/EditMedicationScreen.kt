package com.sebastian.cuidado_diario.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.domain.clockHour
import com.sebastian.cuidado_diario.domain.clockTextWithArticle
import com.sebastian.cuidado_diario.domain.isAfternoon
import com.sebastian.cuidado_diario.domain.stepHour
import com.sebastian.cuidado_diario.domain.stepMinutes
import com.sebastian.cuidado_diario.domain.withAfternoon
import com.sebastian.cuidado_diario.ui.theme.CareColors
import com.sebastian.cuidado_diario.ui.theme.CareDimens
import com.sebastian.cuidado_diario.ui.theme.CareType
import java.time.LocalTime

/** Adds a medication, or changes one when [isNew] is false. */
@Composable
fun EditMedicationScreen(
    isNew: Boolean,
    initialName: String,
    initialTime: LocalTime,
    startsTomorrow: (LocalTime) -> Boolean,
    onSave: (name: String, time: LocalTime) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var time by rememberSaveable { mutableStateOf(initialTime) }
    var showNameError by rememberSaveable { mutableStateOf(false) }

    CarePage(modifier) {
        PageTitle(stringResource(if (isNew) R.string.add_title else R.string.change_title))
        NameField(name, isError = showNameError && name.isBlank(), onChange = { name = it })
        TimeField(time, onChange = { time = it })
        val message = if (startsTomorrow(time)) R.string.rings_from_tomorrow else R.string.rings_every_day
        Text(stringResource(message, time.clockTextWithArticle()), style = CareType.Cuerpo)
        // Next to the button: with large text, the field may be out of sight.
        if (showNameError && name.isBlank()) NameError()
        CareButton(
            text = stringResource(R.string.save),
            kind = ButtonKind.PRIMARY,
            onClick = { if (name.isBlank()) showNameError = true else onSave(name, time) },
        )
        CareButton(stringResource(R.string.back_without_saving), ButtonKind.SECONDARY, onBack)
    }
}

@Composable
private fun NameField(name: String, isError: Boolean, onChange: (String) -> Unit) {
    val label = stringResource(R.string.name_label)
    val shape = RoundedCornerShape(CareDimens.RadioCampo)
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    val outline = when {
        isError -> CareColors.SinConfirmar
        isFocused -> CareColors.Tinta
        else -> CareColors.Borde
    }
    Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio1)) {
        Text(label, style = CareType.Etiqueta)
        BasicTextField(
            value = name,
            // Long names wrap, so the whole name is always in sight, but it is still one line of text.
            onValueChange = { onChange(it.replace('\n', ' ')) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CareDimens.AltoControl)
                .background(CareColors.Superficie, shape)
                .border(if (isFocused) 4.dp else 2.dp, outline, shape)
                .padding(CareDimens.Espacio2)
                .semantics { contentDescription = label },
            textStyle = CareType.Fila,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            interactionSource = interactions,
            cursorBrush = SolidColor(CareColors.Tinta),
            decorationBox = { field -> Box(contentAlignment = Alignment.CenterStart) { field() } },
        )
    }
}

@Composable
private fun NameError() {
    Text(
        text = stringResource(R.string.name_required),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
        style = CareType.Etiqueta.copy(color = CareColors.SinConfirmar),
    )
}

@Composable
private fun TimeField(time: LocalTime, onChange: (LocalTime) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio2)) {
        Text(stringResource(R.string.time_label), style = CareType.Etiqueta)
        Stepper(
            value = time.clockHour.toString(),
            unit = stringResource(R.string.hour_unit),
            lessLabel = stringResource(R.string.hour_less),
            moreLabel = stringResource(R.string.hour_more),
            onLess = { onChange(time.stepHour(-1)) },
            onMore = { onChange(time.stepHour(1)) },
        )
        Stepper(
            value = time.minute.toString().padStart(2, '0'),
            unit = stringResource(R.string.minute_unit),
            lessLabel = stringResource(R.string.minute_less),
            moreLabel = stringResource(R.string.minute_more),
            onLess = { onChange(time.stepMinutes(forward = false)) },
            onMore = { onChange(time.stepMinutes(forward = true)) },
        )
        Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3)) {
            ChoiceButton(stringResource(R.string.morning), !time.isAfternoon, { onChange(time.withAfternoon(false)) })
            ChoiceButton(stringResource(R.string.afternoon), time.isAfternoon, { onChange(time.withAfternoon(true)) })
        }
    }
}

@Composable
private fun Stepper(
    value: String,
    unit: String,
    lessLabel: String,
    moreLabel: String,
    onLess: () -> Unit,
    onMore: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StepButton(R.drawable.ic_minus, lessLabel, onLess)
        Column(
            modifier = Modifier
                .weight(1f)
                // The new value is announced after each tap.
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = CareType.Titulo)
            Text(
                unit,
                style = CareType.Cuerpo.copy(color = CareColors.TintaSuave, textAlign = TextAlign.Center),
            )
        }
        StepButton(R.drawable.ic_plus, moreLabel, onMore)
    }
}

@Composable
private fun StepButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.size(CareDimens.AltoControl),
        shape = RoundedCornerShape(CareDimens.RadioBoton),
        border = BorderStroke(3.dp, CareColors.Tinta),
        contentPadding = PaddingValues(0.dp),
    ) {
        Icon(painterResource(icon), label, Modifier.size(36.dp), tint = CareColors.Tinta)
    }
}
