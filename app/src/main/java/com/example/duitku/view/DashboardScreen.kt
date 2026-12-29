package com.example.duitku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.BudgetSummaryItem
import com.example.duitku.modeldata.TransactionSummaryItem
import com.example.duitku.modeldata.UserSession
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.DashboardViewModel
import java.text.DateFormat
import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    session: UserSession?,
    viewModel: DashboardViewModel,
    onSeeBudgets: () -> Unit,
    onSeeTransactions: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val monthName = remember(state.month) { DateFormatSymbols(Locale("id", "ID")).months[state.month - 1] }
    val today = remember { DateFormat.getDateInstance(DateFormat.FULL, Locale("id", "ID")).format(Date()).uppercase() }
    var balanceVisible by remember { mutableStateOf(true) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    val previousMonthDescription = stringResource(R.string.dashboard_previous_month_description)
    val nextMonthDescription = stringResource(R.string.dashboard_next_month_description)

    Column(
        modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.dashboard_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.dashboard_header_bottom)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(today, style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(
                    stringResource(R.string.dashboard_greeting, session?.name?.substringBefore(" ").orEmpty()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DuitKuNavy
                )
                Text(
                    stringResource(R.string.dashboard_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = DuitKuMuted
                )
            }
            Surface(
                onClick = onOpenProfile,
                modifier = Modifier.size(dimensionResource(R.dimen.dashboard_avatar_size)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_avatar_radius)),
                color = DuitKuOrange,
                shadowElevation = 4.dp
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(DuitKuOrangeLight, DuitKuOrangeDark)))
                        .semantics { contentDescription = session?.name.orEmpty() }
                ) {
                    Text(
                        session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback),
                        style = MaterialTheme.typography.titleMedium,
                        color = DuitKuWhite
                    )
                }
            }
        }

        if (state.loading && state.data == null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.padding_extra_large)),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = DuitKuNavy) }
        } else if (state.data == null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.padding_extra_large)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(state.errorResId ?: R.string.error_unknown), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Button(onClick = viewModel::retry) { Text(stringResource(R.string.btn_retry)) }
            }
        } else {
            val data = state.data!!
            SummaryCard(
                balance = data.totalBalance,
                walletCount = data.walletCount,
                income = data.income,
                expense = data.expense,
                budgets = data.budgets,
                balanceVisible = balanceVisible,
                currency = currency,
                onToggleBalance = { balanceVisible = !balanceVisible }
            )
            SectionHeading(
                title = stringResource(R.string.dashboard_budgets),
                action = stringResource(R.string.dashboard_see_all),
                onClick = onSeeBudgets,
                modifier = Modifier.padding(
                    top = dimensionResource(R.dimen.dashboard_section_spacing),
                    bottom = dimensionResource(R.dimen.dashboard_heading_gap)
                )
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = viewModel::previousMonth,
                    modifier = Modifier.semantics { contentDescription = previousMonthDescription }
                ) { Text(stringResource(R.string.dashboard_previous_month), color = DuitKuNavy) }
                Text(
                    stringResource(R.string.dashboard_period, monthName, state.year),
                    style = MaterialTheme.typography.labelMedium,
                    color = DuitKuMuted
                )
                TextButton(
                    onClick = viewModel::nextMonth,
                    modifier = Modifier.semantics { contentDescription = nextMonthDescription }
                ) { Text(stringResource(R.string.dashboard_next_month), color = DuitKuNavy) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_budget_spacing))) {
                data.budgets.chunked(2).firstOrNull()?.forEach {
                    BudgetSummaryTile(it, currency, Modifier.weight(1f))
                }
                if (data.budgets.size == 1) Spacer(Modifier.weight(1f))
            }
            data.budgets.drop(2).chunked(2).forEach { pair ->
                Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_budget_spacing)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_budget_spacing))) {
                    pair.forEach { BudgetSummaryTile(it, currency, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (data.budgets.isEmpty()) {
                DuitKuCard(contentPadding = dimensionResource(R.dimen.dashboard_budget_card_padding)) {
                    Text(stringResource(R.string.dashboard_no_budgets), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                }
            }

            SectionHeading(
                title = stringResource(R.string.dashboard_recent_transactions),
                action = stringResource(R.string.dashboard_see_all),
                onClick = onSeeTransactions,
                modifier = Modifier.padding(
                    top = dimensionResource(R.dimen.dashboard_section_spacing),
                    bottom = dimensionResource(R.dimen.dashboard_heading_gap)
                )
            )
            DuitKuCard(
                radius = dimensionResource(R.dimen.dashboard_card_radius),
                contentPadding = dimensionResource(R.dimen.dashboard_transaction_padding)
            ) {
                if (data.recentTransactions.isEmpty()) {
                    Text(stringResource(R.string.dashboard_no_transactions), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                } else {
                    data.recentTransactions.forEachIndexed { index, transaction ->
                        DashboardTransactionRow(transaction, currency)
                        if (index != data.recentTransactions.lastIndex) {
                            HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                        }
                    }
                }
            }
            state.errorResId?.let {
                Text(
                    stringResource(it),
                    Modifier.padding(top = dimensionResource(R.dimen.spacing_small)),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), color = DuitKuOrange)
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }
}

@Composable
private fun SummaryCard(
    balance: Double,
    walletCount: Int,
    income: Double,
    expense: Double,
    budgets: List<BudgetSummaryItem>,
    balanceVisible: Boolean,
    currency: NumberFormat,
    onToggleBalance: () -> Unit
) {
    val budgetLimit = budgets.sumOf { it.amountLimit }
    val budgetSpent = budgets.sumOf { it.spent }
    val budgetProgress = if (budgetLimit > 0) (budgetSpent / budgetLimit).coerceIn(0.0, 1.0).toFloat() else 0f

    DuitKuHeroCard(contentPadding = dimensionResource(R.dimen.dashboard_summary_padding)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.dashboard_total_balance).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuWhite.copy(alpha = 0.72f)
            )
            TextButton(
                onClick = onToggleBalance,
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_extra_small))
            ) {
                Icon(
                    imageVector = if (balanceVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = stringResource(R.string.cd_toggle_balance),
                    tint = DuitKuWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(dimensionResource(R.dimen.ds_xs_icon_size))
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
                Text(
                    stringResource(if (balanceVisible) R.string.dashboard_hide_balance else R.string.dashboard_show_balance),
                    color = DuitKuWhite.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (balanceVisible) currency.format(balance) else stringResource(R.string.dashboard_balance_hidden),
                    style = MaterialTheme.typography.displaySmall,
                    color = DuitKuWhite,
                    maxLines = 1
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_extra_small)))
                Text(
                    stringResource(R.string.dashboard_wallet_count, walletCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuWhite.copy(alpha = 0.68f)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_ring_label_gap))
            ) {
                DuitKuProgressRing(
                    progress = budgetProgress,
                    label = stringResource(R.string.dashboard_percent, (budgetProgress * 100).toInt())
                )
                Text(
                    stringResource(R.string.dashboard_budget_short),
                    color = DuitKuWhite.copy(alpha = 0.62f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.dashboard_cash_flow_top)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_column_spacing))
        ) {
            CashFlowCard(
                label = R.string.dashboard_income,
                amount = currency.format(income),
                income = true,
                modifier = Modifier.weight(1f)
            )
            CashFlowCard(
                label = R.string.dashboard_expense,
                amount = currency.format(expense),
                income = false,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CashFlowCard(label: Int, amount: String, income: Boolean, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                DuitKuWhite.copy(alpha = 0.09f),
                RoundedCornerShape(dimensionResource(R.dimen.dashboard_cash_card_radius))
            )
            .padding(
                horizontal = dimensionResource(R.dimen.dashboard_cash_card_padding),
                vertical = dimensionResource(R.dimen.padding_small)
            )
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            color = DuitKuWhite.copy(alpha = 0.64f)
        )
        Text(
            stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, amount),
            style = MaterialTheme.typography.labelLarge,
            color = if (income) DuitKuGreen else DuitKuOrange,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
        Text(
            action,
            modifier = Modifier.clickable(onClick = onClick),
            color = DuitKuOrangeDark,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun BudgetSummaryTile(budget: BudgetSummaryItem, currency: NumberFormat, modifier: Modifier) {
    val labelRes = when (budget.status) {
        "danger" -> R.string.budget_status_exceeded_short
        "warning" -> R.string.budget_status_warning_short
        else -> R.string.budget_status_safe
    }
    val (barStart, barEnd, pillBg) = budgetProgressColors(budget.status)
    val pillFg = budgetStatusTextColor(budget.status)
    val visual = categoryVisual(budget.categoryName, isIncome = false)

    DuitKuCard(
        modifier = modifier,
        radius = dimensionResource(R.dimen.dashboard_budget_card_radius),
        contentPadding = dimensionResource(R.dimen.dashboard_budget_card_padding)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DuitKuIconBox(
                icon = visual.icon,
                backgroundColor = visual.background,
                contentColor = visual.foreground,
                size = dimensionResource(R.dimen.ds_icon_box_size_sm),
                radius = dimensionResource(R.dimen.ds_icon_box_radius_sm),
                iconSize = dimensionResource(R.dimen.icon_size_small)
            )
            DuitKuPillBadge(
                text = stringResource(labelRes),
                backgroundColor = pillBg,
                contentColor = pillFg
            )
        }
        Text(
            budget.categoryName,
            Modifier.padding(top = dimensionResource(R.dimen.dashboard_budget_title_top)),
            style = MaterialTheme.typography.titleSmall,
            color = DuitKuNavy,
            maxLines = 1
        )
        Text(
            currency.format(budget.spent),
            Modifier.padding(top = dimensionResource(R.dimen.dashboard_budget_spent_top)),
            style = MaterialTheme.typography.labelLarge,
            color = DuitKuNavy,
            maxLines = 1
        )
        Text(
            stringResource(R.string.dashboard_budget_limit, currency.format(budget.amountLimit)),
            style = MaterialTheme.typography.labelSmall,
            color = DuitKuMuted,
            maxLines = 1
        )
        DuitKuProgressBar(
            progress = (budget.percentage / 100.0).toFloat(),
            startColor = barStart,
            endColor = barEnd,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.dashboard_progress_spacing))
        )
    }
}

@Composable
private fun DashboardTransactionRow(transaction: TransactionSummaryItem, currency: NumberFormat) {
    val income = transaction.type == "income"
    val visual = categoryVisual(transaction.categoryName, isIncome = income)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.dashboard_transaction_row_padding)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_column_spacing))
    ) {
        DuitKuIconBox(
            icon = visual.icon,
            backgroundColor = visual.background,
            contentColor = visual.foreground
        )
        Column(Modifier.weight(1f)) {
            Text(
                transaction.note?.takeIf { it.isNotBlank() } ?: transaction.categoryName,
                style = MaterialTheme.typography.titleSmall,
                color = DuitKuNavy,
                maxLines = 1
            )
            Text(
                stringResource(R.string.dashboard_transaction_meta, transaction.categoryName, transaction.walletName),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted,
                maxLines = 1
            )
        }
        Text(
            stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, currency.format(transaction.amount)),
            style = MaterialTheme.typography.labelLarge,
            color = if (income) DuitKuGreen else DuitKuNavy
        )
    }
}
