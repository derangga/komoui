package com.komoui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsModifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography

/**
 * A Jetpack Compose Field component for KomoUI. Wraps a form control with an optional [Label] above
 * and a description or error message below.
 *
 * The KomoUI form control inside picks up the field's state, on top of its own `isError` and `enabled`:
 *  - a disabled field disables [Input], [Textarea], [InputGroup], [InputOTP], [Select], [MultiSelect],
 *    [ComboBox], the date and time pickers, [Checkbox], [TriStateCheckbox], [RadioButtonWithLabel],
 *    [Switch] and [Slider].
 *  - [error] and [label] also reach the text inputs, dropdowns and pickers: they draw the error border,
 *    announce [error] to screen readers and are named after [label], unless their `modifier` sets a
 *    `contentDescription`.
 *
 * Popups, dialogs and sheets opened from inside the field, such as a dropdown list, do not take its state.
 *
 * @param modifier The modifier to be applied to the field container.
 * @param label Optional label text shown above the control.
 * @param description Optional helper text shown below the control, in the supporting color.
 * @param error Optional error message. When non-null it replaces [description] and uses the error color.
 * @param required Whether to mark the label as required with an asterisk.
 * @param enabled Whether the wrapped control is enabled. When false the label is dimmed.
 * @param colors The [FieldColors] used for the description and error text.
 * @param content The control (Input, Select, ...) being wrapped.
 */
@Composable
fun Field(
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    colors: FieldColors = KomoFieldDefaults.colors(),
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        if (label != null) {
            Label(label, Modifier.padding(bottom = 8.dp), enabled, required)
        }
        CompositionLocalProvider(LocalFieldState provides FieldState(label, error, enabled), content = content)
        val message = error ?: description
        if (message != null) {
            FieldSupportingText(message, isError = error != null, colors = colors)
        }
    }
}

/** What a [Field] shares with the control inside it. */
internal data class FieldState(val label: String?, val error: String?, val enabled: Boolean)

/** Null outside a [Field] and inside popups, dialogs and sheets. */
internal val LocalFieldState = compositionLocalOf<FieldState?> { null }

/** [enabled], unless the surrounding [Field] is disabled. */
@Composable
internal fun fieldEnabled(enabled: Boolean): Boolean = enabled && LocalFieldState.current?.enabled != false

/** Whether the caller already named the control, which wins over the [Field]'s label. */
internal fun Modifier.setsContentDescription(): Boolean =
    any { it is SemanticsModifier && SemanticsProperties.ContentDescription in it.semanticsConfiguration }

/**
 * Semantics of a dropdown-style trigger: the [Field]'s label with [shownValue], since a description
 * replaces the trigger's text, and the reason it is in error.
 *
 * @param callerModifier The modifier the caller passed to the control.
 */
@Composable
internal fun fieldTriggerSemantics(
    callerModifier: Modifier,
    shownValue: String,
    isError: Boolean,
    supportingText: String?,
): Modifier {
    val field = LocalFieldState.current
    val label = field?.label?.takeUnless { callerModifier.setsContentDescription() }
    val message = if (isError) field?.error ?: supportingText ?: MaterialTheme.komoStrings.invalidInput else null
    if (label == null && message == null) return Modifier
    return Modifier.semantics {
        if (label != null) contentDescription = "$label, $shownValue"
        if (message != null) error(message)
    }
}

/** The single place that renders supporting text under a form field (Select, Combobox, DatePicker, [Field]). */
@Composable
internal fun FieldSupportingText(
    text: String,
    isError: Boolean,
    colors: FieldColors,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = if (isError) colors.errorSupportingText else colors.supportingText,
        style = MaterialTheme.komoTypography.label,
        modifier = modifier.padding(top = 4.dp)
    )
}
