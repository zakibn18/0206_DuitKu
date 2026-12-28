package com.example.duitku

import android.app.Application
import com.example.duitku.repositori.SessionManager
import com.example.duitku.apiservice.ApiClient
import com.example.duitku.repositori.AuthRepository
import com.example.duitku.repositori.DashboardRepository
import com.example.duitku.repositori.TransactionRepository

class DuitKuApplication : Application() {
    val sessionManager: SessionManager by lazy { SessionManager(applicationContext) }
    val apiClient: ApiClient by lazy { ApiClient(sessionManager) }
    val authRepository: AuthRepository by lazy {
        AuthRepository(
            authApiService = apiClient.authApiService,
            sessionManager = sessionManager
        )
    }
    val dashboardRepository: DashboardRepository by lazy { DashboardRepository(apiClient.dashboardApiService) }
    val transactionRepository: TransactionRepository by lazy { TransactionRepository(apiClient.transactionApiService) }
}
