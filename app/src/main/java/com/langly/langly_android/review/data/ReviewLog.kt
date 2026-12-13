package com.langly.langly_android.review.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_logs",
    foreignKeys = [
        ForeignKey(
            entity = ReviewWord::class,
            parentColumns = ["id"],
            childColumns = ["reviewWordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["reviewWordId"])]
)
data class ReviewLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reviewWordId: Long,
    val reviewedAt: Long,
    val level: Int
)