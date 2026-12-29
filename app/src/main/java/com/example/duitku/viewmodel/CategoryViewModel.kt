package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.modeldata.CategoryRequest
import com.example.duitku.repositori.CategoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryUiState(
    val loading: Boolean = false,
    val items: List<CategoryOption> = emptyList(),
    val errorResId: Int? = null,
    val search: String = "",
    val filter: String? = null,
    val categoryId: String? = null,
    val name: String = "",
    val type: String = "income",
    val formSaving: Boolean = false,
    val formSaved: Boolean = false,
    val formErrorResId: Int? = null,
    val nameErrorResId: Int? = null,
    val deletingId: String? = null
)

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState = _uiState.asStateFlow()
    private var listJob: Job? = null

    fun loadCategories() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
            when (val result = repository.list()) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, items = result.data)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
            }
        }
    }

    fun setSearch(value: String) { _uiState.value = _uiState.value.copy(search = value) }
    fun setFilter(value: String?) { _uiState.value = _uiState.value.copy(filter = value) }

    fun beginForm(id: String?) {
        val existing = id?.let { wanted -> _uiState.value.items.firstOrNull { it.id == wanted && !it.isDefault } }
        _uiState.value = _uiState.value.copy(
            categoryId = id,
            name = existing?.name.orEmpty(),
            type = existing?.type ?: "income",
            formSaving = false,
            formSaved = false,
            formErrorResId = if (id != null && existing == null) R.string.category_error_default_locked else null,
            nameErrorResId = null
        )
    }

    fun setName(value: String) { _uiState.value = _uiState.value.copy(name = value, nameErrorResId = null) }
    fun setType(value: String) { _uiState.value = _uiState.value.copy(type = value) }

    fun save() = viewModelScope.launch {
        val current = _uiState.value
        val nameError = if (current.name.isBlank() || current.name.trim().length > 50) R.string.category_error_name else null
        if (nameError != null) {
            _uiState.value = current.copy(nameErrorResId = nameError)
            return@launch
        }
        _uiState.value = current.copy(formSaving = true, formErrorResId = null)
        val request = CategoryRequest(current.name.trim(), current.type)
        val result = current.categoryId?.let { repository.update(it, request) } ?: repository.create(request)
        when (result) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(formSaving = false, formSaved = true)
                loadCategories()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(formSaving = false, formErrorResId = result.messageResId)
        }
    }

    fun delete(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(deletingId = id, errorResId = null)
        when (val result = repository.delete(id)) {
            is ApiResult.Success -> loadCategories()
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
        _uiState.value = _uiState.value.copy(deletingId = null)
    }

    fun clearFormResult() { _uiState.value = _uiState.value.copy(formSaved = false) }

    companion object {
        fun factory(repository: CategoryRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = CategoryViewModel(repository) as T
        }
    }
}
