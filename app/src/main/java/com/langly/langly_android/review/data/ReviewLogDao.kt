package com.langly.langly_android.review.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class ReviewLogEntry(
    val reviewWordId: Long,
    val reviewedAt: Long
)

@Dao
interface ReviewLogDao {

    @Query(
        "SELECT reviewWordId, reviewedAt FROM review_logs " +
                "WHERE completed = 1 AND reviewedAt >= :from"
    )
    fun observeCompleted(from: Long): Flow<List<ReviewLogEntry>>
}