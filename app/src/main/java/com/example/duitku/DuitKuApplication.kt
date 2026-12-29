package com.example.duitku

import android.app.Application
import com.example.duitku.repositori.SessionManager
import com.example.duitku.apiservice.ApiClient
import com.example.duitku.repositori.AuthRepository
import com.example.duitku.repositori.DashboardRepository
import com.example.duitku.repositori.TransactionRepository
import com.example.duitku.repositori.BudgetRepository
import com.example.duitku.repositori.SavingsGoalRepository
import com.example.duitku.repositori.WalletRepository
import com.example.duitku.repositori.CategoryRepository
import com.example.duitku.repositori.AdminRepository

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
    val budgetRepository: BudgetRepository by lazy { BudgetRepository(apiClient.budgetApiService, apiClient.transactionApiService) }
    val savingsGoalRepository: SavingsGoalRepository by lazy { SavingsGoalRepository(apiClient.savingsGoalApiService) }
    val walletRepository: WalletRepository by lazy { WalletRepository(apiClient.walletApiService) }
    val categoryRepository: CategoryRepository by lazy { CategoryRepository(apiClient.transactionApiService) }
    val adminRepository: AdminRepository by lazy { AdminRepository(apiClient.adminApiService) }
}
