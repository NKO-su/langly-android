package com.langly.langly_android.core.network

interface TokenProvider {
    fun accessToken(): String?
    fun refreshAccessToken(): String?
}