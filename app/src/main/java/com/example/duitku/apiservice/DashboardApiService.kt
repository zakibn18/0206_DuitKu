package com.example.duitku.apiservice

import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.BudgetSummaryData
import com.example.duitku.modeldata.TransactionSummaryData
import com.example.duitku.modeldata.WalletSummaryData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface DashboardApiService {
    @GET("wallets") suspend fun wallets(): Response<ApiResponse<WalletSummaryData>>
    @GET("transactions") suspend fun transactions(@Query("month") month: Int, @Query("year") year: Int): Response<ApiResponse<TransactionSummaryData>>
    @GET("budgets") suspend fun budgets(@Query("month") month: Int, @Query("year") year: Int): Response<ApiResponse<BudgetSummaryData>>
}
