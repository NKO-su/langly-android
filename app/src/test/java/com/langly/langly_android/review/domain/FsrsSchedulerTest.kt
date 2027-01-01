package com.langly.langly_android.review.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINUTE = 60_000L
private const val DAY = 24 * 60 * MINUTE
private const val NOW = 1_800_000_000_000L

class FsrsSchedulerTest {

    private val scheduler = FsrsScheduler(enableFuzzing = false)
    private val newCard = FsrsCard(dueAt = NOW)

    private fun graduated(): FsrsCard = scheduler.next(newCard, 1, NOW)

    @Test
    fun newCardAgainWaitsOneMinute() {
        val next = scheduler.next(newCard, 4, NOW)
        assertEquals(CardState.LEARNING, next.state)
        assertEquals(NOW + MINUTE, next.dueAt)
    }

    @Test
    fun newCardGoodTwiceGraduates() {
        val first = scheduler.next(newCard, 2, NOW)
        assertEquals(CardState.LEARNING, first.state)
        assertEquals(NOW + 10 * MINUTE, first.dueAt)

        val second = scheduler.next(first, 2, first.dueAt)
        assertEquals(CardState.REVIEW, second.state)
        assertNull(second.step)
        assertTrue(second.dueAt - first.dueAt >= DAY)
    }

    @Test
    fun newCardEasyGraduatesAtOnce() {
        val next = graduated()
        assertEquals(CardState.REVIEW, next.state)
        assertTrue(next.dueAt - NOW >= DAY)
    }

    @Test
    fun rememberingIncreasesStability() {
        val old = graduated()
        val next = scheduler.next(old, 2, old.dueAt)
        assertTrue(next.stability!! > old.stability!!)
    }

    @Test
    fun forgettingStartsRelearning() {
        val old = graduated()
        val next = scheduler.next(old, 4, old.dueAt)
        assertEquals(CardState.RELEARNING, next.state)
        assertEquals(old.dueAt + 10 * MINUTE, next.dueAt)
        assertTrue(next.stability!! < old.stability!!)
        assertTrue(next.difficulty!! > old.difficulty!!)
    }

    @Test
    fun lateRecallGainsMoreThanOnTimeRecall() {
        val old = graduated()
        val onTime = scheduler.next(old, 2, old.dueAt)
        val late = scheduler.next(old, 2, old.dueAt + 30 * DAY)
        assertTrue(late.stability!! > onTime.stability!!)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownLevel() {
        scheduler.next(newCard, 5, NOW)
    }
}