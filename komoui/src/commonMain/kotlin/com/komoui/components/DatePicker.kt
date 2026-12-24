package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.komoui.kmp.formatPattern
import com.komoui.themes.radius
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoTypography
import com.komoui.themes.komoStrings
import com.komoui.themes.styles
import com.komoui.utils.animatedBorder
import com.komoui.utils.collectIsFocusVisible
import com.komoui.utils.komoClickable
import com.komoui.utils.rememberAnchoredPopupPositionProvider
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

class DateFormatter(private val pattern: String) {
    /**
     * Formats [date] according to [pattern]. Supported tokens:
     * `yyyy`/`yy` (year), `MMMM`/`MMM`/`MM`/`M` (month), `dd`/`d` (day of month).
     * Any other character is emitted verbatim.
     */
    fun format(date: LocalDate): String = formatPattern(pattern, date)

    companion object {
        fun ofPattern(pattern: String): DateFormatter {
            return DateFormatter(pattern)
        }
    }
}

/**
 * Input field that opens a [Calendar] popup to pick a single date.
 *
 * @param firstDayOfWeek The day each calendar week row starts on. Defaults to Sunday.
 */
@Composable
fun DatePicker(
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    selectedDate: LocalDate? = null,
    dateTimeFormat: DateFormatter? = null,
    placeholder: String = MaterialTheme.komoStrings.datePlaceholder,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    dateSelectionMode: DateSelectionMode = DateSelectionMode.All,
    colors: CalendarStyle = CalendarDefaults.colors(),
    fieldColors: FieldColors = KomoFieldDefaults.colors(),
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val formatter = dateTimeFormat ?: DateFormatter.ofPattern("MMM dd, yyyy")
    val formattedDate = selectedDate?.let { formatter.format(it) }

    DatePickerScaffold(
        modifier = modifier,
        displayText = formattedDate,
        hasValue = selectedDate != null,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        colors = fieldColors,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    ) { onDismiss ->
        Calendar(
            selectionMode = CalendarSelectionMode.Single(
                selectedDate = selectedDate,
                onDateSelected = { date ->
                    onDateSelected(date)
                    onDismiss()
                }
            ),
            initialMonth = selectedDate?.let { YearMonth.from(it) } ?: YearMonth.now(),
            dateSelectionMode = dateSelectionMode,
            colors = colors,
            firstDayOfWeek = firstDayOfWeek
        )
    }
}

/**
 * Input field that opens a [Calendar] popup to pick a date range.
 *
 * @param firstDayOfWeek The day each calendar week row starts on. Defaults to Sunday.
 */
@Composable
fun DateRangePicker(
    onRangeSelected: (DateRange) -> Unit,
    modifier: Modifier = Modifier,
    selectedRange: DateRange? = null,
    dateTimeFormat: DateFormatter? = null,
    placeholder: String = MaterialTheme.komoStrings.dateRangePlaceholder,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    dateSelectionMode: DateSelectionMode = DateSelectionMode.All,
    colors: CalendarStyle = CalendarDefaults.colors(),
    fieldColors: FieldColors = KomoFieldDefaults.colors(),
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val formatter = dateTimeFormat ?: DateFormatter.ofPattern("MMM dd, yyyy")
    val formattedRange = selectedRange?.let {
        "${formatter.format(it.start)} - ${formatter.format(it.end)}"
    }

    DatePickerScaffold(
        modifier = modifier,
        displayText = formattedRange,
        hasValue = selectedRange != null,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        colors = fieldColors,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    ) { onDismiss ->
        Calendar(
            selectionMode = CalendarSelectionMode.Range(
                selectedRange = selectedRange,
                onRangeSelected = { range ->
                    onRangeSelected(range)
                    onDismiss()
                }
            ),
            initialMonth = selectedRange?.start?.let { YearMonth.from(it) } ?: YearMonth.now(),
            dateSelectionMode = dateSelectionMode,
            colors = colors,
            firstDayOfWeek = firstDayOfWeek
        )
    }
}

/**
 * Shared trigger + popup scaffold behind [DatePicker], [DateRangePicker] and [TimePicker]. Renders the bordered
 * input field showing [displayText] (or [placeholder]) and hosts [popover] in an anchored popup,
 * passing it a dismiss callback to close after a selection.
 */
@Composable
internal fun DatePickerScaffold(
    modifier: Modifier,
    displayText: String?,
    hasValue: Boolean,
    placeholder: String,
    enabled: Boolean,
    isError: Boolean,
    supportingText: String?,
    colors: FieldColors,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
    popover: @Composable (onDismiss: () -> Unit) -> Unit,
) {
    val enabled = fieldEnabled(enabled)
    val isError = isError || LocalFieldState.current?.error != null
    val triggerSemantics = fieldTriggerSemantics(modifier, displayText ?: placeholder, isError, supportingText)
    val themeColors = MaterialTheme.styles
    val radius = MaterialTheme.radius
    var showCalendarPopup by remember { mutableStateOf(false) }
    val positionProvider = rememberAnchoredPopupPositionProvider()

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusVisible()
    val isPressed by interactionSource.collectIsPressedAsState()
    val currentBorderColor = animateColorAsState(
        targetValue = when {
            isError -> colors.errorBorder
            isFocused || isPressed || showCalendarPopup -> colors.focusedBorder
            else -> colors.border
        },
        animationSpec = tween(150), label = "datePickerBorderColor"
    )

    Column(modifier = modifier.alpha(if (enabled) 1f else 0.5f)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KomoFieldDefaults.Height)
                .clip(RoundedCornerShape(radius.md))
                .animatedBorder(1.dp, RoundedCornerShape(radius.md)) { currentBorderColor.value }
                .then(triggerSemantics)
                .komoClickable(
                    onClick = { showCalendarPopup = !showCalendarPopup },
                    enabled = enabled,
                    role = Role.DropdownList,
                    shape = RoundedCornerShape(radius.md),
                    stateDescription = if (showCalendarPopup) MaterialTheme.komoStrings.expanded else MaterialTheme.komoStrings.collapsed,
                    interactionSource = interactionSource,
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = displayText ?: placeholder,
                    color = if (hasValue) colors.text else colors.placeholder,
                    style = MaterialTheme.komoTypography.body,
                    modifier = Modifier.weight(1f)
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        }

        if (supportingText != null) {
            FieldSupportingText(supportingText, isError, colors)
        }

        if (showCalendarPopup) {
            Popup(
                popupPositionProvider = positionProvider,
                properties = PopupProperties(focusable = true),
                onDismissRequest = { showCalendarPopup = false }
            ) {
                CompositionLocalProvider(LocalFieldState provides null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(radius.md))
                            .background(themeColors.popover)
                    ) {
                        popover { showCalendarPopup = false }
                    }
                }
            }
        }
    }
}