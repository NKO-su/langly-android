package com.langly.langly_android.core.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private lateinit var tokenProvider: TokenProvider

    fun init(tokenProvider: TokenProvider) {
        this.tokenProvider = tokenProvider
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val plainRetrofit: Retrofit by lazy {
        build(
            OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .build()
        )
    }

    val retrofit: Retrofit by lazy {
        build(
            OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenProvider))
                .addInterceptor(loggingInterceptor)
                .authenticator(TokenAuthenticator(tokenProvider))
                .build()
        )
    }

    private fun build(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}