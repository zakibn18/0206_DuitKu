package com.example.duitku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.data.model.ApiResult
import com.example.duitku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(val isLoading: Boolean = false, val errorResId: Int? = null, val errorMessage: String? = null, val registered: Boolean = false)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState(errorResId = R.string.auth_error_email_invalid); return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState(errorResId = R.string.auth_error_password_short); return
        }
        submit { repository.login(email, password) }
    }

    fun register(name: String, email: String, password: String, confirmation: String) {
        if (name.isBlank()) { _uiState.value = AuthUiState(errorResId = R.string.auth_error_name_required); return }
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState(errorResId = R.string.auth_error_email_invalid); return
        }
        if (password.length < 6) { _uiState.value = AuthUiState(errorResId = R.string.auth_error_password_short); return }
        if (password != confirmation) { _uiState.value = AuthUiState(errorResId = R.string.auth_error_password_mismatch); return }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            _uiState.value = when (val result = repository.register(name, email, password)) {
                is ApiResult.Success -> AuthUiState(registered = true)
                is ApiResult.Error -> AuthUiState(errorResId = result.messageResId, errorMessage = result.serverMessage)
            }
        }
    }

    private fun submit(call: suspend () -> ApiResult<*>) = viewModelScope.launch {
        _uiState.value = AuthUiState(isLoading = true)
        _uiState.value = when (val result = call()) {
            is ApiResult.Success -> AuthUiState()
            is ApiResult.Error -> AuthUiState(errorResId = result.messageResId, errorMessage = result.serverMessage)
        }
    }

    fun clearResult() { _uiState.value = AuthUiState() }

    companion object {
        fun factory(repository: AuthRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AuthViewModel(repository) as T
        }
    }
}
