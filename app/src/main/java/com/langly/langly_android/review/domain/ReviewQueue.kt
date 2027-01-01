package com.langly.langly_android.review.domain

import com.langly.langly_android.review.data.ReviewWordItem

const val LEARN_AHEAD_MILLIS = 20 * 60 * 1000L

data class SessionCard(
    val item: ReviewWordItem,
    val schedule: FsrsCard
)

class ReviewQueue(items: List<SessionCard>) {

    private val cards = items.toMutableList()

    val remaining: Int
        get() = cards.size

    fun next(now: Long): SessionCard? =
        dueLearning(now) ?: waitingNewOrReview() ?: earliestLearning()

    fun update(card: SessionCard, schedule: FsrsCard): Boolean {
        cards.removeAll { it.item.id == card.item.id }
        val finished = schedule.state == CardState.REVIEW
        if (!finished) cards.add(card.copy(schedule = schedule))
        return finished
    }

    private fun dueLearning(now: Long): SessionCard? =
        learning().filter { it.schedule.dueAt <= now }.minByOrNull { it.schedule.dueAt }

    private fun waitingNewOrReview(): SessionCard? =
        cards.firstOrNull { !it.isLearning() }

    private fun earliestLearning(): SessionCard? =
        learning().minByOrNull { it.schedule.dueAt }

    private fun learning(): List<SessionCard> = cards.filter { it.isLearning() }

    private fun SessionCard.isLearning(): Boolean =
        schedule.lastReviewAt != null && schedule.state != CardState.REVIEW
}