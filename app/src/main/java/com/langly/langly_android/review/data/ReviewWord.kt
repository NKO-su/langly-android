package com.langly.langly_android.review.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.langly.langly_android.review.domain.CardState
import com.langly.langly_android.vocab.data.VocabWord

enum class ReviewStatus { IN_PROGRESS, DONE }

@Entity(
    tableName = "review_words",
    foreignKeys = [
        ForeignKey(
            entity = ReviewGroup::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VocabWord::class,
            parentColumns = ["id"],
            childColumns = ["sourceWordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["groupId"]),
        Index(value = ["sourceWordId"], unique = true)
    ]
)
data class ReviewWord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val sourceWordId: Long,
    val status: ReviewStatus = ReviewStatus.IN_PROGRESS,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueAt: Long,
    val addedAt: Long,
    val state: CardState = CardState.LEARNING,
    val step: Int? = 0,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val lastReviewAt: Long? = null
)