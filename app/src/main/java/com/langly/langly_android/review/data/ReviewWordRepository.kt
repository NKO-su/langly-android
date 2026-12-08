package com.langly.langly_android.review.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class NewReviewWord(val word: String, val meaning: String)

class ReviewWordRepository(private val dao: ReviewWordDao) {

    val usedWordKeys: Flow<Set<String>> = dao.observeAllWordKeys().map { it.toSet() }

    fun wordsOf(groupId: Long): Flow<List<ReviewWord>> = dao.observeByGroup(groupId)

    suspend fun addWords(groupId: Long, newWords: List<NewReviewWord>): Int {
        val now = System.currentTimeMillis()
        val rows = newWords
            .map { it.copy(word = it.word.trim()) }
            .filter { it.word.isNotEmpty() }
            .distinctBy { it.word.lowercase() }
            .map {
                ReviewWord(
                    groupId = groupId,
                    word = it.word,
                    wordKey = it.word.lowercase(),
                    meaning = it.meaning,
                    addedAt = now
                )
            }
        if (rows.isEmpty()) return 0
        return dao.insertAll(rows).count { it != -1L }
    }
}