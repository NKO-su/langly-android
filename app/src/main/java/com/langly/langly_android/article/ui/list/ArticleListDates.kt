package com.langly.langly_android.article.ui.list

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

internal fun parsePublished(value: String?): ZonedDateTime? {
    if (value.isNullOrBlank()) return null
    return runCatching {
        OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault())
    }.getOrNull()
}

internal fun weekdayLabel(date: ZonedDateTime): String {
    val day = date.dayOfWeek.value
    return if (day == 7) "CN" else "T${day + 1}"
}

internal fun monthLabel(date: ZonedDateTime): String =
    "Tháng ${date.monthValue}, ${date.year}"

internal fun monthKey(date: ZonedDateTime): Int =
    date.year * 100 + date.monthValue