package com.langly.langly_android.auth.ui

sealed interface AuthState {
    data object Loading : AuthState
    data object LoggedOut : AuthState
    data class LoggedIn(val accountKey: String) : AuthState
}