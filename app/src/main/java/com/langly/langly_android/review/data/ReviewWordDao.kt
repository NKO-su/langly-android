package com.langly.langly_android.review.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewWordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<ReviewWord>): List<Long>

    @Query("SELECT * FROM review_words WHERE groupId = :groupId ORDER BY addedAt DESC")
    fun observeByGroup(groupId: Long): Flow<List<ReviewWord>>

    @Query("SELECT wordKey FROM review_words")
    fun observeAllWordKeys(): Flow<List<String>>
}