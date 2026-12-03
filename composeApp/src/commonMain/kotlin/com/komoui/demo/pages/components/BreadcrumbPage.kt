package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.komoui.components.Breadcrumb
import com.komoui.components.BreadcrumbItem
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun BreadcrumbPage() {
    var visited by remember { mutableStateOf("none") }
    val trail = listOf("Home", "Docs", "Components", "Navigation", "Breadcrumb").map { label ->
        BreadcrumbItem(label) { visited = label }
    }

    Layout {
        Text(
            "Breadcrumb",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Shows the path to the current page, with links back up the hierarchy.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Basic") {
            Breadcrumb(items = trail.take(3))
        }

        ContentPageWithTitle("2. Custom separator") {
            Breadcrumb(
                items = trail.take(3),
                separator = { Text("/", style = MaterialTheme.typography.bodyMedium) }
            )
        }

        ContentPageWithTitle("3. Collapsed with ellipsis") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Breadcrumb(items = trail, maxVisibleItems = 4)
                Text(
                    text = "Last visited: $visited",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
