package com.langly.langly_android.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.langly.langly_android.app.session.AccountSession
import com.langly.langly_android.app.session.SessionViewModelStores
import com.langly.langly_android.auth.data.TokenManager
import com.langly.langly_android.auth.ui.AuthState
import com.langly.langly_android.core.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LanglyApp(onLogout: suspend () -> Unit) {
    val authFlow = remember { TokenManager.authState }
    val authState by authFlow.collectAsState(initial = AuthState.Loading)
    val sessions: SessionViewModelStores = viewModel()

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.LoggedIn -> sessions.clearExcept(state.accountKey)
            AuthState.LoggedOut -> {
                sessions.clearExcept(null)
                withContext(Dispatchers.IO) { AppDatabase.closeCurrent() }
            }
            AuthState.Loading -> Unit
        }
    }

    when (val state = authState) {
        AuthState.Loading -> Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        }

        AuthState.LoggedOut -> Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            AuthScreens(modifier = Modifier.padding(innerPadding))
        }

        is AuthState.LoggedIn -> AccountSession(
            accountKey = state.accountKey,
            sessions = sessions
        ) {
            SignedInApp(onLogout = onLogout)
        }
    }
}