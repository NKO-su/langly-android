package com.langly.langly_android.review.session

import kotlin.math.ceil

private const val MIN_EASE = 1.3
private const val DAY_MILLIS = 24L * 60 * 60 * 1000

data class ReviewSchedule(
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val dueAt: Long
)

object Sm2Scheduler {

    fun next(old: ReviewSchedule, firstLevel: Int, now: Long): ReviewSchedule {
        require(firstLevel in 1..4)

        if (firstLevel == 4) {
            return old.copy(
                repetitions = 0,
                intervalDays = 1,
                dueAt = now + DAY_MILLIS
            )
        }

        val ease = maxOf(MIN_EASE, old.easeFactor + easeChange(firstLevel))
        val repetitions = old.repetitions + 1
        val interval = when (repetitions) {
            1 -> 1
            2 -> 6
            else -> ceil(old.intervalDays * ease).toInt()
        }

        return ReviewSchedule(
            easeFactor = ease,
            intervalDays = interval,
            repetitions = repetitions,
            dueAt = now + interval * DAY_MILLIS
        )
    }

    private fun easeChange(level: Int): Double = when (level) {
        1 -> 0.10
        3 -> -0.14
        else -> 0.0
    }
}