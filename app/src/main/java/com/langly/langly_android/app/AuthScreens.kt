package com.langly.langly_android.app

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.langly.langly_android.auth.login.LoginScreen
import com.langly.langly_android.auth.register.RegisterScreen

@Composable
fun AuthScreens(modifier: Modifier = Modifier) {
    var showRegister by remember { mutableStateOf(false) }

    BackHandler(enabled = showRegister) {
        showRegister = false
    }

    if (showRegister) {
        RegisterScreen(
            modifier = modifier,
            onBackToLogin = { showRegister = false }
        )
    } else {
        LoginScreen(
            modifier = modifier,
            onLoginSuccess = { },
            onGoToRegister = { showRegister = true }
        )
    }
}