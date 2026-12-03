package com.komoui.kmp

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

actual fun LocalDateTime.format(format: String): String = formatPattern(format, date, time)

actual fun LocalDate.format(format: String): String = formatPattern(format, this)
