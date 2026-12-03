package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Button
import com.komoui.components.ButtonGroup
import com.komoui.components.ButtonGroupOrientation
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout

@Composable
fun ButtonGroupPage() {
    Layout {
        Text(
            "Button Group",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Horizontal Outline") {
            ButtonGroup {
                item { Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Archive") } }
                item { Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Report") } }
                item { Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Snooze") } }
            }
        }

        ContentPageWithTitle("2. Vertical") {
            ButtonGroup(
                modifier = Modifier.width(IntrinsicSize.Max),
                orientation = ButtonGroupOrientation.Vertical
            ) {
                item { Button(onClick = { }, variant = ButtonVariant.Outline, fullWidth = true) { Text("Top") } }
                item { Button(onClick = { }, variant = ButtonVariant.Outline, fullWidth = true) { Text("Middle") } }
                item { Button(onClick = { }, variant = ButtonVariant.Outline, fullWidth = true) { Text("Bottom") } }
            }
        }

        ContentPageWithTitle("3. With Icon Button") {
            ButtonGroup {
                item { Button(onClick = { }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Follow") } }
                item {
                    IconButton(onClick = { }, variant = ButtonVariant.Outline) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            }
        }

        ContentPageWithTitle("4. Mixed Variants") {
            ButtonGroup {
                item { Button(onClick = { }) { Text("Default") } }
                item { Button(onClick = { }, variant = ButtonVariant.Secondary) { Text("Secondary") } }
                item { Button(onClick = { }, variant = ButtonVariant.Destructive) { Text("Delete") } }
            }
        }
    }
}
