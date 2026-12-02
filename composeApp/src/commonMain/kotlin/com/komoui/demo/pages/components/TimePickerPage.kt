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
import com.komoui.components.TimePicker
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles
import kotlinx.datetime.LocalTime

@Composable
fun TimePickerPage() {
    Layout {
        Text(
            "Time Picker",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A time picker that shares its field and popup with the date picker.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. 12-hour, no initial value") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                var time by remember { mutableStateOf<LocalTime?>(null) }
                TimePicker(
                    selectedTime = time,
                    onTimeSelected = { time = it },
                    modifier = Modifier.width(280.dp),
                )
                Text(
                    text = "Selected: ${time ?: "None"}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("2. 24-hour, 15 minute step") {
            var time by remember { mutableStateOf<LocalTime?>(LocalTime(14, 30)) }
            TimePicker(
                selectedTime = time,
                onTimeSelected = { time = it },
                is24Hour = true,
                minuteStep = 15,
                modifier = Modifier.width(280.dp),
            )
        }

        ContentPageWithTitle("3. Error and disabled") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TimePicker(
                    selectedTime = null,
                    onTimeSelected = {},
                    isError = true,
                    supportingText = "Pick a start time",
                    modifier = Modifier.width(280.dp),
                )
                TimePicker(
                    selectedTime = LocalTime(9, 0),
                    onTimeSelected = {},
                    enabled = false,
                    modifier = Modifier.width(280.dp),
                )
            }
        }
    }
}
