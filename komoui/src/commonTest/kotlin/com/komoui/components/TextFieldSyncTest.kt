package com.komoui.components

import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.komoui.utils.TextSyncAction
import com.komoui.utils.callbackFor
import com.komoui.utils.reportedTextAfterCursorMove
import com.komoui.utils.textSyncAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class TextFieldSyncTest {

    @Test
    fun acceptedEditIsKept() {
        assertEquals(TextSyncAction.Keep, textSyncAction(fieldText = "ab", callerValue = "ab", expectedText = "ab"))
    }

    @Test
    fun rejectedOrNotYetEchoedEditShowsCallerValue() {
        assertEquals(TextSyncAction.ShowCallerValue, textSyncAction("ax", callerValue = "a", expectedText = "ax"))
    }

    @Test
    fun rewrittenEditShowsCallerValue() {
        assertEquals(TextSyncAction.ShowCallerValue, textSyncAction("a", callerValue = "A", expectedText = "a"))
    }

    @Test
    fun programmaticChangeShowsCallerValue() {
        assertEquals(TextSyncAction.ShowCallerValue, textSyncAction("a", callerValue = "b", expectedText = "a"))
    }

    @Test
    fun unseenFieldChangeSuchAsUndoIsReported() {
        assertEquals(TextSyncAction.ReportFieldText, textSyncAction("a", callerValue = "ab", expectedText = "ab"))
    }

    @Test
    fun unseenFieldChangeBackToCallerValueIsKept() {
        assertEquals(TextSyncAction.Keep, textSyncAction("a", callerValue = "a", expectedText = "ab"))
    }

    @Test
    fun cursorMoveOnTheCallerValueForgetsARejectedEdit() {
        assertEquals("ab", reportedTextAfterCursorMove(fieldText = "ab", callerValue = "ab", reportedText = "a"))
    }

    @Test
    fun cursorMoveBeforeAnUndoIsReportedLeavesItToBeReported() {
        assertEquals("ab", reportedTextAfterCursorMove(fieldText = "a", callerValue = "ab", reportedText = "ab"))
    }

    @Test
    fun fieldWithoutImeActionRunsOnDone() {
        val onDone: KeyboardActionScope.() -> Unit = {}
        val actions = KeyboardActions(onDone = onDone)

        assertSame(onDone, actions.callbackFor(ImeAction.Unspecified))
        assertSame(onDone, actions.callbackFor(ImeAction.Default))
    }

    @Test
    fun configuredImeActionPicksItsCallback() {
        val onNext: KeyboardActionScope.() -> Unit = {}
        val actions = KeyboardActions(onNext = onNext)

        assertSame(onNext, actions.callbackFor(ImeAction.Next))
        assertNull(actions.callbackFor(ImeAction.Done))
        assertNull(actions.callbackFor(ImeAction.None))
    }
}
