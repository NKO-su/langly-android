package com.langly.langly_android.auth.data

import com.langly.langly_android.auth.data.dto.LoginRequest
import com.langly.langly_android.auth.data.dto.RefreshRequest
import com.langly.langly_android.auth.data.dto.RegisterRequest
import com.langly.langly_android.core.network.RetrofitInstance

class AuthRepository(
    private val api: AuthApi = RetrofitInstance.retrofit.create(AuthApi::class.java)
) {

    suspend fun login(email: String, password: String) {
        val response = api.login(LoginRequest(email, password))
        saveTokens(response.accessToken, response.refreshToken)
    }

    suspend fun register(email: String, password: String): Boolean =
        api.register(RegisterRequest(email, password)).isSuccessful

    suspend fun resendVerification(email: String): Boolean =
        api.resendVerification(email).isSuccessful

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        TokenManager.saveTokens(accessToken, refreshToken)
    }

    suspend fun logout() {
        try {
            val refresh = TokenManager.getRefreshToken()
            if (refresh != null) {
                api.logout(RefreshRequest(refresh))
            }
        } catch (e: Exception) {
        }
        TokenManager.clearTokens()
    }
}