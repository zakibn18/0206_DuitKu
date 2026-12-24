package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.LoginData
import com.example.duitku.modeldata.LoginRequest
import com.example.duitku.modeldata.RefreshTokenData
import com.example.duitku.modeldata.RefreshTokenRequest
import com.example.duitku.modeldata.RegisterData
import com.example.duitku.modeldata.RegisterRequest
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
