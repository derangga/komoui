package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.themes.KomoStyles
import com.komoui.themes.radius
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoTypography
import com.komoui.themes.komoStrings
import com.komoui.themes.styles
import com.komoui.utils.animatedBackground
import com.komoui.utils.animatedBorder
import com.komoui.utils.keyboardActionHandler
import com.komoui.utils.rememberSyncedTextFieldState

enum class InputVariant {
    Outlined,
    Underlined
}

/**
 * A Jetpack Compose Input component for KomoUI.
 * Provides a customizable text input field with KomoUI styling.
 *
 * @param value The current text value of the input field.
 * @param onValueChange Callback invoked when the text in the input field changes.
 * @param modifier The modifier to be applied to the input field.
 * @param placeholder The placeholder text to display when the input is empty.
 * @param enabled Whether the input field is enabled for interaction.
 * @param readOnly Whether the input field is read-only.
 * @param isError Whether the input field is in an error state.
 * @param outputTransformation Changes how the text is displayed without changing [value].
 * Ignored when [textObfuscationMode] is set.
 * @param interactionSource The [MutableInteractionSource] that will be used to dispatch events when the input field is interacted with.
 * @param focusRequester Optional [FocusRequester] attached to the text field so callers can focus it programmatically.
 * @param leadingIcon Optional composable to display at the start of the input field.
 * @param trailingIcon Optional composable to display at the end of the input field.
 * @param singleLine When true, this text field will not allow multiple lines of text.
 * @param maxLines The maximum number of lines for the input field.
 * @param minLines The minimum number of lines for the input field.
 * @param keyboardOptions Software keyboard options that contain type, capitalization, auto-correct and action.
 * @param keyboardActions When the input service emits an IME action, the callback for
 * [keyboardOptions]' imeAction is called, or onDone when it has none.
 * @param variant The visual style of the input field (Outlined or Underlined).
 * @param supportingText Optional composable to display as a supporting text below the input field.
 * @param colors [InputStyle] that will be used to resolve the colors used for this input in
 * @param textObfuscationMode When not null, the field is a password field that obscures its text this way.
 * A password field is always a single line, so [singleLine], [maxLines] and [minLines] are ignored, and
 * its text cannot be copied or cut. Unless [keyboardOptions] says otherwise, it uses a password keyboard
 * without auto-correct.
 */
@Composable
fun Input(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    outputTransformation: OutputTransformation? = null,
    interactionSource: MutableInteractionSource? = null,
    focusRequester: FocusRequester? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    variant: InputVariant = InputVariant.Outlined,
    colors: InputStyle = InputDefaults.colors(),
    textObfuscationMode: TextObfuscationMode? = null
) {
    val field = LocalFieldState.current
    val enabled = fieldEnabled(enabled)
    val isError = isError || field?.error != null
    val label = field?.label?.takeUnless { modifier.setsContentDescription() }
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val currentInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by currentInteractionSource.collectIsFocusedAsState()

    val borderColor = animateColorAsState(
        targetValue = when {
            isError -> colors.border.error
            isFocused -> colors.border.focus
            else -> colors.border.default
        },
        animationSpec = tween(durationMillis = 150), label = "borderColor"
    )

    val backgroundColor = animateColorAsState(
        targetValue = if (enabled) colors.background else colors.disableBackground,
        animationSpec = tween(durationMillis = 150), label = "backgroundColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (enabled) colors.text else colors.disableText,
        animationSpec = tween(durationMillis = 150), label = "textColor"
    )

    val placeholderColor = colors.placeholder
    val borderStyle = when (variant) {
        InputVariant.Outlined -> Modifier
            .animatedBackground(RoundedCornerShape(radius.md)) { backgroundColor.value }
            .animatedBorder(1.dp, RoundedCornerShape(radius.md)) { borderColor.value }
        InputVariant.Underlined -> Modifier.drawBehind {
            val strokeWidth = 1.dp.toPx()
            val y = size.height - strokeWidth / 2
            drawLine(
                color = borderColor.value,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = strokeWidth
            )
        }
    }

    val synced = rememberSyncedTextFieldState(value, onValueChange)
    val onKeyboardAction = keyboardActionHandler(keyboardActions, keyboardOptions.imeAction)
    val errorMessage = field?.error ?: MaterialTheme.komoStrings.invalidInput
    val fieldModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = KomoFieldDefaults.Height)
        // Expose the error state to screen readers (visual-only border color otherwise).
        .then(if (isError) Modifier.semantics { error(errorMessage) } else Modifier)
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(borderStyle)
    val textStyle = MaterialTheme.komoTypography.body.copy(color = textColor)
    val cursorBrush = SolidColor(themeColors.foreground)
    val decorator = TextFieldDecorator { innerTextField ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.let {
                Box(modifier = Modifier.padding(end = 8.dp)) {
                    ProvideTextStyle(value = TextStyle(color = themeColors.mutedForeground)) {
                        it()
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                // TopStart so the placeholder sits on the first line when minLines > 1.
                contentAlignment = Alignment.TopStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.komoTypography.body.copy(
                            color = placeholderColor
                        )
                    )
                }
                innerTextField()
            }

            trailingIcon?.let {
                Box(modifier = Modifier.padding(start = 8.dp)) {
                    ProvideTextStyle(value = TextStyle(color = themeColors.mutedForeground)) {
                        it()
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
    ) {
        if (textObfuscationMode == null) {
            BasicTextField(
                state = synced.state,
                modifier = fieldModifier,
                enabled = enabled,
                readOnly = readOnly,
                inputTransformation = synced.inputTransformation,
                textStyle = textStyle,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                lineLimits = if (singleLine) {
                    TextFieldLineLimits.SingleLine
                } else {
                    TextFieldLineLimits.MultiLine(minHeightInLines = minLines, maxHeightInLines = maxLines)
                },
                interactionSource = currentInteractionSource,
                cursorBrush = cursorBrush,
                outputTransformation = outputTransformation,
                decorator = decorator
            )
        } else {
            BasicSecureTextField(
                state = synced.state,
                modifier = fieldModifier,
                enabled = enabled,
                readOnly = readOnly,
                inputTransformation = synced.inputTransformation,
                textStyle = textStyle,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password)
                    .merge(keyboardOptions),
                onKeyboardAction = onKeyboardAction,
                interactionSource = currentInteractionSource,
                cursorBrush = cursorBrush,
                decorator = decorator,
                textObfuscationMode = textObfuscationMode
            )
        }

        // Supporting Text
        supportingText?.let {
            Spacer(modifier = Modifier.height(2.dp))
            ProvideTextStyle(
                value = MaterialTheme.komoTypography.label.copy(
                    color = colors.supportingText
                )
            ) {
                it()
            }
        }
    }
}

data class InputBorderStyle(
    val default: Color,
    val focus: Color,
    val error: Color,
)
data class InputStyle(
    val background: Color,
    val disableBackground: Color,
    val text: Color,
    val disableText: Color,
    val placeholder: Color,
    val border: InputBorderStyle,
    val supportingText: Color,
)

object InputDefaults {
    private fun colorsFrom(colors: KomoStyles): InputStyle {
        return InputStyle(
            background = Color.Unspecified,
            disableBackground = colors.muted,
            text = colors.foreground,
            disableText = colors.mutedForeground,
            placeholder = colors.mutedForeground.copy(alpha = 0.5f),
            border = InputBorderStyle(
                default = colors.input,
                error = colors.destructive,
                focus = colors.ring
            ),
            supportingText = colors.mutedForeground
        )
    }

    @Composable
    fun colors(): InputStyle = colorsFrom(MaterialTheme.styles)

    @Composable
    fun colors(overrides: InputStyle.() -> InputStyle): InputStyle {
        val styles = MaterialTheme.styles
        return colorsFrom(styles).overrides()
    }
}