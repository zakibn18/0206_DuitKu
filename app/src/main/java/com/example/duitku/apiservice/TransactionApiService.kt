package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.CategoryOptionsData
import com.example.duitku.modeldata.CategoryRequest
import com.example.duitku.modeldata.CategorySingleData
import com.example.duitku.modeldata.TransactionListData
import com.example.duitku.modeldata.TransactionRequest
import com.example.duitku.modeldata.TransactionSingleData
import com.example.duitku.modeldata.WalletOptionsData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApiService {
    @GET("transactions") suspend fun transactions(@Query("month") month: Int, @Query("year") year: Int): Response<ApiResponse<TransactionListData>>
    @GET("transactions/{id}") suspend fun transaction(@Path("id") id: String): Response<ApiResponse<TransactionSingleData>>
    @POST("transactions") suspend fun create(@Body request: TransactionRequest): Response<ApiResponse<TransactionSingleData>>
    @PUT("transactions/{id}") suspend fun update(@Path("id") id: String, @Body request: TransactionRequest): Response<ApiResponse<TransactionSingleData>>
    @DELETE("transactions/{id}") suspend fun delete(@Path("id") id: String): Response<ApiResponse<Any>>
    @GET("wallets") suspend fun wallets(): Response<ApiResponse<WalletOptionsData>>
    @GET("categories") suspend fun categories(): Response<ApiResponse<CategoryOptionsData>>
    @POST("categories") suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<CategorySingleData>>
    @PUT("categories/{id}") suspend fun updateCategory(@Path("id") id: String, @Body request: CategoryRequest): Response<ApiResponse<CategorySingleData>>
    @DELETE("categories/{id}") suspend fun deleteCategory(@Path("id") id: String): Response<ApiResponse<Any>>
}
