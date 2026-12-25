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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.BudgetSummaryItem
import com.example.duitku.modeldata.TransactionSummaryItem
import com.example.duitku.modeldata.UserSession
import com.example.duitku.ui.theme.DuitKuAmber
import com.example.duitku.ui.theme.DuitKuAmberContainer
import com.example.duitku.ui.theme.DuitKuAmberText
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuNavyLight
import com.example.duitku.ui.theme.DuitKuNavyMid
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuRedContainer
import com.example.duitku.ui.theme.DuitKuRedText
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
    val today = remember { DateFormat.getDateInstance(DateFormat.FULL, Locale("id", "ID")).format(Date()) }
    var balanceVisible by remember { mutableStateOf(true) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    val previousMonthDescription = stringResource(R.string.dashboard_previous_month_description)
    val nextMonthDescription = stringResource(R.string.dashboard_next_month_description)

    Column(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.dashboard_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(Modifier.fillMaxWidth().padding(bottom = dimensionResource(R.dimen.dashboard_header_bottom)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(today, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.dashboard_greeting, session?.name.orEmpty()), style = MaterialTheme.typography.headlineSmall, color = DuitKuNavy)
                Text(stringResource(R.string.dashboard_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                onClick = onOpenProfile,
                modifier = Modifier.size(dimensionResource(R.dimen.dashboard_avatar_size)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_avatar_radius)),
                color = DuitKuOrange,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.semantics { contentDescription = session?.name.orEmpty() }) {
                    Text(session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback), style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        if (state.loading && state.data == null) {
            Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_extra_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (state.data == null) {
            Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_extra_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId ?: R.string.error_unknown), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Button(onClick = viewModel::retry) { Text(stringResource(R.string.btn_retry)) }
            }
        } else {
            val data = state.data!!
            SummaryCard(data.totalBalance, data.walletCount, data.income, data.expense, data.budgets, balanceVisible, currency) { balanceVisible = !balanceVisible }
            SectionHeading(
                title = stringResource(R.string.dashboard_budgets),
                action = stringResource(R.string.dashboard_see_all),
                onClick = onSeeBudgets,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.dashboard_section_spacing), bottom = dimensionResource(R.dimen.dashboard_heading_gap))
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = viewModel::previousMonth, modifier = Modifier.semantics { contentDescription = previousMonthDescription }) { Text(stringResource(R.string.dashboard_previous_month)) }
                Text(stringResource(R.string.dashboard_period, monthName, state.year), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = viewModel::nextMonth, modifier = Modifier.semantics { contentDescription = nextMonthDescription }) { Text(stringResource(R.string.dashboard_next_month)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_budget_spacing))) {
                data.budgets.chunked(2).firstOrNull()?.forEach { BudgetCard(it, currency, Modifier.weight(1f)) }
                if (data.budgets.size == 1) Spacer(Modifier.weight(1f))
            }
            data.budgets.drop(2).chunked(2).forEach { pair ->
                Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_budget_spacing)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_budget_spacing))) {
                    pair.forEach { BudgetCard(it, currency, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (data.budgets.isEmpty()) Text(stringResource(R.string.dashboard_no_budgets), color = MaterialTheme.colorScheme.onSurfaceVariant)

            SectionHeading(
                title = stringResource(R.string.dashboard_recent_transactions),
                action = stringResource(R.string.dashboard_see_all),
                onClick = onSeeTransactions,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.dashboard_section_spacing), bottom = dimensionResource(R.dimen.dashboard_heading_gap))
            )
            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_card_radius)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
            ) {
                if (data.recentTransactions.isEmpty()) {
                    Text(stringResource(R.string.dashboard_no_transactions), Modifier.padding(dimensionResource(R.dimen.dashboard_transaction_padding)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else Column(Modifier.padding(horizontal = dimensionResource(R.dimen.dashboard_transaction_padding))) {
                    data.recentTransactions.forEachIndexed { index, transaction ->
                        TransactionRow(transaction, currency)
                        if (index != data.recentTransactions.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_bottom_spacing)))
    }
}

@Composable
private fun SummaryCard(balance: Double, walletCount: Int, income: Double, expense: Double, budgets: List<BudgetSummaryItem>, balanceVisible: Boolean, currency: NumberFormat, onToggleBalance: () -> Unit) {
    val budgetLimit = budgets.sumOf { it.amountLimit }
    val budgetSpent = budgets.sumOf { it.spent }
    val budgetProgress = if (budgetLimit > 0) (budgetSpent / budgetLimit).coerceIn(0.0, 1.0).toFloat() else 0f
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_card_radius)),
        colors = CardDefaults.cardColors(containerColor = DuitKuNavy),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.dashboard_summary_elevation))
    ) {
        Column(
            Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(DuitKuNavyMid, DuitKuNavyLight, DuitKuNavy)))
                .padding(dimensionResource(R.dimen.dashboard_summary_padding))
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.dashboard_total_balance), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f))
                TextButton(onClick = onToggleBalance, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = dimensionResource(R.dimen.dashboard_zero_padding))) {
                    Text(stringResource(if (balanceVisible) R.string.dashboard_hide_balance else R.string.dashboard_show_balance), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f), style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(if (balanceVisible) currency.format(balance) else stringResource(R.string.dashboard_balance_hidden), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                    Text(stringResource(R.string.dashboard_wallet_count, walletCount), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.68f))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_ring_label_gap))) {
                    Box(Modifier.size(dimensionResource(R.dimen.dashboard_ring_size)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(progress = { budgetProgress }, modifier = Modifier.fillMaxSize(), color = DuitKuOrange, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f), strokeWidth = dimensionResource(R.dimen.dashboard_ring_stroke))
                        Text(stringResource(R.string.dashboard_percent, (budgetProgress * 100).toInt()), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                    Text(stringResource(R.string.dashboard_budget_short), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.62f), style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.dashboard_cash_flow_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_column_spacing))) {
                CashFlowCard(R.string.dashboard_income, currency.format(income), true, Modifier.weight(1f))
                CashFlowCard(R.string.dashboard_expense, currency.format(expense), false, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CashFlowCard(label: Int, amount: String, income: Boolean, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(dimensionResource(R.dimen.dashboard_cash_card_radius)))
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.09f))
            .padding(horizontal = dimensionResource(R.dimen.dashboard_cash_card_padding), vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.62f))
        Text(stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, amount), style = MaterialTheme.typography.labelLarge, color = if (income) DuitKuGreen else DuitKuOrange)
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
        Text(action, modifier = Modifier.clickable(onClick = onClick), color = DuitKuAmberText, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun BudgetCard(budget: BudgetSummaryItem, currency: NumberFormat, modifier: Modifier) {
    val label = when (budget.status) {
        "danger" -> R.string.budget_status_exceeded
        "warning" -> R.string.budget_status_warning
        else -> R.string.budget_status_safe
    }
    val bg = when (budget.status) {
        "danger" -> DuitKuRedContainer
        "warning" -> DuitKuAmberContainer
        else -> DuitKuGreenContainer
    }
    val fg = when (budget.status) {
        "danger" -> DuitKuRedText
        "warning" -> DuitKuAmberText
        else -> DuitKuGreenText
    }
    val progressColor = when (budget.status) {
        "danger" -> MaterialTheme.colorScheme.error
        "warning" -> DuitKuAmber
        else -> DuitKuGreen
    }
    val iconBg = if (budget.categoryName.contains("transport", true)) DuitKuBlueContainer else DuitKuAmberContainer
    val iconFg = if (budget.categoryName.contains("transport", true)) DuitKuBlueText else DuitKuAmberText
    Card(modifier, shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_budget_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
        Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.dashboard_budget_card_padding))) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(dimensionResource(R.dimen.dashboard_budget_icon_size)).clip(RoundedCornerShape(dimensionResource(R.dimen.dashboard_budget_icon_radius))).background(iconBg), contentAlignment = Alignment.Center) {
                    Text(if (budget.categoryName.contains("transport", true)) stringResource(R.string.dashboard_transport_icon) else stringResource(R.string.dashboard_category_icon), color = iconFg, style = MaterialTheme.typography.labelLarge)
                }
                Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_status_radius)), color = bg) {
                    Text(stringResource(label), Modifier.padding(horizontal = dimensionResource(R.dimen.dashboard_status_padding_horizontal), vertical = dimensionResource(R.dimen.dashboard_status_padding_vertical)), color = fg, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(budget.categoryName, Modifier.padding(top = dimensionResource(R.dimen.dashboard_budget_title_top)), style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
            Text(currency.format(budget.spent), Modifier.padding(top = dimensionResource(R.dimen.dashboard_budget_spent_top)), style = MaterialTheme.typography.labelLarge, color = DuitKuNavy)
            Text(stringResource(R.string.dashboard_budget_limit, currency.format(budget.amountLimit)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            LinearProgressIndicator(progress = { (budget.percentage / 100.0).coerceIn(0.0, 1.0).toFloat() }, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.dashboard_progress_spacing)), color = progressColor, trackColor = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}

@Composable
private fun TransactionRow(transaction: TransactionSummaryItem, currency: NumberFormat) {
    val income = transaction.type == "income"
    Row(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.dashboard_transaction_row_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_column_spacing))) {
        val iconBg = if (income) DuitKuGreenContainer else if (transaction.categoryName.contains("transport", true)) DuitKuBlueContainer else DuitKuAmberContainer
        val iconFg = if (income) DuitKuGreenText else if (transaction.categoryName.contains("transport", true)) DuitKuBlueText else DuitKuAmberText
        Surface(modifier = Modifier.size(dimensionResource(R.dimen.dashboard_transaction_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.dashboard_transaction_icon_radius)), color = iconBg) {
            Box(contentAlignment = Alignment.Center) { Text(if (income) stringResource(R.string.dashboard_income_icon) else stringResource(R.string.dashboard_expense_icon), color = iconFg, style = MaterialTheme.typography.titleSmall) }
        }
        Column(Modifier.weight(1f)) {
            Text(transaction.note?.takeIf { it.isNotBlank() } ?: transaction.categoryName, style = MaterialTheme.typography.labelLarge, color = DuitKuNavy, maxLines = 1)
            Text(stringResource(R.string.dashboard_transaction_meta, transaction.categoryName, transaction.walletName), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text(stringResource(if (income) R.string.dashboard_income_amount else R.string.dashboard_expense_amount, currency.format(transaction.amount)), style = MaterialTheme.typography.labelMedium, color = if (income) DuitKuGreen else DuitKuNavy)
    }
}
