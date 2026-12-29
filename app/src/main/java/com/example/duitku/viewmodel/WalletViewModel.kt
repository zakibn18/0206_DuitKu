package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.WalletDto
import com.example.duitku.modeldata.WalletRequest
import com.example.duitku.repositori.WalletRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WalletUiState(
    val loading: Boolean = false,
    val items: List<WalletDto> = emptyList(),
    val totalBalance: Double = 0.0,
    val errorResId: Int? = null,
    val search: String = "",
    val formSaving: Boolean = false,
    val formSaved: Boolean = false,
    val formErrorResId: Int? = null,
    val walletId: String? = null,
    val name: String = "",
    val type: String = "Tunai",
    val balance: String = "0",
    val nameErrorResId: Int? = null,
    val balanceErrorResId: Int? = null,
    val deletingId: String? = null
)

class WalletViewModel(private val repository: WalletRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState = _uiState.asStateFlow()
    private var listJob: Job? = null

    fun loadWallets() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
            when (val result = repository.list()) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, items = result.data.wallets, totalBalance = result.data.totalBalance)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
            }
        }
    }

    fun setSearch(value: String) { _uiState.value = _uiState.value.copy(search = value) }

    fun beginForm(id: String?) {
        val existing = id?.let { wanted -> _uiState.value.items.firstOrNull { it.id == wanted } }
        _uiState.value = _uiState.value.copy(
            walletId = id,
            name = existing?.name.orEmpty(),
            type = existing?.type ?: "Tunai",
            balance = existing?.balance?.toMoneyInput() ?: "0",
            formSaving = false,
            formSaved = false,
            formErrorResId = if (id != null && existing == null) R.string.error_not_found else null,
            nameErrorResId = null,
            balanceErrorResId = null
        )
    }

    fun setName(value: String) { _uiState.value = _uiState.value.copy(name = value, nameErrorResId = null) }
    fun setType(value: String) { _uiState.value = _uiState.value.copy(type = value) }
    fun setBalance(value: String) { _uiState.value = _uiState.value.copy(balance = value, balanceErrorResId = null) }

    fun save() = viewModelScope.launch {
        val current = _uiState.value
        val balance = current.balance.trim().replace(',', '.').toDoubleOrNull()
        val nameError = if (current.name.isBlank() || current.name.trim().length > 50) R.string.wallet_error_name else null
        val balanceError = if (balance == null || !balance.isFinite() || balance < 0) R.string.wallet_error_balance else null
        if (nameError != null || balanceError != null) {
            _uiState.value = current.copy(nameErrorResId = nameError, balanceErrorResId = balanceError)
            return@launch
        }
        _uiState.value = current.copy(formSaving = true, formErrorResId = null)
        val request = WalletRequest(current.name.trim(), current.type, balance!!)
        val result = current.walletId?.let { repository.update(it, request) } ?: repository.create(request)
        when (result) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(formSaving = false, formSaved = true)
                loadWallets()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(formSaving = false, formErrorResId = result.messageResId)
        }
    }

    fun delete(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(deletingId = id, errorResId = null)
        when (val result = repository.delete(id)) {
            is ApiResult.Success -> loadWallets()
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
        _uiState.value = _uiState.value.copy(deletingId = null)
    }

    fun clearFormResult() { _uiState.value = _uiState.value.copy(formSaved = false) }

    companion object {
        fun factory(repository: WalletRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = WalletViewModel(repository) as T
        }
    }
}
