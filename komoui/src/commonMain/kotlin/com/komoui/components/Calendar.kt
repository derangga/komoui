package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.komoui.themes.KomoStyles
import com.komoui.themes.radius
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.animatedBackground
import com.komoui.utils.komoSelectable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class DateSelectionMode {
    /** Allows selection of all dates. */
    All,
    /** Allows selection of today's date and past dates. */
    PastOrToday,
    /** Allows selection of today's date and future dates. */
    FutureOrToday
}

/**
 * Represents a date range with a start and end date.
 */
data class DateRange(val start: LocalDate, val end: LocalDate)

/**
 * Defines the selection mode for the Calendar component.
 */
sealed interface CalendarSelectionMode {
    /**
     * Single date selection mode.
     *
     * @param selectedDate The currently selected date, or null if none.
     * @param onDateSelected Callback invoked when a date is selected.
     */
    data class Single(
        val selectedDate: LocalDate? = null,
        val onDateSelected: (LocalDate) -> Unit
    ) : CalendarSelectionMode

    /**
     * Range date selection mode. First click sets start, second click sets end.
     * Clicking after a complete range resets and starts a new selection.
     *
     * @param selectedRange The currently selected date range, or null if none.
     * @param onRangeSelected Callback invoked when a complete range is selected.
     */
    data class Range(
        val selectedRange: DateRange? = null,
        val onRangeSelected: (DateRange) -> Unit
    ) : CalendarSelectionMode
}

/**
 * Helper data class to represent a year-month pair for calendar navigation.
 */
data class YearMonth(val year: Int, val month: Month) {
    fun atDay(day: Int): LocalDate {
        return LocalDate(year, month, day)
    }

    fun minusMonths(months: Long): YearMonth {
        var newYear = year
        var newMonth = month.ordinal + 1 // Month is 1-based
        newMonth -= months.toInt()
        while (newMonth <= 0) {
            newMonth += 12
            newYear--
        }
        return YearMonth(newYear, Month(newMonth))
    }

    fun plusMonths(months: Long): YearMonth {
        var newYear = year
        var newMonth = month.ordinal + 1 // Month is 1-based
        newMonth += months.toInt()
        while (newMonth > 12) {
            newMonth -= 12
            newYear++
        }
        return YearMonth(newYear, Month(newMonth))
    }

    fun lengthOfMonth(): Int {
        return month.length(isLeapYear(year))
    }

    fun withMonth(monthValue: Int): YearMonth {
        return YearMonth(year, Month(monthValue))
    }

    fun withYear(newYear: Int): YearMonth {
        return YearMonth(newYear, month)
    }

    companion object {
        @OptIn(ExperimentalTime::class)
        fun now(): YearMonth {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            return YearMonth(today.year, today.month)
        }

        fun from(date: LocalDate): YearMonth {
            return YearMonth(date.year, date.month)
        }
    }
}

// Helper function to check if a year is a leap year
internal fun isLeapYear(year: Int): Boolean {
    return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
}

// Helper function to get month length
internal fun Month.length(isLeapYear: Boolean): Int {
    return when (this) {
        Month.FEBRUARY -> if (isLeapYear) 29 else 28
        Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
        else -> 31
    }
}

/** Column of this day in a week that starts on [firstDayOfWeek] (0..6). */
internal fun DayOfWeek.indexInWeek(firstDayOfWeek: DayOfWeek): Int = (ordinal - firstDayOfWeek.ordinal + 7) % 7

/** Number of grid cells for a month: leading blanks plus days, rounded up to whole weeks. */
internal fun calendarCellCount(leadingEmptyDays: Int, daysInMonth: Int): Int =
    ((leadingEmptyDays + daysInMonth + 6) / 7) * 7

/** The dates shown for [month], padded to whole weeks with the neighbouring months' days. */
internal fun calendarGridDates(month: YearMonth, firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY): List<LocalDate> {
    val first = month.atDay(1)
    val leading = first.dayOfWeek.indexInWeek(firstDayOfWeek)
    return List(calendarCellCount(leading, month.lengthOfMonth())) {
        first.plus(it - leading, DateTimeUnit.DAY)
    }
}

/** Index a picker list opens at: [selected], or the top when it is not in [values]. */
internal fun <T> initialListIndex(values: List<T>, selected: T): Int =
    values.indexOf(selected).coerceAtLeast(0)

/** Whether [date] may be picked under [mode], given today's date. */
internal fun isDateSelectable(date: LocalDate, today: LocalDate, mode: DateSelectionMode): Boolean =
    when (mode) {
        DateSelectionMode.All -> true
        DateSelectionMode.PastOrToday -> date <= today
        DateSelectionMode.FutureOrToday -> date >= today
    }

/** In-progress range selection. [complete] is true once both ends are chosen. */
internal data class RangeSelectionState(
    val start: LocalDate? = null,
    val end: LocalDate? = null,
    val complete: Boolean = false,
)

/**
 * Next state after clicking [clicked]. The first click (or any click after a complete range)
 * starts a new range; the second click completes it, swapping the ends if it is earlier.
 */
internal fun RangeSelectionState.afterClick(clicked: LocalDate): RangeSelectionState =
    if (complete || start == null) {
        RangeSelectionState(clicked, clicked, false)
    } else if (clicked < start) {
        RangeSelectionState(clicked, start, true)
    } else {
        RangeSelectionState(start, clicked, true)
    }

/** Width a range calendar needs for two months: 2 x 7 cells of 36dp, the gap between them and the padding. */
internal val TwoMonthCalendarWidth = 536.dp

/** Whether [date] is a padding day in [gridMonth]'s grid that another of the [visibleMonths] already shows. */
internal fun isShownInOtherMonth(date: LocalDate, gridMonth: YearMonth, visibleMonths: List<YearMonth>): Boolean {
    val dateMonth = YearMonth.from(date)
    return dateMonth != gridMonth && dateMonth in visibleMonths
}

/** First of [monthCount] visible months after picking [date]: moves only as far as needed to show it. */
internal fun firstMonthShowing(date: LocalDate, firstMonth: YearMonth, monthCount: Int): YearMonth {
    val target = YearMonth.from(date)
    return when {
        date < firstMonth.atDay(1) -> target
        date >= firstMonth.plusMonths(monthCount.toLong()).atDay(1) -> target.minusMonths(monthCount - 1L)
        else -> firstMonth
    }
}

/** Which sides of a day's range band are rounded. */
internal data class RangeBandEnds(val roundStart: Boolean, val roundEnd: Boolean)

/**
 * The band behind [date] for the range [start]..[end], or null when it has none. [isRowStart] and
 * [isRowEnd] mark the first and last day shown in a week, where the band wraps.
 */
internal fun rangeBandEnds(
    date: LocalDate,
    start: LocalDate?,
    end: LocalDate?,
    isRowStart: Boolean,
    isRowEnd: Boolean,
): RangeBandEnds? =
    if (start == null || end == null || start == end || date < start || date > end) {
        null
    } else {
        RangeBandEnds(roundStart = date == start || isRowStart, roundEnd = date == end || isRowEnd)
    }

/**
 * A Jetpack Compose Calendar component for KomoUI.
 * Backward-compatible overload that wraps single date selection into [CalendarSelectionMode.Single].
 *
 * @param modifier The modifier to be applied to the calendar container.
 * @param selectedDate The currently selected date. Null if no date is selected.
 * @param onDateSelected Callback invoked when a date is selected.
 * @param initialMonth The month to display initially in uncontrolled mode. Defaults to current month.
 * @param month Controlled displayed month. Pass non-null (with [onMonthChange]) to drive navigation externally.
 * @param onMonthChange Called when the displayed month changes (via arrows, pickers, or cross-month day taps).
 * @param dateSelectionMode Defines which dates are clickable (All, PastOrToday, FutureOrToday).
 * @param colors [CalendarStyle] that will be used to resolve the colors used for this calendar in
 * @param firstDayOfWeek The day each week row starts on. Defaults to Sunday.
 */
@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    selectedDate: LocalDate? = null,
    onDateSelected: (LocalDate) -> Unit,
    initialMonth: YearMonth = YearMonth.now(),
    month: YearMonth? = null,
    onMonthChange: ((YearMonth) -> Unit)? = null,
    enabled: Boolean = true,
    dateSelectionMode: DateSelectionMode = DateSelectionMode.All,
    colors: CalendarStyle = CalendarDefaults.colors(),
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY
) {
    Calendar(
        modifier = modifier,
        selectionMode = CalendarSelectionMode.Single(
            selectedDate = selectedDate,
            onDateSelected = onDateSelected
        ),
        initialMonth = initialMonth,
        month = month,
        onMonthChange = onMonthChange,
        enabled = enabled,
        dateSelectionMode = dateSelectionMode,
        colors = colors,
        firstDayOfWeek = firstDayOfWeek
    )
}

/**
 * A Jetpack Compose Calendar component for KomoUI.
 * Supports single date selection and range date selection via [CalendarSelectionMode].
 *
 * In range mode the calendar shows two consecutive months when it is given at least 536dp of width,
 * and one month otherwise. [month], [initialMonth] and [onMonthChange] then refer to the first of the
 * two. To always show one month, pass `Modifier.widthIn(max = 300.dp)`. Range mode measures its
 * available width, so it cannot be placed in a parent that asks for intrinsic sizes.
 *
 * @param modifier The modifier to be applied to the calendar container.
 * @param selectionMode The selection mode (single or range).
 * @param initialMonth The month to display initially in uncontrolled mode. Defaults to current month.
 * @param month Controlled displayed month. Pass non-null (with [onMonthChange]) to drive navigation externally.
 * @param onMonthChange Called when the displayed month changes (via arrows, pickers, or cross-month day taps).
 * @param dateSelectionMode Defines which dates are clickable (All, PastOrToday, FutureOrToday).
 * @param colors [CalendarStyle] that will be used to resolve the colors used for this calendar in
 * @param firstDayOfWeek The day each week row starts on. Defaults to Sunday.
 */
@OptIn(ExperimentalTime::class)
@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    selectionMode: CalendarSelectionMode,
    initialMonth: YearMonth = YearMonth.now(),
    month: YearMonth? = null,
    onMonthChange: ((YearMonth) -> Unit)? = null,
    enabled: Boolean = true,
    dateSelectionMode: DateSelectionMode = DateSelectionMode.All,
    colors: CalendarStyle = CalendarDefaults.colors(),
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY
) {
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val strings = MaterialTheme.komoStrings
    // Controlled ([month] non-null) or uncontrolled (seeded by [initialMonth]) month navigation.
    var internalMonth by remember(initialMonth) { mutableStateOf(initialMonth) }
    val currentMonth = month ?: internalMonth
    val setMonth: (YearMonth) -> Unit = { next ->
        if (month == null) internalMonth = next
        onMonthChange?.invoke(next)
    }
    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }

    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    // Range selection internal state, seeded so the first frame already shows the range
    val initialRange = (selectionMode as? CalendarSelectionMode.Range)?.selectedRange
    var rangeStart by remember { mutableStateOf(initialRange?.start) }
    var rangeEnd by remember { mutableStateOf(initialRange?.end) }
    var rangeComplete by remember { mutableStateOf(initialRange != null) }

    // Sync internal range state with external selectedRange
    if (selectionMode is CalendarSelectionMode.Range) {
        LaunchedEffect(selectionMode.selectedRange) {
            if (selectionMode.selectedRange != null) {
                rangeStart = selectionMode.selectedRange.start
                rangeEnd = selectionMode.selectedRange.end
                rangeComplete = true
            } else {
                rangeStart = null
                rangeEnd = null
                rangeComplete = false
            }
        }
    }

    // One instance for the life of the calendar, so a selection does not stop day cells from skipping.
    val latestSelectionMode by rememberUpdatedState(selectionMode)
    val latestSetMonth by rememberUpdatedState(setMonth)
    val latestMonth by rememberUpdatedState(currentMonth)
    val onDayClick = remember<(LocalDate, Int) -> Unit> {
        { date, monthCount ->
            when (val mode = latestSelectionMode) {
                is CalendarSelectionMode.Single -> {
                    mode.onDateSelected(date)
                }
                is CalendarSelectionMode.Range -> {
                    val next = RangeSelectionState(rangeStart, rangeEnd, rangeComplete)
                        .afterClick(date)
                    rangeStart = next.start
                    rangeEnd = next.end
                    rangeComplete = next.complete
                    if (next.complete) {
                        mode.onRangeSelected(DateRange(next.start!!, next.end!!))
                    }
                }
            }
            // Navigate to the selected date's month if it is not visible
            val nextMonth = firstMonthShowing(date, latestMonth, monthCount)
            if (nextMonth != latestMonth) {
                latestSetMonth(nextMonth)
            }
        }
    }

    // Weekday names (e.g., "Sun", "Mon"), in column order
    val weekdays = remember(strings, firstDayOfWeek) {
        List(7) { strings.weekdayNamesShort[(firstDayOfWeek.ordinal + it) % 7] }
    }

    val previousButton = @Composable {
        IconButton(onClick = { setMonth(currentMonth.minusMonths(1)) }, enabled = enabled) {
            Icon(
                imageVector = KomoIcons.KeyboardArrowLeft,
                contentDescription = strings.previousMonth,
                tint = colors.leftIconTint
            )
        }
    }
    val nextButton = @Composable {
        IconButton(onClick = { setMonth(currentMonth.plusMonths(1)) }, enabled = enabled) {
            Icon(
                imageVector = KomoIcons.KeyboardArrowRight,
                contentDescription = strings.nextMonth,
                tint = colors.rightIconTint
            )
        }
    }

    val monthGrid = @Composable { gridMonth: YearMonth, visibleMonths: List<YearMonth>, weekSpacing: Dp ->
        val isRange = selectionMode is CalendarSelectionMode.Range
        CalendarMonthGrid(
            month = gridMonth,
            visibleMonths = visibleMonths,
            weekdays = weekdays,
            firstDayOfWeek = firstDayOfWeek,
            weekSpacing = weekSpacing,
            selectedDate = (selectionMode as? CalendarSelectionMode.Single)?.selectedDate,
            rangeStart = if (isRange) rangeStart else null,
            rangeEnd = if (isRange) rangeEnd else null,
            today = today,
            enabled = enabled,
            dateSelectionMode = dateSelectionMode,
            colors = colors,
            onDayClick = onDayClick,
        )
    }

    val singleMonth = @Composable { cardModifier: Modifier ->
        Column(
            modifier = cardModifier
                .widthIn(max = 300.dp)
                .fillMaxWidth()
                .border(1.dp, colors.border, RoundedCornerShape(radius.lg))
                .padding(8.dp)
        ) {
            // --- Header: Month, Year and Navigation Arrows ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                previousButton()

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Month Selector
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(radius.md))
                            .border(1.dp, colors.monthSelectorBorder, RoundedCornerShape(radius.md))
                            .clickable(enabled = enabled) { showMonthPicker = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.monthNamesShort[currentMonth.month.ordinal],
                                style = MaterialTheme.komoTypography.titleMedium,
                                color = colors.monthText
                            )
                            Icon(
                                imageVector = KomoIcons.KeyboardArrowDown,
                                contentDescription = strings.selectMonth,
                                tint = themeColors.foreground,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Year Selector
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(radius.md))
                            .border(1.dp, colors.yearSelectorBorder, RoundedCornerShape(radius.md))
                            .clickable(enabled = enabled) { showYearPicker = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentMonth.year.toString(),
                                style = MaterialTheme.komoTypography.titleMedium,
                                color = colors.yearText
                            )
                            Icon(
                                imageVector = KomoIcons.KeyboardArrowDown,
                                contentDescription = strings.selectYear,
                                tint = themeColors.foreground,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                nextButton()
            }

            Spacer(modifier = Modifier.height(16.dp))

            monthGrid(currentMonth, listOf(currentMonth), 0.dp)
        }
    }

    val twoMonths = @Composable {
        val visibleMonths = listOf(currentMonth, currentMonth.plusMonths(1))
        Row(
            modifier = Modifier
                .widthIn(max = TwoMonthCalendarWidth)
                .fillMaxWidth()
                .border(1.dp, colors.border, RoundedCornerShape(radius.lg))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            visibleMonths.forEachIndexed { index, visibleMonth ->
                Column(modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (index == 0) {
                            Box(Modifier.align(Alignment.CenterStart)) { previousButton() }
                        }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = colors.monthText)) {
                                    append(strings.monthNamesFull[visibleMonth.month.ordinal])
                                }
                                append(" ")
                                withStyle(SpanStyle(color = colors.yearText)) {
                                    append(visibleMonth.year.toString())
                                }
                            },
                            style = MaterialTheme.komoTypography.titleMedium,
                        )
                        if (index == visibleMonths.lastIndex) {
                            Box(Modifier.align(Alignment.CenterEnd)) { nextButton() }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    monthGrid(visibleMonth, visibleMonths, 4.dp)
                }
            }
        }
    }

    val rootModifier = modifier.alpha(if (enabled) 1f else 0.5f)
    if (selectionMode is CalendarSelectionMode.Range) {
        // Min constraints are passed on so a caller's fillMaxWidth() still stretches the card.
        BoxWithConstraints(modifier = rootModifier, propagateMinConstraints = true) {
            if (maxWidth >= TwoMonthCalendarWidth) twoMonths() else singleMonth(Modifier)
        }
    } else {
        singleMonth(rootModifier)
    }

    // Month Picker Dialog
    if (showMonthPicker) {
        MonthPickerDialog(
            currentMonth = currentMonth.month,
            onMonthSelected = { selected ->
                setMonth(currentMonth.withMonth(selected.ordinal + 1))
                showMonthPicker = false
            },
            onDismissRequest = { showMonthPicker = false },
            colors = colors.dialogStyle
        )
    }

    // Year Picker Dialog
    if (showYearPicker) {
        YearPickerDialog(
            currentYear = currentMonth.year,
            onYearSelected = { year ->
                setMonth(currentMonth.withYear(year))
                showYearPicker = false
            },
            onDismissRequest = { showYearPicker = false },
            colors = colors.dialogStyle
        )
    }
}

/** Weekday names and day cells of [month]. Days that another of the [visibleMonths] shows stay blank. */
@Composable
private fun CalendarMonthGrid(
    month: YearMonth,
    visibleMonths: List<YearMonth>,
    weekdays: List<String>,
    firstDayOfWeek: DayOfWeek,
    weekSpacing: Dp,
    selectedDate: LocalDate?,
    rangeStart: LocalDate?,
    rangeEnd: LocalDate?,
    today: LocalDate,
    enabled: Boolean,
    dateSelectionMode: DateSelectionMode,
    colors: CalendarStyle,
    onDayClick: (LocalDate, Int) -> Unit,
) {
    val radius = MaterialTheme.radius
    val dayTextStyleNormal = MaterialTheme.komoTypography.body
    val dayTextStyleBold = dayTextStyleNormal.copy(fontWeight = FontWeight.SemiBold)
    val cellBgStyle = colors.dateCellBgStyle
    val cellTextStyle = colors.dateCellTextStyle
    // Remembered so each cell keeps the same date instance while the month is unchanged.
    val weeks = remember(month, firstDayOfWeek) { calendarGridDates(month, firstDayOfWeek).chunked(7) }

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.komoTypography.labelMedium.copy(
                        color = colors.weekDaysText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(weekSpacing)) {
            weeks.forEach { week ->
                val shownDays = week.filterNot { isShownInOtherMonth(it, month, visibleMonths) }
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        if (date !in shownDays) {
                            Spacer(modifier = Modifier.weight(1f))
                            return@forEach
                        }

                        val isCurrentMonth = date.month == month.month
                        val isSelected = date == selectedDate
                        val isRangeEndpoint = date == rangeStart || date == rangeEnd
                        val bandEnds = rangeBandEnds(
                            date = date,
                            start = rangeStart,
                            end = rangeEnd,
                            isRowStart = date == shownDays.first(),
                            isRowEnd = date == shownDays.last(),
                        )
                        val isTodayInMonth = date == today && isCurrentMonth
                        val isSelectable = isDateSelectable(date, today, dateSelectionMode)
                        val isClickable = enabled && isSelectable

                        val restingBackground = when {
                            isSelected -> cellBgStyle.selectedDate
                            isRangeEndpoint -> cellBgStyle.rangeEndpointBg
                            bandEnds != null -> Color.Transparent // the band is drawn behind the cell
                            isTodayInMonth -> cellBgStyle.todayUnselectedBg
                            else -> cellBgStyle.defaultDateCell
                        }

                        val textColor = when {
                            isSelected -> cellTextStyle.selectedDate
                            isRangeEndpoint -> cellTextStyle.rangeEndpointText
                            bandEnds != null -> cellTextStyle.inRangeText
                            isTodayInMonth -> cellTextStyle.todayUnselected
                            isCurrentMonth && isSelectable -> cellTextStyle.currentMonthUnselected
                            isCurrentMonth -> cellTextStyle.currentMonthDisabled
                            isClickable -> cellTextStyle.previousAndNextDateMonth
                            else -> cellTextStyle.previousAndNextDateMonthDisabled
                        }

                        val isEmphasized = isSelected || isRangeEndpoint || bandEnds != null || isTodayInMonth

                        CalendarDayCell(
                            date = date,
                            monthCount = visibleMonths.size,
                            isSelected = isSelected,
                            isClickable = isClickable,
                            backgroundColor = restingBackground,
                            pressedColor = cellBgStyle.onPressed,
                            textColor = textColor,
                            textStyle = if (isEmphasized) dayTextStyleBold else dayTextStyleNormal,
                            shape = RoundedCornerShape(radius.sm),
                            bandColor = cellBgStyle.inRangeBg,
                            bandShape = bandEnds?.let {
                                val startRadius = if (it.roundStart) radius.sm else 0.dp
                                val endRadius = if (it.roundEnd) radius.sm else 0.dp
                                RoundedCornerShape(startRadius, endRadius, endRadius, startRadius)
                            },
                            onClick = onDayClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** One day of the grid. Press and animation state live here so they do not recompose the calendar. */
@Composable
private fun CalendarDayCell(
    date: LocalDate,
    monthCount: Int,
    isSelected: Boolean,
    isClickable: Boolean,
    backgroundColor: Color,
    pressedColor: Color,
    textColor: Color,
    textStyle: TextStyle,
    shape: RoundedCornerShape,
    bandColor: Color,
    bandShape: RoundedCornerShape?,
    onClick: (LocalDate, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember(date) { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetBackground = if (isPressed && isClickable) pressedColor else backgroundColor
    // Avoid animateColorAsState fading through black: Color.Transparent is
    // (0,0,0, alpha 0), so tweening a transparent cell to a light fill (in-range
    // accent) passes through muddy grey. Swap a transparent target for a same-hue
    // zero-alpha color so transparent<->fill transitions animate alpha only.
    val animTarget = if (targetBackground.alpha == 0f)
        MaterialTheme.styles.accent.copy(alpha = 0f) else targetBackground
    val animatedColor = animateColorAsState(
        targetValue = animTarget,
        animationSpec = tween(durationMillis = 100),
        label = "dayBackground"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .then(if (bandShape != null) Modifier.background(bandColor, bandShape) else Modifier)
            .clip(shape)
            .animatedBackground(RectangleShape) { animatedColor.value }
            .komoSelectable(
                selected = isSelected,
                enabled = isClickable,
                role = Role.Button,
                shape = shape,
                interactionSource = interactionSource,
                onClick = { onClick(date, monthCount) },
            )
            .semantics { contentDescription = date.toString() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.day.toString(),
            style = textStyle,
            color = textColor
        )
    }
}

/**
 * Dialog for selecting a month.
 */
@Composable
private fun MonthPickerDialog(
    currentMonth: Month,
    onMonthSelected: (Month) -> Unit,
    onDismissRequest: () -> Unit,
    colors: SelectorDialogStyle
) {
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val density = LocalDensity.current

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .background(themeColors.popover, RoundedCornerShape(radius.lg))
                .border(1.dp, themeColors.border, RoundedCornerShape(radius.lg))
                .padding(8.dp)
                .height(300.dp)
        ) {
            val months = remember { Month.entries }
            // A negative offset opens the list with the current month about in the middle.
            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = initialListIndex(months, currentMonth),
                initialFirstVisibleItemScrollOffset = with(density) { ((44.dp - 300.dp) / 2).roundToPx() },
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(months) { month ->
                    val isSelected = month == currentMonth
                    val backgroundColor = if (isSelected) colors.selectedBg else colors.unselectedBg
                    val textColor = if (isSelected) colors.selectedText else colors.unselectedText

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(radius.sm))
                            .background(backgroundColor)
                            .clickable { onMonthSelected(month) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = MaterialTheme.komoStrings.monthNamesFull[month.ordinal],
                            style = MaterialTheme.komoTypography.titleMedium.copy(
                                color = textColor
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog for selecting a year.
 */
@OptIn(ExperimentalTime::class)
@Composable
private fun YearPickerDialog(
    currentYear: Int,
    onYearSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    colors: SelectorDialogStyle
) {
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val density = LocalDensity.current

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .background(themeColors.popover, RoundedCornerShape(radius.lg))
                .border(1.dp, themeColors.border, RoundedCornerShape(radius.lg))
                .padding(8.dp)
                .height(300.dp)
        ) {
            val years = remember {
                val now = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date.year
                (1970..now + 5).toList()
            }
            // A negative offset opens the list with the current year about in the middle.
            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = initialListIndex(years, currentYear),
                initialFirstVisibleItemScrollOffset = with(density) { ((44.dp - 300.dp) / 2).roundToPx() },
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(years) { year ->
                    val isSelected = year == currentYear
                    val backgroundColor = if (isSelected) colors.selectedBg else colors.unselectedBg
                    val textColor = if (isSelected) colors.selectedText else colors.unselectedText

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(radius.sm))
                            .background(backgroundColor)
                            .clickable { onYearSelected(year) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = year.toString(),
                            style = MaterialTheme.komoTypography.titleMedium.copy(
                                color = textColor
                            )
                        )
                    }
                }
            }
        }
    }
}

data class CalendarStyle(
    val border: Color,
    val leftIconTint: Color,
    val rightIconTint: Color,
    val monthText: Color,
    val yearText: Color,
    val monthSelectorBorder: Color,
    val yearSelectorBorder: Color,
    val weekDaysText: Color,
    val dateCellBgStyle: DateCellBackgroundStyle,
    val dateCellTextStyle: DateCellTextStyle,
    val dialogStyle: SelectorDialogStyle
)

data class DateCellBackgroundStyle(
    val selectedDate: Color,
    val todayUnselectedBg: Color,
    val onPressed: Color,
    val defaultDateCell: Color,
    val rangeEndpointBg: Color = Color.Unspecified,
    val inRangeBg: Color = Color.Unspecified
)

data class DateCellTextStyle(
    val selectedDate: Color,
    val todayUnselected: Color,
    val currentMonthUnselected: Color,
    val currentMonthDisabled: Color,
    val previousAndNextDateMonth: Color,
    val previousAndNextDateMonthDisabled: Color,
    val rangeEndpointText: Color = Color.Unspecified,
    val inRangeText: Color = Color.Unspecified
)

data class SelectorDialogStyle(
    val selectedBg: Color,
    val selectedText: Color,
    val unselectedBg: Color,
    val unselectedText: Color,
)

object CalendarDefaults {
    @Composable
    private fun colorsFrom(colors: KomoStyles): CalendarStyle {
        return CalendarStyle(
            border = colors.border,
            leftIconTint = colors.foreground,
            rightIconTint = colors.foreground,
            monthText = colors.foreground,
            yearText = colors.foreground,
            monthSelectorBorder = colors.border,
            yearSelectorBorder = colors.border,
            weekDaysText = colors.mutedForeground,
            dateCellBgStyle = DateCellBackgroundStyle(
                selectedDate = colors.primary,
                todayUnselectedBg = colors.muted,
                onPressed = colors.accent,
                defaultDateCell = Color.Transparent,
                rangeEndpointBg = colors.primary,
                inRangeBg = colors.accent
            ),
            dateCellTextStyle = DateCellTextStyle(
                selectedDate = colors.primaryForeground,
                todayUnselected = colors.accentForeground,
                currentMonthUnselected = colors.foreground,
                currentMonthDisabled = colors.mutedForeground.copy(alpha = 0.4f),
                previousAndNextDateMonth = colors.mutedForeground,
                previousAndNextDateMonthDisabled = colors.mutedForeground.copy(alpha = 0.3f),
                rangeEndpointText = colors.primaryForeground,
                inRangeText = colors.accentForeground
            ),
            dialogStyle = SelectorDialogStyle(
                selectedBg = colors.primary,
                selectedText = colors.primaryForeground,
                unselectedBg = Color.Transparent,
                unselectedText = colors.popoverForeground,
            )
        )
    }

    @Composable
    fun colors(): CalendarStyle {
        return colorsFrom(MaterialTheme.styles)
    }

    @Composable
    fun colors(overrides: CalendarStyle.() -> CalendarStyle): CalendarStyle {
        return colorsFrom(MaterialTheme.styles).overrides()
    }
}
