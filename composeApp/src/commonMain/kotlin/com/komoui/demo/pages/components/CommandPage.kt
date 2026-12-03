package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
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
import com.komoui.components.Command
import com.komoui.components.CommandDialog
import com.komoui.components.CommandGroup
import com.komoui.components.CommandItem
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun CommandPage() {
    var lastSelected by remember { mutableStateOf("none") }
    var showDialog by remember { mutableStateOf(false) }

    val groups = listOf(
        CommandGroup(
            heading = "Suggestions",
            items = listOf(
                CommandItem("Calendar", { lastSelected = "Calendar" }, Icons.Default.CalendarMonth, "Ctrl+C"),
                CommandItem("Send email", { lastSelected = "Send email" }, Icons.Default.Email, keywords = listOf("mail", "message")),
            )
        ),
        CommandGroup(
            heading = "Settings",
            items = listOf(
                CommandItem("Profile", { lastSelected = "Profile" }, Icons.Default.Person, "Ctrl+P"),
                CommandItem("Settings", { lastSelected = "Settings" }, Icons.Default.Settings, "Ctrl+S"),
                CommandItem("Billing (disabled)", { lastSelected = "Billing" }, enabled = false),
            )
        ),
    )

    Layout {
        Text(
            "Command",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A searchable list of grouped commands with an empty state.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Inline") {
            Command(groups = groups)
            Text(
                text = "Selected: $lastSelected",
                color = MaterialTheme.styles.foreground,
                style = MaterialTheme.typography.bodySmall
            )
        }

        ContentPageWithTitle("2. In a dialog") {
            Button(onClick = { showDialog = true }) { Text("Open command palette") }
            CommandDialog(
                open = showDialog,
                onDismissRequest = { showDialog = false },
                groups = groups,
            )
        }
    }
}
