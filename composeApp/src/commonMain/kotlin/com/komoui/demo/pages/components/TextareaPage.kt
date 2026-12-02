package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import com.komoui.components.Textarea
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun TextareaPage() {
    Layout {
        Text(
            "Textarea",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Displays a multi-line text input field.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Basic usage") {
            var message by remember { mutableStateOf("") }
            Textarea(
                value = message,
                onValueChange = { message = it },
                placeholder = "Type your message here."
            )
        }

        ContentPageWithTitle("2. Textarea with error and supporting text") {
            var bio by remember { mutableStateOf("Too short") }
            Textarea(
                value = bio,
                onValueChange = { bio = it },
                isError = true,
                supportingText = { Text("Bio must be at least 20 characters.", color = MaterialTheme.styles.destructive) }
            )
        }

        ContentPageWithTitle("3. Disabled textarea") {
            var disabledText by remember { mutableStateOf("This textarea is disabled.") }
            Textarea(
                value = disabledText,
                onValueChange = { disabledText = it },
                enabled = false
            )
        }

        ContentPageWithTitle("4. Textarea with max lines") {
            var notes by remember { mutableStateOf("") }
            Textarea(
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Grows up to 5 lines, then scrolls.",
                minLines = 2,
                maxLines = 5,
                supportingText = { Text("Press Enter to add new lines.") }
            )
        }
    }
}
