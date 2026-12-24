package com.komoui.themes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Localizable UI strings for KomoUI components (labels, accessibility descriptions, calendar
 * names). Override via [KomoTheme]'s `strings` parameter — English defaults keep existing
 * callers working unchanged. Read within components via `MaterialTheme.komoStrings`.
 *
 * Month/weekday name lists are indexed by the corresponding `ordinal`: months JANUARY(0)..
 * DECEMBER(11), weekdays MONDAY(0)..SUNDAY(6).
 */
data class KomoStrings(
    val closeDialog: String = "Close dialog",
    val close: String = "Close",
    val toggleSidebar: String = "Toggle Sidebar",
    val expanded: String = "Expanded",
    val collapsed: String = "Collapsed",
    val previous: String = "Previous",
    val next: String = "Next",
    val currentPage: String = "Current page",
    val more: String = "More",
    val noResults: String = "No results.",
    val noResultsFound: String = "No results found.",
    val searchPlaceholder: String = "Search options...",
    val rowsSelected: (selected: Int, total: Int) -> String = { selected, total ->
        "$selected of $total row(s) selected."
    },
    val pageIndicator: (page: Int, pageCount: Int) -> String = { page, pageCount ->
        "Page $page of $pageCount"
    },
    val monthNamesFull: List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    ),
    val monthNamesShort: List<String> = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    ),
    val weekdayNamesShort: List<String> = listOf(
        "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun",
    ),
    val rowsPerPage: String = "Rows per page",
    val selected: String = "Selected",
    val loading: String = "Loading",
    val dialog: String = "Dialog",
    val alertDialog: String = "Alert dialog",
    val sheet: String = "Sheet",
    val previousMonth: String = "Previous Month",
    val nextMonth: String = "Next Month",
    val selectMonth: String = "Select Month",
    val selectYear: String = "Select Year",
    val am: String = "AM",
    val pm: String = "PM",
    val selectPlaceholder: String = "Select option...",
    val datePlaceholder: String = "Pick a date",
    val dateRangePlaceholder: String = "Pick a date range",
    val timePlaceholder: String = "Pick a time",
    val notSorted: String = "Not sorted",
    val sortedAscending: String = "Sorted ascending",
    val sortedDescending: String = "Sorted descending",
    val sortBy: (column: String) -> String = { column -> "Sort $column" },
    val invalidInput: String = "Invalid input",
    val invalidVerificationCode: String = "Invalid verification code",
    val verificationCode: (entered: Int, length: Int) -> String = { entered, length ->
        "Verification code, $entered of $length digits entered"
    },
    val commandPlaceholder: String = "Type a command or search...",
)

internal val LocalKomoStrings = staticCompositionLocalOf { KomoStrings() }

val MaterialTheme.komoStrings: KomoStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalKomoStrings.current
