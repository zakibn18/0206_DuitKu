package com.example.duitku.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.ReportFile
import com.example.duitku.modeldata.ReportRow
import com.example.duitku.viewmodel.ReportViewModel
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportScreen(viewModel: ReportViewModel, onBack: () -> Unit, onPreview: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<ReportFile?>(null) }
    val monthName = DateFormatSymbols(Locale("id", "ID")).months[state.month - 1]
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.report_page_padding), vertical = dimensionResource(R.dimen.report_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(R.string.report_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.report_page_padding))) {
            Card(shape = RoundedCornerShape(dimensionResource(R.dimen.report_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.report_card_padding))) {
                    Text(stringResource(R.string.report_period_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f))
                    Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_period_top)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.report_period, monthName, state.year), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                        Row {
                            TextButton(onClick = viewModel::previousMonth) { Text(stringResource(R.string.report_previous_month), color = MaterialTheme.colorScheme.onPrimary) }
                            TextButton(onClick = viewModel::nextMonth) { Text(stringResource(R.string.report_next_month), color = MaterialTheme.colorScheme.onPrimary) }
                        }
                    }
                    Text(stringResource(R.string.report_transaction_count, state.transactions.size), Modifier.padding(top = dimensionResource(R.dimen.report_meta_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.76f))
                    Button(onClick = viewModel::export, enabled = !state.exporting, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_export_top))) {
                        if (state.exporting) CircularProgressIndicator(Modifier.width(dimensionResource(R.dimen.report_progress_size)), color = MaterialTheme.colorScheme.onPrimary) else Text(stringResource(R.string.report_export_action))
                    }
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.error) }
            state.noticeResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.tertiary) }
            state.savedName?.let { name ->
                Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_message_top)), shape = RoundedCornerShape(dimensionResource(R.dimen.report_message_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Text(stringResource(R.string.report_saved, name), Modifier.padding(dimensionResource(R.dimen.report_message_padding)), color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_section_top), bottom = dimensionResource(R.dimen.report_section_bottom)), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.report_history_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.report_file_count, state.files.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (state.loading && state.transactions.isEmpty()) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            if (state.files.isEmpty()) Text(stringResource(R.string.report_history_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.files.forEach { file -> ReportFileCard(file, onClick = { onPreview(file.name) }, onDelete = { deleteTarget = file }) }
            Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_format_top), bottom = dimensionResource(R.dimen.report_bottom_spacing)), shape = RoundedCornerShape(dimensionResource(R.dimen.report_message_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(dimensionResource(R.dimen.report_message_padding))) {
                    Text(stringResource(R.string.report_format_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.report_columns), Modifier.padding(top = dimensionResource(R.dimen.report_meta_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    deleteTarget?.let { file ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.report_delete_title)) },
            text = { Text(stringResource(R.string.report_delete_message, file.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(file.name) }) { Text(stringResource(R.string.btn_delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun ReportFileCard(file: ReportFile, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = dimensionResource(R.dimen.report_file_gap)), shape = RoundedCornerShape(dimensionResource(R.dimen.report_file_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.report_file_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.report_file_gap))) {
            Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.report_file_icon_radius)), color = MaterialTheme.colorScheme.primaryContainer) { Text(stringResource(R.string.report_file_icon), Modifier.padding(dimensionResource(R.dimen.report_file_icon_padding)), color = MaterialTheme.colorScheme.onPrimaryContainer) }
            Column(Modifier.weight(1f).clickable(onClick = onClick)) {
                Text(file.name, style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.report_file_meta, bytesLabel(file.sizeBytes), SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(file.modifiedAt))), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onDelete) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun ReportPreviewScreen(viewModel: ReportViewModel, fileName: String, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val createDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { destination ->
        if (destination != null) viewModel.download(fileName, context.contentResolver, destination)
    }
    LaunchedEffect(fileName) { viewModel.open(fileName) }
    val file = state.selectedFile
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.report_page_padding), vertical = dimensionResource(R.dimen.report_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(R.string.report_preview_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.report_page_padding))) {
            file?.let {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.report_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(dimensionResource(R.dimen.report_card_padding))) {
                        Text(it.name, style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.report_preview_meta, state.rows.size, bytesLabel(it.sizeBytes), SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(it.modifiedAt))), Modifier.padding(top = dimensionResource(R.dimen.report_meta_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { createDocument.launch(it.name) }, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_export_top))) { Text(stringResource(R.string.report_download_action)) }
                    }
                }
                if (state.downloadComplete) Text(stringResource(R.string.report_download_success), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.tertiary)
                Text(stringResource(R.string.report_contents_title), Modifier.padding(top = dimensionResource(R.dimen.report_section_top), bottom = dimensionResource(R.dimen.report_section_bottom)), style = MaterialTheme.typography.titleMedium)
                if (state.rows.isEmpty()) Text(stringResource(R.string.report_preview_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ReportTable(state.rows)
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.report_bottom_spacing)))
        }
    }
}

@Composable
private fun ReportTable(rows: List<ReportRow>) {
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        Row(Modifier.background(MaterialTheme.colorScheme.secondaryContainer).padding(dimensionResource(R.dimen.report_table_cell_padding))) {
            listOf(R.string.report_col_date, R.string.report_col_type, R.string.report_col_category, R.string.report_col_wallet, R.string.report_col_amount, R.string.report_col_note).forEach { id -> ReportCell(stringResource(id), true) }
        }
        rows.forEach { row ->
            Row(Modifier.background(MaterialTheme.colorScheme.surface).padding(horizontal = dimensionResource(R.dimen.report_table_cell_padding), vertical = dimensionResource(R.dimen.report_table_row_padding))) {
                listOf(row.date, row.type, row.category, row.wallet, row.amount, row.note).forEachIndexed { index, value ->
                    ReportCell(if (value.isBlank()) stringResource(R.string.report_empty_value) else value, false, index == 4)
                }
            }
        }
    }
}

@Composable
private fun ReportCell(value: String, header: Boolean, amount: Boolean = false) {
    Text(value, Modifier.width(dimensionResource(R.dimen.report_table_column_width)).padding(end = dimensionResource(R.dimen.report_table_column_gap)), style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall, color = if (header) MaterialTheme.colorScheme.onSecondaryContainer else if (amount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, maxLines = 2)
}

private fun bytesLabel(bytes: Long): String = if (bytes < 1024) "$bytes B" else String.format(Locale.ROOT, "%.1f KB", bytes / 1024f)
