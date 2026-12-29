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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.TransactionDto
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.TransactionViewModel
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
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

    Column(
        modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.transaction_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.transaction_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(stringResource(R.string.nav_transactions), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                Text(stringResource(R.string.transaction_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
            }
            DuitKuHeaderIconButton(
                icon = Icons.Rounded.Tune,
                contentDescription = stringResource(R.string.transaction_filter_hint),
                onClick = { viewModel.setTypeFilter(if (state.typeFilter == null) "expense" else if (state.typeFilter == "expense") "income" else null) }
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.transaction_section_gap)))
        DuitKuSearchBar(
            value = state.search,
            onValueChange = viewModel::setSearch,
            placeholder = stringResource(R.string.transaction_search_hint)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.transaction_filter_top)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_filter_gap))
        ) {
            DuitKuPillChip(stringResource(R.string.transaction_filter_all), state.typeFilter == null, { viewModel.setTypeFilter(null) })
            DuitKuPillChip(stringResource(R.string.transaction_filter_income), state.typeFilter == "income", { viewModel.setTypeFilter("income") })
            DuitKuPillChip(stringResource(R.string.transaction_filter_expense), state.typeFilter == "expense", { viewModel.setTypeFilter("expense") })
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.transaction_summary_top)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.dashboard_period, monthName, state.year),
                    style = MaterialTheme.typography.titleSmall,
                    color = DuitKuNavy
                )
                TextButton(
                    onClick = viewModel::previousMonth,
                    modifier = Modifier.semantics { contentDescription = previousDescription }
                ) { Text(stringResource(R.string.dashboard_previous_month), color = DuitKuNavy) }
                TextButton(
                    onClick = viewModel::nextMonth,
                    modifier = Modifier.semantics { contentDescription = nextDescription }
                ) { Text(stringResource(R.string.dashboard_next_month), color = DuitKuNavy) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_summary_gap))) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.transaction_income_short), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                    Text(stringResource(R.string.dashboard_income_amount, currency.format(income)), style = MaterialTheme.typography.labelSmall, color = DuitKuGreen)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.transaction_expense_short), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                    Text(stringResource(R.string.dashboard_expense_amount, currency.format(expense)), style = MaterialTheme.typography.labelSmall, color = DuitKuNavy)
                }
            }
        }

        if (state.loading && state.items.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DuitKuNavy)
            }
        } else if (state.errorResId != null && state.items.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::loadTransactions, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) {
                    Text(stringResource(R.string.btn_retry))
                }
            }
        } else if (filtered.isEmpty()) {
            DuitKuCard(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_medium)),
                contentPadding = dimensionResource(R.dimen.padding_medium)
            ) {
                Text(
                    stringResource(if (state.search.isBlank()) R.string.transaction_empty else R.string.transaction_search_empty),
                    color = DuitKuMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else {
            filtered.groupBy { it.transactionDate }.forEach { (date, transactions) ->
                Text(
                    transactionDateLabel(date).uppercase(),
                    Modifier.padding(
                        start = dimensionResource(R.dimen.transaction_date_inset),
                        top = dimensionResource(R.dimen.transaction_date_top),
                        bottom = dimensionResource(R.dimen.transaction_date_bottom)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuMuted
                )
                DuitKuCard(
                    radius = dimensionResource(R.dimen.transaction_card_radius),
                    contentPadding = dimensionResource(R.dimen.transaction_card_padding)
                ) {
                    transactions.forEachIndexed { index, item ->
                        TransactionRow(item, currency, onEdit = { onEdit(item.id) }, onDelete = { deleteTarget = item })
                        if (index != transactions.lastIndex) {
                            HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                        }
                    }
                }
            }
        }
        state.errorResId?.let {
            Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error)
        }
        if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), color = DuitKuOrange)
        Spacer(Modifier.height(dimensionResource(R.dimen.transaction_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.transaction_delete_title)) },
            text = { Text(stringResource(R.string.transaction_delete_message, item.note?.takeIf(String::isNotBlank) ?: item.categoryName)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(item.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun TransactionRow(item: TransactionDto, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val income = item.type == "income"
    val moreDescription = stringResource(R.string.transaction_more_description)
    val visual = categoryVisual(item.categoryName, isIncome = income)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.transaction_row_padding)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.transaction_row_gap))
    ) {
        DuitKuIconBox(
            icon = visual.icon,
            backgroundColor = visual.background,
            contentColor = visual.foreground
        )
        Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
            Text(
                item.note?.takeIf(String::isNotBlank) ?: item.categoryName,
                style = MaterialTheme.typography.titleSmall,
                color = DuitKuNavy,
                maxLines = 1
            )
            Text(
                stringResource(R.string.transaction_meta, item.categoryName, item.walletName),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted,
                maxLines = 1
            )
        }
        Text(
            stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, currency.format(item.amount)),
            style = MaterialTheme.typography.labelLarge,
            color = if (income) DuitKuGreen else DuitKuNavy
        )
        Box {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = moreDescription,
                tint = DuitKuMuted,
                modifier = Modifier
                    .clickable { menuOpen = true }
                    .padding(dimensionResource(R.dimen.padding_extra_small))
                    .size(dimensionResource(R.dimen.ds_small_icon_size))
                    .semantics { contentDescription = moreDescription }
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onDelete() })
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

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (isEdit) R.string.transaction_edit_title else R.string.transaction_add_title),
            onBack = onDone
        )
        if (state.formLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
        } else {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.transaction_page_padding))
            ) {
                DuitKuSegmentedControl(
                    options = listOf(
                        stringResource(R.string.transaction_filter_expense),
                        stringResource(R.string.transaction_filter_income)
                    ),
                    selectedIndex = if (state.type == "expense") 0 else 1,
                    onSelect = { index -> viewModel.setType(if (index == 0) "expense" else "income") }
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.transaction_form_section_gap)))
                DuitKuCard(
                    radius = dimensionResource(R.dimen.ds_card_radius),
                    contentPadding = dimensionResource(R.dimen.ds_amount_card_padding)
                ) {
                    Text(
                        stringResource(if (state.type == "income") R.string.transaction_income_amount_label else R.string.transaction_expense_amount_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = DuitKuMuted
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    RupiahAmountField(state.amount, viewModel::setAmount, R.string.transaction_amount_label, state.amountErrorResId)
                }
                DatePickerField(state.date, R.string.transaction_date_label, state.dateErrorResId, R.dimen.transaction_field_gap, viewModel::setDate)
                TransactionDropdown(
                    label = R.string.transaction_category_label,
                    selected = categories.firstOrNull { it.id == state.categoryId }?.name.orEmpty(),
                    errorResId = state.categoryErrorResId,
                    emptyResId = R.string.transaction_no_categories,
                    options = categories.map { it.id to it.name },
                    isCategory = true,
                    isIncome = state.type == "income",
                    onSelect = viewModel::setCategory
                )
                TransactionDropdown(
                    label = R.string.transaction_wallet_label,
                    selected = state.wallets.firstOrNull { it.id == state.walletId }?.let { stringResource(R.string.transaction_wallet_option, it.name, it.type) }.orEmpty(),
                    errorResId = state.walletErrorResId,
                    emptyResId = R.string.transaction_no_wallets,
                    options = state.wallets.map { it.id to stringResource(R.string.transaction_wallet_option, it.name, it.type) },
                    isCategory = false,
                    walletType = state.wallets.firstOrNull { it.id == state.walletId }?.type.orEmpty(),
                    onSelect = viewModel::setWallet
                )
                Column(Modifier.padding(top = dimensionResource(R.dimen.transaction_field_gap))) {
                    Text(
                        stringResource(R.string.transaction_note_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = DuitKuNavy,
                        modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small))
                    )
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::setNote,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = DuitKuMuted,
                                modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
                            )
                        },
                        placeholder = { Text(stringResource(R.string.transaction_note_hint), color = DuitKuMuted) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = DuitKuNavy, fontWeight = FontWeight.SemiBold),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DuitKuOrange,
                            unfocusedBorderColor = DuitKuLine,
                            focusedContainerColor = DuitKuWhite,
                            unfocusedContainerColor = DuitKuWhite
                        )
                    )
                }
                if (walletName.isNotBlank()) {
                    DuitKuInfoBanner(
                        text = stringResource(if (state.type == "income") R.string.transaction_balance_increase else R.string.transaction_balance_decrease, walletName),
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.transaction_info_top))
                    )
                }
                state.formErrorResId?.let {
                    Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.transaction_bottom_spacing)))
            }
            Box(Modifier.padding(horizontal = dimensionResource(R.dimen.transaction_page_padding), vertical = dimensionResource(R.dimen.transaction_save_padding))) {
                DuitKuPrimaryButton(
                    text = stringResource(if (isEdit) R.string.transaction_save_edit else R.string.transaction_save_add),
                    loading = state.formSaving,
                    enabled = !state.formLoading,
                    onClick = viewModel::save
                )
            }
        }
    }
}

@Composable
private fun TransactionDropdown(
    label: Int,
    selected: String,
    errorResId: Int?,
    emptyResId: Int,
    options: List<Pair<String, String>>,
    isCategory: Boolean,
    isIncome: Boolean = false,
    walletType: String = "",
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val visual = if (isCategory) categoryVisual(selected, isIncome) else walletVisual(walletType)
    Column(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.transaction_field_gap))) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = DuitKuNavy,
            modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small))
        )
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = options.isNotEmpty()) { expanded = true },
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                color = DuitKuWhite,
                border = BorderStroke(
                    dimensionResource(R.dimen.ds_hairline),
                    if (errorResId != null) MaterialTheme.colorScheme.error else DuitKuLine
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.padding_small), vertical = dimensionResource(R.dimen.padding_small)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
                ) {
                    DuitKuIconBox(
                        icon = visual.icon,
                        backgroundColor = visual.background,
                        contentColor = visual.foreground,
                        size = dimensionResource(R.dimen.ds_icon_box_size_sm),
                        radius = dimensionResource(R.dimen.ds_icon_box_radius_sm),
                        iconSize = dimensionResource(R.dimen.icon_size_small)
                    )
                    Text(
                        selected.ifBlank { stringResource(emptyResId) },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selected.isBlank()) DuitKuMuted else DuitKuNavy
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_dropdown),
                        tint = DuitKuMuted
                    )
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, name) ->
                    DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(id) })
                }
            }
        }
        errorResId?.let {
            Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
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
