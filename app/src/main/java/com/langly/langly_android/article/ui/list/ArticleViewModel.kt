package com.langly.langly_android.article.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.article.data.ArticleCategory
import com.langly.langly_android.article.data.ArticleRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
        if (state.isLoading || state.isRefreshing || !state.hasMore) return

        loadJob = viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getArticles(state.nextCursor, state.category)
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
        val current = _uiState.value
        if (current.isRefreshing) return
        if (current.articles.isEmpty()) {
            reload(current.category)
            return
        }

        loadJob?.cancel()
        val state = current.copy(isLoading = false, errorMessage = null)
        _uiState.value = state.copy(isRefreshing = true)

        loadJob = viewModelScope.launch {
            try {
                delay(500)
                val response = repository.getArticles(null, state.category)
                _uiState.value = state.copy(
                    articles = response.articles,
                    nextCursor = response.nextCursor,
                    hasMore = response.hasMore
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    errorMessage = "Không tải lại được: ${e.message}"
                )
            }
        }
    }

    fun selectCategory(category: ArticleCategory?) {
        if (category == _uiState.value.category) return
        reload(category)
    }

    private fun reload(category: ArticleCategory?) {
        loadJob?.cancel()
        _uiState.value = ArticleUiState(category = category)
        loadMore()
    }
}