package com.langly.langly_android.app

import androidx.compose.foundation.layout.Box
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.rememberNavBackStack
import com.langly.langly_android.app.bars.BottomBarPillHeight
import com.langly.langly_android.app.bars.BottomBarTopPadding
import com.langly.langly_android.app.bars.BottomBarWidth
import com.langly.langly_android.app.bars.MainBottomBar
import com.langly.langly_android.app.bars.MainTopBar
import com.langly.langly_android.app.navigation.ArticleDetailRoute
import com.langly.langly_android.app.navigation.ArticleListRoute
import com.langly.langly_android.app.navigation.MainTab
import com.langly.langly_android.app.navigation.ReviewGroupListRoute
import com.langly.langly_android.app.navigation.WordListRoute
import com.langly.langly_android.settings.SettingsScreen
import com.langly.langly_android.translate.fab.SCREEN_MARGIN
import com.langly.langly_android.translate.fab.TranslateFab
import com.langly.langly_android.translate.state.WordPopupViewModel
import kotlinx.coroutines.launch

@Composable
internal fun SignedInApp(onLogout: suspend () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val readBackStack = rememberNavBackStack(ArticleListRoute)
    val wordsBackStack = rememberNavBackStack(WordListRoute)
    val reviewBackStack = rememberNavBackStack(ReviewGroupListRoute)
    val scope = rememberCoroutineScope()

    val popupViewModel: WordPopupViewModel = viewModel()
    val density = LocalDensity.current
    var bottomBarHeight by remember { mutableStateOf(0.dp) }
    var barVisible by remember { mutableStateOf(true) }

    val hideThresholdPx = with(density) { 14.dp.toPx() }
    val showThresholdPx = with(density) { 10.dp.toPx() }
    val barScroll = remember(hideThresholdPx, showThresholdPx) {
        object : NestedScrollConnection {
            var accumulated = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                if (accumulated * dy < 0f) accumulated = 0f
                accumulated += dy
                if (accumulated < -hideThresholdPx) barVisible = false
                if (accumulated > showThresholdPx) barVisible = true
                return Offset.Zero
            }
        }
    }

    val cardOpen by popupViewModel.isCardOpen.collectAsState()

    LaunchedEffect(selectedTab, readBackStack.size, cardOpen) {
        barVisible = true
    }

    val barOffset by animateDpAsState(
        targetValue = if (barVisible) 0.dp else bottomBarHeight,
        animationSpec = tween(280),
        label = "barOffset"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val pairEndMargin = ((maxWidth - BottomBarWidth) / 2)
            .coerceAtLeast(0.dp)
        val buttonEndMargin by animateDpAsState(
            targetValue = if (barVisible) pairEndMargin else SCREEN_MARGIN,
            animationSpec = tween(280),
            label = "buttonEndMargin"
        )
        val buttonBottomMargin = (bottomBarHeight - BottomBarTopPadding - BottomBarPillHeight)
            .coerceAtLeast(0.dp)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(barScroll),
            topBar = {
                val articleOpen = (selectedTab == MainTab.HOME || selectedTab == MainTab.READ) &&
                        readBackStack.lastOrNull() is ArticleDetailRoute
                MainTopBar(
                    onOpenSettings = { showSettings = true },
                    onBack = if (articleOpen) {
                        { readBackStack.removeLastOrNull() }
                    } else {
                        null
                    }
                )
            }
        ) { innerPadding ->
            MainContent(
                selectedTab = selectedTab,
                readBackStack = readBackStack,
                wordsBackStack = wordsBackStack,
                reviewBackStack = reviewBackStack,
                popupViewModel = popupViewModel,
                innerPadding = innerPadding,
                bottomInset = bottomBarHeight
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged {
                    bottomBarHeight = with(density) { it.height.toDp() }
                }
                .offset(y = barOffset)
        ) {
            MainBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }

        TranslateFab(
            viewModel = popupViewModel,
            bottomPadding = bottomBarHeight,
            buttonEndMargin = buttonEndMargin,
            buttonBottomMargin = buttonBottomMargin
        )

        if (showSettings) {
            SettingsScreen(
                onBack = { showSettings = false },
                onLogout = { scope.launch { onLogout() } }
            )
        }
    }
}