package com.komoui.components

import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoTheme
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35], qualifiers = "w800dp-h900dp")
class CalendarUiTest {

    @get:Rule
    val rule = createComposeRule()

    private var width by mutableStateOf(536.dp)
    private val picked = mutableListOf<DateRange>()

    private fun showRangeCalendar(initialWidth: Dp) {
        width = initialWidth
        rule.setContent {
            var range by remember { mutableStateOf<DateRange?>(null) }
            KomoTheme(isDarkTheme = false) {
                Calendar(
                    modifier = Modifier.requiredWidth(width),
                    selectionMode = CalendarSelectionMode.Range(range) {
                        picked += it
                        range = it
                    },
                    initialMonth = YearMonth(2026, Month.JANUARY),
                )
            }
        }
    }

    private fun day(date: String) = rule.onNodeWithContentDescription(date)

    @Test
    fun showsTwoMonthsWhenWideEnough() {
        showRangeCalendar(536.dp)

        rule.onNodeWithText("January 2026").assertIsDisplayed()
        rule.onNodeWithText("February 2026").assertIsDisplayed()
        day("2026-02-28").assertIsDisplayed()
    }

    @Test
    fun showsOneMonthWhenNarrower() {
        showRangeCalendar(535.dp)

        rule.onNodeWithText("Jan").assertIsDisplayed()
        rule.onNodeWithText("February 2026").assertDoesNotExist()
        day("2026-02-28").assertDoesNotExist()
    }

    @Test
    fun picksARangeAcrossBothMonths() {
        showRangeCalendar(536.dp)

        day("2026-01-28").performClick()
        day("2026-02-03").performClick()

        assertEquals(listOf(DateRange(LocalDate(2026, 1, 28), LocalDate(2026, 2, 3))), picked)
        rule.onNodeWithText("January 2026").assertIsDisplayed()
    }

    @Test
    fun halfFinishedRangeSurvivesAWidthChange() {
        showRangeCalendar(536.dp)

        day("2026-01-10").performClick()
        width = 300.dp
        rule.waitForIdle()
        day("2026-01-20").performClick()

        assertEquals(listOf(DateRange(LocalDate(2026, 1, 10), LocalDate(2026, 1, 20))), picked)
    }

    @Test
    fun mondayStartOrdersTheHeaderAndTheDates() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Calendar(
                    onDateSelected = {},
                    initialMonth = YearMonth(2026, Month.JANUARY),
                    firstDayOfWeek = DayOfWeek.MONDAY,
                )
            }
        }

        fun left(name: String) = rule.onNodeWithText(name).getUnclippedBoundsInRoot().left
        val columns = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").map(::left)

        assertEquals(columns.sortedBy { it.value }, columns)
        // 2026-01-05 is a Monday and 2026-01-11 a Sunday; a day sits in the same column as its name.
        fun center(node: SemanticsNodeInteraction) =
            node.getUnclippedBoundsInRoot().let { (it.left + it.right).value / 2 }
        assertEquals(center(rule.onNodeWithText("Mon")), center(day("2026-01-05")), 1f)
        assertEquals(center(rule.onNodeWithText("Sun")), center(day("2026-01-11")), 1f)
    }

    @Test
    fun rangePickerPopupShowsTwoMonthsInAWideWindow() {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                DateRangePicker(
                    onRangeSelected = {},
                    selectedRange = DateRange(LocalDate(2026, 1, 6), LocalDate(2026, 1, 17)),
                    modifier = Modifier.requiredWidth(280.dp),
                )
            }
        }

        rule.onNodeWithText("Jan 06, 2026 - Jan 17, 2026").performClick()

        rule.onNodeWithText("February 2026").assertIsDisplayed()
    }
}
