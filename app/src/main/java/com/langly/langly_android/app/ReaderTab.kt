package com.langly.langly_android.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.langly.langly_android.article.detail.ArticleDetailScreen
import com.langly.langly_android.article.list.ArticleListScreen
import com.langly.langly_android.article.list.ArticleViewModel
import com.langly.langly_android.translate.state.WordPopupViewModel

@Composable
fun ReaderTab(
    articleId: Long?,
    onArticleClick: (Long) -> Unit,
    onBackToList: () -> Unit,
    articleViewModel: ArticleViewModel,
    popupViewModel: WordPopupViewModel,
    modifier: Modifier = Modifier
) {
    if (articleId == null) {
        ArticleListScreen(
            onArticleClick = onArticleClick,
            modifier = modifier,
            viewModel = articleViewModel
        )
    } else {
        ArticleDetailScreen(
            articleId = articleId,
            popupViewModel = popupViewModel,
            onBackToList = {
                articleViewModel.refresh()
                onBackToList()
            },
            modifier = modifier
        )
    }
}