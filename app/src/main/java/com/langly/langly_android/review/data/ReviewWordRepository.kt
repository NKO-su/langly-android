package com.langly.langly_android.review.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReviewWordRepository(private val dao: ReviewWordDao) {

    val usedSourceWordIds: Flow<Set<Long>> = dao.observeAllSourceWordIds().map { it.toSet() }

    fun wordsOf(groupId: Long): Flow<List<ReviewWordItem>> = dao.observeByGroup(groupId)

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
}