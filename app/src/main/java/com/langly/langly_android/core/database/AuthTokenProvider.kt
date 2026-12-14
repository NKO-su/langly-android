package com.langly.langly_android.auth.data

import com.langly.langly_android.auth.data.dto.RefreshRequest
import com.langly.langly_android.core.network.RetrofitInstance
import com.langly.langly_android.core.network.TokenProvider
import kotlinx.coroutines.runBlocking
import java.io.IOException

class AuthTokenProvider : TokenProvider {

    private val refreshApi by lazy {
        RetrofitInstance.plainRetrofit.create(AuthApi::class.java)
    }

    override fun accessToken(): String? = runBlocking { TokenManager.getAccessToken() }

    override fun refreshAccessToken(): String? {
        val refreshToken = runBlocking { TokenManager.getRefreshToken() } ?: return null

        val refreshResponse = try {
            runBlocking { refreshApi.refresh(RefreshRequest(refreshToken)) }
        } catch (e: IOException) {
            return null
        }

        if (!refreshResponse.isSuccessful) {
            if (refreshResponse.code() in 400..499) {
                runBlocking { TokenManager.clearTokens() }
            }
            return null
        }

        val body = refreshResponse.body() ?: return null

        runBlocking { TokenManager.saveTokens(body.accessToken, body.refreshToken) }

        return body.accessToken
    }
}