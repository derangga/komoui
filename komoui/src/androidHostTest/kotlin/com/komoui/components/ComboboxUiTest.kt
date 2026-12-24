package com.komoui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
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
class ComboboxUiTest {

    @get:Rule
    val rule = createComposeRule()

    private var options by mutableStateOf(listOf(1, 2, 3))
    private var loading by mutableStateOf(false)
    private val queries = mutableListOf<String>()
    private val picked = mutableListOf<Int>()

    private fun setThemedContent(content: @Composable () -> Unit) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) { content() }
        }
    }

    private fun setAsyncContent(
        selected: Int? = null,
        optionEnabled: (Int) -> Boolean = { true },
    ) = setThemedContent {
        ComboBox(
            options = options,
            selectedOption = selected,
            onOptionSelected = { picked += it },
            label = { "Item $it" },
            optionEnabled = optionEnabled,
            onQueryChange = { queries += it },
            loading = loading,
        )
    }

    private fun open() = rule.onNodeWithText("Select option...").performClick()

    private fun search() = rule.onNode(hasSetTextAction())

    private fun press(keys: List<Key>) {
        search().performKeyInput { keys.forEach { pressKey(it) } }
    }

    @Test
    fun genericOverloadFiltersByLabel() {
        setThemedContent {
            ComboBox(
                options = listOf(1, 2),
                selectedOption = null,
                onOptionSelected = {},
                label = { "Item $it" },
            )
        }
        open()
        search().performTextInput("m 2")

        rule.onNodeWithText("Item 2").assertIsDisplayed()
        rule.onNodeWithText("Item 1").assertDoesNotExist()
    }

    @Test
    fun triggerShowsASelectionThatIsNotInTheOptions() {
        setAsyncContent(selected = 9)

        rule.onNodeWithText("Item 9").assertIsDisplayed()
    }

    @Test
    fun asyncSearchReportsEachTextAndDoesNotFilter() {
        setAsyncContent()
        open()
        assertEquals(emptyList(), queries)

        search().performTextInput("z")
        search().performTextInput("z")

        rule.onNodeWithText("Item 1").assertIsDisplayed()
        assertEquals(listOf("z", "zz"), queries)

        rule.onNodeWithText("Item 2").performClick()
        rule.waitForIdle()

        assertEquals(listOf("z", "zz", ""), queries)
    }

    @Test
    fun closingAfterTheSearchWasClearedReportsNothingMore() {
        setAsyncContent()
        open()
        search().performTextInput("z")
        search().performTextClearance()

        rule.onNodeWithText("Item 2").performClick()
        rule.waitForIdle()

        assertEquals(listOf("z", ""), queries)
    }

    @Test
    fun loadingShowsInPlaceOfNoResultsAndEnterDoesNothing() {
        options = emptyList()
        loading = true
        setAsyncContent()
        open()

        rule.onNodeWithContentDescription("Loading").assertExists()
        rule.onNodeWithText("No results found.").assertDoesNotExist()

        press(listOf(Key.Enter))

        assertEquals(emptyList(), picked)
        loading = false
        rule.onNodeWithText("No results found.").assertIsDisplayed()
        rule.onNodeWithContentDescription("Loading").assertDoesNotExist()
    }

    @Test
    fun loadingKeepsExistingOptionsVisible() {
        loading = true
        setAsyncContent()
        open()

        rule.onNodeWithText("Item 1").assertIsDisplayed()
        rule.onNodeWithContentDescription("Loading").assertExists()
    }

    @Test
    fun highlightStaysOnAnEnabledOptionWhenOptionsChange() {
        setAsyncContent(optionEnabled = { it != 5 })
        open()
        press(listOf(Key.DirectionDown, Key.DirectionDown))

        // Shorter than the highlighted index, and its last option is disabled.
        options = listOf(4, 5)
        rule.waitForIdle()
        press(listOf(Key.Enter))

        assertEquals(listOf(4), picked)
    }
}
