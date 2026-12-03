package com.komoui.demo.pages.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.ScrollArea
import com.komoui.components.ScrollAreaOrientation
import com.komoui.components.Separator
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.radius
import com.komoui.themes.styles

@Composable
fun ScrollAreaPage() {
    Layout {
        Text(
            "Scroll Area",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A scrollable container with a thin, themed scrollbar thumb.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Vertical") {
            ScrollArea(
                modifier = Modifier
                    .height(200.dp)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.styles.border, RoundedCornerShape(MaterialTheme.radius.md))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tags",
                        color = MaterialTheme.styles.foreground,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    (1..50).forEach { i ->
                        Text(
                            text = "v1.2.0-beta.$i",
                            color = MaterialTheme.styles.foreground,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Separator(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }

        ContentPageWithTitle("2. Horizontal") {
            ScrollArea(
                modifier = Modifier.fillMaxWidth(),
                orientation = ScrollAreaOrientation.Horizontal
            ) {
                Row(
                    modifier = Modifier.padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    (1..10).forEach { i ->
                        Box(
                            modifier = Modifier
                                .size(width = 120.dp, height = 150.dp)
                                .border(1.dp, MaterialTheme.styles.border, RoundedCornerShape(MaterialTheme.radius.md)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Card $i",
                                color = MaterialTheme.styles.foreground,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
