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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.SavingsGoalDto
import com.example.duitku.viewmodel.SavingsGoalViewModel
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavingsGoalScreen(viewModel: SavingsGoalViewModel, onEdit: (String) -> Unit, onAdd: () -> Unit, onBudgets: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<SavingsGoalDto?>(null) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    val addDescription = stringResource(R.string.goal_add_description)
    LaunchedEffect(Unit) { viewModel.loadGoals() }
    LaunchedEffect(state.depositSaved) { if (state.depositSaved) viewModel.clearDepositResult() }

    val filtered = state.items.filter { it.name.contains(state.search, ignoreCase = true) }
    val totalCurrent = state.items.sumOf { it.currentAmount }
    val totalTarget = state.items.sumOf { it.targetAmount }
    val totalProgress = if (totalTarget > 0) (totalCurrent / totalTarget).coerceIn(0.0, 1.0).toFloat() else 0f

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.goal_page_padding))) {
            Spacer(Modifier.height(dimensionResource(R.dimen.goal_top_spacing)))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.goal_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.goal_title), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(stringResource(R.string.goal_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(onClick = onAdd, shape = RoundedCornerShape(dimensionResource(R.dimen.goal_add_radius)), color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(dimensionResource(R.dimen.goal_add_size)).semantics { contentDescription = addDescription }) {
                    Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.dashboard_add_icon), style = MaterialTheme.typography.titleLarge) }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.goal_summary_top)))
            GoalSummaryCard(totalCurrent, totalTarget, totalProgress, currency)
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_tabs_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.goal_tabs_gap))) {
                TextButton(onClick = onBudgets, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.nav_budgets)) }
                Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(dimensionResource(R.dimen.goal_tab_radius)), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = dimensionResource(R.dimen.goal_tab_padding))) { Text(stringResource(R.string.goal_tab), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge) }
                }
            }
            OutlinedTextField(value = state.search, onValueChange = viewModel::setSearch, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_search_top)), singleLine = true, label = { Text(stringResource(R.string.goal_search_label)) }, placeholder = { Text(stringResource(R.string.goal_search_hint)) })

            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadGoals, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
                }
                filtered.isEmpty() -> Text(stringResource(if (state.search.isBlank()) R.string.goal_empty else R.string.goal_search_empty), Modifier.padding(vertical = dimensionResource(R.dimen.padding_large)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> filtered.forEach { goal ->
                    SavingsGoalCard(goal, currency, onDeposit = { viewModel.beginDeposit(goal.id) }, onEdit = { onEdit(goal.id) }, onDelete = { deleteTarget = goal }, modifier = Modifier.padding(top = dimensionResource(R.dimen.goal_card_top)))
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(dimensionResource(R.dimen.goal_bottom_spacing)))
        }
        TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.goal_page_padding), vertical = dimensionResource(R.dimen.goal_action_padding))) { Text(stringResource(R.string.goal_add_action)) }
    }

    state.depositId?.let { id ->
        val goal = state.items.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { if (!state.depositSaving) viewModel.cancelDeposit() },
            title = { Text(stringResource(R.string.goal_deposit_title)) },
            text = {
                Column {
                    if (goal != null) Text(stringResource(R.string.goal_deposit_subtitle, goal.name), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.goal_deposit_independent), Modifier.padding(top = dimensionResource(R.dimen.goal_deposit_hint_top)), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = state.depositAmount, onValueChange = viewModel::setDepositAmount, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_deposit_field_top)), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(R.string.goal_deposit_amount_label)) }, isError = state.depositErrorResId != null, supportingText = state.depositErrorResId?.let { { Text(stringResource(it)) } })
                }
            },
            confirmButton = { TextButton(onClick = viewModel::deposit, enabled = !state.depositSaving) { if (state.depositSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.goal_save_indicator_size))) else Text(stringResource(R.string.goal_deposit_save)) } },
            dismissButton = { TextButton(onClick = viewModel::cancelDeposit, enabled = !state.depositSaving) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }

    deleteTarget?.let { goal ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text(stringResource(R.string.goal_delete_title)) }, text = { Text(stringResource(R.string.goal_delete_message, goal.name)) }, confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(goal.id) }) { Text(stringResource(R.string.btn_delete)) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } })
    }
}

@Composable
private fun GoalSummaryCard(current: Double, target: Double, progress: Float, currency: NumberFormat) {
    Card(shape = RoundedCornerShape(dimensionResource(R.dimen.goal_summary_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(dimensionResource(R.dimen.goal_summary_padding))) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.goal_summary_title), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(R.string.dashboard_percent, (progress * 100).toInt()), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
            }
            Text(currency.format(current), Modifier.padding(top = dimensionResource(R.dimen.goal_summary_amount_top)), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.goal_summary_of, currency.format(target)), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_progress_top)), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
        }
    }
}

@Composable
private fun SavingsGoalCard(goal: SavingsGoalDto, currency: NumberFormat, onDeposit: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val progress = (goal.percentage / 100.0).coerceIn(0.0, 1.0).toFloat()
    val deadline = remember(goal.deadline) { runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(goal.deadline)?.let { DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("id", "ID")).format(it) } }.getOrNull() ?: goal.deadline }
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.goal_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
        Column(Modifier.padding(dimensionResource(R.dimen.goal_card_padding))) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.goal_card_gap))) {
                Surface(Modifier.size(dimensionResource(R.dimen.goal_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.goal_icon_radius)), color = MaterialTheme.colorScheme.primaryContainer) { Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.goal_icon), color = MaterialTheme.colorScheme.onPrimaryContainer) } }
                Column(Modifier.weight(1f)) {
                    Text(goal.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    Text(stringResource(R.string.goal_deadline, deadline), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    Text(stringResource(R.string.transaction_more), Modifier.clickable { menuOpen = true }.padding(dimensionResource(R.dimen.goal_menu_padding)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete)) }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
            Text(stringResource(R.string.goal_collected_of, currency.format(goal.currentAmount), currency.format(goal.targetAmount)), Modifier.padding(top = dimensionResource(R.dimen.goal_amount_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_progress_top)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.goal_progress_gap))) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                Text(stringResource(R.string.dashboard_percent, goal.percentage.toInt()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_action_top)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.goal_remaining, currency.format(goal.remaining)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onDeposit) { Text(stringResource(R.string.goal_deposit_button)) }
            }
        }
    }
}

@Composable
fun SavingsGoalFormScreen(viewModel: SavingsGoalViewModel, goalId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = goalId != null
    LaunchedEffect(goalId) { viewModel.beginForm(goalId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.goal_page_padding), vertical = dimensionResource(R.dimen.goal_form_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (isEdit) R.string.goal_edit_title else R.string.goal_add_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.goal_page_padding))) {
            OutlinedTextField(value = state.name, onValueChange = viewModel::setName, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.goal_name_label)) }, isError = state.nameErrorResId != null, supportingText = state.nameErrorResId?.let { { Text(stringResource(it)) } })
            OutlinedTextField(value = state.targetAmount, onValueChange = viewModel::setTargetAmount, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_field_top)), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(R.string.goal_target_label)) }, isError = state.targetErrorResId != null, supportingText = state.targetErrorResId?.let { { Text(stringResource(it)) } })
            OutlinedTextField(value = state.currentAmount, onValueChange = viewModel::setCurrentAmount, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_field_top)), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(R.string.goal_current_label)) }, isError = state.currentErrorResId != null, supportingText = state.currentErrorResId?.let { { Text(stringResource(it)) } })
            OutlinedTextField(value = state.deadline, onValueChange = viewModel::setDeadline, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_field_top)), singleLine = true, label = { Text(stringResource(R.string.goal_deadline_label)) }, placeholder = { Text(stringResource(R.string.goal_deadline_hint)) }, isError = state.deadlineErrorResId != null, supportingText = state.deadlineErrorResId?.let { { Text(stringResource(it)) } })
            Text(stringResource(R.string.goal_deposit_independent), Modifier.padding(top = dimensionResource(R.dimen.goal_form_hint_top)), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.goal_bottom_spacing)))
        }
        Button(onClick = viewModel::save, enabled = !state.formSaving, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.goal_page_padding), vertical = dimensionResource(R.dimen.goal_action_padding))) {
            if (state.formSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.goal_save_indicator_size))) else Text(stringResource(R.string.goal_save))
        }
    }
}
