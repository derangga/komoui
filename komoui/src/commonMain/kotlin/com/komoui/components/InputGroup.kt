package com.komoui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoTypography
import com.komoui.themes.styles

/** Tells [InputGroupText] and [InputGroupButton] whether their [InputGroup] is enabled. */
private val LocalInputGroupEnabled = compositionLocalOf { true }

/**
 * A single bordered input with addons at its start and/or end, like shadcn's InputGroup.
 * Built on [Input], so the border, focus ring and error styling belong to the whole group.
 *
 * An addon can be an [androidx.compose.material3.Icon], an [InputGroupText] or an [InputGroupButton].
 * Plain icons are tinted muted; addons dim automatically when [enabled] is false.
 *
 * @param value The current text value.
 * @param onValueChange Callback invoked when the text changes.
 * @param modifier The modifier to be applied to the group.
 * @param leading Optional addon shown before the text, such as a search icon or "https://".
 * @param trailing Optional addon shown after the text, such as ".com", "USD" or a clear button.
 * @param placeholder The placeholder text to display when the input is empty.
 * @param enabled Whether the input and its addons are enabled.
 * @param readOnly Whether the input is read-only.
 * @param isError Whether the group is in an error state.
 * @param singleLine When true, the input will not allow multiple lines. Defaults to true.
 * @param outputTransformation Changes how the text is displayed without changing [value].
 * Ignored when [textObfuscationMode] is set.
 * @param keyboardOptions Software keyboard options.
 * @param keyboardActions Callbacks for IME actions.
 * @param variant The visual style of the group (Outlined or Underlined).
 * @param supportingText Optional composable displayed below the group.
 * @param interactionSource Optional source for the text field's interactions.
 * @param focusRequester Optional [FocusRequester] to focus the text field programmatically.
 * @param textObfuscationMode When not null, the field is a password field. See [Input].
 */
@Composable
fun InputGroup(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    singleLine: Boolean = true,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    variant: InputVariant = InputVariant.Outlined,
    supportingText: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    focusRequester: FocusRequester? = null,
    textObfuscationMode: TextObfuscationMode? = null
) {
    val enabled = fieldEnabled(enabled) // the addons dim with the input
    val styles = MaterialTheme.styles
    val addonColor = if (enabled) styles.mutedForeground else styles.mutedForeground.copy(alpha = 0.5f)

    // Built here, not by a local function, so the compiler remembers them and Input can skip the add-ons.
    val leadingIcon: (@Composable () -> Unit)? =
        if (leading != null) {
            { Addon(enabled, addonColor, leading) }
        } else {
            null
        }
    val trailingIcon: (@Composable () -> Unit)? =
        if (trailing != null) {
            { Addon(enabled, addonColor, trailing) }
        } else {
            null
        }

    Input(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        outputTransformation = outputTransformation,
        interactionSource = interactionSource,
        focusRequester = focusRequester,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        variant = variant,
        textObfuscationMode = textObfuscationMode
    )
}

@Composable
private fun Addon(enabled: Boolean, color: Color, content: @Composable RowScope.() -> Unit) {
    CompositionLocalProvider(
        LocalInputGroupEnabled provides enabled,
        LocalContentColor provides color
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * A muted text addon for [InputGroup], such as "https://", ".com" or "USD".
 *
 * @param text The text to display.
 * @param modifier The modifier to be applied to the text.
 */
@Composable
fun InputGroupText(
    text: String,
    modifier: Modifier = Modifier
) {
    val mutedForeground = MaterialTheme.styles.mutedForeground
    val color = if (LocalInputGroupEnabled.current) mutedForeground else mutedForeground.copy(alpha = 0.5f)
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.komoTypography.body.copy(color = color)
    )
}

/**
 * A compact ghost button addon for [InputGroup], such as copy, clear or send.
 * It is disabled automatically when the group is disabled.
 *
 * The button has no label of its own, so an icon-only button must set the [androidx.compose.material3.Icon]'s
 * `contentDescription`. It also drops the usual 48dp minimum touch target to fit [Input]'s 48dp field
 * height, so its touch target is the 28dp [ButtonSize.IconSm] size.
 *
 * @param onClick Lambda invoked when the button is clicked.
 * @param modifier The modifier to be applied to the button.
 * @param enabled Whether the button is enabled. Also false whenever the group is disabled.
 * @param content The icon content to display inside the button.
 */
@Composable
fun InputGroupButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    // Drop the 48.dp touch-target padding so the button fits inside the field's height.
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
            enabled = enabled && LocalInputGroupEnabled.current,
            content = content
        )
    }
}
