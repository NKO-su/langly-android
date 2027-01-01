package com.langly.langly_android.review.domain

import com.langly.langly_android.review.data.ReviewStatus
import com.langly.langly_android.review.data.ReviewWordItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val NOW = 1_800_000_000_000L

class ReviewQueueTest {

    private fun card(id: Long) = SessionCard(
        item = ReviewWordItem(id, 1, id, "word$id", "meaning$id", ReviewStatus.IN_PROGRESS, NOW),
        schedule = FsrsCard(dueAt = NOW)
    )

    private fun learning(dueAt: Long) =
        FsrsCard(dueAt = dueAt, lastReviewAt = NOW)

    @Test
    fun learningCardWaitsBehindNewCards() {
        val queue = ReviewQueue(listOf(card(1), card(2)))
        queue.update(card(1), learning(NOW + 60_000))
        assertEquals(2L, queue.next(NOW)?.item?.id)
    }

    @Test
    fun dueLearningCardComesFirst() {
        val queue = ReviewQueue(listOf(card(1), card(2)))
        queue.update(card(1), learning(NOW + 60_000))
        assertEquals(1L, queue.next(NOW + 60_000)?.item?.id)
    }

    @Test
    fun learnsAheadWhenNothingElseIsLeft() {
        val queue = ReviewQueue(listOf(card(1)))
        queue.update(card(1), learning(NOW + 600_000))
        assertEquals(1L, queue.next(NOW)?.item?.id)
    }

    @Test
    fun graduatedCardLeaves() {
        val queue = ReviewQueue(listOf(card(1)))
        val graduated = FsrsCard(dueAt = NOW, state = CardState.REVIEW, lastReviewAt = NOW)
        assertTrue(queue.update(card(1), graduated))
        assertNull(queue.next(NOW))
    }

    @Test
    fun learningCardStays() {
        val queue = ReviewQueue(listOf(card(1)))
        assertFalse(queue.update(card(1), learning(NOW)))
        assertEquals(1, queue.remaining)
    }
}