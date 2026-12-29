package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.BudgetDto
import com.example.duitku.modeldata.BudgetRequest
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.repositori.BudgetRepository
import java.util.Calendar
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BudgetUiState(
    val loading: Boolean = false,
    val items: List<BudgetDto> = emptyList(),
    val errorResId: Int? = null,
    val search: String = "",
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val formLoading: Boolean = false,
    val formSaving: Boolean = false,
    val formSaved: Boolean = false,
    val formErrorResId: Int? = null,
    val amountErrorResId: Int? = null,
    val categoryErrorResId: Int? = null,
    val yearErrorResId: Int? = null,
    val budgetId: String? = null,
    val categoryId: String = "",
    val amountLimit: String = "",
    val formMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val formYear: String = Calendar.getInstance().get(Calendar.YEAR).toString(),
    val categories: List<CategoryOption> = emptyList(),
    val deletingId: String? = null
)

class BudgetViewModel(private val repository: BudgetRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState = _uiState.asStateFlow()
    private var listJob: Job? = null
    private var formJob: Job? = null

    fun loadBudgets() {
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
        loadBudgets()
    }

    fun setSearch(value: String) { _uiState.value = _uiState.value.copy(search = value) }

    fun beginForm(id: String?) {
        formJob?.cancel()
        val existing = id?.let { wanted -> _uiState.value.items.firstOrNull { it.id == wanted } }
        _uiState.value = _uiState.value.copy(
            formLoading = id == null,
            formSaving = false,
            formSaved = false,
            formErrorResId = if (id != null && existing == null) R.string.error_not_found else null,
            amountErrorResId = null,
            categoryErrorResId = null,
            yearErrorResId = null,
            budgetId = id,
            categoryId = existing?.categoryId.orEmpty(),
            amountLimit = existing?.amountLimit?.toMoneyInput().orEmpty(),
            formMonth = existing?.month ?: _uiState.value.month,
            formYear = (existing?.year ?: _uiState.value.year).toString(),
            categories = emptyList()
        )
        if (id != null) return
        formJob = viewModelScope.launch {
            when (val result = repository.expenseCategories()) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(formLoading = false, categories = result.data)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(formLoading = false, formErrorResId = result.messageResId)
            }
        }
    }

    fun setCategory(value: String) { _uiState.value = _uiState.value.copy(categoryId = value, categoryErrorResId = null) }
    fun setAmount(value: String) { _uiState.value = _uiState.value.copy(amountLimit = value, amountErrorResId = null) }
    fun setMonth(value: Int) { _uiState.value = _uiState.value.copy(formMonth = value) }
    fun setYear(value: String) { _uiState.value = _uiState.value.copy(formYear = value, yearErrorResId = null) }

    fun save() = viewModelScope.launch {
        val current = _uiState.value
        val amount = current.amountLimit.trim().replace(',', '.').toDoubleOrNull()
        val year = current.formYear.toIntOrNull()
        val amountError = if (amount == null || !amount.isFinite() || amount <= 0) R.string.budget_error_amount else null
        val categoryError = if (current.budgetId == null && current.categories.none { it.id == current.categoryId }) R.string.budget_error_category else null
        val yearError = if (current.budgetId == null && (year == null || year !in 2000..32767)) R.string.budget_error_year else null
        if (amountError != null || categoryError != null || yearError != null) {
            _uiState.value = current.copy(amountErrorResId = amountError, categoryErrorResId = categoryError, yearErrorResId = yearError)
            return@launch
        }
        _uiState.value = current.copy(formSaving = true, formErrorResId = null)
        val result = if (current.budgetId == null) {
            repository.create(BudgetRequest(current.categoryId, current.formMonth, year!!, amount!!))
        } else repository.update(current.budgetId, amount!!)
        when (result) {
            is ApiResult.Success -> {
                val saved = result.data
                _uiState.value = _uiState.value.copy(formSaving = false, formSaved = true, month = saved.month, year = saved.year)
                loadBudgets()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(formSaving = false, formErrorResId = result.messageResId)
        }
    }

    fun delete(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(deletingId = id, errorResId = null)
        when (val result = repository.delete(id)) {
            is ApiResult.Success -> loadBudgets()
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
        _uiState.value = _uiState.value.copy(deletingId = null)
    }

    fun clearFormResult() { _uiState.value = _uiState.value.copy(formSaved = false) }

    companion object {
        fun factory(repository: BudgetRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = BudgetViewModel(repository) as T
        }
    }
}
