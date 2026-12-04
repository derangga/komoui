package com.komoui.utils

import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction

/**
 * The callback of these [KeyboardActions] for a field configured with [imeAction], or null when the
 * default behaviour should run.
 *
 * shortcut: [KeyboardActionHandler] is not told which action fired, so this assumes the keyboard sends
 * the configured one. Revisit if Compose passes the action to the handler.
 */
internal fun KeyboardActions.callbackFor(imeAction: ImeAction): (KeyboardActionScope.() -> Unit)? = when (imeAction) {
    // With no action configured, keyboards that send one send Done: single-line fields and Android
    // number keyboards, also on multi-line fields. A new line never reaches the handler.
    ImeAction.Unspecified, ImeAction.Default, ImeAction.Done -> onDone
    ImeAction.Go -> onGo
    ImeAction.Next -> onNext
    ImeAction.Previous -> onPrevious
    ImeAction.Search -> onSearch
    ImeAction.Send -> onSend
    else -> null
}

/** Adapts [KeyboardActions] to the handler of a state-based text field. Null keeps the default behaviour. */
@Composable
internal fun keyboardActionHandler(keyboardActions: KeyboardActions, imeAction: ImeAction): KeyboardActionHandler? {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val callback = keyboardActions.callbackFor(imeAction) ?: return null
    val scope = object : KeyboardActionScope {
        override fun defaultKeyboardAction(imeAction: ImeAction) {
            when (imeAction) {
                ImeAction.Next -> focusManager.moveFocus(FocusDirection.Next)
                ImeAction.Previous -> focusManager.moveFocus(FocusDirection.Previous)
                ImeAction.Done -> keyboardController?.hide()
                else -> Unit
            }
        }
    }
    return KeyboardActionHandler { scope.callback() }
}
