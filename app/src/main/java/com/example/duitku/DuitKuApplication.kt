package com.example.duitku

import android.app.Application
import com.example.duitku.data.local.SessionManager
import com.example.duitku.data.remote.ApiClient
import com.example.duitku.data.repository.AuthRepository

class DuitKuApplication : Application() {
    val sessionManager: SessionManager by lazy { SessionManager(applicationContext) }
    val apiClient: ApiClient by lazy { ApiClient(sessionManager) }
    val authRepository: AuthRepository by lazy {
        AuthRepository(
            authApiService = apiClient.authApiService,
            sessionManager = sessionManager
        )
    }
}
