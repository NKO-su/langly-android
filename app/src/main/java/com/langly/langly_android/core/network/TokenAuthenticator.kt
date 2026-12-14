package com.langly.langly_android.core.network

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(private val tokens: TokenProvider) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null

        val accessToken = tokens.refreshAccessToken() ?: return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()
    }
}