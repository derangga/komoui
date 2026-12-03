package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Button
import com.komoui.components.ButtonVariant
import com.komoui.components.DrawerAction
import com.komoui.components.DrawerCancel
import com.komoui.components.DrawerDescription
import com.komoui.components.DrawerTitle
import com.komoui.components.Sheet
import com.komoui.components.SheetSide
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SheetPage() {
    Layout {
        Text(
            "Sheet",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A panel that slides in from the top, right, bottom or left edge of the screen over a scrim.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        var openSide by remember { mutableStateOf<SheetSide?>(null) }
        var withFooter by remember { mutableStateOf(false) }

        ContentPageWithTitle("1. Sides") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SheetSide.entries.forEach { side ->
                    Button(variant = ButtonVariant.Outline, onClick = {
                        withFooter = false
                        openSide = side
                    }) { Text(side.name) }
                }
            }
        }

        ContentPageWithTitle("2. With footer") {
            Button(onClick = {
                withFooter = true
                openSide = SheetSide.Right
            }) { Text("Edit profile") }
        }

        // Keep the last side so the sheet can play its exit animation after openSide is cleared.
        var lastSide by remember { mutableStateOf(SheetSide.Right) }
        openSide?.let { lastSide = it }

        Sheet(
            open = openSide != null,
            onDismissRequest = { openSide = null },
            side = lastSide,
            title = { DrawerTitle { Text(if (withFooter) "Edit profile" else "Sheet from ${lastSide.name.lowercase()}") } },
            description = {
                DrawerDescription {
                    Text("Make changes to your profile here. Click save when you're done.")
                }
            },
            footer = if (withFooter) {
                {
                    DrawerCancel(onClick = { openSide = null }) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    DrawerAction(onClick = { openSide = null }) { Text("Save changes") }
                }
            } else null
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "This is the main content area of the sheet.",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap the scrim, press back or use the close button to dismiss.",
                    color = MaterialTheme.styles.mutedForeground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
