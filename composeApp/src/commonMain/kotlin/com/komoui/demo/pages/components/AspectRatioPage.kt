package com.komoui.demo.pages.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.AspectRatio
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.radius
import com.komoui.themes.styles

@Composable
fun AspectRatioPage() {
    Layout {
        Text(
            "Aspect Ratio",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Keeps its content at a fixed width-to-height ratio.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. 16:9") {
            AspectRatio(16f / 9f, Modifier.fillMaxWidth().clip(RoundedCornerShape(MaterialTheme.radius.lg))) {
                RatioLabel("16:9")
            }
        }

        ContentPageWithTitle("2. 1:1") {
            AspectRatio(1f, Modifier.width(160.dp).clip(RoundedCornerShape(MaterialTheme.radius.lg))) {
                RatioLabel("1:1")
            }
        }

        ContentPageWithTitle("3. 4:3") {
            AspectRatio(4f / 3f, Modifier.fillMaxWidth().clip(RoundedCornerShape(MaterialTheme.radius.lg))) {
                RatioLabel("4:3")
            }
        }
    }
}

@Composable
private fun RatioLabel(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.styles.muted),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = MaterialTheme.styles.mutedForeground,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
