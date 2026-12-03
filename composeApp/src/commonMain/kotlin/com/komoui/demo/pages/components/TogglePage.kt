package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Toggle
import com.komoui.components.ToggleGroup
import com.komoui.components.ToggleGroupItem
import com.komoui.components.ToggleGroupType
import com.komoui.components.ToggleSize
import com.komoui.components.ToggleVariant
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun TogglePage() {
    Layout {
        Text(
            "Toggle",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A two-state button that can be either on or off, alone or joined in a group.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Variants") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Toggle { BoldIcon() }
                Toggle(variant = ToggleVariant.Outline, initialPressed = true) { ItalicIcon() }
            }
        }

        ContentPageWithTitle("2. Sizes") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Toggle(variant = ToggleVariant.Outline, size = ToggleSize.Sm) { BoldIcon() }
                Toggle(variant = ToggleVariant.Outline, size = ToggleSize.Default) { BoldIcon() }
                Toggle(variant = ToggleVariant.Outline, size = ToggleSize.Lg) { BoldIcon() }
            }
        }

        ContentPageWithTitle("3. With text and disabled") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Toggle { ItalicIcon(); Text("Italic") }
                Toggle(enabled = false) { Text("Disabled") }
                Toggle(variant = ToggleVariant.Outline, initialPressed = true, enabled = false) {
                    Text("Disabled on")
                }
            }
        }

        var bold by remember { mutableStateOf(false) }
        ContentPageWithTitle("4. Controlled") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Toggle(pressed = bold, onPressedChange = { bold = it }) { BoldIcon() }
                Text(
                    text = "Bold: $bold",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        var alignment by remember { mutableStateOf(setOf("left")) }
        ContentPageWithTitle("5. Single group (text alignment)") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleGroup(
                    type = ToggleGroupType.Single,
                    values = alignment,
                    onValuesChange = { alignment = it },
                    variant = ToggleVariant.Outline
                ) {
                    ToggleGroupItem("left") { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, "Align left", Modifier.size(16.dp)) }
                    ToggleGroupItem("center") { Icon(Icons.Default.FormatAlignCenter, "Align center", Modifier.size(16.dp)) }
                    ToggleGroupItem("right") { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, "Align right", Modifier.size(16.dp)) }
                }
                Text(
                    text = "Selected: ${alignment.joinToString().ifEmpty { "none" }}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        ContentPageWithTitle("6. Multiple group (uncontrolled)") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleGroup(type = ToggleGroupType.Multiple, initialValues = setOf("bold")) {
                    ToggleGroupItem("bold") { BoldIcon() }
                    ToggleGroupItem("italic") { ItalicIcon() }
                    ToggleGroupItem("underline") { Icon(Icons.Default.FormatUnderlined, "Underline", Modifier.size(16.dp)) }
                }
                ToggleGroup(
                    type = ToggleGroupType.Multiple,
                    variant = ToggleVariant.Outline,
                    size = ToggleSize.Sm
                ) {
                    ToggleGroupItem("bold") { BoldIcon() }
                    ToggleGroupItem("italic") { ItalicIcon() }
                    ToggleGroupItem("underline", enabled = false) {
                        Icon(Icons.Default.FormatUnderlined, "Underline", Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BoldIcon() = Icon(Icons.Default.FormatBold, "Bold", Modifier.size(16.dp))

@Composable
private fun ItalicIcon() = Icon(Icons.Default.FormatItalic, "Italic", Modifier.size(16.dp))
