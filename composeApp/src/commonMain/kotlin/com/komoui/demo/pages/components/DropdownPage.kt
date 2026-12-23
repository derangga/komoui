package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.komoui.components.DropdownMenu
import com.komoui.components.DropdownMenuCheckboxItem
import com.komoui.components.DropdownMenuItem
import com.komoui.components.DropdownMenuLabel
import com.komoui.components.DropdownMenuRadioItem
import com.komoui.components.DropdownMenuSeparator
import com.komoui.components.DropdownMenuShortcut
import com.komoui.components.DropdownMenuSub
import com.komoui.demo.components.Layout

@Composable
fun DropDownPage() {
    Layout {
        var showDropdown by remember { mutableStateOf(false) }
        var showStatusBar by remember { mutableStateOf(true) }
        var panelSide by remember { mutableStateOf("Left") }

        Text(
            "Dropdown",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DropdownMenu(
                expanded = showDropdown,
                onDismissRequest = { showDropdown = false },
                trigger = {
                    Button(onClick = { showDropdown = !showDropdown }) {
                        Text("Open Menu")
                    }
                }
            ) {
                DropdownMenuLabel("My account")
                DropdownMenuItem(onClick = { showDropdown = false /* Handle New Team */ }) {
                    Text("New Team")
                    DropdownMenuShortcut("⌘T")
                }
                DropdownMenuItem(onClick = { showDropdown = false /* Handle Settings */ }) {
                    Text("Settings")
                }
                DropdownMenuItem(onClick = { showDropdown = false /* Handle Keyboard shortcuts */ }) {
                    Text("Keyboard shortcuts")
                }
                DropdownMenuSeparator()
                DropdownMenuCheckboxItem(checked = showStatusBar, onCheckedChange = { showStatusBar = it }) {
                    Text("Status bar")
                }
                DropdownMenuSeparator()
                listOf("Left", "Right").forEach {
                    DropdownMenuRadioItem(selected = panelSide == it, onClick = { panelSide = it }) {
                        Text("Panel $it")
                    }
                }
                DropdownMenuSeparator()
                DropdownMenuSub("Invite users") {
                    DropdownMenuItem(onClick = { showDropdown = false }) { Text("Email") }
                    DropdownMenuItem(onClick = { showDropdown = false }) { Text("Message") }
                }
                DropdownMenuItem(onClick = { showDropdown = false /* Handle GitHub */ }) {
                    Text("GitHub")
                }
                DropdownMenuItem(onClick = { showDropdown = false /* Handle Support */ }) {
                    Text("Support")
                }
                DropdownMenuItem(onClick = { showDropdown = false /* Handle API */ }, enabled = false) {
                    Text("API (Disabled)")
                }
                DropdownMenuSeparator()
                DropdownMenuItem(onClick = { showDropdown = false /* Handle Log out */ }) {
                    Text("Log out")
                }
            }
        }
    }
}