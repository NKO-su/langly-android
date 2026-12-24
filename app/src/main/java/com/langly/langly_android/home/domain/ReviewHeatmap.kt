package com.langly.langly_android.home.domain

import com.langly.langly_android.review.data.ReviewLogEntry
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class HeatmapDay(
    val date: LocalDate,
    val count: Int,
    val level: Int
)

data class HeatmapData(
    val weeks: List<List<HeatmapDay?>>,
    val total: Int,
    val activeDays: Int
)

object ReviewHeatmap {

    private const val WEEKS = 53

    fun rangeStart(today: LocalDate): LocalDate =
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks((WEEKS - 1).toLong())

    fun rangeStartMillis(today: LocalDate, zone: ZoneId): Long =
        rangeStart(today).atStartOfDay(zone).toInstant().toEpochMilli()

    fun levelOf(count: Int): Int = when {
        count <= 0 -> 0
        count <= 2 -> 1
        count <= 5 -> 2
        count <= 9 -> 3
        else -> 4
    }

    fun build(entries: List<ReviewLogEntry>, today: LocalDate, zone: ZoneId): HeatmapData {
        val wordsByDay = entries
            .groupBy { Instant.ofEpochMilli(it.reviewedAt).atZone(zone).toLocalDate() }
            .mapValues { (_, list) -> list.map { it.reviewWordId }.toSet().size }

        val start = rangeStart(today)
        val weeks = (0 until WEEKS).map { week ->
            (0 until 7).map { dayOfWeek ->
                val date = start.plusDays((week * 7 + dayOfWeek).toLong())
                if (date.isAfter(today)) {
                    null
                } else {
                    val count = wordsByDay[date] ?: 0
                    HeatmapDay(date, count, levelOf(count))
                }
            }
        }

        val days = weeks.flatten().filterNotNull()
        return HeatmapData(
            weeks = weeks,
            total = days.sumOf { it.count },
            activeDays = days.count { it.count > 0 }
        )
    }
}