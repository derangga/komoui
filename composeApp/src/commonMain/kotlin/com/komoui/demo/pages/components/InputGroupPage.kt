package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.komoui.components.InputGroup
import com.komoui.components.InputGroupButton
import com.komoui.components.InputGroupText
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun InputGroupPage() {
    Layout {
        Text(
            "Input Group",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "An input with icons, text or buttons at its start and end, inside one border.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Leading icon") {
            var query by remember { mutableStateOf("") }
            InputGroup(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search...",
                leading = { Icon(Icons.Default.Search, contentDescription = "Search") }
            )
        }

        ContentPageWithTitle("2. Text prefix and suffix") {
            var domain by remember { mutableStateOf("") }
            InputGroup(
                value = domain,
                onValueChange = { domain = it },
                placeholder = "example",
                leading = { InputGroupText("https://") },
                trailing = { InputGroupText(".com") }
            )
        }

        ContentPageWithTitle("3. Amount") {
            var amount by remember { mutableStateOf("") }
            InputGroup(
                value = amount,
                onValueChange = { amount = it },
                placeholder = "0.00",
                leading = { InputGroupText("$") },
                trailing = { InputGroupText("USD") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        ContentPageWithTitle("4. Trailing button") {
            var link by remember { mutableStateOf("https://komoui.dev") }
            InputGroup(
                value = link,
                onValueChange = { link = it },
                placeholder = "Link",
                trailing = {
                    if (link.isNotEmpty()) {
                        InputGroupButton(onClick = { link = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                    InputGroupButton(onClick = { println("Copied: $link") }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                    }
                }
            )
        }

        ContentPageWithTitle("5. Disabled") {
            var text by remember { mutableStateOf("komoui") }
            InputGroup(
                value = text,
                onValueChange = { text = it },
                enabled = false,
                leading = { InputGroupText("https://") },
                trailing = {
                    InputGroupButton(onClick = {}) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                    }
                }
            )
        }

        ContentPageWithTitle("6. Error") {
            var text by remember { mutableStateOf("not a url") }
            InputGroup(
                value = text,
                onValueChange = { text = it },
                isError = true,
                leading = { InputGroupText("https://") },
                trailing = { InputGroupText(".com") },
                supportingText = { Text("Enter a valid domain", color = MaterialTheme.styles.destructive) }
            )
        }
    }
}
