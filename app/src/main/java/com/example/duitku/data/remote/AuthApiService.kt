package com.example.duitku.data.remote

import com.example.duitku.data.model.ApiResponse
import com.example.duitku.data.model.LoginData
import com.example.duitku.data.model.LoginRequest
import com.example.duitku.data.model.RefreshTokenData
import com.example.duitku.data.model.RefreshTokenRequest
import com.example.duitku.data.model.RegisterData
import com.example.duitku.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    // Synchronous Call so OkHttp TokenAuthenticator can execute refresh on its worker thread.
    @POST("auth/refresh")
    fun refreshToken(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshTokenData>>
}
