package com.langly.langly_android.review.domain

import io.github.openspacedrepetition.Card
import io.github.openspacedrepetition.Rating
import io.github.openspacedrepetition.Scheduler
import io.github.openspacedrepetition.State
import java.time.Instant

enum class CardState { LEARNING, REVIEW, RELEARNING }

data class FsrsCard(
    val dueAt: Long,
    val state: CardState = CardState.LEARNING,
    val step: Int? = 0,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val lastReviewAt: Long? = null
)

class FsrsScheduler(enableFuzzing: Boolean = true) {

    private val scheduler = Scheduler.builder()
        .enableFuzzing(enableFuzzing)
        .build()

    fun next(card: FsrsCard, level: Int, now: Long): FsrsCard {
        val result = scheduler.reviewCard(
            card.toLibrary(),
            ratingOf(level),
            Instant.ofEpochMilli(now)
        ).card()
        return result.toDomain()
    }

    private fun ratingOf(level: Int): Rating = when (level) {
        1 -> Rating.EASY
        2 -> Rating.GOOD
        3 -> Rating.HARD
        4 -> Rating.AGAIN
        else -> throw IllegalArgumentException("level must be 1..4")
    }

    private fun FsrsCard.toLibrary(): Card = Card.builder()
        .cardId(0)
        .state(State.valueOf(state.name))
        .step(step)
        .stability(stability)
        .difficulty(difficulty)
        .due(Instant.ofEpochMilli(dueAt))
        .lastReview(lastReviewAt?.let { Instant.ofEpochMilli(it) })
        .build()

    private fun Card.toDomain(): FsrsCard = FsrsCard(
        dueAt = due.toEpochMilli(),
        state = CardState.valueOf(state.name),
        step = step,
        stability = stability,
        difficulty = difficulty,
        lastReviewAt = lastReview?.toEpochMilli()
    )
}