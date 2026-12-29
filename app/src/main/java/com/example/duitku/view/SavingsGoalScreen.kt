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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.SavingsGoalDto
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeContainer
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuOrangeText
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.SavingsGoalViewModel
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalScreen(viewModel: SavingsGoalViewModel, onEdit: (String) -> Unit, onAdd: () -> Unit, onBudgets: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<SavingsGoalDto?>(null) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    LaunchedEffect(Unit) { viewModel.loadGoals() }
    LaunchedEffect(state.depositSaved) { if (state.depositSaved) viewModel.clearDepositResult() }

    val filtered = state.items.filter { it.name.contains(state.search, ignoreCase = true) }
    val totalCurrent = state.items.sumOf { it.currentAmount }
    val totalTarget = state.items.sumOf { it.targetAmount }
    val totalProgress = if (totalTarget > 0) (totalCurrent / totalTarget).coerceIn(0.0, 1.0).toFloat() else 0f

    Column(
        modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.goal_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.goal_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(stringResource(R.string.goal_title), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                Text(stringResource(R.string.goal_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
            }
            DuitKuHeaderIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.goal_add_description),
                onClick = onAdd,
                containerColor = DuitKuOrange,
                contentColor = DuitKuWhite,
                bordered = false
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.goal_summary_top)))
        GoalSummaryCard(totalCurrent, totalTarget, totalProgress, currency)
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
        DuitKuSegmentedControl(
            options = listOf(stringResource(R.string.nav_budgets_short), stringResource(R.string.goal_tab)),
            selectedIndex = 1,
            onSelect = { if (it == 0) onBudgets() }
        )
        if (state.items.isNotEmpty() || state.search.isNotBlank()) {
            DuitKuSearchBar(
                value = state.search,
                onValueChange = viewModel::setSearch,
                placeholder = stringResource(R.string.goal_search_hint),
                modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_item))
            )
        }

        when {
            state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
            state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::loadGoals, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
            }
            filtered.isEmpty() -> DuitKuCard(contentPadding = dimensionResource(R.dimen.padding_medium), modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_item))) {
                Text(stringResource(if (state.search.isBlank()) R.string.goal_empty else R.string.goal_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            }
            else -> filtered.forEachIndexed { index, goal ->
                SavingsGoalCard(
                    goal = goal,
                    index = index,
                    currency = currency,
                    onDeposit = { viewModel.beginDeposit(goal.id) },
                    onEdit = { onEdit(goal.id) },
                    onDelete = { deleteTarget = goal },
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.goal_card_top))
                )
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
        DuitKuDashedButton(text = stringResource(R.string.goal_add_action), onClick = onAdd)
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), color = DuitKuOrange)
        Spacer(Modifier.height(dimensionResource(R.dimen.goal_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }

    state.depositId?.let { id ->
        val goal = state.items.firstOrNull { it.id == id }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (!state.depositSaving) viewModel.cancelDeposit() },
            sheetState = sheetState,
            containerColor = DuitKuWhite,
            shape = RoundedCornerShape(
                topStart = dimensionResource(R.dimen.ds_sheet_radius),
                topEnd = dimensionResource(R.dimen.ds_sheet_radius)
            ),
            dragHandle = null
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.ds_screen_padding), vertical = dimensionResource(R.dimen.padding_medium))
            ) {
                DuitKuSheetGrabber()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.goal_deposit_title), style = MaterialTheme.typography.titleLarge, color = DuitKuNavy)
                        if (goal != null) {
                            Text(
                                stringResource(R.string.goal_deposit_progress_meta, goal.name, goal.percentage.toInt()),
                                style = MaterialTheme.typography.bodySmall,
                                color = DuitKuMuted
                            )
                        }
                    }
                    if (goal != null) {
                        DuitKuPillBadge(
                            text = stringResource(R.string.goal_remaining, currency.format(goal.remaining)),
                            backgroundColor = DuitKuBlueContainer,
                            contentColor = DuitKuBlueText
                        )
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                DuitKuInfoBanner(text = stringResource(R.string.goal_deposit_independent))
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
                RupiahAmountField(state.depositAmount, viewModel::setDepositAmount, R.string.goal_deposit_amount_label, state.depositErrorResId)
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                DuitKuPrimaryButton(
                    text = stringResource(R.string.goal_deposit_save),
                    loading = state.depositSaving,
                    onClick = viewModel::deposit
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            }
        }
    }

    deleteTarget?.let { goal ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.goal_delete_title)) },
            text = { Text(stringResource(R.string.goal_delete_message, goal.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(goal.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun GoalSummaryCard(current: Double, target: Double, progress: Float, currency: NumberFormat) {
    DuitKuHeroCard(contentPadding = dimensionResource(R.dimen.goal_summary_padding)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.goal_summary_title).uppercase(), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            DuitKuPillBadge(
                text = stringResource(R.string.dashboard_percent, (progress * 100).toInt()),
                backgroundColor = DuitKuWhite.copy(alpha = 0.14f),
                contentColor = DuitKuWhite
            )
        }
        Text(currency.format(current), Modifier.padding(top = dimensionResource(R.dimen.goal_summary_amount_top)), color = DuitKuWhite, style = MaterialTheme.typography.displaySmall, maxLines = 1)
        Text(stringResource(R.string.goal_summary_of, currency.format(target)), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
        DuitKuProgressBar(
            progress = progress,
            startColor = DuitKuOrangeLight,
            endColor = DuitKuOrangeDark,
            trackColor = DuitKuWhite.copy(alpha = 0.18f),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.goal_progress_top))
        )
    }
}

@Composable
private fun SavingsGoalCard(goal: SavingsGoalDto, index: Int, currency: NumberFormat, onDeposit: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val progress = (goal.percentage / 100.0).toFloat()
    val deadline = remember(goal.deadline) {
        runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(goal.deadline)?.let {
                DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("id", "ID")).format(it)
            }
        }.getOrNull() ?: goal.deadline
    }
    val iconPalette = when (index % 3) {
        0 -> DuitKuNavy to DuitKuWhite
        1 -> DuitKuGreenContainer to DuitKuGreenText
        else -> DuitKuOrangeContainer to DuitKuOrangeText
    }

    DuitKuCard(
        modifier = modifier,
        radius = dimensionResource(R.dimen.goal_card_radius),
        contentPadding = dimensionResource(R.dimen.goal_card_padding)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.goal_card_gap))) {
            DuitKuIconBox(
                icon = goalIconForName(goal.name),
                backgroundColor = iconPalette.first,
                contentColor = iconPalette.second
            )
            Column(Modifier.weight(1f)) {
                Text(goal.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                Text(stringResource(R.string.goal_collected_of, currency.format(goal.currentAmount), currency.format(goal.targetAmount)), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted, maxLines = 1)
            }
            DuitKuPillBadge(text = deadline, backgroundColor = DuitKuBlueContainer, contentColor = DuitKuBlueText)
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
        Row(
            Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_progress_top)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.goal_progress_gap))
        ) {
            DuitKuProgressBar(
                progress = progress,
                startColor = DuitKuOrangeLight,
                endColor = DuitKuOrangeDark,
                modifier = Modifier.weight(1f)
            )
            Text(stringResource(R.string.dashboard_percent, goal.percentage.toInt()), style = MaterialTheme.typography.labelSmall, color = DuitKuOrangeText)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.goal_action_top)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.goal_remaining, currency.format(goal.remaining)), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
            Surface(
                onClick = onDeposit,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_chip_radius)),
                color = DuitKuNavy,
                contentColor = DuitKuWhite
            ) {
                Text(
                    stringResource(R.string.goal_deposit_action_plus),
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_small)
                    ),
                    style = MaterialTheme.typography.labelSmall
                )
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

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (isEdit) R.string.goal_edit_title else R.string.goal_add_title),
            onBack = onDone
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.goal_page_padding))
        ) {
            Text(stringResource(R.string.goal_name_label), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy, modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)))
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::setName,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = DuitKuNavy, fontWeight = FontWeight.Bold),
                isError = state.nameErrorResId != null,
                supportingText = state.nameErrorResId?.let { { Text(stringResource(it)) } },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DuitKuOrange,
                    unfocusedBorderColor = DuitKuLine,
                    focusedContainerColor = DuitKuWhite,
                    unfocusedContainerColor = DuitKuWhite
                )
            )
            RupiahAmountField(state.targetAmount, viewModel::setTargetAmount, R.string.goal_target_label, state.targetErrorResId, Modifier.padding(top = dimensionResource(R.dimen.goal_field_top)))
            RupiahAmountField(state.currentAmount, viewModel::setCurrentAmount, R.string.goal_current_label, state.currentErrorResId, Modifier.padding(top = dimensionResource(R.dimen.goal_field_top)))
            DatePickerField(state.deadline, R.string.goal_deadline_label, state.deadlineErrorResId, R.dimen.goal_field_top, viewModel::setDeadline)
            DuitKuInfoBanner(
                text = stringResource(R.string.goal_deposit_independent),
                modifier = Modifier.padding(top = dimensionResource(R.dimen.goal_form_hint_top))
            )
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(dimensionResource(R.dimen.goal_bottom_spacing)))
        }
        Box(Modifier.padding(horizontal = dimensionResource(R.dimen.goal_page_padding), vertical = dimensionResource(R.dimen.goal_action_padding))) {
            DuitKuPrimaryButton(
                text = stringResource(R.string.goal_save),
                loading = state.formSaving,
                onClick = viewModel::save
            )
        }
    }
}
