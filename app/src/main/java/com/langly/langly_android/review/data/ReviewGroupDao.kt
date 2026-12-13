package com.langly.langly_android.review.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewGroupDao {

    @Insert
    suspend fun insert(group: ReviewGroup): Long

    @Query("SELECT * FROM review_groups ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ReviewGroup>>

    @Query("SELECT * FROM review_groups WHERE id = :id")
    fun observeById(id: Long): Flow<ReviewGroup?>

    @Query("DELETE FROM review_groups WHERE id = :id")
    suspend fun deleteById(id: Long)
}