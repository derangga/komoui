package com.komoui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.komoui.themes.KomoTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
class FieldUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val fruits = listOf("Apple", "Banana", "Cherry")

    private fun hasError(message: String) = SemanticsMatcher.expectValue(SemanticsProperties.Error, message)

    private val noError = SemanticsMatcher.keyNotDefined(SemanticsProperties.Error)

    @Test
    fun inputCarriesTheFieldsErrorAndLabel() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Email", error = "Required") {
                    Input(value = "me@", onValueChange = {})
                }
            }
        }

        rule.onNodeWithContentDescription("Email").assert(hasError("Required"))
        rule.onNodeWithText("me@").assert(hasError("Required"))
    }

    @Test
    fun textareaIsNamedOnce() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Bio", enabled = false) {
                    Textarea(value = "hi", onValueChange = {})
                }
            }
        }

        rule.onNodeWithContentDescription("Bio").assertIsNotEnabled()
    }

    @Test
    fun disabledFieldDisablesItsControl() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Name", enabled = false) {
                    Input(value = "Ann", onValueChange = {})
                }
                Field(label = "Fruit", enabled = false) {
                    Select(options = fruits, selectedOption = null, onOptionSelected = {})
                }
                Field(label = "City", enabled = false) {
                    ComboBox(options = fruits, selectedOption = "Cherry", onOptionSelected = {})
                }
                Field(enabled = false) {
                    Switch(checked = false, onCheckedChange = {})
                }
            }
        }

        rule.onNodeWithContentDescription("Name").assertIsNotEnabled()
        rule.onNodeWithContentDescription("City, Cherry").assertIsNotEnabled()
        rule.onNode(isToggleable()).assertIsNotEnabled()
        rule.onNodeWithContentDescription("Fruit, Select option...").assertIsNotEnabled().performClick()
        rule.onNodeWithText("Banana").assertDoesNotExist()
    }

    @Test
    fun controlParametersStillWin() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field {
                    Input(value = "Ann", onValueChange = {}, enabled = false, isError = true)
                }
            }
        }

        rule.onNodeWithText("Ann").assertIsNotEnabled().assert(hasError("Invalid input"))
    }

    @Test
    fun callersContentDescriptionWins() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Fruit") {
                    Select(
                        options = fruits,
                        selectedOption = "Banana",
                        onOptionSelected = {},
                        modifier = Modifier.semantics { contentDescription = "Snack" },
                    )
                }
            }
        }

        rule.onNodeWithContentDescription("Snack").assertExists()
        rule.onNodeWithContentDescription("Fruit, Banana").assertDoesNotExist()
    }

    @Test
    fun selectKeepsItsShownValueAndTakesTheError() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Fruit", error = "Pick another") {
                    Select(options = fruits, selectedOption = "Banana", onOptionSelected = {})
                }
            }
        }

        rule.onNodeWithText("Banana").assert(hasError("Pick another"))
        rule.onNodeWithContentDescription("Fruit, Banana").assert(hasError("Pick another"))
    }

    @Test
    fun selectOutsideAFieldAnnouncesItsSupportingText() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Select(
                    options = fruits,
                    selectedOption = null,
                    onOptionSelected = {},
                    isError = true,
                    supportingText = "Pick a fruit",
                )
            }
        }

        rule.onNodeWithText("Select option...").assert(hasError("Pick a fruit"))
    }

    @Test
    fun comboBoxSearchFieldDoesNotTakeTheFieldState() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Fruit", error = "Required") {
                    ComboBox(options = fruits, selectedOption = null, onOptionSelected = {})
                }
            }
        }

        rule.onNodeWithContentDescription("Fruit, Select option...").performClick()

        rule.onNodeWithText("Search options...").assert(noError)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun inputInADialogDoesNotTakeTheFieldState() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Field(label = "Fruit", error = "Required") {
                    Dialog(open = true, onDismissRequest = {}, body = { Input(value = "Kiwi", onValueChange = {}) })
                }
            }
        }

        rule.onNodeWithText("Kiwi").assert(noError)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }
}
