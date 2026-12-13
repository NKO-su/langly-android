package com.langly.langly_android.review.session

import com.langly.langly_android.review.data.ReviewWordItem

private const val MAX_SHOWS = 6

data class SessionCard(
    val item: ReviewWordItem,
    val firstLevel: Int? = null,
    val shownCount: Int = 0
)

class ReviewQueue(items: List<ReviewWordItem>) {

    private val cards = items.map { SessionCard(it) }.toMutableList()

    val current: SessionCard?
        get() = cards.firstOrNull()

    val remaining: Int
        get() = cards.size

    fun rate(level: Int): SessionCard? {
        require(level in 1..4)
        if (cards.isEmpty()) return null

        val old = cards.removeAt(0)
        val card = old.copy(
            firstLevel = old.firstLevel ?: level,
            shownCount = old.shownCount + 1
        )

        val remembered = level == 1 && old.shownCount > 0
        if (remembered || card.shownCount >= MAX_SHOWS) return card

        cards.add(positionFor(level), card)
        return null
    }

    private fun positionFor(level: Int): Int {
        val gap = when (level) {
            4 -> 2
            3 -> 4
            2 -> 8
            else -> cards.size
        }
        return minOf(gap, cards.size)
    }
}