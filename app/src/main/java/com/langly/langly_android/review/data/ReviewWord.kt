package com.langly.langly_android.review.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ReviewStatus { IN_PROGRESS, DONE }

@Entity(
    tableName = "review_words",
    foreignKeys = [
        ForeignKey(
            entity = ReviewGroup::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["groupId"]),
        Index(value = ["wordKey"], unique = true)
    ]
)
data class ReviewWord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val word: String,
    val wordKey: String,
    val meaning: String,
    val status: ReviewStatus = ReviewStatus.IN_PROGRESS,
    val addedAt: Long
)