package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.komoui.components.Pagination
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun PaginationPage() {
    var controlledPage by remember { mutableStateOf(3) }
    Layout {
        Text(
            "Pagination",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Page navigation with previous/next buttons, page numbers and ellipsis.",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Uncontrolled") {
            Pagination(pageCount = 5)
        }

        ContentPageWithTitle("2. Controlled") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pagination(
                    pageCount = 8,
                    page = controlledPage,
                    onPageChange = { controlledPage = it }
                )
                Text(
                    text = "Page $controlledPage of 8",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("3. Many pages (ellipsis)") {
            Pagination(pageCount = 20, initialPage = 10)
        }
    }
}
