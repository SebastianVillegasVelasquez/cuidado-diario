package com.sebastian.cuidado_diario.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.alarm.AlarmScreen
import com.sebastian.cuidado_diario.alarm.RingingAlarm
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.DoseStatus
import com.sebastian.cuidado_diario.domain.at
import com.sebastian.cuidado_diario.domain.dose
import com.sebastian.cuidado_diario.domain.take
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w393dp-h851dp")
class ScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val answers = mutableListOf<String>()

    @Test
    fun today_saysTheStateOfEachDoseInWords() {
        showToday(
            dose("08:00", DoseStatus.UNCONFIRMED, id = 1),
            dose("13:00", DoseStatus.RINGING, id = 2).take(at("13:05")),
            dose("20:00", DoseStatus.PENDING, id = 3),
        )

        composeRule.onNodeWithText("Hoy, martes 10").assertIsDisplayed()
        composeRule.onNodeWithText("Le falta 1 pastilla").assertIsDisplayed()
        composeRule.onNodeWithText("Sin confirmar", substring = true).assertExists()
        composeRule.onNodeWithText("Tomada a la 1:05\u00A0p.\u00A0m.", substring = true).assertExists()
        composeRule.onNodeWithText("Pendiente", substring = true).assertExists()
    }

    @Test
    fun today_doesNotSayThatAnUnconfirmedDoseIsMissing() {
        showToday(dose("08:00", DoseStatus.UNCONFIRMED))

        composeRule.onNodeWithText("Hay 1 sin confirmar").assertIsDisplayed()
    }

    @Test
    fun today_onlyOffersToTakeWhatCanBeTaken() {
        showToday(dose("14:30", DoseStatus.PENDING, id = 1), dose("20:00", DoseStatus.PENDING, id = 2))

        composeRule.onAllNodesWithContentDescription("Ya la tomé", substring = true).assertCountEquals(1)
        composeRule.onNodeWithContentDescription("Ya la tomé, Vitamina D").assertHasClickAction().performClick()
        assertThat(answers).containsExactly("take 1")
    }

    @Test
    fun takenRow_isOneSentenceWithItsAction() {
        showToday(dose("13:00", DoseStatus.RINGING).take(at("13:05")))

        composeRule.onNode(hasText("Vitamina D", substring = true) and hasText("Tomada a la", substring = true))
            .assertHasClickAction()
    }

    @Test
    fun undo_asksBefore() {
        showToday(dose("13:00", DoseStatus.RINGING).take(at("13:05")))

        composeRule.onNodeWithText("Tomada a la", substring = true).performClick()
        composeRule.onNodeWithText("No, ya la tomé").performClick()
        assertThat(answers).isEmpty()

        composeRule.onNodeWithText("Tomada a la", substring = true).performClick()
        composeRule.onNodeWithText("Sí, no la he tomado").performClick()
        assertThat(answers).containsExactly("undo 1")
    }

    @Test
    fun missingPermission_isAnnouncedAndLeadsToTheSetting() {
        showToday(blocker = AlarmBlocker.EXACT_ALARM)

        composeRule.onNodeWithText("La alarma puede fallar").assertIsDisplayed()
        composeRule.onNodeWithText("Arreglar").performClick()
        assertThat(answers).containsExactly("fix EXACT_ALARM")
    }

    @Test
    fun medicationWithoutName_isNotSaved() {
        showEdit()

        composeRule.onNodeWithText("Guardar").performScrollTo().performClick()

        composeRule.onNodeWithText("Escriba el nombre de la pastilla").assertExists()
        assertThat(answers).isEmpty()
    }

    @Test
    fun newMedication_isSavedWithItsHour() {
        showEdit()

        composeRule.onNodeWithContentDescription("Nombre").performTextInput("Calcio")
        composeRule.onNodeWithText("Tarde").performScrollTo().performClick()
        repeat(6) { composeRule.onNodeWithContentDescription("Más hora").performScrollTo().performClick() }
        composeRule.onNodeWithContentDescription("Más minutos").performScrollTo().performClick()
        composeRule.onNodeWithText("Sonará todos los días a las 2:05\u00A0p.\u00A0m.").assertExists()
        composeRule.onNodeWithText("Guardar").performScrollTo().performClick()

        assertThat(answers).containsExactly("save Calcio 14:05")
    }

    @Test
    fun hourAlreadyPast_saysItStartsTomorrow() {
        showEdit()

        composeRule.onNodeWithText("Sonará todos los días a las 8:00\u00A0a.\u00A0m., desde mañana").assertExists()
    }

    @Test
    fun alarm_ignoresTouchesDuringTheFirstSecond() {
        composeRule.mainClock.autoAdvance = false
        showAlarm()

        composeRule.onNodeWithText("Ya la tomé").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        assertThat(answers).isEmpty()

        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.onNodeWithText("Ya la tomé").performClick()
        composeRule.mainClock.advanceTimeBy(100)
        assertThat(answers).containsExactly("taken")
    }

    @Test
    fun lastWarning_cannotBeSnoozed() {
        showAlarm(canSnooze = false)

        composeRule.onNodeWithText("Este es el último aviso.").assertIsDisplayed()
        composeRule.onAllNodesWithText("Posponer", substring = true).assertCountEquals(0)
    }

    @Test
    fun alarmButtons_areBig() {
        showAlarm()

        composeRule.onNodeWithText("Ya la tomé").assertHeightIsAtLeast(128.dp)
        composeRule.onNodeWithText("Posponer 10\u00A0minutos").assertHeightIsAtLeast(96.dp)
    }

    @Test
    fun alarmAnswers_stayInSightWithLargeTextAndALongName() {
        RuntimeEnvironment.setFontScale(2f)
        showAlarm(name = "Multivitamínico con minerales y vitamina D para la noche")

        composeRule.onNodeWithText("Ya la tomé").assertIsDisplayed()
        composeRule.onNodeWithText("Posponer 10\u00A0minutos").assertIsDisplayed()
        composeRule.onNodeWithText("Multivitamínico", substring = true).performScrollTo().assertIsDisplayed()
    }

    private fun show(content: @Composable () -> Unit) = composeRule.setContent { CuidadodiarioTheme(content) }

    private fun showToday(vararg doses: Dose, blocker: AlarmBlocker? = null) = show {
        TodayScreen(
            doses = doses.toList(),
            now = at("14:00"),
            blocker = blocker,
            onFixBlocker = { answers += "fix $it" },
            onTake = { answers += "take ${it.id}" },
            onUndo = { answers += "undo ${it.id}" },
            onOpenMedications = {},
        )
    }

    private fun showEdit() = show {
        EditMedicationScreen(
            isNew = true,
            initialName = "",
            initialTime = LocalTime.of(8, 0),
            startsTomorrow = { it < LocalTime.NOON },
            onSave = { name, time -> answers += "save $name $time" },
            onBack = {},
        )
    }

    private fun showAlarm(name: String = "Vitamina D", canSnooze: Boolean = true) = show {
        AlarmScreen(
            alarm = RingingAlarm(doseId = 1, medicationName = name, canSnooze = canSnooze),
            time = LocalTime.of(14, 0),
            snoozeMinutes = 10,
            onTake = { answers += "taken" },
            onSnooze = { answers += "snoozed" },
        )
    }
}
