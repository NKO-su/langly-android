package com.langly.langly_android.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.langly.langly_android.article.ui.detail.ArticleDetailScreen
import com.langly.langly_android.article.ui.list.ArticleListScreen
import com.langly.langly_android.article.ui.list.ArticleViewModel
import com.langly.langly_android.translate.state.WordPopupViewModel

@Composable
internal fun ReaderTab(
    backStack: MutableList<NavKey>,
    articleViewModel: ArticleViewModel,
    popupViewModel: WordPopupViewModel,
    modifier: Modifier = Modifier
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ArticleListRoute> {
                ArticleListScreen(
                    onArticleClick = { backStack.add(ArticleDetailRoute(it)) },
                    modifier = modifier,
                    viewModel = articleViewModel
                )
            }
            entry<ArticleDetailRoute> { route ->
                ArticleDetailScreen(
                    articleId = route.id,
                    popupViewModel = popupViewModel,
                    onBackToList = {
                        articleViewModel.refresh()
                        backStack.removeLastOrNull()
                    },
                    modifier = modifier
                )
            }
        }
    )
}