package com.komoui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.komoui.themes.komoTypography
import com.komoui.themes.styles

/**
 * A Jetpack Compose Label component for KomoUI. Caption for a form control, typically placed above it.
 *
 * @param text The label text.
 * @param modifier The modifier to be applied to the label.
 * @param enabled Whether the labelled control is enabled. When false the label is dimmed.
 * @param required Whether the labelled control is required. When true a destructive-colored asterisk is appended.
 */
@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    required: Boolean = false,
) {
    val styles = MaterialTheme.styles
    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) {
                append(" ")
                withStyle(SpanStyle(color = styles.destructive)) { append("*") }
            }
        },
        color = styles.foreground,
        style = MaterialTheme.komoTypography.bodyMedium,
        modifier = modifier.then(if (enabled) Modifier else Modifier.alpha(0.5f))
    )
}
