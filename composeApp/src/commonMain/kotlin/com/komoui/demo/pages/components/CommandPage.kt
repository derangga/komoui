package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import com.komoui.components.Command
import com.komoui.components.CommandDialog
import com.komoui.components.CommandItem
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun CommandPage() {
    var picked by remember { mutableStateOf("None") }
    val items = remember {
        fun item(label: String) = CommandItem(label = label, onSelect = { picked = label })
        listOf(
            item("Calendar").copy(icon = Icons.Default.DateRange, group = "Suggestions"),
            item("Search emoji").copy(icon = Icons.Default.Search, group = "Suggestions", keywords = listOf("smiley")),
            item("Calculator").copy(group = "Suggestions", enabled = false),
            item("Profile").copy(icon = Icons.Default.Person, shortcut = "⌘P", group = "Settings"),
            item("Preferences").copy(icon = Icons.Default.Settings, shortcut = "⌘S", group = "Settings"),
        )
    }

    Layout {
        Text(
            "Command",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A searchable list of actions.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Inline") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Command(items = items, modifier = Modifier.width(320.dp))

                Text(
                    text = "Selected: $picked",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("2. Dialog") {
            var open by remember { mutableStateOf(false) }
            Button(variant = ButtonVariant.Outline, onClick = { open = true }) {
                Text("Open command palette")
            }
            CommandDialog(open = open, onDismissRequest = { open = false }, items = items)
        }
    }
}
