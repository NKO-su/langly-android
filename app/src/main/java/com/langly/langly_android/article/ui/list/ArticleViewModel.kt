package com.langly.langly_android.article.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.article.data.ArticleRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArticleViewModel : ViewModel() {

    private val repository = ArticleRepository()

    private val _uiState = MutableStateFlow(ArticleUiState())
    val uiState: StateFlow<ArticleUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadMore()
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || !state.hasMore) return

        loadJob = viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getArticles(state.nextCursor)
                _uiState.value = state.copy(
                    articles = state.articles + response.articles,
                    nextCursor = response.nextCursor,
                    hasMore = response.hasMore,
                    isLoading = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isLoading = false,
                    errorMessage = "Không tải được bài báo: ${e.message}"
                )
            }
        }
    }

    fun refresh() {
        loadJob?.cancel()
        _uiState.value = ArticleUiState()
        loadMore()
    }
}