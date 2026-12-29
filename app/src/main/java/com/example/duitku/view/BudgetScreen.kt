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
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.duitku.modeldata.BudgetDto
import com.example.duitku.viewmodel.BudgetViewModel
import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun BudgetScreen(viewModel: BudgetViewModel, onEdit: (String) -> Unit, onAdd: () -> Unit, onGoals: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<BudgetDto?>(null) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    val monthName = remember(state.month) { DateFormatSymbols(Locale("id", "ID")).months[state.month - 1] }
    val previousDescription = stringResource(R.string.dashboard_previous_month_description)
    val nextDescription = stringResource(R.string.dashboard_next_month_description)
    LaunchedEffect(Unit) { viewModel.loadBudgets() }

    val filtered = state.items.filter { it.categoryName.contains(state.search, ignoreCase = true) }
    val totalLimit = state.items.sumOf { it.amountLimit }
    val totalSpent = state.items.sumOf { it.spent }
    val totalRemaining = totalLimit - totalSpent
    val totalProgress = if (totalLimit > 0) (totalSpent / totalLimit).coerceIn(0.0, 1.0).toFloat() else 0f

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.budget_page_padding))) {
            Spacer(Modifier.height(dimensionResource(R.dimen.budget_top_spacing)))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.dashboard_period, monthName, state.year), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.nav_budgets), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(stringResource(R.string.budget_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val addDescription = stringResource(R.string.budget_add_description)
                Surface(onClick = onAdd, shape = RoundedCornerShape(dimensionResource(R.dimen.budget_add_radius)), color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(dimensionResource(R.dimen.budget_add_size)).semantics { contentDescription = addDescription }) {
                    Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.dashboard_add_icon), style = MaterialTheme.typography.titleLarge) }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.budget_summary_top)))
            BudgetSummaryCard(state.items.size, totalSpent, totalLimit, totalRemaining, totalProgress, currency)
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_tabs_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.budget_tabs_gap))) {
                Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(dimensionResource(R.dimen.budget_tab_radius)), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = dimensionResource(R.dimen.budget_tab_padding))) { Text(stringResource(R.string.nav_budgets), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge) }
                }
                TextButton(onClick = onGoals, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.goal_tab)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = viewModel::previousMonth, modifier = Modifier.semantics { contentDescription = previousDescription }) { Text(stringResource(R.string.dashboard_previous_month)) }
                Text(stringResource(R.string.dashboard_period, monthName, state.year), style = MaterialTheme.typography.labelMedium)
                TextButton(onClick = viewModel::nextMonth, modifier = Modifier.semantics { contentDescription = nextDescription }) { Text(stringResource(R.string.dashboard_next_month)) }
            }
            OutlinedTextField(value = state.search, onValueChange = viewModel::setSearch, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.budget_search_label)) }, placeholder = { Text(stringResource(R.string.budget_search_hint)) })

            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadBudgets, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
                }
                filtered.isEmpty() -> Text(stringResource(if (state.search.isBlank()) R.string.budget_empty else R.string.budget_search_empty), Modifier.padding(vertical = dimensionResource(R.dimen.padding_large)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> filtered.forEach { budget ->
                    BudgetCard(budget, currency, onEdit = { onEdit(budget.id) }, onDelete = { deleteTarget = budget }, modifier = Modifier.padding(top = dimensionResource(R.dimen.budget_card_top)))
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(dimensionResource(R.dimen.budget_bottom_spacing)))
        }
        TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.budget_page_padding), vertical = dimensionResource(R.dimen.budget_action_padding))) {
            Text(stringResource(R.string.budget_add_action))
        }
    }

    deleteTarget?.let { budget ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.budget_delete_title)) },
            text = { Text(stringResource(R.string.budget_delete_message, budget.categoryName)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(budget.id) }) { Text(stringResource(R.string.btn_delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun BudgetSummaryCard(count: Int, spent: Double, limit: Double, remaining: Double, progress: Float, currency: NumberFormat) {
    Card(shape = RoundedCornerShape(dimensionResource(R.dimen.budget_summary_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(dimensionResource(R.dimen.budget_summary_padding))) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.budget_summary_title), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(R.string.budget_category_count, count), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.budget_summary_gap)))
            Text(currency.format(spent), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.budget_spent_of, currency.format(limit)), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_progress_top)), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_remaining_top)), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.budget_remaining), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                Text(currency.format(remaining), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun BudgetCard(budget: BudgetDto, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val progress = (budget.percentage / 100.0).coerceIn(0.0, 1.0).toFloat()
    val statusColor = when (budget.status) {
        "danger" -> MaterialTheme.colorScheme.error
        "warning" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }
    val statusText = when (budget.status) {
        "danger" -> R.string.budget_status_exceeded
        "warning" -> R.string.budget_status_warning
        else -> R.string.budget_status_safe
    }
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.budget_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
        Column(Modifier.padding(dimensionResource(R.dimen.budget_card_padding))) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.budget_card_gap))) {
                Surface(Modifier.size(dimensionResource(R.dimen.budget_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.budget_icon_radius)), color = statusColor.copy(alpha = 0.14f)) { Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.nav_icon_budgets), color = statusColor) } }
                Column(Modifier.weight(1f)) {
                    Text(budget.categoryName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    Text(stringResource(statusText), color = statusColor, style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.dashboard_percent, budget.percentage.toInt()), style = MaterialTheme.typography.labelMedium, color = statusColor)
                    Box {
                        Text(stringResource(R.string.transaction_more), Modifier.clickable { menuOpen = true }.padding(dimensionResource(R.dimen.budget_menu_padding)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                            DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete)) }, onClick = { menuOpen = false; onDelete() })
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_amount_top)), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.budget_limit_pair, currency.format(budget.spent), currency.format(budget.amountLimit)), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(statusText), style = MaterialTheme.typography.labelSmall, color = statusColor)
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_progress_top)), color = statusColor, trackColor = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}

@Composable
fun BudgetFormScreen(viewModel: BudgetViewModel, budgetId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = budgetId != null
    val monthNames = remember { DateFormatSymbols(Locale("id", "ID")).months.take(12) }
    val selectedCategory = state.categories.firstOrNull { it.id == state.categoryId }?.name.orEmpty()
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    LaunchedEffect(budgetId) { viewModel.beginForm(budgetId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.budget_page_padding), vertical = dimensionResource(R.dimen.budget_form_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (isEdit) R.string.budget_edit_title else R.string.budget_add_title), style = MaterialTheme.typography.titleLarge)
        }
        if (state.formLoading) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.budget_page_padding))) {
            Card(shape = RoundedCornerShape(dimensionResource(R.dimen.budget_info_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Text(stringResource(R.string.budget_form_info), Modifier.padding(dimensionResource(R.dimen.budget_info_padding)), color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodySmall)
            }
            if (isEdit) {
                Text(stringResource(R.string.budget_category_label), Modifier.padding(top = dimensionResource(R.dimen.budget_field_top)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(state.items.firstOrNull { it.id == budgetId }?.categoryName.orEmpty(), Modifier.padding(top = dimensionResource(R.dimen.budget_value_top)), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.dashboard_period, monthNames[state.formMonth - 1], state.formYear.toIntOrNull() ?: state.year), Modifier.padding(top = dimensionResource(R.dimen.budget_value_top)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                BudgetCategoryDropdown(selectedCategory, state.categories.map { it.id to it.name }, state.categoryErrorResId, viewModel::setCategory)
                Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_field_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.budget_form_gap))) {
                    BudgetMonthDropdown(monthNames, state.formMonth, viewModel::setMonth, Modifier.weight(1f))
                    OutlinedTextField(value = state.formYear, onValueChange = viewModel::setYear, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), label = { Text(stringResource(R.string.budget_year_label)) }, isError = state.yearErrorResId != null, supportingText = state.yearErrorResId?.let { { Text(stringResource(it)) } })
                }
            }
            OutlinedTextField(value = state.amountLimit, onValueChange = viewModel::setAmount, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_field_top)), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(R.string.budget_amount_label)) }, isError = state.amountErrorResId != null, supportingText = state.amountErrorResId?.let { { Text(stringResource(it)) } })
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.budget_bottom_spacing)))
        }
        Button(onClick = viewModel::save, enabled = !state.formSaving && !state.formLoading, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.budget_page_padding), vertical = dimensionResource(R.dimen.budget_action_padding))) {
            if (state.formSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.budget_save_indicator_size))) else Text(stringResource(R.string.budget_save))
        }
    }
}

@Composable
private fun BudgetCategoryDropdown(selected: String, options: List<Pair<String, String>>, errorResId: Int?, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_field_top))) {
        Text(stringResource(R.string.budget_category_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            Surface(Modifier.fillMaxWidth().clickable(enabled = options.isNotEmpty()) { expanded = true }, shape = RoundedCornerShape(dimensionResource(R.dimen.budget_dropdown_radius)), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(dimensionResource(R.dimen.border_width), if (errorResId != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline)) {
                Text(selected.ifBlank { stringResource(R.string.budget_category_hint) }, Modifier.padding(dimensionResource(R.dimen.budget_dropdown_padding)), color = if (selected.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, name) -> DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(id) }) }
            }
        }
        errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (options.isEmpty() && errorResId == null) Text(stringResource(R.string.budget_no_categories), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun BudgetMonthDropdown(monthNames: List<String>, selectedMonth: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(stringResource(R.string.budget_month_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            Surface(Modifier.fillMaxWidth().clickable { expanded = true }, shape = RoundedCornerShape(dimensionResource(R.dimen.budget_dropdown_radius)), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(dimensionResource(R.dimen.border_width), MaterialTheme.colorScheme.outline)) {
                Text(monthNames[selectedMonth - 1], Modifier.padding(dimensionResource(R.dimen.budget_dropdown_padding)), color = MaterialTheme.colorScheme.onSurface)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                monthNames.forEachIndexed { index, name -> DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(index + 1) }) }
            }
        }
    }
}
