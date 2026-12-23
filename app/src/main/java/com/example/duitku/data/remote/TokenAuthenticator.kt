package com.example.duitku.data.remote

import com.example.duitku.data.local.TokenStorage
import com.example.duitku.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refreshApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (AuthInterceptor.isPublicAuthPath(response.request.url.encodedPath)) {
            return null
        }

        // Prevent infinite loops if the retried request also returns 401.
        if (responseCount(response) >= MAX_AUTH_RETRIES) {
            runBlocking { tokenStorage.clearSession(notifyExpired = true) }
            return null
        }

        val failedToken = response.request
            .header(AuthInterceptor.HEADER_AUTHORIZATION)
            ?.removePrefix(AuthInterceptor.BEARER_PREFIX)
            ?.trim()

        synchronized(this) {
            val currentToken = runBlocking { tokenStorage.getAccessToken() }

            // Another concurrent request already refreshed the token; reuse it.
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header(
                        AuthInterceptor.HEADER_AUTHORIZATION,
                        "${AuthInterceptor.BEARER_PREFIX}$currentToken"
                    )
                    .build()
            }

            val refreshToken = runBlocking { tokenStorage.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenStorage.clearSession(notifyExpired = true) }
                return null
            }

            val refreshResponse = try {
                refreshApiService.refreshToken(RefreshTokenRequest(refreshToken)).execute()
            } catch (_: IOException) {
                // Keep session on transient network failure so the user is not logged out unexpectedly.
                return null
            }

            val newAccessToken = refreshResponse.body()?.data?.accessToken
            if (refreshResponse.isSuccessful && !newAccessToken.isNullOrBlank()) {
                runBlocking { tokenStorage.updateAccessToken(newAccessToken) }
                return response.request.newBuilder()
                    .header(
                        AuthInterceptor.HEADER_AUTHORIZATION,
                        "${AuthInterceptor.BEARER_PREFIX}$newAccessToken"
                    )
                    .build()
            }

            if (refreshResponse.code() == 401 || refreshResponse.code() == 403) {
                runBlocking { tokenStorage.clearSession(notifyExpired = true) }
            }
            return null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    companion object {
        private const val MAX_AUTH_RETRIES = 2
    }
}
