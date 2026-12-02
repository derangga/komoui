package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Separator
import com.komoui.components.SeparatorOrientation
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun SeparatorPage() {
    Layout {
        Text(
            "Separator",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Visually or semantically separates content.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Horizontal separator") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "KomoUI",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium)
                    )
                    Text("An open-source UI component library.", style = MaterialTheme.typography.bodyMedium)
                }
                Separator()
                Text("Built with Compose Multiplatform.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        ContentPageWithTitle("2. Vertical separator") {
            Row(
                modifier = Modifier.height(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Blog", style = MaterialTheme.typography.bodyMedium)
                Separator(orientation = SeparatorOrientation.Vertical)
                Text("Docs", style = MaterialTheme.typography.bodyMedium)
                Separator(orientation = SeparatorOrientation.Vertical)
                Text("Source", style = MaterialTheme.typography.bodyMedium)
            }
        }

        ContentPageWithTitle("3. Custom color and thickness") {
            Separator(color = MaterialTheme.styles.primary, thickness = 4.dp)
        }
    }
}
