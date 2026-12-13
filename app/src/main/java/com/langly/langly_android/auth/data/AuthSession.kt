package com.langly.langly_android.auth.data

import android.content.Intent
import com.langly.langly_android.auth.data.dto.RefreshRequest
import com.langly.langly_android.core.network.RetrofitInstance

object AuthSession {

    suspend fun handleRedirect(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme != "ourilang" || uri.host != "auth") return

        val access = uri.getQueryParameter("access")
        val refresh = uri.getQueryParameter("refresh")
        if (access.isNullOrBlank() || refresh.isNullOrBlank()) return

        TokenManager.saveTokens(access, refresh)
    }

    suspend fun logout() {
        try {
            val refresh = TokenManager.getRefreshToken()
            if (refresh != null) {
                RetrofitInstance.authApi.logout(RefreshRequest(refresh))
            }
        } catch (e: Exception) {
        }
        TokenManager.clearTokens()
    }
}