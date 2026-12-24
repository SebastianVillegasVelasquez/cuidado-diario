package com.sebastian.cuidado_diario.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sebastian.cuidado_diario.R
import com.sebastian.cuidado_diario.domain.CareRules
import com.sebastian.cuidado_diario.domain.Medication
import com.sebastian.cuidado_diario.domain.clockText
import com.sebastian.cuidado_diario.ui.theme.CareColors
import com.sebastian.cuidado_diario.ui.theme.CareDimens
import com.sebastian.cuidado_diario.ui.theme.CareType
import java.time.Duration

@Composable
fun MedicationsScreen(
    medications: List<Medication>,
    snoozeDelay: Duration,
    onAdd: () -> Unit,
    onChange: (Medication) -> Unit,
    onRemove: (Medication) -> Unit,
    onSnoozeDelayChange: (Duration) -> Unit,
    onTestAlarm: () -> Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var removing by remember { mutableStateOf<Medication?>(null) }
    var testStarted by remember { mutableStateOf<Boolean?>(null) }

    CarePage(
        modifier = modifier,
        bottom = { CareButton(stringResource(R.string.back_to_today), ButtonKind.SECONDARY, onBack) },
    ) {
        PageTitle(stringResource(R.string.medications_title))
        if (medications.isEmpty()) Text(stringResource(R.string.medications_empty), style = CareType.Cuerpo)
        medications.forEach { medication ->
            MedicationRow(medication, onChange = { onChange(medication) }, onRemove = { removing = medication })
        }
        CareButton(stringResource(R.string.add_title), ButtonKind.PRIMARY, onAdd, icon = R.drawable.ic_plus)

        SnoozeSetting(snoozeDelay, onSnoozeDelayChange)

        CareButton(stringResource(R.string.test_alarm), ButtonKind.SECONDARY, { testStarted = onTestAlarm() })
        testStarted?.let { started ->
            Text(
                text = stringResource(if (started) R.string.test_alarm_started else R.string.test_alarm_failed),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = CareType.Cuerpo,
            )
        }
    }

    removing?.let { medication ->
        ConfirmDialog(
            title = stringResource(R.string.remove_title, medication.name),
            text = stringResource(R.string.remove_text),
            confirmText = stringResource(R.string.remove_confirm),
            dismissText = stringResource(R.string.remove_dismiss),
            onConfirm = {
                onRemove(medication)
                removing = null
            },
            onDismiss = { removing = null },
        )
    }
}

@Composable
private fun MedicationRow(medication: Medication, onChange: () -> Unit, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(CareDimens.RadioCampo),
        color = CareColors.Superficie,
        border = BorderStroke(2.dp, CareColors.Borde),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CareDimens.Espacio2),
            verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3),
        ) {
            Text(
                stringResource(R.string.dose_name_time, medication.name, medication.time.clockText()),
                style = CareType.Fila,
            )
            // Without the name, TalkBack would read the same two buttons for every medication.
            val changeLabel = stringResource(R.string.change_named, medication.name)
            val removeLabel = stringResource(R.string.remove_named, medication.name)
            SmallButton(stringResource(R.string.change), changeLabel, onChange)
            SmallButton(stringResource(R.string.remove), removeLabel, onRemove)
        }
    }
}

@Composable
private fun SmallButton(text: String, description: String, onClick: () -> Unit) {
    CareButton(
        text = text,
        kind = ButtonKind.SECONDARY,
        onClick = onClick,
        minHeight = CareDimens.AltoControl,
        style = CareType.Fila,
        spokenText = description,
    )
}

@Composable
private fun SnoozeSetting(current: Duration, onChange: (Duration) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3)) {
        Text(stringResource(R.string.snooze_setting), style = CareType.Etiqueta)
        CareRules.SNOOZE_OPTIONS.forEach { option ->
            ChoiceButton(
                text = stringResource(R.string.minutes, option.toMinutes()),
                isSelected = option == current,
                onClick = { onChange(option) },
            )
        }
    }
}

/** The check mark says which one is chosen without depending on color. */
@Composable
fun ChoiceButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    CareButton(
        text = text,
        kind = if (isSelected) ButtonKind.PRIMARY else ButtonKind.SECONDARY,
        onClick = onClick,
        modifier = modifier.semantics { selected = isSelected },
        icon = if (isSelected) R.drawable.ic_check else null,
        minHeight = CareDimens.AltoControl,
        style = CareType.Fila,
    )
}
