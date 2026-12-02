package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import com.komoui.components.Field
import com.komoui.components.Input
import com.komoui.components.Select
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout

@Composable
fun FieldPage() {
    Layout {
        Text(
            "Field",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Wraps a form control with a label, a description and an error message.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Label and description") {
            var username by remember { mutableStateOf("") }
            Field(
                modifier = Modifier.width(280.dp),
                label = "Username",
                description = "This is your public display name.",
            ) {
                Input(value = username, onValueChange = { username = it }, placeholder = "komoui")
            }
        }

        ContentPageWithTitle("2. Required with error") {
            var email by remember { mutableStateOf("") }
            Field(
                modifier = Modifier.width(280.dp),
                label = "Email",
                description = "We will never share your email.",
                error = "Enter a valid email address.",
                required = true,
            ) {
                Input(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "you@example.com",
                    isError = true,
                )
            }
        }

        val fruits = remember { listOf("Apple", "Banana", "Cherry", "Date", "Elderberry") }

        ContentPageWithTitle("3. Select with label and description") {
            var fruit by remember { mutableStateOf<String?>(null) }
            Field(
                modifier = Modifier.width(280.dp),
                label = "Favorite fruit",
                description = "Pick the one you like most.",
            ) {
                Select(
                    options = fruits,
                    selectedOption = fruit,
                    onOptionSelected = { fruit = it },
                    placeholder = "Select a fruit..."
                )
            }
        }

        ContentPageWithTitle("4. Select with error") {
            Field(
                modifier = Modifier.width(280.dp),
                label = "Favorite fruit",
                error = "Please select a fruit.",
                required = true,
            ) {
                Select(
                    options = fruits,
                    selectedOption = null,
                    onOptionSelected = {},
                    placeholder = "Select a fruit...",
                    isError = true,
                )
            }
        }

        ContentPageWithTitle("5. Disabled") {
            Field(
                modifier = Modifier.width(280.dp),
                label = "Favorite fruit",
                enabled = false,
            ) {
                Select(
                    options = fruits,
                    selectedOption = "Banana",
                    onOptionSelected = {},
                    enabled = false,
                )
            }
        }
    }
}
