package com.langly.langly_android.app.navigation

import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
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
import com.langly.langly_android.review.ui.session.ReviewSessionViewModel
import com.langly.langly_android.review.ui.pick.PickWordsScreen
import com.langly.langly_android.review.ui.detail.ReviewGroupDetailScreen
import com.langly.langly_android.review.ui.detail.ReviewGroupDetailViewModel
import com.langly.langly_android.review.ui.groups.ReviewGroupListScreen
import com.langly.langly_android.review.ui.session.ReviewSessionScreen
import com.langly.langly_android.review.ui.groups.ReviewViewModel
import com.langly.langly_android.review.ui.pick.PickWordsViewModel

@Composable
internal fun ReviewTab(
    backStack: MutableList<NavKey>,
    modifier: Modifier = Modifier
) {
    val listViewModel: ReviewViewModel = viewModel()
    val application = LocalContext.current.applicationContext as Application

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ReviewGroupListRoute> {
                ReviewGroupListScreen(
                    onGroupClick = { backStack.add(ReviewGroupDetailRoute(it)) },
                    modifier = modifier,
                    viewModel = listViewModel
                )
            }
            entry<ReviewGroupDetailRoute> { route ->
                val detailViewModel: ReviewGroupDetailViewModel = viewModel(
                    factory = ReviewGroupDetailViewModel.factory(application, route.id)
                )
                val group by detailViewModel.group.collectAsState()
                val words by detailViewModel.words.collectAsState()
                val dueCount by detailViewModel.dueCount.collectAsState()
                LaunchedEffect(detailViewModel) {
                    while (true) {
                        detailViewModel.refreshNow()
                        delay(60_000)
                    }
                }
                ReviewGroupDetailScreen(
                    group = group,
                    words = words,
                    dueCount = dueCount,
                    onBack = { backStack.removeLastOrNull() },
                    onAddWords = { backStack.add(PickWordsRoute(route.id)) },
                    onReview = { backStack.add(ReviewSessionRoute(route.id)) },
                    onRemoveWord = detailViewModel::removeWord,
                    onDeleteGroup = {
                        detailViewModel.deleteGroup { backStack.removeLastOrNull() }
                    },
                    modifier = modifier
                )
            }
            entry<ReviewSessionRoute> { route ->
                val sessionViewModel: ReviewSessionViewModel = viewModel(
                    factory = ReviewSessionViewModel.factory(application, route.groupId)
                )
                val state by sessionViewModel.state.collectAsState()
                ReviewSessionScreen(
                    state = state,
                    onReveal = sessionViewModel::reveal,
                    onGrade = sessionViewModel::grade,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = modifier
                )
            }
            entry<PickWordsRoute> { route ->
                val pickViewModel: PickWordsViewModel = viewModel(
                    factory = PickWordsViewModel.factory(application, route.groupId)
                )
                val words by pickViewModel.words.collectAsState()
                val selected by pickViewModel.selected.collectAsState()
                PickWordsScreen(
                    words = words,
                    selected = selected,
                    onToggle = pickViewModel::toggle,
                    onConfirm = { pickViewModel.confirm { backStack.removeLastOrNull() } },
                    onBack = { backStack.removeLastOrNull() },
                    modifier = modifier
                )
            }
        }
    )
}