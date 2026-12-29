package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.WalletListData
import com.example.duitku.modeldata.WalletRequest
import com.example.duitku.modeldata.WalletSingleData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface WalletApiService {
    @GET("wallets") suspend fun wallets(): Response<ApiResponse<WalletListData>>
    @POST("wallets") suspend fun create(@Body request: WalletRequest): Response<ApiResponse<WalletSingleData>>
    @PUT("wallets/{id}") suspend fun update(@Path("id") id: String, @Body request: WalletRequest): Response<ApiResponse<WalletSingleData>>
    @DELETE("wallets/{id}") suspend fun delete(@Path("id") id: String): Response<ApiResponse<Any>>
}
