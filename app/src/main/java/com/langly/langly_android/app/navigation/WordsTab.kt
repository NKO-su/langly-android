package com.langly.langly_android.app.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.langly.langly_android.vocab.ui.list.SavedWordsScreen
import com.langly.langly_android.vocab.ui.detail.WordDetailContent
import com.langly.langly_android.vocab.ui.detail.WordDetailViewModel
import com.langly.langly_android.vocab.ui.list.SavedWordsViewModel

@Composable
internal fun WordsTab(
    backStack: MutableList<NavKey>,
    modifier: Modifier = Modifier
) {
    val savedWordsViewModel: SavedWordsViewModel = viewModel()
    val application = LocalContext.current.applicationContext as Application

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<WordListRoute> {
                SavedWordsScreen(
                    onWordClick = { backStack.add(WordDetailRoute(it)) },
                    modifier = modifier,
                    viewModel = savedWordsViewModel
                )
            }
            entry<WordDetailRoute> { route ->
                val detailViewModel: WordDetailViewModel = viewModel(
                    factory = WordDetailViewModel.factory(application, route.id)
                )
                val state by detailViewModel.state.collectAsState()
                WordDetailContent(
                    state = state,
                    onBack = { backStack.removeLastOrNull() },
                    onDelete = { id ->
                        savedWordsViewModel.deleteWord(id)
                        backStack.removeLastOrNull()
                    },
                    onSave = detailViewModel::save,
                    modifier = modifier
                )
            }
        }
    )
}