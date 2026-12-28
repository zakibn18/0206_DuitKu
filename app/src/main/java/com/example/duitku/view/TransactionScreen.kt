package com.example.duitku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.TransactionDto
import com.example.duitku.viewmodel.TransactionViewModel
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TransactionScreen(viewModel: TransactionViewModel, onEdit: (String) -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<TransactionDto?>(null) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    LaunchedEffect(Unit) { viewModel.loadTransactions() }
    val filtered = state.items.filter { item ->
        (state.typeFilter == null || item.type == state.typeFilter) &&
            (state.search.isBlank() || item.note.orEmpty().contains(state.search, true) || item.categoryName.contains(state.search, true))
    }
    val income = state.items.filter { it.type == "income" }.sumOf { it.amount }
    val expense = state.items.filter { it.type == "expense" }.sumOf { it.amount }
    val monthName = remember(state.month) { java.text.DateFormatSymbols(Locale("id", "ID")).months[state.month - 1] }
    val previousDescription = stringResource(R.string.dashboard_previous_month_description)
    val nextDescription = stringResource(R.string.dashboard_next_month_description)

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.transaction_page_padding))) {
        Spacer(Modifier.height(dimensionResource(R.dimen.transaction_top_spacing)))
        Text(stringResource(R.string.transaction_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.nav_transactions), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        Text(stringResource(R.string.transaction_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(dimensionResource(R.dimen.transaction_section_gap)))
        OutlinedTextField(
            value = state.search,
            onValueChange = viewModel::setSearch,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(stringResource(R.string.transaction_search_label)) },
            placeholder = { Text(stringResource(R.string.transaction_search_hint)) }
        )
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_filter_gap))) {
            FilterChip(state.typeFilter == null, { viewModel.setTypeFilter(null) }, label = { Text(stringResource(R.string.transaction_filter_all)) })
            FilterChip(state.typeFilter == "income", { viewModel.setTypeFilter("income") }, label = { Text(stringResource(R.string.transaction_filter_income)) })
            FilterChip(state.typeFilter == "expense", { viewModel.setTypeFilter("expense") }, label = { Text(stringResource(R.string.transaction_filter_expense)) })
        }
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_summary_top)), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.dashboard_period, monthName, state.year), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_summary_gap))) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.transaction_income_short), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.dashboard_income_amount, currency.format(income)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.transaction_expense_short), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.dashboard_expense_amount, currency.format(expense)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = viewModel::previousMonth, modifier = Modifier.semantics { contentDescription = previousDescription }) { Text(stringResource(R.string.dashboard_previous_month)) }
            TextButton(onClick = viewModel::nextMonth, modifier = Modifier.semantics { contentDescription = nextDescription }) { Text(stringResource(R.string.dashboard_next_month)) }
        }
        if (state.loading && state.items.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (state.errorResId != null && state.items.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::loadTransactions, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
            }
        } else if (filtered.isEmpty()) {
            Text(stringResource(if (state.search.isBlank()) R.string.transaction_empty else R.string.transaction_search_empty), Modifier.padding(vertical = dimensionResource(R.dimen.padding_large)), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            filtered.groupBy { it.transactionDate }.forEach { (date, transactions) ->
                Text(transactionDateLabel(date), Modifier.padding(start = dimensionResource(R.dimen.transaction_date_inset), top = dimensionResource(R.dimen.transaction_date_top), bottom = dimensionResource(R.dimen.transaction_date_bottom)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Card(shape = RoundedCornerShape(dimensionResource(R.dimen.transaction_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
                    Column(Modifier.padding(horizontal = dimensionResource(R.dimen.transaction_card_padding))) {
                        transactions.forEachIndexed { index, item ->
                            TransactionRow(item, currency, onEdit = { onEdit(item.id) }, onDelete = { deleteTarget = item })
                            if (index != transactions.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
        if (state.loading && state.items.isNotEmpty()) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        Spacer(Modifier.height(dimensionResource(R.dimen.transaction_bottom_spacing)))
    }

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.transaction_delete_title)) },
            text = { Text(stringResource(R.string.transaction_delete_message, item.note?.takeIf(String::isNotBlank) ?: item.categoryName)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(item.id) }) { Text(stringResource(R.string.btn_delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun TransactionRow(item: TransactionDto, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val income = item.type == "income"
    val moreDescription = stringResource(R.string.transaction_more_description)
    Row(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.transaction_row_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_row_gap))) {
        Surface(modifier = Modifier.size(dimensionResource(R.dimen.transaction_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.transaction_icon_radius)), color = if (income) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer) {
            Box(contentAlignment = Alignment.Center) { Text(stringResource(if (income) R.string.dashboard_income_icon else R.string.dashboard_expense_icon), color = if (income) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.titleSmall) }
        }
        Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
            Text(item.note?.takeIf(String::isNotBlank) ?: item.categoryName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(stringResource(R.string.transaction_meta, item.categoryName, item.walletName), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text(stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, currency.format(item.amount)), style = MaterialTheme.typography.labelMedium, color = if (income) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface)
        Box {
            Text(stringResource(R.string.transaction_more), Modifier.clickable { menuOpen = true }.padding(dimensionResource(R.dimen.transaction_menu_padding)).semantics { contentDescription = moreDescription }, color = MaterialTheme.colorScheme.onSurfaceVariant)
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete)) }, onClick = { menuOpen = false; onDelete() })
            }
        }
    }
}

@Composable
fun TransactionFormScreen(viewModel: TransactionViewModel, transactionId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = transactionId != null
    LaunchedEffect(transactionId) { viewModel.beginForm(transactionId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }
    val categories = state.categories.filter { it.type == state.type }
    val walletName = state.wallets.firstOrNull { it.id == state.walletId }?.name.orEmpty()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.transaction_page_padding), vertical = dimensionResource(R.dimen.transaction_form_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (isEdit) R.string.transaction_edit_title else R.string.transaction_add_title), style = MaterialTheme.typography.titleLarge)
        }
        if (state.formLoading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.transaction_page_padding))) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(dimensionResource(R.dimen.transaction_segment_radius))).background(MaterialTheme.colorScheme.surfaceVariant).padding(dimensionResource(R.dimen.transaction_segment_padding)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_segment_gap))) {
                FilterChip(selected = state.type == "expense", onClick = { viewModel.setType("expense") }, label = { Text(stringResource(R.string.transaction_filter_expense)) }, modifier = Modifier.weight(1f))
                FilterChip(selected = state.type == "income", onClick = { viewModel.setType("income") }, label = { Text(stringResource(R.string.transaction_filter_income)) }, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.transaction_form_section_gap)))
            Text(stringResource(if (state.type == "income") R.string.transaction_income_amount_label else R.string.transaction_expense_amount_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(value = state.amount, onValueChange = viewModel::setAmount, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(R.string.transaction_amount_label)) }, isError = state.amountErrorResId != null, supportingText = state.amountErrorResId?.let { { Text(stringResource(it)) } })
            OutlinedTextField(value = state.date, onValueChange = viewModel::setDate, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_field_gap)), singleLine = true, label = { Text(stringResource(R.string.transaction_date_label)) }, placeholder = { Text(stringResource(R.string.transaction_date_hint)) }, isError = state.dateErrorResId != null, supportingText = state.dateErrorResId?.let { { Text(stringResource(it)) } })
            TransactionDropdown(
                label = R.string.transaction_category_label,
                selected = categories.firstOrNull { it.id == state.categoryId }?.name.orEmpty(),
                errorResId = state.categoryErrorResId,
                emptyResId = R.string.transaction_no_categories,
                options = categories.map { it.id to it.name },
                onSelect = viewModel::setCategory
            )
            TransactionDropdown(
                label = R.string.transaction_wallet_label,
                selected = state.wallets.firstOrNull { it.id == state.walletId }?.let { stringResource(R.string.transaction_wallet_option, it.name, it.type) }.orEmpty(),
                errorResId = state.walletErrorResId,
                emptyResId = R.string.transaction_no_wallets,
                options = state.wallets.map { it.id to stringResource(R.string.transaction_wallet_option, it.name, it.type) },
                onSelect = viewModel::setWallet
            )
            OutlinedTextField(value = state.note, onValueChange = viewModel::setNote, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_field_gap)), label = { Text(stringResource(R.string.transaction_note_label)) }, placeholder = { Text(stringResource(R.string.transaction_note_hint)) }, minLines = 2)
            if (walletName.isNotBlank()) Text(stringResource(if (state.type == "income") R.string.transaction_balance_increase else R.string.transaction_balance_decrease, walletName), Modifier.padding(top = dimensionResource(R.dimen.transaction_info_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.transaction_bottom_spacing)))
        }
        Button(onClick = viewModel::save, enabled = !state.formSaving && !state.formLoading, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.transaction_page_padding), vertical = dimensionResource(R.dimen.transaction_save_padding))) {
            if (state.formSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.transaction_save_indicator_size)))
            else Text(stringResource(if (isEdit) R.string.transaction_save_edit else R.string.transaction_save_add))
        }
    }
}

@Composable
private fun TransactionDropdown(label: Int, selected: String, errorResId: Int?, emptyResId: Int, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_field_gap))) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            Surface(modifier = Modifier.fillMaxWidth().clickable(enabled = options.isNotEmpty()) { expanded = true }, shape = RoundedCornerShape(dimensionResource(R.dimen.transaction_dropdown_radius)), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(dimensionResource(R.dimen.border_width), if (errorResId != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline)) {
                Text(selected.ifBlank { stringResource(emptyResId) }, Modifier.padding(dimensionResource(R.dimen.transaction_dropdown_padding)), color = if (selected.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, name) -> DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(id) }) }
            }
        }
        errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun transactionDateLabel(value: String): String {
    val date = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(value) }.getOrNull() ?: return value
    val target = Calendar.getInstance().apply { time = date }
    val today = Calendar.getInstance()
    if (target.get(Calendar.YEAR) == today.get(Calendar.YEAR) && target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) return stringResource(R.string.transaction_today)
    today.add(Calendar.DAY_OF_YEAR, -1)
    if (target.get(Calendar.YEAR) == today.get(Calendar.YEAR) && target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) return stringResource(R.string.transaction_yesterday)
    return DateFormat.getDateInstance(DateFormat.LONG, Locale("id", "ID")).format(date)
}
