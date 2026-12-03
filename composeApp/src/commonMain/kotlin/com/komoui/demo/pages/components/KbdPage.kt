package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Button
import com.komoui.components.ButtonVariant
import com.komoui.components.Kbd
import com.komoui.components.KbdGroup
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.komoTypography
import com.komoui.themes.styles

@Composable
fun KbdPage() {
    Layout {
        Text(
            "Kbd",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A small keyboard-key chip for shortcut hints.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Single keys") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Kbd("⌘")
                Kbd("K")
                Kbd("Esc")
                Kbd("Enter")
            }
        }

        ContentPageWithTitle("2. Group") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KbdGroup {
                    Kbd("⌘")
                    Kbd("K")
                }
                KbdGroup {
                    Kbd("Ctrl")
                    Text(
                        "+",
                        color = MaterialTheme.styles.mutedForeground,
                        style = MaterialTheme.komoTypography.labelMedium
                    )
                    Kbd("Shift")
                    Text(
                        "+",
                        color = MaterialTheme.styles.mutedForeground,
                        style = MaterialTheme.komoTypography.labelMedium
                    )
                    Kbd("P")
                }
            }
        }

        ContentPageWithTitle("3. Inline in a sentence") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Press",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodySmall
                )
                KbdGroup {
                    Kbd("⌘")
                    Kbd("K")
                }
                Text(
                    text = "to open the command menu.",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        ContentPageWithTitle("4. Inside a button") {
            Button(onClick = { }, variant = ButtonVariant.Outline) {
                Text("Search")
                Spacer(modifier = Modifier.width(8.dp))
                Kbd("⌘K")
            }
        }
    }
}
