package com.sebastian.cuidado_diario

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sebastian.cuidado_diario.ui.theme.CuidadodiarioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GreetingTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun greeting_showsGivenName() {
        composeRule.setContent {
            CuidadodiarioTheme {
                Greeting(name = "Sebastian")
            }
        }

        composeRule.onNodeWithText("Hello Sebastian!").assertIsDisplayed()
    }
}
