# Dates and times

These components use `kotlinx.datetime.LocalDate` and `LocalTime`. KomoUI 0.5.0 brings `kotlinx-datetime` with it. On 0.4.1, add it to your module (see [setup.md](setup.md)). All of them are controlled: hold the value in your state and pass it back.

## Date Picker

```kotlin
import com.komoui.components.DateFormatter
import com.komoui.components.DatePicker
import com.komoui.components.DateRange
import com.komoui.components.DateRangePicker
import kotlinx.datetime.LocalDate

@Composable
fun DatePickerExample() {
    var date by remember { mutableStateOf<LocalDate?>(null) }
    var range by remember { mutableStateOf<DateRange?>(null) }

    DatePicker(
        selectedDate = date,
        onDateSelected = { date = it },
        dateTimeFormat = DateFormatter.ofPattern("dd MMM yyyy"),
    )
    DateRangePicker(selectedRange = range, onRangeSelected = { range = it })
}
```

## Calendar

```kotlin
import com.komoui.components.Calendar
import com.komoui.components.CalendarSelectionMode

@Composable
fun CalendarExample() {
    var day by remember { mutableStateOf<LocalDate?>(null) }
    var span by remember { mutableStateOf<DateRange?>(null) }

    Calendar(selectedDate = day, onDateSelected = { day = it })
    Calendar(selectionMode = CalendarSelectionMode.Range(selectedRange = span, onRangeSelected = { span = it }))
}
```

Weeks start on Sunday. From 0.6.0, pass `firstDayOfWeek = DayOfWeek.MONDAY` (from `kotlinx.datetime`) to `Calendar`, `DatePicker` or `DateRangePicker` to change that.

From 0.6.0, a range `Calendar` and `DateRangePicker` show two months when they have at least 536 dp of width, and one month otherwise. `month` is then the first of the two. To keep a `Calendar` at one month, pass `Modifier.widthIn(max = 300.dp)`. Do not put a range `Calendar` in a parent that uses `IntrinsicSize`, such as `DropdownMenu`: it crashes.

For `initialMonth` and `month`, import `com.komoui.components.YearMonth`. `kotlinx.datetime.YearMonth` is a different type.

## Time Picker

Not in 0.4.1.

```kotlin
import com.komoui.components.TimePicker
import kotlinx.datetime.LocalTime

@Composable
fun TimePickerExample() {
    var time by remember { mutableStateOf<LocalTime?>(null) }

    TimePicker(selectedTime = time, onTimeSelected = { time = it }, is24Hour = true, minuteStep = 15)
}
```

`onTimeSelected` fires on each tap inside the popup. `minuteStep` must divide 60, or the call throws.

## Formatting

`DateFormatter` supports `y`, `M` and `d` tokens and always writes English month names. For your own text in the device locale, import `com.komoui.kmp.format` and call `date.format(pattern)`. On web it supports only the `y`, `M`, `d`, `H`, `h`, `m`, `s` and `a` tokens, in English.
