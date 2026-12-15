package com.langly.langly_android.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.rememberNavBackStack
import com.langly.langly_android.app.bars.MainBottomBar
import com.langly.langly_android.app.bars.MainTopBar
import com.langly.langly_android.app.navigation.ArticleDetailRoute
import com.langly.langly_android.app.navigation.ArticleListRoute
import com.langly.langly_android.app.navigation.MainTab
import com.langly.langly_android.app.navigation.ReviewGroupListRoute
import com.langly.langly_android.app.navigation.WordListRoute
import com.langly.langly_android.auth.data.TokenManager
import com.langly.langly_android.auth.ui.AuthState
import com.langly.langly_android.settings.SettingsScreen
import com.langly.langly_android.translate.fab.TranslateFab
import com.langly.langly_android.translate.state.WordPopupViewModel
import kotlinx.coroutines.launch

@Composable
fun LanglyApp(onLogout: suspend () -> Unit) {
    val authFlow = remember { TokenManager.authState }
    val authState by authFlow.collectAsState(initial = AuthState.Loading)

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.READ) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val readBackStack = rememberNavBackStack(ArticleListRoute)
    val wordsBackStack = rememberNavBackStack(WordListRoute)
    val reviewBackStack = rememberNavBackStack(ReviewGroupListRoute)
    val scope = rememberCoroutineScope()

    val popupViewModel: WordPopupViewModel = viewModel()
    val density = LocalDensity.current
    var bottomBarHeight by remember { mutableStateOf(0.dp) }

    LaunchedEffect(authState) {
        if (authState == AuthState.LoggedOut) {
            readBackStack.clear()
            readBackStack.add(ArticleListRoute)
            wordsBackStack.clear()
            wordsBackStack.add(WordListRoute)
            reviewBackStack.clear()
            reviewBackStack.add(ReviewGroupListRoute)
            selectedTab = MainTab.READ
            showSettings = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                if (authState == AuthState.LoggedIn &&
                    (selectedTab == MainTab.WORDS || readBackStack.lastOrNull() !is ArticleDetailRoute)
                ) {
                    MainTopBar(onOpenSettings = { showSettings = true })
                }
            },
            bottomBar = {
                if (authState == AuthState.LoggedIn) {
                    Box(
                        Modifier.onSizeChanged {
                            bottomBarHeight = with(density) { it.height.toDp() }
                        }
                    ) {
                        MainBottomBar(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                }
            }
        ) { innerPadding ->

            when (authState) {
                AuthState.Loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))

                AuthState.LoggedIn -> MainContent(
                    selectedTab = selectedTab,
                    readBackStack = readBackStack,
                    wordsBackStack = wordsBackStack,
                    reviewBackStack = reviewBackStack,
                    popupViewModel = popupViewModel,
                    innerPadding = innerPadding
                )

                AuthState.LoggedOut -> AuthScreens(modifier = Modifier.padding(innerPadding))
            }
        }

        if (authState == AuthState.LoggedIn) {
            TranslateFab(
                viewModel = popupViewModel,
                bottomPadding = bottomBarHeight
            )
        }

        if (authState == AuthState.LoggedIn && showSettings) {
            SettingsScreen(
                onBack = { showSettings = false },
                onLogout = { scope.launch { onLogout() } }
            )
        }
    }
}