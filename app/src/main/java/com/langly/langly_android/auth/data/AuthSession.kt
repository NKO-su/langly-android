package com.langly.langly_android.auth.data

import android.content.Intent

object AuthSession {

    private val repository by lazy { AuthRepository() }

    suspend fun handleRedirect(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme != "ourilang" || uri.host != "auth") return

        val access = uri.getQueryParameter("access")
        val refresh = uri.getQueryParameter("refresh")
        if (access.isNullOrBlank() || refresh.isNullOrBlank()) return

        repository.saveTokens(access, refresh)
    }

    suspend fun logout() {
        repository.logout()
    }
}