package com.komoui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import com.komoui.themes.KomoTheme
import com.komoui.themes.KomoStrings
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
@OptIn(ExperimentalTestApi::class)
class OptionKeyboardUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val fruits = listOf("Apple", "Banana", "Cherry")
    private val picked = mutableListOf<String>()

    private fun setThemedContent(content: @Composable () -> Unit) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) { content() }
        }
    }

    /** Sends [keys] to the open popup, found through one of its options. */
    private fun press(option: String, keys: List<Key>) {
        rule.onNodeWithText(option).performKeyInput { keys.forEach { pressKey(it) } }
    }

    @Test
    fun arrowsAndEnterPickAnOption() {
        setThemedContent {
            Select(options = fruits, selectedOption = null, onOptionSelected = { picked += it })
        }
        rule.onNodeWithText("Select option...").performClick()

        press("Banana", listOf(Key.DirectionDown, Key.DirectionDown, Key.DirectionUp, Key.Enter))

        assertEquals(listOf("Banana"), picked)
        rule.onNodeWithText("Cherry").assertDoesNotExist()
    }

    @Test
    fun arrowsSkipDisabledOptions() {
        setThemedContent {
            Select(
                options = fruits,
                selectedOption = null,
                onOptionSelected = { picked += it },
                optionEnabled = { it != "Banana" },
            )
        }
        rule.onNodeWithText("Select option...").performClick()
        rule.onNodeWithText("Banana").performClick()
        assertEquals(emptyList(), picked)

        press("Apple", listOf(Key.DirectionDown, Key.Enter))

        assertEquals(listOf("Cherry"), picked)
    }

    @Test
    fun typingJumpsToAnOption() {
        setThemedContent {
            Select(options = fruits, selectedOption = null, onOptionSelected = { picked += it })
        }
        rule.onNodeWithText("Select option...").performClick()

        press("Apple", listOf(Key.C, Key.Enter))

        assertEquals(listOf("Cherry"), picked)
    }

    @Test
    fun comboBoxFocusesItsSearchFieldWhenOpened() {
        setThemedContent {
            ComboBox(options = fruits, selectedOption = null, onOptionSelected = {})
        }
        rule.onNodeWithText("Select option...").performClick()

        rule.onNode(hasSetTextAction()).assertIsFocused()
    }

    @Test
    fun comboBoxPicksTheFirstMatchWithEnter() {
        setThemedContent {
            ComboBox(options = fruits, selectedOption = null, onOptionSelected = { picked += it })
        }
        rule.onNodeWithText("Select option...").performClick()
        rule.onNode(hasSetTextAction()).performTextInput("an")
        rule.onNodeWithText("Apple").assertDoesNotExist()

        press("Banana", listOf(Key.Enter))

        assertEquals(listOf("Banana"), picked)
    }

    @Test
    fun multiSelectStaysOpenAndTogglesOptions() {
        setThemedContent {
            var selection by remember { mutableStateOf(setOf<String>()) }
            MultiSelect(
                options = fruits,
                selectedOptions = selection,
                onSelectionChange = { selection = it },
                label = { it },
            )
        }
        rule.onNodeWithText("Select option...").performClick()
        rule.onNodeWithText("Cherry").performClick()
        rule.onNodeWithText("Apple").performClick()

        // The field lists the labels in option order, while the popup is still open.
        rule.onNodeWithText("Apple, Cherry").assertIsDisplayed()

        rule.onNodeWithText("Apple").performClick()
        rule.onNodeWithText("Apple, Cherry").assertDoesNotExist()
    }

    @Test
    fun groupHeadingsAreShown() {
        setThemedContent {
            Select(
                options = fruits,
                selectedOption = null,
                onOptionSelected = {},
                optionGroup = { if (it == "Cherry") "Stone fruit" else null },
            )
        }
        rule.onNodeWithText("Select option...").performClick()

        rule.onNodeWithText("Stone fruit").assertIsDisplayed()
    }

    @Test
    fun placeholderIsTranslated() {
        rule.setContent {
            KomoTheme(isDarkTheme = false, strings = KomoStrings(selectPlaceholder = "Pilih opsi")) {
                Select(options = fruits, selectedOption = null, onOptionSelected = {})
            }
        }

        rule.onNodeWithText("Pilih opsi").assertIsDisplayed()
    }
}
