package com.komoui.components

import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import com.komoui.themes.KomoTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
@OptIn(ExperimentalTestApi::class)
class CommandUiTest {

    @get:Rule
    val rule = createComposeRule()

    private var open by mutableStateOf(true)
    private val events = mutableListOf<String>()

    private val items = listOf(
        item("Calendar", group = "Apps"),
        item("Calculator", group = "Apps", enabled = false),
        item("Profile", shortcut = "⌘P"),
        item("Mail", group = "Apps", keywords = listOf("inbox")),
    )

    private fun item(
        label: String,
        group: String? = null,
        shortcut: String? = null,
        keywords: List<String> = emptyList(),
        enabled: Boolean = true,
    ) = CommandItem(
        label = label,
        onSelect = { events += label },
        shortcut = shortcut,
        group = group,
        keywords = keywords,
        enabled = enabled,
    )

    private fun setThemedContent(content: @Composable () -> Unit) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) { content() }
        }
    }

    private fun setInline() = setThemedContent { Command(items = items) }

    private fun setDialog() = setThemedContent {
        CommandDialog(
            open = open,
            onDismissRequest = {
                events += "dismiss"
                open = false
            },
            items = items,
        )
    }

    private fun search() = rule.onNode(hasSetTextAction())

    private fun press(keys: List<Key>) {
        search().performKeyInput { keys.forEach { pressKey(it) } }
    }

    /** Arrows and Enter only reach an inline list once its search field has focus. */
    private fun focusSearch() = search().performClick()

    @Test
    fun typingFiltersByLabelAndKeyword() {
        setInline()
        search().performTextInput("inbox")

        rule.onNodeWithText("Mail").assertIsDisplayed()
        rule.onNodeWithText("Profile").assertDoesNotExist()
    }

    @Test
    fun arrowsSkipDisabledItemsAndEnterRunsOnce() {
        setInline()
        focusSearch()
        // Rows: Profile (no group), then Calendar, Calculator (disabled), Mail.
        press(listOf(Key.DirectionDown, Key.DirectionDown, Key.Enter))
        assertEquals(listOf("Mail"), events)

        press(listOf(Key.DirectionUp, Key.Enter))
        assertEquals(listOf("Mail", "Calendar"), events)
    }

    @Test
    fun clickRunsAnItemAndMouseMoveHighlightsIt() {
        setInline()
        rule.onNodeWithText("Mail").performClick()
        rule.onNodeWithText("Calendar").performMouseInput { moveTo(center) }
        focusSearch()
        press(listOf(Key.Enter))

        assertEquals(listOf("Mail", "Calendar"), events)
    }

    @Test
    fun noMatchShowsTextAndEnterDoesNothing() {
        setInline()
        search().performTextInput("zzz")
        press(listOf(Key.Enter))

        rule.onNodeWithText("No results found.").assertIsDisplayed()
        assertEquals(emptyList(), events)
    }

    @Test
    fun inlineCommandDoesNotTakeFocus() {
        setInline()

        search().assertIsNotFocused()
    }

    @Test
    fun dialogFocusesSearchAndDismissesBeforeRunning() {
        setDialog()
        search().assertIsFocused()

        press(listOf(Key.Enter))

        assertEquals(listOf("dismiss", "Profile"), events)
        search().assertDoesNotExist()
    }

    @Test
    fun dialogStartsWithAnEmptyQueryEachTime() {
        setDialog()
        search().performTextInput("mail")
        rule.onNodeWithText("Profile").assertDoesNotExist()

        open = false
        rule.waitForIdle()
        open = true

        rule.onNodeWithText("Profile").assertIsDisplayed()
    }

    @Test
    fun dialogClosesOnEscape() {
        setDialog()
        rule.waitForIdle()
        // Test key input skips the dialog window, which is what handles Escape on Android.
        rule.runOnUiThread {
            val dialog = ShadowDialog.getLatestDialog()
            dialog.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE))
            dialog.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ESCAPE))
        }
        rule.waitForIdle()

        assertEquals(listOf("dismiss"), events)
    }

    @Test
    fun dialogClosesOnAnOutsideClickOnly() {
        setDialog()
        // A heading has no click of its own, so this checks that the panel keeps the tap.
        rule.onNodeWithText("Apps").performClick()
        assertEquals(emptyList(), events)

        rule.onNode(isDialog()).performTouchInput { click(bottomCenter.copy(y = bottom - 1f)) }

        assertEquals(listOf("dismiss"), events)
    }
}
