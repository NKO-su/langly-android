package com.langly.langly_android.article.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.langly.langly_android.translate.state.WordPopupViewModel

@Composable
fun ArticleDetailScreen(
    articleId: Long,
    onBackToList: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArticleDetailViewModel = viewModel(),
    popupViewModel: WordPopupViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val savedWords by popupViewModel.savedWords.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(articleId) {
        viewModel.load(articleId)
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (val s = state) {
            ArticleDetailUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is ArticleDetailUiState.Success -> {
                ArticleDetailContent(
                    article = s.article,
                    savedWords = savedWords,
                    scrollState = scrollState,
                    onTextSelected = popupViewModel::onTextSelected
                )
            }

            ArticleDetailUiState.NotFound -> {
                ArticleMessage(
                    message = "Bài viết không còn khả dụng.",
                    buttonText = "Quay lại danh sách",
                    onClick = onBackToList
                )
            }

            ArticleDetailUiState.NetworkError -> {
                ArticleMessage(
                    message = "Không có kết nối mạng.",
                    buttonText = "Thử lại",
                    onClick = { viewModel.load(articleId) }
                )
            }

            ArticleDetailUiState.Error -> {
                ArticleMessage(
                    message = "Có lỗi xảy ra.",
                    buttonText = "Thử lại",
                    onClick = { viewModel.load(articleId) }
                )
            }
        }
    }
}