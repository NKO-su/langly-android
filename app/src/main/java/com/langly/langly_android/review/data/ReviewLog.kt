package com.langly.langly_android.review.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_logs",
    indices = [Index(value = ["reviewWordId"])]
)
data class ReviewLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reviewWordId: Long,
    val reviewedAt: Long,
    val level: Int
)