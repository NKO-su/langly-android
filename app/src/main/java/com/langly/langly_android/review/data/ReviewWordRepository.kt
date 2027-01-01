package com.langly.langly_android.review.data

import com.langly.langly_android.review.domain.LEARN_AHEAD_MILLIS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReviewWordRepository(private val dao: ReviewWordDao) {

    val usedSourceWordIds: Flow<Set<Long>> = dao.observeAllSourceWordIds().map { it.toSet() }

    fun wordsOf(groupId: Long): Flow<List<ReviewWordItem>> = dao.observeByGroup(groupId)

    fun counts(now: Long): Flow<Map<Long, ReviewGroupCount>> =
        dao.observeCounts(now, now + LEARN_AHEAD_MILLIS).map { list -> list.associateBy { it.groupId } }

    suspend fun addWords(groupId: Long, sourceWordIds: List<Long>): Int {
        val now = System.currentTimeMillis()
        val rows = sourceWordIds
            .distinct()
            .map {
                ReviewWord(
                    groupId = groupId,
                    sourceWordId = it,
                    dueAt = now,
                    addedAt = now
                )
            }
        if (rows.isEmpty()) return 0
        return dao.insertAll(rows).count { it != -1L }
    }

    suspend fun dueWords(groupId: Long, now: Long, learnUntil: Long): List<ReviewWordItem> =
        dao.getDue(groupId, now, learnUntil)

    suspend fun find(id: Long): ReviewWord? = dao.getById(id)

    suspend fun update(word: ReviewWord) = dao.update(word)

    suspend fun logGrade(reviewWordId: Long, level: Int, now: Long, completed: Boolean) =
        dao.insertLog(
            ReviewLog(
                reviewWordId = reviewWordId,
                reviewedAt = now,
                level = level,
                completed = completed
            )
        )

    suspend fun remove(id: Long) = dao.deleteById(id)
}