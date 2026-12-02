package com.komoui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoTypography

/**
 * A Jetpack Compose Field component for KomoUI. Wraps a form control with an optional [Label] above
 * and a description or error message below.
 *
 * @param modifier The modifier to be applied to the field container.
 * @param label Optional label text shown above the control.
 * @param description Optional helper text shown below the control, in the supporting color.
 * @param error Optional error message. When non-null it replaces [description] and uses the error color.
 * @param required Whether to mark the label as required with an asterisk.
 * @param enabled Whether the wrapped control is enabled. When false the label is dimmed.
 *   Field does not pass [error] or [enabled] to the control: set `isError` / `enabled` on it too.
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
        content()
        val message = error ?: description
        if (message != null) {
            FieldSupportingText(message, isError = error != null, colors = colors)
        }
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
