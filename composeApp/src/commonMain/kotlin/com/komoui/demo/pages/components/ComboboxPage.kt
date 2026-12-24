package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.ComboBox
import com.komoui.themes.styles
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import kotlinx.coroutines.delay

private data class ComboCountry(val code: String, val name: String)

private val comboCountries = listOf(
    ComboCountry("AU", "Australia"), ComboCountry("BR", "Brazil"), ComboCountry("ID", "Indonesia"),
    ComboCountry("JP", "Japan"), ComboCountry("MY", "Malaysia"), ComboCountry("SG", "Singapore")
)

@Composable
fun ComboBoxPage() {
    Layout {
        Text(
            "Combobox",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "Autocomplete input and command palette with a list of suggestions.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Basic usage combobox") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val programmingLanguages = remember {
                    listOf(
                        "JavaScript", "Python", "Java", "C#", "C++", "Ruby", "Swift",
                        "Go", "Kotlin", "PHP", "TypeScript", "Rust", "Dart", "Scala"
                    )
                }

                var selectedLanguage by remember { mutableStateOf<String?>(null) }

                ComboBox(
                    options = programmingLanguages,
                    selectedOption = selectedLanguage,
                    onOptionSelected = {
                        selectedLanguage = it
                    },
                    modifier = Modifier.width(280.dp),
                    placeholder = "Select a language..."
                )

                Text(
                    text = "Selected Language: ${selectedLanguage ?: "None"}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("2. Basic usage combobox") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var selectedFramework by remember { mutableStateOf<String?>("React") }
                val frameworks = remember {
                    listOf(
                        "React", "Angular", "Vue", "Svelte", "Next.js", "Nuxt.js",
                        "Gatsby", "Flutter", "React Native", "Spring Boot", "Django", "Flask"
                    )
                }

                ComboBox(
                    options = frameworks,
                    selectedOption = selectedFramework,
                    onOptionSelected = {
                        selectedFramework = it
                    },
                    modifier = Modifier.width(280.dp),
                    placeholder = "Select a framework..."
                )

                Text(
                    text = "Selected Framework: ${selectedFramework ?: "None"}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("3. Groups and disabled options") {
            var selected by remember { mutableStateOf<String?>(null) }
            ComboBox(
                options = listOf("Apple", "Banana", "Carrot", "Leek"),
                selectedOption = selected,
                onOptionSelected = { selected = it },
                modifier = Modifier.width(280.dp),
                optionEnabled = { it != "Banana" },
                optionGroup = { if (it == "Apple" || it == "Banana") "Fruits" else "Vegetables" }
            )
        }

        ContentPageWithTitle("4. Any type") {
            var selected by remember { mutableStateOf<ComboCountry?>(null) }
            ComboBox(
                options = comboCountries,
                selectedOption = selected,
                onOptionSelected = { selected = it },
                label = { "${it.name} (${it.code})" },
                modifier = Modifier.width(280.dp),
                placeholder = "Select a country..."
            )
        }

        ContentPageWithTitle("5. Async search") {
            var selected by remember { mutableStateOf<ComboCountry?>(null) }
            var query by remember { mutableStateOf("") }
            var results by remember { mutableStateOf(emptyList<ComboCountry>()) }
            var loading by remember { mutableStateOf(false) }

            LaunchedEffect(query) {
                loading = true
                delay(600) // Stands in for the debounce and the server request.
                results = comboCountries.filter { it.name.contains(query, ignoreCase = true) }
                loading = false
            }

            ComboBox(
                options = results,
                selectedOption = selected,
                onOptionSelected = { selected = it },
                label = { it.name },
                modifier = Modifier.width(280.dp),
                placeholder = "Search countries...",
                onQueryChange = { query = it },
                loading = loading
            )
        }
    }
}
