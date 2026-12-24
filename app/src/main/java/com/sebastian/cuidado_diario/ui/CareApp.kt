package com.sebastian.cuidado_diario.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.sebastian.cuidado_diario.alarm.AlarmScheduler
import com.sebastian.cuidado_diario.app
import com.sebastian.cuidado_diario.data.CareData
import com.sebastian.cuidado_diario.data.CareRepository
import com.sebastian.cuidado_diario.domain.Medication
import com.sebastian.cuidado_diario.domain.dosesOfDay
import com.sebastian.cuidado_diario.domain.startAfterChange
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.launch

private enum class Screen { TODAY, MEDICATIONS, EDIT }

private const val NEW_MEDICATION = 0L
private const val TEST_DELAY_SECONDS = 10L
private val DEFAULT_TIME = LocalTime.of(8, 0)

/** Three screens in a line, so an enum is enough and a navigation library is not needed. */
@Composable
fun CareApp(modifier: Modifier = Modifier) {
    val app = LocalContext.current.app
    val data by remember { app.repository.observe() }.collectAsState(initial = null)
    val now by rememberNow()
    var screen by rememberSaveable { mutableStateOf(Screen.TODAY) }
    var editedId by rememberSaveable { mutableStateOf(NEW_MEDICATION) }
    val current = data ?: return

    fun run(action: suspend CareRepository.() -> Unit) = app.scope.launch { app.repository.action() }

    fun edit(id: Long) {
        editedId = id
        screen = Screen.EDIT
    }

    BackHandler(enabled = screen != Screen.TODAY) {
        screen = if (screen == Screen.EDIT) Screen.MEDICATIONS else Screen.TODAY
    }
    when (screen) {
        Screen.TODAY -> TodayPage(current, now, ::run, onOpenMedications = { screen = Screen.MEDICATIONS }, modifier)

        Screen.MEDICATIONS -> {
            var snoozeDelay by remember { mutableStateOf(app.settings.snoozeDelay) }
            MedicationsScreen(
                medications = current.medications.filter { it.active }.sortedBy { it.time },
                snoozeDelay = snoozeDelay,
                onAdd = { edit(NEW_MEDICATION) },
                onChange = { edit(it.id) },
                onRemove = { run { removeMedication(it.id) } },
                onSnoozeDelayChange = {
                    app.settings.snoozeDelay = it
                    snoozeDelay = it
                },
                onTestAlarm = { AlarmScheduler(app).scheduleTest(Instant.now().plusSeconds(TEST_DELAY_SECONDS)) },
                onBack = { screen = Screen.TODAY },
                modifier = modifier,
            )
        }

        Screen.EDIT -> {
            val edited = current.medications.find { it.id == editedId }
            EditMedicationScreen(
                isNew = edited == null,
                initialName = edited?.name.orEmpty(),
                initialTime = edited?.time ?: DEFAULT_TIME,
                startsTomorrow = { startsTomorrow(edited, it, current, now) },
                onSave = { name, time ->
                    run { if (edited == null) addMedication(name, time) else changeMedication(edited.id, name, time) }
                    screen = Screen.MEDICATIONS
                },
                onBack = { screen = Screen.MEDICATIONS },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun TodayPage(
    data: CareData,
    now: ZonedDateTime,
    run: (suspend CareRepository.() -> Unit) -> Unit,
    onOpenMedications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var blocker by remember { mutableStateOf(findAlarmBlocker(context)) }
    // The person may come back from the settings.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { blocker = findAlarmBlocker(context) }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // Android stops showing its question after two refusals.
        if (!granted) openSettingsFor(context, AlarmBlocker.NOTIFICATIONS)
    }
    TodayScreen(
        doses = dosesOfDay(data.medications, data.doses, now.toLocalDate()),
        now = now,
        blocker = blocker,
        onFixBlocker = {
            if (it == AlarmBlocker.NOTIFICATIONS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openSettingsFor(context, it)
            }
        },
        onTake = { dose -> run { take(dose) } },
        onUndo = { dose -> run { undo(dose.id) } },
        onOpenMedications = onOpenMedications,
        modifier = modifier,
    )
}

/** Tells beforehand that a new hour does not apply today, instead of leaving the person waiting. */
private fun startsTomorrow(edited: Medication?, time: LocalTime, data: CareData, now: ZonedDateTime): Boolean {
    if (edited?.time == time) return false
    val start = if (edited == null) now.toLocalDateTime() else startAfterChange(edited.id, data.doses, now)
    return now.toLocalDate().atTime(time) < start
}
