package com.langly.langly_android.review.data

data class ReviewWordItem(
    val id: Long,
    val groupId: Long,
    val sourceWordId: Long,
    val word: String,
    val meaning: String,
    val status: ReviewStatus,
    val dueAt: Long
)