package com.sebastian.cuidado_diario.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sebastian.cuidado_diario.MainActivity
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

    private fun tap(text: String) {
        waitFor(text)
        composeRule.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun waitFor(text: String) =
        composeRule.waitUntilAtLeastOneExists(hasText(text, substring = true), timeoutMillis = 10_000)
}
