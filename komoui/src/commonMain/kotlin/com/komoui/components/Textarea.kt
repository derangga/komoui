package com.komoui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester

/**
 * A multi-line text field for KomoUI. The multi-line counterpart of [Input]: same border, focus,
 * error colors, radius and typography.
 *
 * @param value The current text value of the field.
 * @param onValueChange Callback invoked when the text in the field changes.
 * @param modifier The modifier to be applied to the field.
 * @param placeholder The placeholder text to display when the field is empty.
 * @param enabled Whether the field is enabled for interaction.
 * @param readOnly Whether the field is read-only.
 * @param isError Whether the field is in an error state.
 * @param supportingText Optional composable to display as a supporting text below the field.
 * @param minLines The minimum number of visible lines. Clamped to [maxLines] so a small [maxLines] cannot crash the field.
 * @param maxLines The maximum number of visible lines before the field scrolls.
 * @param keyboardOptions Software keyboard options that contain type, capitalization, auto-correct and action.
 * @param keyboardActions When the input service emits an IME action, the corresponding callback is called.
 * @param interactionSource The [MutableInteractionSource] that will be used to dispatch events when the field is interacted with.
 * @param focusRequester Optional [FocusRequester] attached to the text field so callers can focus it programmatically.
 * @param colors [InputStyle] that will be used to resolve the colors used for this field.
 */
@Composable
fun Textarea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    minLines: Int = 3,
    maxLines: Int = Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource? = null,
    focusRequester: FocusRequester? = null,
    colors: InputStyle = InputDefaults.colors()
) {
    Input(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        interactionSource = interactionSource,
        focusRequester = focusRequester,
        supportingText = supportingText,
        singleLine = false,
        maxLines = maxLines,
        minLines = minLines.coerceAtMost(maxLines),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = colors
    )
}
