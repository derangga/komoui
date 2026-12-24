package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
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
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.DateFormatter
import com.komoui.components.DatePicker
import com.komoui.components.DateRange
import com.komoui.components.DateRangePicker
import com.komoui.components.DateSelectionMode
import com.komoui.kmp.format
import com.komoui.themes.styles
import com.komoui.utils.now
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

@Composable
fun DatePickerPage() {
    Layout {
        Text(
            "Date Picker",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "A date picker component with range and presets.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Date picker without pre-filled") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var selectedDate1 by remember { mutableStateOf<LocalDate?>(null) }
                DatePicker(
                    selectedDate = selectedDate1,
                    onDateSelected = { selectedDate1 = it },
                    modifier = Modifier.width(280.dp),
                    placeholder = "Pick your birthday",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Pick date",
                            tint = MaterialTheme.styles.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                Text(
                    text = "Selected Date: ${selectedDate1?.format("MMM dd, yyyy") ?: "None"}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("2. Date picker with pre-filled") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var selectedDate2 by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
                DatePicker(
                    selectedDate = selectedDate2,
                    onDateSelected = { selectedDate2 = it },
                    modifier = Modifier.width(280.dp),
                    placeholder = "Select an event date",
                    dateSelectionMode = DateSelectionMode.FutureOrToday,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Pick date",
                            tint = MaterialTheme.styles.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                Text(
                    text = "Event Date: ${selectedDate2?.format("MMM dd, yyyy") ?: "None"}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("3. Date range picker without pre-filled") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var range1 by remember { mutableStateOf<DateRange?>(null) }
                DateRangePicker(
                    selectedRange = range1,
                    onRangeSelected = { range1 = it },
                    modifier = Modifier.width(280.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Pick date range",
                            tint = MaterialTheme.styles.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                Text(
                    text = "Selected Range: ${range1.label()}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("4. Date range picker with pre-filled, future or today") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var range2 by remember {
                    val today = LocalDate.now()
                    mutableStateOf<DateRange?>(DateRange(today, today.plus(6, DateTimeUnit.DAY)))
                }
                DateRangePicker(
                    selectedRange = range2,
                    onRangeSelected = { range2 = it },
                    modifier = Modifier.width(280.dp),
                    dateSelectionMode = DateSelectionMode.FutureOrToday,
                    supportingText = "Check-in and check-out",
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Pick date range",
                            tint = MaterialTheme.styles.mutedForeground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                Text(
                    text = "Booking: ${range2.label()}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        ContentPageWithTitle("5. Date range picker with presets and custom format") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                var range3 by remember { mutableStateOf<DateRange?>(null) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 30).forEach { days ->
                        Button(
                            onClick = {
                                val today = LocalDate.now()
                                range3 = DateRange(today.minus(days - 1, DateTimeUnit.DAY), today)
                            },
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Sm,
                        ) {
                            Text("Last $days days")
                        }
                    }
                }
                DateRangePicker(
                    selectedRange = range3,
                    onRangeSelected = { range3 = it },
                    modifier = Modifier.width(280.dp),
                    placeholder = "Select a report period",
                    dateTimeFormat = DateFormatter.ofPattern("dd/MM/yyyy"),
                    dateSelectionMode = DateSelectionMode.PastOrToday
                )

                Text(
                    text = "Report Period: ${range3.label()}",
                    color = MaterialTheme.styles.foreground,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

private fun DateRange?.label(): String =
    this?.let { "${it.start.format("MMM dd, yyyy")} - ${it.end.format("MMM dd, yyyy")}" } ?: "None"
