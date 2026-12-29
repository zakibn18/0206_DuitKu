package com.example.duitku.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.BudgetDto
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.BudgetViewModel
import java.text.DateFormatSymbols
import java.text.NumberFormat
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

    Column(
        modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.budget_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.dashboard_period, monthName, state.year).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(stringResource(R.string.nav_budgets_short), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                Text(stringResource(R.string.budget_subtitle), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
            }
            DuitKuHeaderIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.budget_add_description),
                onClick = onAdd,
                containerColor = DuitKuOrange,
                contentColor = DuitKuWhite,
                bordered = false
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.budget_summary_top)))
        BudgetSummaryCard(state.items.size, totalSpent, totalLimit, totalRemaining, totalProgress, currency)
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
        DuitKuSegmentedControl(
            options = listOf(stringResource(R.string.nav_budgets_short), stringResource(R.string.goal_tab)),
            selectedIndex = 0,
            onSelect = { if (it == 1) onGoals() }
        )
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = viewModel::previousMonth, modifier = Modifier.semantics { contentDescription = previousDescription }) { Text(stringResource(R.string.dashboard_previous_month), color = DuitKuNavy) }
            Text(stringResource(R.string.dashboard_period, monthName, state.year), style = MaterialTheme.typography.labelMedium, color = DuitKuMuted)
            TextButton(onClick = viewModel::nextMonth, modifier = Modifier.semantics { contentDescription = nextDescription }) { Text(stringResource(R.string.dashboard_next_month), color = DuitKuNavy) }
        }
        if (state.items.isNotEmpty() || state.search.isNotBlank()) {
            DuitKuSearchBar(
                value = state.search,
                onValueChange = viewModel::setSearch,
                placeholder = stringResource(R.string.budget_search_hint),
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_small))
            )
        }

        when {
            state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
            state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::loadBudgets, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
            }
            filtered.isEmpty() -> DuitKuCard(contentPadding = dimensionResource(R.dimen.padding_medium), modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) {
                Text(stringResource(if (state.search.isBlank()) R.string.budget_empty else R.string.budget_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            }
            else -> filtered.forEach { budget ->
                BudgetCard(
                    budget = budget,
                    currency = currency,
                    onEdit = { onEdit(budget.id) },
                    onDelete = { deleteTarget = budget },
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.budget_card_top))
                )
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
        DuitKuDashedButton(text = stringResource(R.string.budget_add_action), onClick = onAdd)
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), color = DuitKuOrange)
        Spacer(Modifier.height(dimensionResource(R.dimen.budget_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }

    deleteTarget?.let { budget ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.budget_delete_title)) },
            text = { Text(stringResource(R.string.budget_delete_message, budget.categoryName)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(budget.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun BudgetSummaryCard(count: Int, spent: Double, limit: Double, remaining: Double, progress: Float, currency: NumberFormat) {
    DuitKuHeroCard(contentPadding = dimensionResource(R.dimen.budget_summary_padding)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.budget_summary_title).uppercase(), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            DuitKuPillBadge(
                text = stringResource(R.string.budget_category_count, count),
                backgroundColor = DuitKuWhite.copy(alpha = 0.14f),
                contentColor = DuitKuWhite
            )
        }
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(currency.format(spent), color = DuitKuWhite, style = MaterialTheme.typography.displaySmall, maxLines = 1)
                Text(stringResource(R.string.budget_spent_of, currency.format(limit)), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            }
            DuitKuProgressRing(
                progress = progress,
                label = stringResource(R.string.dashboard_percent, (progress * 100).toInt())
            )
        }
        DuitKuProgressBar(
            progress = progress,
            startColor = DuitKuOrangeLight,
            endColor = DuitKuOrangeDark,
            trackColor = DuitKuWhite.copy(alpha = 0.18f),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.budget_progress_top))
        )
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_remaining_top)), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.budget_remaining), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            Text(currency.format(remaining), color = DuitKuOrange, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun BudgetCard(budget: BudgetDto, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val progress = (budget.percentage / 100.0).toFloat()
    val (barStart, barEnd, pillBg) = budgetProgressColors(budget.status)
    val pillFg = budgetStatusTextColor(budget.status)
    val statusText = when (budget.status) {
        "danger" -> R.string.budget_status_exceeded_short
        "warning" -> R.string.budget_status_warning_short
        else -> R.string.budget_status_safe
    }
    val visual = categoryVisual(budget.categoryName, isIncome = false)

    DuitKuCard(
        modifier = modifier,
        radius = dimensionResource(R.dimen.budget_card_radius),
        contentPadding = dimensionResource(R.dimen.budget_card_padding)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.budget_card_gap))) {
            DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground)
            Column(Modifier.weight(1f)) {
                Text(budget.categoryName, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                Text(
                    stringResource(R.string.budget_limit_pair, currency.format(budget.spent), currency.format(budget.amountLimit)),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuMuted,
                    maxLines = 1
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                    DuitKuPillBadge(text = stringResource(statusText), backgroundColor = pillBg, contentColor = pillFg)
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.transaction_more_description),
                            tint = DuitKuMuted,
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.ds_small_icon_size))
                                .clickable { menuOpen = true }
                        )
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                            DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onDelete() })
                        }
                    }
                }
                Text(stringResource(R.string.dashboard_percent, budget.percentage.toInt()), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
            }
        }
        DuitKuProgressBar(
            progress = progress,
            startColor = barStart,
            endColor = barEnd,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.budget_progress_top))
        )
    }
}

@Composable
fun BudgetFormScreen(viewModel: BudgetViewModel, budgetId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = budgetId != null
    val monthNames = remember { DateFormatSymbols(Locale("id", "ID")).months.take(12) }
    val selectedCategory = state.categories.firstOrNull { it.id == state.categoryId }?.name.orEmpty()
    LaunchedEffect(budgetId) { viewModel.beginForm(budgetId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (isEdit) R.string.budget_edit_title else R.string.budget_add_title),
            onBack = onDone
        )
        if (state.formLoading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
        } else {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.budget_page_padding))
            ) {
                DuitKuInfoBanner(text = stringResource(R.string.budget_form_info))
                if (isEdit) {
                    Text(stringResource(R.string.budget_category_label), Modifier.padding(top = dimensionResource(R.dimen.budget_field_top)), style = MaterialTheme.typography.labelMedium, color = DuitKuMuted)
                    Text(state.items.firstOrNull { it.id == budgetId }?.categoryName.orEmpty(), Modifier.padding(top = dimensionResource(R.dimen.budget_value_top)), style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
                    Text(stringResource(R.string.dashboard_period, monthNames[state.formMonth - 1], state.formYear.toIntOrNull() ?: state.year), Modifier.padding(top = dimensionResource(R.dimen.budget_value_top)), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                } else {
                    BudgetCategoryDropdown(selectedCategory, state.categories.map { it.id to it.name }, state.categoryErrorResId, viewModel::setCategory)
                    Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_field_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.budget_form_gap))) {
                        BudgetMonthDropdown(monthNames, state.formMonth, viewModel::setMonth, Modifier.weight(1f))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.budget_year_label), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy, modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)))
                            OutlinedTextField(
                                value = state.formYear,
                                onValueChange = viewModel::setYear,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = DuitKuNavy, fontWeight = FontWeight.Bold),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = state.yearErrorResId != null,
                                supportingText = state.yearErrorResId?.let { { Text(stringResource(it)) } },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DuitKuOrange,
                                    unfocusedBorderColor = DuitKuLine,
                                    focusedContainerColor = DuitKuWhite,
                                    unfocusedContainerColor = DuitKuWhite
                                )
                            )
                        }
                    }
                }
                RupiahAmountField(state.amountLimit, viewModel::setAmount, R.string.budget_amount_label, state.amountErrorResId, Modifier.padding(top = dimensionResource(R.dimen.budget_field_top)))
                state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                Spacer(Modifier.height(dimensionResource(R.dimen.budget_bottom_spacing)))
            }
            Box(Modifier.padding(horizontal = dimensionResource(R.dimen.budget_page_padding), vertical = dimensionResource(R.dimen.budget_action_padding))) {
                DuitKuPrimaryButton(
                    text = stringResource(R.string.budget_save),
                    loading = state.formSaving,
                    enabled = !state.formLoading,
                    onClick = viewModel::save
                )
            }
        }
    }
}

@Composable
private fun BudgetCategoryDropdown(selected: String, options: List<Pair<String, String>>, errorResId: Int?, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val visual = categoryVisual(selected, isIncome = false)
    Column(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.budget_field_top))) {
        Text(stringResource(R.string.budget_category_label), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy, modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)))
        Box {
            Surface(
                Modifier.fillMaxWidth().clickable(enabled = options.isNotEmpty()) { expanded = true },
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                color = DuitKuWhite,
                border = BorderStroke(dimensionResource(R.dimen.ds_hairline), if (errorResId != null) MaterialTheme.colorScheme.error else DuitKuLine)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_small)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
                ) {
                    DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground, size = dimensionResource(R.dimen.ds_icon_box_size_sm), radius = dimensionResource(R.dimen.ds_icon_box_radius_sm), iconSize = dimensionResource(R.dimen.icon_size_small))
                    Text(selected.ifBlank { stringResource(R.string.budget_category_hint) }, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (selected.isBlank()) DuitKuMuted else DuitKuNavy)
                    Icon(imageVector = Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_dropdown), tint = DuitKuMuted)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, name) -> DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(id) }) }
            }
        }
        errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (options.isEmpty() && errorResId == null) Text(stringResource(R.string.budget_no_categories), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun BudgetMonthDropdown(monthNames: List<String>, selectedMonth: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(stringResource(R.string.budget_month_label), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy, modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)))
        Box {
            Surface(
                Modifier.fillMaxWidth().clickable { expanded = true },
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                color = DuitKuWhite,
                border = BorderStroke(dimensionResource(R.dimen.ds_hairline), DuitKuLine)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.budget_dropdown_padding)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(monthNames[selectedMonth - 1], style = MaterialTheme.typography.bodyMedium, color = DuitKuNavy)
                    Icon(imageVector = Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_dropdown), tint = DuitKuMuted, modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size)))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                monthNames.forEachIndexed { index, name -> DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(index + 1) }) }
            }
        }
    }
}
