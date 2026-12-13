package com.langly.langly_android.auth.data

import com.langly.langly_android.auth.data.dto.AuthResponse
import com.langly.langly_android.auth.data.dto.LoginRequest
import com.langly.langly_android.auth.data.dto.RefreshRequest
import com.langly.langly_android.auth.data.dto.RegisterRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @POST("api/auth/resend-verification")
    suspend fun resendVerification(@Query("email") email: String): Response<ResponseBody>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshRequest): Response<ResponseBody>
}