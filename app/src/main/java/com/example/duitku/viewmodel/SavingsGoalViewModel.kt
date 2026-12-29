package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.SavingsGoalDto
import com.example.duitku.modeldata.SavingsGoalRequest
import com.example.duitku.repositori.SavingsGoalRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavingsGoalUiState(
    val loading: Boolean = false,
    val items: List<SavingsGoalDto> = emptyList(),
    val errorResId: Int? = null,
    val search: String = "",
    val formLoading: Boolean = false,
    val formSaving: Boolean = false,
    val formSaved: Boolean = false,
    val formErrorResId: Int? = null,
    val name: String = "",
    val targetAmount: String = "",
    val currentAmount: String = "",
    val deadline: String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date()),
    val nameErrorResId: Int? = null,
    val targetErrorResId: Int? = null,
    val currentErrorResId: Int? = null,
    val deadlineErrorResId: Int? = null,
    val goalId: String? = null,
    val depositId: String? = null,
    val depositAmount: String = "",
    val depositErrorResId: Int? = null,
    val depositSaving: Boolean = false,
    val depositSaved: Boolean = false,
    val deletingId: String? = null
)

class SavingsGoalViewModel(private val repository: SavingsGoalRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SavingsGoalUiState())
    val uiState = _uiState.asStateFlow()
    private var listJob: Job? = null

    fun loadGoals() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
            _uiState.value = when (val result = repository.list()) {
                is ApiResult.Success -> _uiState.value.copy(loading = false, items = result.data)
                is ApiResult.Error -> _uiState.value.copy(loading = false, errorResId = result.messageResId)
            }
        }
    }

    fun setSearch(value: String) { _uiState.value = _uiState.value.copy(search = value) }

    fun beginForm(id: String?) {
        val existing = id?.let { wanted -> _uiState.value.items.firstOrNull { it.id == wanted } }
        _uiState.value = _uiState.value.copy(
            formLoading = false,
            formSaving = false,
            formSaved = false,
            formErrorResId = if (id != null && existing == null) R.string.error_not_found else null,
            goalId = id,
            name = existing?.name.orEmpty(),
            targetAmount = existing?.targetAmount?.toMoneyInput().orEmpty(),
            currentAmount = existing?.currentAmount?.toMoneyInput() ?: "0",
            deadline = existing?.deadline ?: SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date()),
            nameErrorResId = null,
            targetErrorResId = null,
            currentErrorResId = null,
            deadlineErrorResId = null
        )
    }

    fun setName(value: String) { _uiState.value = _uiState.value.copy(name = value, nameErrorResId = null) }
    fun setTargetAmount(value: String) { _uiState.value = _uiState.value.copy(targetAmount = value, targetErrorResId = null) }
    fun setCurrentAmount(value: String) { _uiState.value = _uiState.value.copy(currentAmount = value, currentErrorResId = null) }
    fun setDeadline(value: String) { _uiState.value = _uiState.value.copy(deadline = value, deadlineErrorResId = null) }

    fun save() = viewModelScope.launch {
        val current = _uiState.value
        val target = current.targetAmount.trim().replace(',', '.').toDoubleOrNull()
        val amount = current.currentAmount.trim().replace(',', '.').toDoubleOrNull()
        val dateValid = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }.parse(current.deadline)?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(it) == current.deadline
            } == true
        }.getOrDefault(false)
        val nameError = if (current.name.isBlank() || current.name.trim().length > 100) R.string.goal_error_name else null
        val targetError = if (target == null || !target.isFinite() || target <= 0) R.string.goal_error_target else null
        val currentError = if (amount == null || !amount.isFinite() || amount < 0) R.string.goal_error_current else null
        val deadlineError = if (!dateValid) R.string.goal_error_deadline else null
        if (nameError != null || targetError != null || currentError != null || deadlineError != null) {
            _uiState.value = current.copy(nameErrorResId = nameError, targetErrorResId = targetError, currentErrorResId = currentError, deadlineErrorResId = deadlineError)
            return@launch
        }
        _uiState.value = current.copy(formSaving = true, formErrorResId = null)
        val request = SavingsGoalRequest(current.name.trim(), target!!, amount!!, current.deadline)
        val result = current.goalId?.let { repository.update(it, request) } ?: repository.create(request)
        when (result) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(formSaving = false, formSaved = true)
                loadGoals()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(formSaving = false, formErrorResId = result.messageResId)
        }
    }

    fun beginDeposit(id: String) {
        _uiState.value = _uiState.value.copy(depositId = id, depositAmount = "", depositErrorResId = null, depositSaved = false)
    }
    fun setDepositAmount(value: String) { _uiState.value = _uiState.value.copy(depositAmount = value, depositErrorResId = null) }
    fun cancelDeposit() { _uiState.value = _uiState.value.copy(depositId = null, depositErrorResId = null) }

    fun deposit() = viewModelScope.launch {
        val current = _uiState.value
        val amount = current.depositAmount.trim().replace(',', '.').toDoubleOrNull()
        if (current.depositId == null) return@launch
        if (amount == null || !amount.isFinite() || amount <= 0) {
            _uiState.value = current.copy(depositErrorResId = R.string.goal_error_deposit)
            return@launch
        }
        _uiState.value = current.copy(depositSaving = true, depositErrorResId = null)
        when (val result = repository.deposit(current.depositId, amount)) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(depositSaving = false, depositSaved = true, depositId = null)
                loadGoals()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(depositSaving = false, depositErrorResId = result.messageResId)
        }
    }

    fun clearFormResult() { _uiState.value = _uiState.value.copy(formSaved = false) }
    fun clearDepositResult() { _uiState.value = _uiState.value.copy(depositSaved = false) }

    fun delete(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(deletingId = id, errorResId = null)
        when (val result = repository.delete(id)) {
            is ApiResult.Success -> loadGoals()
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
        _uiState.value = _uiState.value.copy(deletingId = null)
    }

    companion object {
        fun factory(repository: SavingsGoalRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = SavingsGoalViewModel(repository) as T
        }
    }
}
