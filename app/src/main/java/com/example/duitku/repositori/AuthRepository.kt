package com.example.duitku.data.repository

import com.example.duitku.R
import com.example.duitku.data.local.SessionManager
import com.example.duitku.data.model.ApiResponse
import com.example.duitku.data.model.ApiResult
import com.example.duitku.data.model.LoginData
import com.example.duitku.data.model.LoginRequest
import com.example.duitku.data.model.RegisterData
import com.example.duitku.data.model.RegisterRequest
import com.example.duitku.data.model.UserSession
import com.example.duitku.data.remote.AuthApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class AuthRepository(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()

    val sessionFlow: Flow<UserSession?> = sessionManager.sessionFlow
    val sessionExpiredEvent: SharedFlow<Unit> = sessionManager.sessionExpiredEvent

    suspend fun login(email: String, password: String): ApiResult<LoginData> {
        val result = safeApiCall {
            authApiService.login(LoginRequest(email.trim(), password))
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun register(name: String, email: String, password: String): ApiResult<RegisterData> {
        return safeApiCall {
            authApiService.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun logout() {
        sessionManager.clearSession(notifyExpired = false)
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): ApiResult<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(data = body.data, message = body.message)
            } else {
                val serverMessage = body?.message ?: parseErrorMessage(response.errorBody()?.string())
                ApiResult.Error(
                    messageResId = mapHttpCodeToStringRes(response.code()),
                    serverMessage = serverMessage,
                    code = response.code()
                )
            }
        } catch (_: SocketTimeoutException) {
            ApiResult.Error(messageResId = R.string.error_timeout)
        } catch (_: IOException) {
            ApiResult.Error(messageResId = R.string.error_network)
        } catch (_: Exception) {
            ApiResult.Error(messageResId = R.string.error_unknown)
        }
    }

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            gson.fromJson(errorJson, ApiResponse::class.java)?.message
        } catch (_: Exception) {
            null
        }
    }

    private fun mapHttpCodeToStringRes(code: Int): Int = when (code) {
        400 -> R.string.error_bad_request
        401 -> R.string.error_unauthorized
        403 -> R.string.error_forbidden
        404 -> R.string.error_not_found
        409 -> R.string.error_conflict
        in 500..599 -> R.string.error_server
        else -> R.string.error_unknown
    }
}
