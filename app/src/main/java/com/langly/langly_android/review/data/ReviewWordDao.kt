package com.langly.langly_android.review.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewWordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<ReviewWord>): List<Long>

    @Query(
        "SELECT r.id AS id, r.groupId AS groupId, r.sourceWordId AS sourceWordId, " +
                "v.word AS word, v.meaning AS meaning, r.status AS status, r.dueAt AS dueAt " +
                "FROM review_words r " +
                "INNER JOIN vocab_words v ON r.sourceWordId = v.id " +
                "WHERE r.groupId = :groupId " +
                "ORDER BY r.addedAt DESC"
    )
    fun observeByGroup(groupId: Long): Flow<List<ReviewWordItem>>

    @Query("SELECT sourceWordId FROM review_words")
    fun observeAllSourceWordIds(): Flow<List<Long>>

    @Query(
        "SELECT groupId AS groupId, COUNT(*) AS total, " +
                "SUM(CASE WHEN lastReviewAt IS NULL AND dueAt <= :now " +
                "THEN 1 ELSE 0 END) AS newCount, " +
                "SUM(CASE WHEN lastReviewAt IS NOT NULL AND state != 'REVIEW' " +
                "AND dueAt <= :learnUntil THEN 1 ELSE 0 END) AS learningCount, " +
                "SUM(CASE WHEN state = 'REVIEW' AND dueAt <= :now " +
                "THEN 1 ELSE 0 END) AS reviewCount " +
                "FROM review_words GROUP BY groupId"
    )
    fun observeCounts(now: Long, learnUntil: Long): Flow<List<ReviewGroupCount>>

    @Query(
        "SELECT r.id AS id, r.groupId AS groupId, r.sourceWordId AS sourceWordId, " +
                "v.word AS word, v.meaning AS meaning, r.status AS status, r.dueAt AS dueAt " +
                "FROM review_words r " +
                "INNER JOIN vocab_words v ON r.sourceWordId = v.id " +
                "WHERE r.groupId = :groupId AND " +
                "(r.dueAt <= :now OR (r.state != 'REVIEW' AND r.dueAt <= :learnUntil)) " +
                "ORDER BY r.dueAt ASC, r.addedAt ASC"
    )
    suspend fun getDue(groupId: Long, now: Long, learnUntil: Long): List<ReviewWordItem>

    @Query("SELECT * FROM review_words WHERE id = :id")
    suspend fun getById(id: Long): ReviewWord?

    @Update
    suspend fun update(word: ReviewWord)

    @Insert
    suspend fun insertLog(log: ReviewLog)

    @Query("DELETE FROM review_words WHERE id = :id")
    suspend fun deleteById(id: Long)
}