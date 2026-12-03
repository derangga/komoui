package com.komoui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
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

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
class SelectUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val fruits = listOf("Apple", "Banana", "Cherry")

    @Test
    fun showsPlaceholderAndHidesOptionsUntilOpened() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Select(options = fruits, selectedOption = null, onOptionSelected = {})
            }
        }

        rule.onNodeWithText("Select option...").assertIsDisplayed()
        rule.onNodeWithText("Banana").assertDoesNotExist()
    }

    @Test
    fun picksAnOptionAndShowsItsLabel() {
        val picked = mutableListOf<String>()
        rule.setContent {
            var selected by remember { mutableStateOf<String?>(null) }
            KomoTheme(isDarkTheme = false) {
                Select(
                    options = fruits,
                    selectedOption = selected,
                    onOptionSelected = {
                        picked += it
                        selected = it
                    },
                )
            }
        }

        rule.onNodeWithText("Select option...").performClick()
        rule.onNodeWithText("Banana").performClick()

        assertEquals(listOf("Banana"), picked)
        // The popup closes after a pick, so the label is only in the trigger.
        rule.onNodeWithText("Banana").assertIsDisplayed()
        rule.onNodeWithText("Cherry").assertDoesNotExist()
    }

    @Test
    fun genericOverloadUsesTheLabelFunction() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Select(
                    options = listOf(1, 2),
                    selectedOption = 2,
                    onOptionSelected = {},
                    label = { "Item #$it" },
                )
            }
        }

        rule.onNodeWithText("Item #2").assertIsDisplayed()
    }

    @Test
    fun disabledSelectDoesNotOpen() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Select(options = fruits, selectedOption = null, onOptionSelected = {}, enabled = false)
            }
        }

        rule.onNodeWithText("Select option...").performClick()

        rule.onNodeWithText("Banana").assertDoesNotExist()
    }
}
