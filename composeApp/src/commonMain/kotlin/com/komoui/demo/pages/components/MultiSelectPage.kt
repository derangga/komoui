package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.komoui.components.MultiSelect
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout

@Composable
fun MultiSelectPage() {
    Layout {
        Text(
            "Multi Select",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Picks any number of options from a list.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        val languages = remember { listOf("C", "Dart", "Go", "Java", "Kotlin", "Python", "Rust", "Swift") }

        ContentPageWithTitle("1. Basic usage") {
            var selected by remember { mutableStateOf(setOf<String>()) }
            MultiSelect(
                options = languages,
                selectedOptions = selected,
                onSelectionChange = { selected = it },
                label = { it },
                modifier = Modifier.width(280.dp),
                placeholder = "Select languages..."
            )
        }

        ContentPageWithTitle("2. Searchable, with groups and a disabled option") {
            var selected by remember { mutableStateOf(setOf("Kotlin")) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MultiSelect(
                    options = languages,
                    selectedOptions = selected,
                    onSelectionChange = { selected = it },
                    label = { it },
                    modifier = Modifier.width(280.dp),
                    searchable = true,
                    optionEnabled = { it != "C" },
                    optionGroup = { if (it in setOf("Dart", "Kotlin", "Swift")) "Mobile" else "General" }
                )
                Text("${selected.size} selected")
            }
        }
    }
}
