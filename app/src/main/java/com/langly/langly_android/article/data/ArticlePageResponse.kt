package com.langly.langly_android.article.data

data class ArticlePageResponse(
    val articles: List<ArticleSummary>,
    val nextCursor: Long?,
    val hasMore: Boolean
)