package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.DashboardSummary
import com.example.duitku.repositori.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.util.Calendar

data class DashboardUiState(val loading: Boolean = true, val errorResId: Int? = null, val data: DashboardSummary? = null, val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1, val year: Int = Calendar.getInstance().get(Calendar.YEAR))

class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init { load() }
    fun previousMonth() = changeMonth(-1)
    fun nextMonth() = changeMonth(1)
    fun retry() = load()
    private fun changeMonth(offset: Int) {
        val calendar = Calendar.getInstance().apply { set(_uiState.value.year, _uiState.value.month - 1, 1); add(Calendar.MONTH, offset) }
        _uiState.value = _uiState.value.copy(month = calendar.get(Calendar.MONTH) + 1, year = calendar.get(Calendar.YEAR), data = null)
        load()
    }
    private fun load() { loadJob?.cancel(); loadJob = viewModelScope.launch {
        val current = _uiState.value
        _uiState.value = current.copy(loading = true, errorResId = null)
        _uiState.value = when (val result = repository.load(current.month, current.year)) {
            is ApiResult.Success -> current.copy(loading = false, data = result.data)
            is ApiResult.Error -> current.copy(loading = false, errorResId = result.messageResId)
        }
    } }
    companion object {
        fun factory(repository: DashboardRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(repository) as T
        }
    }
}
