package com.komoui.kmp

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

/**
 * Formats this date-time with a `java.time`-style [format] pattern.
 * Android and desktop use `java.time`, iOS uses `NSDateFormatter`, both in the device locale.
 * Web supports only the tokens of [formatPattern] and always uses English names.
 */
expect fun LocalDateTime.format(format: String): String

/** Formats this date with a `java.time`-style [format] pattern. See [LocalDateTime.format] for platform differences. */
expect fun LocalDate.format(format: String): String

private val shortMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)
private val fullMonths = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

/**
 * Pure-Kotlin pattern formatter with English names.
 * Date tokens: `yyyy`/`yy`, `MMMM`/`MMM`/`MM`/`M`, `dd`/`d`.
 * Time tokens, only when [time] is given: `HH`/`H` (0-23), `hh`/`h` (1-12), `mm`/`m`, `ss`/`s`, `a` (AM/PM).
 * Any other character is emitted verbatim.
 */
internal fun formatPattern(pattern: String, date: LocalDate, time: LocalTime? = null): String {
    val tokens = if (time == null) "yMd" else "yMdHhmsa"
    val sb = StringBuilder()
    var i = 0
    while (i < pattern.length) {
        val c = pattern[i]
        when {
            c in tokens -> {
                var j = i
                while (j < pattern.length && pattern[j] == c) j++
                sb.append(formatToken(c, j - i, date, time))
                i = j
            }
            else -> {
                sb.append(c)
                i++
            }
        }
    }
    return sb.toString()
}

private fun formatToken(token: Char, count: Int, date: LocalDate, time: LocalTime?): String {
    fun Int.pad() = if (count >= 2) toString().padStart(2, '0') else toString()
    // Month.ordinal is 0-based (JANUARY == 0).
    val monthIndex = date.month.ordinal
    return when (token) {
        'y' -> if (count <= 2) (date.year % 100).toString().padStart(2, '0') else date.year.toString()
        'M' -> when {
            count >= 4 -> fullMonths[monthIndex]
            count == 3 -> shortMonths[monthIndex]
            else -> (monthIndex + 1).pad()
        }
        'd' -> date.day.pad()
        'H' -> time!!.hour.pad()
        'h' -> (if (time!!.hour % 12 == 0) 12 else time.hour % 12).pad()
        'm' -> time!!.minute.pad()
        's' -> time!!.second.pad()
        'a' -> if (time!!.hour < 12) "AM" else "PM"
        else -> ""
    }
}
