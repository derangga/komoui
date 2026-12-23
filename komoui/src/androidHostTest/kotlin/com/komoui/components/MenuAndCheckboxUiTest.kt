package com.komoui.components

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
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
@OptIn(ExperimentalTestApi::class)
class MenuAndCheckboxUiTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setThemedContent(content: @Composable () -> Unit) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) { content() }
        }
    }

    @Test
    fun triStateCheckboxReportsIndeterminateAndLeavesTheNextStateToTheCaller() {
        var clicks = 0
        setThemedContent {
            TriStateCheckbox(
                state = ToggleableState.Indeterminate,
                onClick = { clicks++ },
                modifier = Modifier.testTag("box"),
            )
        }
        val indeterminate =
            SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate)

        rule.onNodeWithTag("box").performClick()

        assertEquals(1, clicks)
        rule.onNodeWithTag("box").assert(indeterminate)
    }

    @Test
    fun checkboxStillTogglesItsValue() {
        val reported = mutableListOf<Boolean>()
        setThemedContent {
            var checked by remember { mutableStateOf(false) }
            Checkbox(
                checked = checked,
                onCheckedChange = { reported += it; checked = it },
                modifier = Modifier.testTag("box"),
            )
        }

        rule.onNodeWithTag("box").assertIsOff().performClick().assertIsOn().performClick()

        assertEquals(listOf(true, false), reported)
    }

    @Test
    fun checkboxAndRadioItemsKeepTheMenuOpen() {
        setThemedContent {
            var bar by remember { mutableStateOf(false) }
            var side by remember { mutableStateOf("Left") }
            DropdownMenu(expanded = true, onDismissRequest = {}, trigger = {}) {
                DropdownMenuLabel("View")
                DropdownMenuCheckboxItem(checked = bar, onCheckedChange = { bar = it }) { Text("Status bar") }
                listOf("Left", "Right").forEach {
                    DropdownMenuRadioItem(selected = side == it, onClick = { side = it }) { Text(it) }
                }
            }
        }

        rule.onNodeWithText("View").assertIsDisplayed()
        rule.onNodeWithText("Status bar").assertIsOff().performClick().assertIsOn()
        rule.onNodeWithText("Right").performClick().assertIsSelected()
    }

    @Test
    fun submenuOpensOnClick() {
        var clicked = false
        setThemedContent {
            DropdownMenu(expanded = true, onDismissRequest = {}, trigger = {}) {
                DropdownMenuSub("Share") {
                    DropdownMenuItem(onClick = { clicked = true }) { Text("Email") }
                }
            }
        }
        rule.onNodeWithText("Email").assertDoesNotExist()

        rule.onNodeWithText("Share").performClick()
        rule.onNodeWithText("Email").performClick()

        assertEquals(true, clicked)
    }

    @Test
    fun backArrowClosesTheSubmenu() {
        setThemedContent {
            DropdownMenu(expanded = true, onDismissRequest = {}, trigger = {}) {
                DropdownMenuSub("Share") {
                    DropdownMenuItem(onClick = {}) { Text("Email") }
                }
            }
        }
        rule.onNodeWithText("Share").performClick()

        rule.onNodeWithText("Email").performKeyInput { pressKey(Key.DirectionLeft) }

        rule.onNodeWithText("Email").assertDoesNotExist()
        rule.onNodeWithText("Share").assertIsDisplayed()
    }
}
