package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Checkbox
import com.komoui.components.TriStateCheckbox
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout

@Composable
fun TriStateCheckboxPage() {
    Layout {
        Text(
            "Tri-state Checkbox",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A checkbox that can also show that only part of a group is checked.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Parent of a group") {
            val toppings = remember { listOf("Cheese", "Mushrooms", "Olives") }
            var selected by remember { mutableStateOf(setOf("Cheese")) }
            val state = when (selected.size) {
                0 -> ToggleableState.Off
                toppings.size -> ToggleableState.On
                else -> ToggleableState.Indeterminate
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TriStateCheckbox(
                        state = state,
                        onClick = {
                            selected = if (state == ToggleableState.On) emptySet() else toppings.toSet()
                        }
                    )
                    Text("All toppings")
                }
                toppings.forEach { topping ->
                    Row(
                        modifier = Modifier.padding(start = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = topping in selected,
                            onCheckedChange = { selected = if (it) selected + topping else selected - topping }
                        )
                        Text(topping)
                    }
                }
            }
        }

        ContentPageWithTitle("2. Disabled") {
            TriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {}, enabled = false)
        }
    }
}
