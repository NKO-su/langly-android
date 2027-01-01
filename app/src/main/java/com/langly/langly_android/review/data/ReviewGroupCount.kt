package com.langly.langly_android.review.data

data class ReviewGroupCount(
    val groupId: Long,
    val total: Int,
    val newCount: Int,
    val learningCount: Int,
    val reviewCount: Int
) {
    val due: Int
        get() = newCount + learningCount + reviewCount
}