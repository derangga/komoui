package com.komoui.components

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.komoui.themes.KomoTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Calls Button with `onClick` first and the content as a trailing lambda. A refactor that
 * reorders the parameters or renames the trailing slot stops this file compiling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ButtonUiTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun clickInvokesOnClick() {
        var clicks = 0
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Button({ clicks++ }) { Text("Go") }
            }
        }

        rule.onNodeWithText("Go").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun disabledButtonIgnoresClicks() {
        var clicks = 0
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Button(onClick = { clicks++ }, enabled = false) { Text("Go") }
            }
        }

        rule.onNodeWithText("Go").assertIsNotEnabled()
        rule.onNodeWithText("Go").performClick()

        assertEquals(0, clicks)
    }
}
