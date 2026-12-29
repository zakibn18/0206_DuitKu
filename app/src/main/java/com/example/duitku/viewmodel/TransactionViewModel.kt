package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.modeldata.TransactionDto
import com.example.duitku.modeldata.TransactionFormOptions
import com.example.duitku.modeldata.TransactionRequest
import com.example.duitku.modeldata.WalletOption
import com.example.duitku.repositori.TransactionRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransactionUiState(
    val loading: Boolean = false,
    val items: List<TransactionDto> = emptyList(),
    val errorResId: Int? = null,
    val search: String = "",
    val typeFilter: String? = null,
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val formLoading: Boolean = false,
    val formSaving: Boolean = false,
    val formSaved: Boolean = false,
    val formErrorResId: Int? = null,
    val amountErrorResId: Int? = null,
    val dateErrorResId: Int? = null,
    val walletErrorResId: Int? = null,
    val categoryErrorResId: Int? = null,
    val transactionId: String? = null,
    val type: String = "expense",
    val amount: String = "",
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date()),
    val walletId: String = "",
    val categoryId: String = "",
    val note: String = "",
    val wallets: List<WalletOption> = emptyList(),
    val categories: List<CategoryOption> = emptyList(),
    val deletingId: String? = null
)

class TransactionViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState = _uiState.asStateFlow()
    private var listJob: Job? = null
    private var formJob: Job? = null

    fun loadTransactions() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            val current = _uiState.value
            _uiState.value = current.copy(loading = true, errorResId = null)
            _uiState.value = when (val result = repository.list(current.month, current.year)) {
                is ApiResult.Success -> _uiState.value.copy(loading = false, items = result.data)
                is ApiResult.Error -> _uiState.value.copy(loading = false, errorResId = result.messageResId)
            }
        }
    }

    fun previousMonth() = changeMonth(-1)
    fun nextMonth() = changeMonth(1)
    private fun changeMonth(offset: Int) {
        val calendar = Calendar.getInstance().apply { set(_uiState.value.year, _uiState.value.month - 1, 1); add(Calendar.MONTH, offset) }
        _uiState.value = _uiState.value.copy(month = calendar.get(Calendar.MONTH) + 1, year = calendar.get(Calendar.YEAR), items = emptyList())
        loadTransactions()
    }

    fun setSearch(value: String) { _uiState.value = _uiState.value.copy(search = value) }
    fun setTypeFilter(value: String?) { _uiState.value = _uiState.value.copy(typeFilter = value) }

    fun beginForm(id: String?) {
        formJob?.cancel()
        _uiState.value = _uiState.value.copy(
            formLoading = true,
            formSaving = false,
            formSaved = false,
            formErrorResId = null,
            amountErrorResId = null,
            dateErrorResId = null,
            walletErrorResId = null,
            categoryErrorResId = null,
            transactionId = id,
            type = "expense",
            amount = "",
            date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date()),
            walletId = "",
            categoryId = "",
            note = "",
            wallets = emptyList(),
            categories = emptyList()
        )
        formJob = viewModelScope.launch {
            val optionsResult = repository.formOptions()
            if (optionsResult !is ApiResult.Success) {
                val error = optionsResult as ApiResult.Error
                _uiState.value = _uiState.value.copy(formLoading = false, formErrorResId = error.messageResId)
                return@launch
            }
            val options = optionsResult.data
            if (id == null) {
                _uiState.value = _uiState.value.copy(formLoading = false, wallets = options.wallets, categories = options.categories)
                return@launch
            }
            when (val result = repository.get(id)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.withForm(result.data, options)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(formLoading = false, formErrorResId = result.messageResId)
            }
        }
    }

    private fun TransactionUiState.withForm(value: TransactionDto, options: TransactionFormOptions) = copy(
        formLoading = false,
        type = value.type,
        amount = value.amount.toMoneyInput(),
        date = value.transactionDate,
        walletId = value.walletId,
        categoryId = value.categoryId,
        note = value.note.orEmpty(),
        wallets = options.wallets,
        categories = options.categories
    )

    fun setType(value: String) {
        val current = _uiState.value
        val categoryId = current.categories.firstOrNull { it.id == current.categoryId && it.type == value }?.id.orEmpty()
        _uiState.value = current.copy(type = value, categoryId = categoryId, categoryErrorResId = null)
    }
    fun setAmount(value: String) { _uiState.value = _uiState.value.copy(amount = value, amountErrorResId = null) }
    fun setDate(value: String) { _uiState.value = _uiState.value.copy(date = value, dateErrorResId = null) }
    fun setWallet(value: String) { _uiState.value = _uiState.value.copy(walletId = value, walletErrorResId = null) }
    fun setCategory(value: String) { _uiState.value = _uiState.value.copy(categoryId = value, categoryErrorResId = null) }
    fun setNote(value: String) { _uiState.value = _uiState.value.copy(note = value) }

    fun save() = viewModelScope.launch {
        val current = _uiState.value
        val amount = current.amount.trim().replace(',', '.').toDoubleOrNull()
        val dateValid = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }.parse(current.date)?.let { SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(it) == current.date } == true }.getOrDefault(false)
        val amountError = if (amount == null || !amount.isFinite() || amount <= 0) R.string.transaction_error_amount else null
        val dateError = if (!dateValid) R.string.transaction_error_date else null
        val walletError = if (current.wallets.none { it.id == current.walletId }) R.string.transaction_error_wallet else null
        val categoryError = if (current.categories.none { it.id == current.categoryId && it.type == current.type }) R.string.transaction_error_category else null
        if (amountError != null || dateError != null || walletError != null || categoryError != null) {
            _uiState.value = current.copy(amountErrorResId = amountError, dateErrorResId = dateError, walletErrorResId = walletError, categoryErrorResId = categoryError)
            return@launch
        }
        _uiState.value = current.copy(formSaving = true, formErrorResId = null)
        val request = TransactionRequest(current.walletId, current.categoryId, current.type, amount!!, current.date, current.note.trim().ifEmpty { null })
        when (val result = repository.save(current.transactionId, request)) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(formSaving = false, formSaved = true)
                loadTransactions()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(formSaving = false, formErrorResId = result.messageResId)
        }
    }

    fun delete(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(deletingId = id, errorResId = null)
        when (val result = repository.delete(id)) {
            is ApiResult.Success -> loadTransactions()
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
        _uiState.value = _uiState.value.copy(deletingId = null)
    }

    fun clearFormResult() { _uiState.value = _uiState.value.copy(formSaved = false) }

    companion object {
        fun factory(repository: TransactionRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = TransactionViewModel(repository) as T
        }
    }
}
