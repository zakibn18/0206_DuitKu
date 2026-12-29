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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.ReportFile
import com.example.duitku.modeldata.ReportRow
import com.example.duitku.ui.theme.DuitKuAmberContainer
import com.example.duitku.ui.theme.DuitKuAmberText
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuBody
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuError
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuWhite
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
    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(R.string.report_title),
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.report_page_padding))
        ) {
            DuitKuHeroCard(contentPadding = dimensionResource(R.dimen.report_card_padding)) {
                Text(stringResource(R.string.report_period_label), style = MaterialTheme.typography.labelSmall, color = DuitKuWhite.copy(alpha = 0.72f))
                Row(
                    Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.report_period_top)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.report_period, monthName, state.year), style = MaterialTheme.typography.headlineSmall, color = DuitKuWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                        Surface(
                            onClick = viewModel::previousMonth,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.ds_chip_radius)),
                            color = DuitKuWhite.copy(alpha = 0.14f),
                            modifier = Modifier.size(dimensionResource(R.dimen.ds_icon_box_size_sm))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(R.string.dashboard_previous_month_description), tint = DuitKuWhite)
                            }
                        }
                        Surface(
                            onClick = viewModel::nextMonth,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.ds_chip_radius)),
                            color = DuitKuWhite.copy(alpha = 0.14f),
                            modifier = Modifier.size(dimensionResource(R.dimen.ds_icon_box_size_sm))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(R.string.dashboard_next_month_description), tint = DuitKuWhite)
                            }
                        }
                    }
                }
                Text(stringResource(R.string.report_transaction_count, state.transactions.size), Modifier.padding(top = dimensionResource(R.dimen.report_meta_top)), style = MaterialTheme.typography.bodySmall, color = DuitKuWhite.copy(alpha = 0.76f))
                Spacer(Modifier.height(dimensionResource(R.dimen.report_export_top)))
                DuitKuPrimaryButton(
                    text = stringResource(R.string.report_export_action),
                    leadingIcon = Icons.Rounded.Download,
                    loading = state.exporting,
                    onClick = viewModel::export
                )
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            state.noticeResId?.let { DuitKuInfoBanner(text = stringResource(it), modifier = Modifier.padding(top = dimensionResource(R.dimen.report_message_top))) }
            state.savedName?.let { name ->
                DuitKuInfoBanner(
                    text = stringResource(R.string.report_saved, name),
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.report_message_top))
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(
                    top = dimensionResource(R.dimen.report_section_top),
                    bottom = dimensionResource(R.dimen.report_section_bottom)
                ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.report_history_title), style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
                DuitKuPillBadge(
                    text = stringResource(R.string.report_file_count, state.files.size),
                    backgroundColor = DuitKuBlueContainer,
                    contentColor = DuitKuBlueText
                )
            }
            if (state.loading && state.transactions.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
            }
            if (state.files.isEmpty()) {
                DuitKuCard(contentPadding = dimensionResource(R.dimen.padding_medium)) {
                    Text(stringResource(R.string.report_history_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
            state.files.forEach { file ->
                ReportFileCard(file, onClick = { onPreview(file.name) }, onDelete = { deleteTarget = file })
            }
            DuitKuCard(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.report_format_top), bottom = dimensionResource(R.dimen.report_bottom_spacing)),
                radius = dimensionResource(R.dimen.ds_card_radius_compact),
                contentPadding = dimensionResource(R.dimen.report_file_padding)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))) {
                    DuitKuIconBox(icon = Icons.Rounded.Info, backgroundColor = DuitKuAmberContainer, contentColor = DuitKuAmberText)
                    Column {
                        Text(stringResource(R.string.report_format_title), style = MaterialTheme.typography.titleSmall, color = DuitKuNavy)
                        Text(stringResource(R.string.report_columns), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                    }
                }
            }
        }
    }
    deleteTarget?.let { file ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.report_delete_title)) },
            text = { Text(stringResource(R.string.report_delete_message, file.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(file.name) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun ReportFileCard(file: ReportFile, onClick: () -> Unit, onDelete: () -> Unit) {
    DuitKuCard(
        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.report_file_gap)),
        radius = dimensionResource(R.dimen.ds_card_radius_compact),
        contentPadding = dimensionResource(R.dimen.report_file_padding),
        onClick = onClick
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
        ) {
            DuitKuIconBox(icon = Icons.Rounded.Description, backgroundColor = DuitKuBlueContainer, contentColor = DuitKuBlueText)
            Column(Modifier.weight(1f)) {
                Text(file.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                Text(
                    stringResource(
                        R.string.report_file_meta,
                        bytesLabel(file.sizeBytes),
                        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(file.modifiedAt))
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = DuitKuMuted
                )
            }
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.btn_delete),
                tint = DuitKuError,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ds_small_icon_size))
                    .clickable(onClick = onDelete)
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = DuitKuMuted,
                modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
            )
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

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(R.string.report_preview_title),
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.report_page_padding))
        ) {
            file?.let {
                DuitKuCard(
                    radius = dimensionResource(R.dimen.ds_card_radius_compact),
                    contentPadding = dimensionResource(R.dimen.report_file_padding)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))) {
                        DuitKuIconBox(icon = Icons.Rounded.Description, backgroundColor = DuitKuBlueContainer, contentColor = DuitKuBlueText)
                        Column(Modifier.weight(1f)) {
                            Text(it.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                            Text(
                                stringResource(
                                    R.string.report_preview_meta,
                                    state.rows.size,
                                    bytesLabel(it.sizeBytes),
                                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(it.modifiedAt))
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = DuitKuMuted
                            )
                        }
                        DuitKuPillBadge(text = stringResource(R.string.report_preview_badge), backgroundColor = DuitKuGreenContainer, contentColor = DuitKuGreenText)
                    }
                }
                if (state.downloadComplete) {
                    DuitKuInfoBanner(text = stringResource(R.string.report_download_success), modifier = Modifier.padding(top = dimensionResource(R.dimen.report_message_top)))
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                DuitKuCard(
                    radius = dimensionResource(R.dimen.ds_card_radius),
                    contentPadding = dimensionResource(R.dimen.padding_medium)
                ) {
                    Row(Modifier.fillMaxWidth().padding(bottom = dimensionResource(R.dimen.spacing_small)), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.report_contents_title).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                        Text(stringResource(R.string.report_preview_meta, state.rows.size, bytesLabel(it.sizeBytes), ""), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted, maxLines = 1)
                    }
                    if (state.rows.isEmpty()) Text(stringResource(R.string.report_preview_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
                    else ReportTable(state.rows)
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))) {
                    DuitKuGhostButton(
                        text = stringResource(R.string.btn_back),
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    )
                    DuitKuPrimaryButton(
                        text = stringResource(R.string.report_download_action),
                        leadingIcon = Icons.Rounded.Download,
                        onClick = { createDocument.launch(it.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    stringResource(R.string.report_preview_footer),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuMuted,
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_item))
                )
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.report_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(dimensionResource(R.dimen.report_bottom_spacing)))
        }
    }
}

@Composable
private fun ReportTable(rows: List<ReportRow>) {
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        Row(Modifier.padding(vertical = dimensionResource(R.dimen.report_table_cell_padding))) {
            listOf(R.string.report_col_date, R.string.report_col_type, R.string.report_col_category, R.string.report_col_wallet, R.string.report_col_amount, R.string.report_col_note).forEach { id ->
                ReportCell(stringResource(id).uppercase(), true)
            }
        }
        HorizontalDivider(color = DuitKuLine, thickness = dimensionResource(R.dimen.ds_hairline))
        rows.forEachIndexed { rowIndex, row ->
            Row(Modifier.padding(vertical = dimensionResource(R.dimen.report_table_row_padding))) {
                listOf(row.date, row.type, row.category, row.wallet, row.amount, row.note).forEachIndexed { index, value ->
                    ReportCell(if (value.isBlank()) stringResource(R.string.report_empty_value) else value, false, index == 4)
                }
            }
            if (rowIndex != rows.lastIndex) HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
        }
    }
}

@Composable
private fun ReportCell(value: String, header: Boolean, amount: Boolean = false) {
    Text(
        value,
        Modifier.width(dimensionResource(R.dimen.report_table_column_width)).padding(end = dimensionResource(R.dimen.report_table_column_gap)),
        style = if (header) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
        color = if (header) DuitKuMuted else if (amount) DuitKuNavy else DuitKuBody,
        maxLines = 2
    )
}

private fun bytesLabel(bytes: Long): String = if (bytes < 1024) "$bytes B" else String.format(Locale.ROOT, "%.1f KB", bytes / 1024f)
