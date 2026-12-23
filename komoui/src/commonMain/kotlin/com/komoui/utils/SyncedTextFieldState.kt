package com.komoui.utils

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange

// Backs a `value: String` / `onValueChange` API with a TextFieldState, keeping the behaviour of the
// old value-based BasicTextField: the field shows the caller's value after every composition, and the
// caller hears about each user edit from inside that edit.

internal enum class TextSyncAction { Keep, ReportFieldText, ShowCallerValue }

/**
 * Decides how to bring the field and the caller together after a composition.
 *
 * @param fieldText What the field holds now.
 * @param callerValue The caller's value in this composition.
 * @param expectedText What the field held after the last sync or the last user edit that was seen.
 */
internal fun textSyncAction(fieldText: String, callerValue: String, expectedText: String): TextSyncAction =
    when {
        fieldText == callerValue -> TextSyncAction.Keep
        // Changed without going through the input transformation, which is what undo and redo do.
        fieldText != expectedText -> TextSyncAction.ReportFieldText
        // The caller rejected or rewrote the edit, has not echoed it yet, or changed the value itself.
        else -> TextSyncAction.ShowCallerValue
    }

/**
 * The text that counts as reported after a user action that left the text alone, such as a cursor move.
 * On the caller's value it forgets a rejected edit, so that repeating the edit reports it again.
 */
internal fun reportedTextAfterCursorMove(fieldText: String, callerValue: String, reportedText: String): String =
    // A field that differs from the caller holds an undo that sync has yet to report.
    if (fieldText == callerValue) fieldText else reportedText

internal class SyncedTextFieldState(
    initialValue: String,
    private val onValueChange: (String) -> Unit,
) {
    // The cursor starts at 0, as it did in the value-based BasicTextField.
    val state = TextFieldState(initialValue, TextRange.Zero)

    private var callerValue = initialValue
    private var reportedText = initialValue
    private var expectedText = initialValue

    private var resyncRequests by mutableIntStateOf(0)

    /** Must be passed to the field that renders [state]. */
    val inputTransformation = InputTransformation {
        val text = asCharSequence().toString()
        if (text != originalText.toString()) {
            onUserText(text)
        } else {
            reportedText = reportedTextAfterCursorMove(text, callerValue, reportedText)
        }
    }

    private fun onUserText(text: String) {
        expectedText = text
        // Not reported twice until the caller's value changes or the cursor moves.
        if (text == reportedText) return
        // Set first: onValueChange may clear focus, which runs the input transformation again.
        reportedText = text
        onValueChange(text)
    }

    // state.text is invalidated by cursor and selection changes too.
    private val text by derivedStateOf { state.text.toString() }

    /** Reads everything that must recompose the caller of [sync]. */
    fun observe() {
        text
        resyncRequests
    }

    fun sync(value: String) {
        if (value != callerValue) {
            callerValue = value
            reportedText = value
        }
        val fieldText = state.text.toString()
        when (textSyncAction(fieldText, value, expectedText)) {
            TextSyncAction.Keep -> expectedText = value
            TextSyncAction.ReportFieldText -> {
                onUserText(fieldText)
                // A caller that rejects it changes nothing else that would bring us back here.
                resyncRequests++
            }
            TextSyncAction.ShowCallerValue -> {
                expectedText = value
                show(value)
            }
        }
    }

    private fun show(value: String) {
        val previous = state.selection
        state.edit {
            replace(0, length, value)
            selection = TextRange(previous.start.coerceAtMost(length), previous.end.coerceAtMost(length))
        }
        // Undo must not bring back text the caller rejected or replaced.
        state.undoState.clearHistory()
    }
}

@Composable
internal fun rememberSyncedTextFieldState(value: String, onValueChange: (String) -> Unit): SyncedTextFieldState {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val synced = remember { SyncedTextFieldState(value) { latestOnValueChange(it) } }
    synced.observe()
    SideEffect { synced.sync(value) }
    return synced
}
