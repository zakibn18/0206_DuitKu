package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.BudgetListData
import com.example.duitku.modeldata.BudgetRequest
import com.example.duitku.modeldata.BudgetSingleData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BudgetApiService {
    @GET("budgets") suspend fun budgets(@Query("month") month: Int, @Query("year") year: Int): Response<ApiResponse<BudgetListData>>
    @POST("budgets") suspend fun create(@Body request: BudgetRequest): Response<ApiResponse<BudgetSingleData>>
    @PUT("budgets/{id}") suspend fun update(@Path("id") id: String, @Body request: Map<String, Double>): Response<ApiResponse<BudgetSingleData>>
    @DELETE("budgets/{id}") suspend fun delete(@Path("id") id: String): Response<ApiResponse<Any>>
}
