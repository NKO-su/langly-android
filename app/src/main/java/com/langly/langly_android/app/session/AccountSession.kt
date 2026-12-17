package com.langly.langly_android.app.session

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.langly.langly_android.app.LoadingScreen
import com.langly.langly_android.core.database.AppDatabase

@Composable
internal fun AccountSession(
    accountKey: String,
    sessions: SessionViewModelStores,
    content: @Composable () -> Unit
) {
    val activity = LocalActivity.current as ComponentActivity
    val appContext = LocalContext.current.applicationContext
    var ready by remember(accountKey) { mutableStateOf(AppDatabase.isOpenFor(accountKey)) }

    LaunchedEffect(accountKey) {
        AppDatabase.openFor(appContext, accountKey)
        ready = true
    }

    if (ready) {
        val owner = remember(accountKey) {
            SessionViewModelStoreOwner(sessions.storeFor(accountKey), activity)
        }
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
            content()
        }
    } else {
        LoadingScreen()
    }
}