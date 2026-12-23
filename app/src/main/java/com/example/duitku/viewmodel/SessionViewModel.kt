package com.example.duitku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.data.model.UserSession
import com.example.duitku.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SessionUiState(
    val isLoading: Boolean = true,
    val session: UserSession? = null
)

class SessionViewModel(
    authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<SessionUiState> = authRepository.sessionFlow
        .map { session -> SessionUiState(isLoading = false, session = session) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SessionUiState(isLoading = true)
        )

    val sessionExpiredEvent: SharedFlow<Unit> = authRepository.sessionExpiredEvent

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SessionViewModel(authRepository) as T
                }
            }
        }
    }
}
