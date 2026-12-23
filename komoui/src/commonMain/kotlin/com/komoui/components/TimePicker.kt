package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.KomoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.komoStrings
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.komoClickable
import kotlinx.datetime.LocalTime

/**
 * Time selection field that shares its trigger, popup, error state and colors with [DatePicker].
 * The popup has an hour column, a minute column and, when [is24Hour] is false, an AM/PM column.
 * [onTimeSelected] fires on every tap, so the popup stays open until the user clicks outside it.
 * A column that has not been tapped yet keeps the value of [selectedTime], or hour 0 / minute 0
 * (12 AM) when nothing is selected.
 *
 * @param onTimeSelected Called with the new time after any hour, minute or period tap.
 * @param selectedTime The current value, or null to show [placeholder].
 * @param is24Hour Show `HH:mm` and no period column when true, `h:mm AM/PM` when false.
 * @param minuteStep Spacing of the minute column, a divisor of 60 such as 1, 5, 15 or 30.
 * @param fieldColors Colors of the trigger field, shared with [DatePicker].
 */
@Composable
fun TimePicker(
    onTimeSelected: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    selectedTime: LocalTime? = null,
    is24Hour: Boolean = false,
    minuteStep: Int = 1,
    placeholder: String = MaterialTheme.komoStrings.timePlaceholder,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    fieldColors: FieldColors = KomoFieldDefaults.colors(),
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    require(minuteStep in 1..60 && 60 % minuteStep == 0) { "minuteStep must divide 60, was $minuteStep" }

    val strings = MaterialTheme.komoStrings

    DatePickerScaffold(
        modifier = modifier,
        displayText = selectedTime?.let { formatTime(it, is24Hour, strings) },
        hasValue = selectedTime != null,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        colors = fieldColors,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    ) { _ ->
        val current = selectedTime ?: LocalTime(0, 0)
        val hours = if (is24Hour) (0..23).toList() else listOf(12) + (1..11)
        val minutes = (0 until 60 step minuteStep).toList()
        Row(
            modifier = Modifier
                // The popup is the page's color, so the edge has to be drawn. Calendar draws its own.
                .border(1.dp, MaterialTheme.styles.border, RoundedCornerShape(MaterialTheme.radius.md))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TimeColumn(
                values = hours,
                selected = if (is24Hour) current.hour else hourTo12(current.hour),
                label = { it.toString().padStart(2, '0') },
                onSelect = { onTimeSelected(timeFor(it, current.minute, current.hour >= 12, is24Hour)) }
            )
            TimeColumn(
                values = minutes,
                selected = current.minute,
                label = { it.toString().padStart(2, '0') },
                onSelect = { onTimeSelected(LocalTime(current.hour, it)) }
            )
            if (!is24Hour) {
                TimeColumn(
                    values = listOf(false, true),
                    selected = current.hour >= 12,
                    label = { if (it) strings.pm else strings.am },
                    onSelect = { onTimeSelected(timeFor(hourTo12(current.hour), current.minute, it, false)) }
                )
            }
        }
    }
}

@Composable
private fun <T> TimeColumn(
    values: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    // Open with the selection in view. Later taps are already on screen.
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initialListIndex(values, selected))
    LazyColumn(
        state = state,
        modifier = Modifier.width(56.dp).height(200.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(values) { value ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(radius.md))
                    .background(if (isSelected) themeColors.primary else Color.Transparent)
                    .komoClickable(
                        onClick = { onSelect(value) },
                        role = Role.RadioButton,
                        shape = RoundedCornerShape(radius.md),
                        stateDescription = if (isSelected) MaterialTheme.komoStrings.selected else null,
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(value),
                    color = if (isSelected) themeColors.primaryForeground else themeColors.popoverForeground,
                    style = MaterialTheme.komoTypography.body,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** 0..23 to the 12-hour clock face: 0 and 12 show as 12. */
internal fun hourTo12(hour: Int): Int = if (hour % 12 == 0) 12 else hour % 12

/** Builds a time from what the popup shows. In 12-hour mode [hour] is 1..12 and [pm] picks the half of the day. */
internal fun timeFor(hour: Int, minute: Int, pm: Boolean, is24Hour: Boolean): LocalTime =
    LocalTime(if (is24Hour) hour else hour % 12 + if (pm) 12 else 0, minute)

internal fun formatTime(time: LocalTime, is24Hour: Boolean, strings: KomoStrings = KomoStrings()): String {
    val mm = time.minute.toString().padStart(2, '0')
    return if (is24Hour) {
        "${time.hour.toString().padStart(2, '0')}:$mm"
    } else {
        "${hourTo12(time.hour)}:$mm ${if (time.hour >= 12) strings.pm else strings.am}"
    }
}
