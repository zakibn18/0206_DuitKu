package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.SavingsDepositRequest
import com.example.duitku.modeldata.SavingsGoalListData
import com.example.duitku.modeldata.SavingsGoalRequest
import com.example.duitku.modeldata.SavingsGoalSingleData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SavingsGoalApiService {
    @GET("savings-goals") suspend fun goals(): Response<ApiResponse<SavingsGoalListData>>
    @POST("savings-goals") suspend fun create(@Body request: SavingsGoalRequest): Response<ApiResponse<SavingsGoalSingleData>>
    @PUT("savings-goals/{id}") suspend fun update(@Path("id") id: String, @Body request: SavingsGoalRequest): Response<ApiResponse<SavingsGoalSingleData>>
    @PATCH("savings-goals/{id}/deposit") suspend fun deposit(@Path("id") id: String, @Body request: SavingsDepositRequest): Response<ApiResponse<SavingsGoalSingleData>>
    @DELETE("savings-goals/{id}") suspend fun delete(@Path("id") id: String): Response<ApiResponse<Any>>
}
