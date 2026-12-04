package com.komoui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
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
class TextFieldUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val reported = mutableListOf<String>()

    private fun setThemedContent(content: @Composable () -> Unit) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) { content() }
        }
    }

    private fun field() = rule.onNode(hasSetTextAction())

    private fun assertFieldText(expected: String) {
        assertEquals(expected, field().fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
    }

    private fun assertCursorAt(expected: Int) {
        assertEquals(TextRange(expected), field().fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
    }

    @Test
    fun typingReportsEachEditOnce() {
        setThemedContent {
            var value by remember { mutableStateOf("") }
            Input(value = value, onValueChange = { reported += it; value = it })
        }

        field().performTextInput("ab")
        field().performTextInput("c")

        assertFieldText("abc")
        assertCursorAt(3)
        assertEquals(listOf("ab", "abc"), reported)
    }

    @Test
    fun rejectingCallerWins() {
        setThemedContent {
            var value by remember { mutableStateOf("") }
            Input(
                value = value,
                onValueChange = {
                    reported += it
                    if (it.all(Char::isDigit)) value = it
                },
            )
        }

        field().performTextInput("1")
        field().performTextInput("a")
        assertFieldText("1")
        field().performTextInput("2")

        assertFieldText("12")
        assertEquals(listOf("1", "1a", "12"), reported)
    }

    @Test
    fun rejectedEditIsReportedAgainAfterACursorMove() {
        setThemedContent {
            Input(value = "ab", onValueChange = { reported += it })
        }

        field().performTextInput("x")
        assertFieldText("ab")
        field().performTextInputSelection(TextRange(0))
        field().performTextInput("x")

        assertFieldText("ab")
        assertEquals(listOf("xab", "xab"), reported)
    }

    @Test
    fun rewritingCallerWinsAndKeepsTheCursor() {
        setThemedContent {
            var value by remember { mutableStateOf("") }
            Input(value = value, onValueChange = { reported += it; value = it.uppercase() })
        }

        field().performTextInput("a")
        field().performTextInput("b")

        assertFieldText("AB")
        assertCursorAt(2)
        assertEquals(listOf("a", "Ab"), reported)
    }

    @Test
    fun programmaticChangesAppearWithoutBeingReported() {
        val value = mutableStateOf("")
        setThemedContent {
            Input(value = value.value, onValueChange = { reported += it; value.value = it })
        }

        rule.runOnIdle { value.value = "hello" }
        assertFieldText("hello")
        rule.runOnIdle { value.value = "" }

        assertFieldText("")
        assertEquals(emptyList<String>(), reported)
    }

    @Test
    fun imeActionRunsTheMatchingCallback() {
        var done = 0
        setThemedContent {
            Input(
                value = "",
                onValueChange = {},
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { done++ }),
            )
        }

        field().performImeAction()

        rule.runOnIdle { assertEquals(1, done) }
    }

    @Test
    fun passwordFieldReportsTypedText() {
        setThemedContent {
            var value by remember { mutableStateOf("") }
            Input(
                value = value,
                onValueChange = { reported += it; value = it },
                textObfuscationMode = TextObfuscationMode.Hidden,
            )
        }

        field().assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        field().performTextInput("secret")

        rule.runOnIdle { assertEquals(listOf("secret"), reported) }
    }

    @Test
    fun otpFiltersAndTrimsPastedAndExternalValues() {
        val value = mutableStateOf("")
        setThemedContent {
            InputOTP(value = value.value, onValueChange = { reported += it; value.value = it }, length = 4)
        }

        field().performTextInput("1a2 3456")
        assertFieldText("1234")
        rule.runOnIdle { value.value = "9x8" }

        assertFieldText("98")
        assertEquals(listOf("1234"), reported)
    }
}
