package com.komoui.utils

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal object DateTimeNames {
    val MonthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val ShortMonthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
}


@OptIn(ExperimentalTime::class)
fun YearMonth.Companion.now(): YearMonth {
    val now = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())

    return YearMonth(
        year = now.year,
        month = now.month
    )
}

fun YearMonth.plusMonths(months: Int): YearMonth = plus(months, DateTimeUnit.MONTH)

fun YearMonth.minusMonths(months: Int): YearMonth {
    return plusMonths(-months)
}

fun YearMonth.withYear(year: Int): YearMonth = YearMonth(year, month)
fun YearMonth.withMonth(month: Int): YearMonth = YearMonth(year, month)

fun YearMonth.atDay(day: Int): LocalDate = LocalDate(year, month, day)
fun YearMonth.lengthOfMonth(): Int = numberOfDays

@OptIn(ExperimentalTime::class)
fun LocalDate.Companion.now(): LocalDate {
    return Clock.System.todayIn(TimeZone.currentSystemDefault())
}
