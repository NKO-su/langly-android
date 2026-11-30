package com.langly.langly_android.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.langly.langly_android.ui.article.ArticleViewModel
import com.langly.langly_android.ui.savedwords.SavedWordsScreen
import com.langly.langly_android.ui.translate.WordPopupViewModel

@Composable
internal fun MainContent(
    selectedTab: MainTab,
    selectedArticleId: Long?,
    onSelectArticle: (Long?) -> Unit,
    popupViewModel: WordPopupViewModel,
    innerPadding: PaddingValues
) {
    val articleViewModel: ArticleViewModel = viewModel()
    val saveableStateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = selectedTab == MainTab.READ && selectedArticleId != null) {
        onSelectArticle(null)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedTab) {
            MainTab.READ -> saveableStateHolder.SaveableStateProvider("tab_read") {
                ReaderTab(
                    articleId = selectedArticleId,
                    onArticleClick = { onSelectArticle(it) },
                    onBackToList = { onSelectArticle(null) },
                    articleViewModel = articleViewModel,
                    popupViewModel = popupViewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            MainTab.WORDS -> saveableStateHolder.SaveableStateProvider("tab_words") {
                SavedWordsScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}