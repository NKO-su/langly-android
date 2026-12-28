package com.langly.langly_android.auth.ui.register

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isResending: Boolean = false,
    val resendMessage: String? = null
)