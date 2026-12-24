package com.sebastian.cuidado_diario.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.MainActivity
import com.sebastian.cuidado_diario.app
import java.time.Duration
import java.time.LocalTime
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Goes through the real app, database included. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w393dp-h851dp")
class CareFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun medication_canBeAddedAndRemoved() {
        tap("Mis pastillas")
        tap("Agregar pastilla")
        composeRule.onNodeWithContentDescription("Nombre").performTextInput("Calcio")
        tap("Guardar")

        waitFor("Calcio, 8:00")
        composeRule.onNodeWithContentDescription("Quitar Calcio").performScrollTo().performClick()
        composeRule.onNodeWithText("Sí, quitarla").performClick()

        waitFor("Todavía no hay pastillas.")
    }

    @Test
    fun medications_areListedByHour() {
        val app = composeRule.activity.app
        // Not runBlocking: the main thread would wait for work that only it can finish.
        app.scope.launch {
            app.repository.addMedication("Vitamina D", LocalTime.of(20, 0))
            app.repository.addMedication("Calcio", LocalTime.of(8, 0))
        }
        tap("Mis pastillas")
        waitFor("Vitamina D, 8:00")
        waitFor("Calcio, 8:00")

        val names = composeRule.onAllNodesWithText(", 8:00", substring = true).fetchSemanticsNodes()
            .sortedBy { it.positionInRoot.y }
            .map { it.config[SemanticsProperties.Text].first().text.substringBefore(',') }
        assertThat(names).containsExactly("Calcio", "Vitamina D").inOrder()
    }

    @Test
    fun snoozeDelay_canBeChangedToFifteenMinutes() {
        tap("Mis pastillas")
        tap("15 minutos")

        composeRule.waitForIdle()
        assertThat(composeRule.activity.app.settings.snoozeDelay).isEqualTo(Duration.ofMinutes(15))
    }

    private fun tap(text: String) {
        waitFor(text)
        composeRule.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun waitFor(text: String) =
        composeRule.waitUntilAtLeastOneExists(hasText(text, substring = true), timeoutMillis = 10_000)
}
