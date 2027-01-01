package com.langly.langly_android.article.ui.list

import com.langly.langly_android.article.data.ArticleCategory
import com.langly.langly_android.article.data.ArticleSummary

data class ArticleUiState(
    val articles: List<ArticleSummary> = emptyList(),
    val nextCursor: Long? = null,
    val hasMore: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val category: ArticleCategory? = null
)