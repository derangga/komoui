package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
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
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.Tooltip
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout

@Composable
fun TooltipPage() {
    Layout {
        Text(
            "Tooltip",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A popup that displays information related to an element on hover or long-press.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Text tooltip") {
            Tooltip(text = "Add to library") {
                Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Hover me") }
            }
        }

        ContentPageWithTitle("2. Icon button tooltip") {
            var likes by remember { mutableStateOf(0) }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tooltip(text = "Like") {
                    Button(
                        onClick = { likes++ },
                        size = ButtonSize.Icon,
                        variant = ButtonVariant.Outline
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = "Like")
                    }
                }
                Text("Clicked $likes times")
            }
        }

        ContentPageWithTitle("3. Slot tooltip with rich content") {
            Tooltip(
                tooltip = {
                    Column {
                        Text("Keyboard shortcut", fontWeight = FontWeight.Medium)
                        Text("Press Ctrl + K to open search")
                    }
                }
            ) {
                Button(onClick = { }, variant = ButtonVariant.Secondary) { Text("Search") }
            }
        }

        ContentPageWithTitle("4. Disabled tooltip") {
            Tooltip(text = "You will never see this", enabled = false) {
                Button(onClick = { }, variant = ButtonVariant.Outline) { Text("No tooltip") }
            }
        }
    }
}
