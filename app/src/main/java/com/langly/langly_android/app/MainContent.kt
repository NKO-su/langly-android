package com.langly.langly_android.app

import com.langly.langly_android.home.ui.HomeScreen
import com.langly.langly_android.core.layout.LocalBottomBarInset
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.langly.langly_android.app.navigation.MainTab
import com.langly.langly_android.app.navigation.ReaderTab
import com.langly.langly_android.app.navigation.ReviewTab
import com.langly.langly_android.app.navigation.WordsTab
import com.langly.langly_android.article.ui.list.ArticleViewModel
import com.langly.langly_android.translate.state.WordPopupViewModel

@Composable
internal fun MainContent(
    selectedTab: MainTab,
    readBackStack: MutableList<NavKey>,
    wordsBackStack: MutableList<NavKey>,
    reviewBackStack: MutableList<NavKey>,
    popupViewModel: WordPopupViewModel,
    innerPadding: PaddingValues,
    bottomInset: Dp
) {
    val articleViewModel: ArticleViewModel = viewModel()
    val saveableStateHolder = rememberSaveableStateHolder()

    CompositionLocalProvider(LocalBottomBarInset provides bottomInset) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                MainTab.HOME -> saveableStateHolder.SaveableStateProvider("tab_home") {
                    HomeScreen(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(bottom = bottomInset)
                    )
                }

                MainTab.READ -> saveableStateHolder.SaveableStateProvider("tab_read") {
                    ReaderTab(
                        backStack = readBackStack,
                        articleViewModel = articleViewModel,
                        popupViewModel = popupViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                MainTab.WORDS -> saveableStateHolder.SaveableStateProvider("tab_words") {
                    WordsTab(
                        backStack = wordsBackStack,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                MainTab.REVIEW -> saveableStateHolder.SaveableStateProvider("tab_review") {
                    ReviewTab(
                        backStack = reviewBackStack,
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(bottom = bottomInset)
                    )
                }
            }
        }
    }
}