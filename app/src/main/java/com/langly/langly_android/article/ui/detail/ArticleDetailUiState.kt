package com.langly.langly_android.article.ui.detail

import com.langly.langly_android.article.data.ArticleDetail

sealed interface ArticleDetailUiState {
    data object Loading : ArticleDetailUiState
    data class Success(val article: ArticleDetail) : ArticleDetailUiState
    data object NotFound : ArticleDetailUiState
    data object NetworkError : ArticleDetailUiState
    data object Error : ArticleDetailUiState
}