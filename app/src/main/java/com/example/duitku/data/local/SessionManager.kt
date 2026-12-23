package com.example.duitku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.duitku.data.model.UserDto
import com.example.duitku.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "duitku_session"
)

interface TokenStorage {
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun updateAccessToken(accessToken: String)
    suspend fun clearSession(notifyExpired: Boolean = false)
}

class SessionManager(private val context: Context) : TokenStorage {

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val accessToken = prefs[KEY_ACCESS_TOKEN] ?: return@map null
        val refreshToken = prefs[KEY_REFRESH_TOKEN] ?: return@map null
        val userId = prefs[KEY_USER_ID] ?: return@map null
        val name = prefs[KEY_USER_NAME].orEmpty()
        val email = prefs[KEY_USER_EMAIL].orEmpty()
        val role = prefs[KEY_USER_ROLE].orEmpty()

        if (accessToken.isBlank() || refreshToken.isBlank() || userId.isBlank()) {
            null
        } else {
            UserSession(
                accessToken = accessToken,
                refreshToken = refreshToken,
                userId = userId,
                name = name,
                email = email,
                role = role
            )
        }
    }

    override suspend fun getAccessToken(): String? {
        return context.sessionDataStore.data.first()[KEY_ACCESS_TOKEN]
    }

    override suspend fun getRefreshToken(): String? {
        return context.sessionDataStore.data.first()[KEY_REFRESH_TOKEN]
    }

    suspend fun saveSession(accessToken: String, refreshToken: String, user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            prefs[KEY_USER_ROLE] = user.role
        }
    }

    override suspend fun updateAccessToken(accessToken: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
        }
    }

    override suspend fun clearSession(notifyExpired: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
        if (notifyExpired) {
            _sessionExpiredEvent.tryEmit(Unit)
        }
    }

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
    }
}
