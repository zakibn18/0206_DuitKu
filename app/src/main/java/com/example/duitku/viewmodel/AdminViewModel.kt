package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.AdminCategory
import com.example.duitku.modeldata.AdminCategoryRequest
import com.example.duitku.modeldata.AdminStats
import com.example.duitku.modeldata.AdminUser
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.repositori.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val loading: Boolean = false,
    val stats: AdminStats? = null,
    val categories: List<AdminCategory> = emptyList(),
    val users: List<AdminUser> = emptyList(),
    val categorySearch: String = "",
    val categoryFilter: String? = null,
    val userSearch: String = "",
    val userFilter: String? = null,
    val errorResId: Int? = null,
    val categoryId: String? = null,
    val categoryName: String = "",
    val categoryType: String = "expense",
    val categoryNameErrorResId: Int? = null,
    val categoryFormErrorResId: Int? = null,
    val categorySaving: Boolean = false,
    val categorySaved: Boolean = false,
    val updatingUserId: String? = null
)

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState = _uiState.asStateFlow()

    fun loadDashboard() = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
        when (val result = repository.stats()) {
            is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, stats = result.data)
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
        }
    }

    fun loadCategories() = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
        when (val result = repository.categories()) {
            is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, categories = result.data)
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
        }
    }

    fun loadUsers() = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(loading = true, errorResId = null)
        when (val result = repository.users()) {
            is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, users = result.data)
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
        }
    }

    fun setCategorySearch(value: String) { _uiState.value = _uiState.value.copy(categorySearch = value) }
    fun setCategoryFilter(value: String?) { _uiState.value = _uiState.value.copy(categoryFilter = value) }
    fun setUserSearch(value: String) { _uiState.value = _uiState.value.copy(userSearch = value) }
    fun setUserFilter(value: String?) { _uiState.value = _uiState.value.copy(userFilter = value) }

    fun beginCategoryForm(id: String?) {
        val category = id?.let { key -> _uiState.value.categories.firstOrNull { it.id == key } }
        _uiState.value = _uiState.value.copy(
            categoryId = id,
            categoryName = category?.name.orEmpty(),
            categoryType = category?.type ?: "expense",
            categoryNameErrorResId = null,
            categoryFormErrorResId = if (id != null && category == null) R.string.error_not_found else null,
            categorySaved = false,
            categorySaving = false
        )
    }

    fun setCategoryName(value: String) { _uiState.value = _uiState.value.copy(categoryName = value, categoryNameErrorResId = null) }
    fun setCategoryType(value: String) { _uiState.value = _uiState.value.copy(categoryType = value) }

    fun saveCategory() = viewModelScope.launch {
        val current = _uiState.value
        if (current.categoryName.isBlank() || current.categoryName.trim().length > 50) {
            _uiState.value = current.copy(categoryNameErrorResId = R.string.admin_category_error_name)
            return@launch
        }
        _uiState.value = current.copy(categorySaving = true, categoryFormErrorResId = null)
        when (val result = repository.saveCategory(current.categoryId, AdminCategoryRequest(current.categoryName.trim(), current.categoryType))) {
            is ApiResult.Success -> {
                _uiState.value = _uiState.value.copy(categorySaving = false, categorySaved = true)
                loadCategories()
            }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(categorySaving = false, categoryFormErrorResId = result.messageResId)
        }
    }

    fun clearCategorySaved() { _uiState.value = _uiState.value.copy(categorySaved = false) }
    fun deleteCategory(id: String) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(errorResId = null)
        when (val result = repository.deleteCategory(id)) {
            is ApiResult.Success -> { _uiState.value = _uiState.value.copy(categories = _uiState.value.categories.filterNot { it.id == id }); loadDashboard() }
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(errorResId = result.messageResId)
        }
    }

    fun setUserActive(user: AdminUser, active: Boolean) = viewModelScope.launch {
        _uiState.value = _uiState.value.copy(updatingUserId = user.id, errorResId = null)
        when (val result = repository.setUserStatus(user.id, active)) {
            is ApiResult.Success -> _uiState.value = _uiState.value.copy(updatingUserId = null, users = _uiState.value.users.map { if (it.id == user.id) result.data else it })
            is ApiResult.Error -> _uiState.value = _uiState.value.copy(updatingUserId = null, errorResId = result.messageResId)
        }
    }

    companion object {
        fun factory(repository: AdminRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AdminViewModel(repository) as T
        }
    }
}
