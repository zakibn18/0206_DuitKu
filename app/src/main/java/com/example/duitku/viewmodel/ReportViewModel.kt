package com.example.duitku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.duitku.R
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.ReportFile
import com.example.duitku.modeldata.ReportRow
import com.example.duitku.repositori.ReportFileRepository
import com.example.duitku.repositori.TransactionRepository
import java.io.File
import android.content.ContentResolver
import android.net.Uri
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReportUiState(
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val loading: Boolean = false,
    val exporting: Boolean = false,
    val transactions: List<com.example.duitku.modeldata.TransactionDto> = emptyList(),
    val files: List<ReportFile> = emptyList(),
    val selectedFile: ReportFile? = null,
    val rows: List<ReportRow> = emptyList(),
    val errorResId: Int? = null,
    val savedName: String? = null,
    val downloadComplete: Boolean = false,
    val noticeResId: Int? = null
)

class ReportViewModel(private val transactions: TransactionRepository, directory: File) : ViewModel() {
    private val storage = ReportFileRepository(directory)
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    init { refresh() }

    fun previousMonth() = changeMonth(-1)
    fun nextMonth() = changeMonth(1)
    private fun changeMonth(offset: Int) {
        val calendar = Calendar.getInstance().apply { set(_uiState.value.year, _uiState.value.month - 1, 1); add(Calendar.MONTH, offset) }
        _uiState.value = _uiState.value.copy(month = calendar.get(Calendar.MONTH) + 1, year = calendar.get(Calendar.YEAR), transactions = emptyList(), savedName = null)
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.value = state.copy(loading = true, errorResId = null, files = storage.list())
            when (val result = transactions.list(state.month, state.year)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(loading = false, transactions = result.data, files = storage.list())
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(loading = false, errorResId = result.messageResId)
            }
        }
    }

    fun export() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.value = state.copy(exporting = true, errorResId = null)
            when (val result = transactions.list(state.month, state.year)) {
                is ApiResult.Success -> runCatching { withContext(Dispatchers.IO) { storage.write(state.year, state.month, result.data) } }
                    .onSuccess { file -> _uiState.value = _uiState.value.copy(exporting = false, transactions = result.data, files = storage.list(), savedName = file.name) }
                    .onFailure { _uiState.value = _uiState.value.copy(exporting = false, errorResId = R.string.report_error_file) }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(exporting = false, errorResId = result.messageResId)
            }
        }
    }

    fun open(name: String) {
        runCatching {
            val file = storage.list().first { it.name == name }
            storage.read(name).also { rows -> _uiState.value = _uiState.value.copy(selectedFile = file, rows = rows, errorResId = null, downloadComplete = false) }
        }.onFailure { _uiState.value = _uiState.value.copy(selectedFile = null, rows = emptyList(), errorResId = R.string.report_error_read, downloadComplete = false) }
    }

    fun download(name: String, resolver: ContentResolver, destination: Uri) {
        viewModelScope.launch {
            val copied = withContext(Dispatchers.IO) { runCatching { storage.copyTo(name, resolver, destination) }.isSuccess }
            _uiState.value = _uiState.value.copy(downloadComplete = copied, noticeResId = null, errorResId = if (copied) null else R.string.report_error_download)
        }
    }

    fun delete(name: String) {
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) { runCatching { storage.delete(name) }.isSuccess }
            _uiState.value = _uiState.value.copy(
                files = if (deleted) storage.list() else _uiState.value.files,
                savedName = if (deleted && _uiState.value.savedName == name) null else _uiState.value.savedName,
                noticeResId = if (deleted) R.string.report_delete_success else null,
                errorResId = if (deleted) null else R.string.report_delete_error
            )
        }
    }

    companion object {
        fun factory(repository: TransactionRepository, directory: File) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = ReportViewModel(repository, directory) as T
        }
    }
}
