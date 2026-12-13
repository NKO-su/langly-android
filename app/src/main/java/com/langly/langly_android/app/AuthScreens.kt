package com.langly.langly_android.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.langly.langly_android.auth.ui.login.LoginScreen
import com.langly.langly_android.auth.ui.register.RegisterScreen
import kotlinx.serialization.Serializable

@Serializable
private data object LoginRoute : NavKey

@Serializable
private data object RegisterRoute : NavKey

@Composable
fun AuthScreens(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(LoginRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(
                    modifier = modifier,
                    onLoginSuccess = { },
                    onGoToRegister = { backStack.add(RegisterRoute) }
                )
            }
            entry<RegisterRoute> {
                RegisterScreen(
                    modifier = modifier,
                    onBackToLogin = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}