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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.WalletDto
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.WalletViewModel
import java.text.NumberFormat
import java.util.Locale

private val walletTypes = listOf(
    "Tunai" to R.string.wallet_type_cash,
    "Bank" to R.string.wallet_type_bank,
    "E-Wallet" to R.string.wallet_type_ewallet,
    "Lainnya" to R.string.wallet_type_other
)

@Composable
fun WalletScreen(viewModel: WalletViewModel, onEdit: (String) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<WalletDto?>(null) }
    var balanceVisible by remember { mutableStateOf(true) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    LaunchedEffect(Unit) { viewModel.loadWallets() }
    val filtered = state.items.filter { it.name.contains(state.search, ignoreCase = true) }

    Column(
        modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.wallet_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.wallet_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(stringResource(R.string.nav_wallets_short), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                Text(stringResource(R.string.wallet_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
            }
            DuitKuHeaderIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.wallet_add_description),
                onClick = onAdd,
                containerColor = DuitKuOrange,
                contentColor = DuitKuWhite,
                bordered = false
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.wallet_summary_top)))
        WalletSummaryCard(
            total = state.totalBalance,
            types = state.items.map { it.type }.distinct(),
            balanceVisible = balanceVisible,
            onToggleBalance = { balanceVisible = !balanceVisible },
            currency = currency
        )
        DuitKuSearchBar(
            value = state.search,
            onValueChange = viewModel::setSearch,
            placeholder = stringResource(R.string.wallet_search_hint),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_search_top))
        )
        when {
            state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
            state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::loadWallets, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
            }
            filtered.isEmpty() -> DuitKuCard(contentPadding = dimensionResource(R.dimen.padding_medium), modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_card_top))) {
                Text(stringResource(if (state.search.isBlank()) R.string.wallet_empty else R.string.wallet_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            }
            else -> filtered.forEach { wallet ->
                WalletCard(
                    wallet = wallet,
                    balanceVisible = balanceVisible,
                    currency = currency,
                    onEdit = { onEdit(wallet.id) },
                    onDelete = { deleteTarget = wallet },
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_card_top))
                )
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
        DuitKuDashedButton(text = stringResource(R.string.wallet_add_action), onClick = onAdd)
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.spacing_small)), color = DuitKuOrange)
        DuitKuInfoBanner(
            text = stringResource(R.string.wallet_balance_note),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_note_top))
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.wallet_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }

    deleteTarget?.let { wallet ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.wallet_delete_title)) },
            text = { Text(stringResource(R.string.wallet_delete_message, wallet.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(wallet.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun WalletSummaryCard(total: Double, types: List<String>, balanceVisible: Boolean, onToggleBalance: () -> Unit, currency: NumberFormat) {
    DuitKuHeroCard(contentPadding = dimensionResource(R.dimen.wallet_summary_padding)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.wallet_summary_title).uppercase(), color = DuitKuWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            Icon(
                imageVector = if (balanceVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                contentDescription = stringResource(R.string.cd_toggle_balance),
                tint = DuitKuWhite.copy(alpha = 0.8f),
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ds_small_icon_size))
                    .clickable(onClick = onToggleBalance)
            )
        }
        Text(
            if (balanceVisible) currency.format(total) else stringResource(R.string.dashboard_balance_hidden),
            Modifier.padding(top = dimensionResource(R.dimen.wallet_summary_amount_top)),
            color = DuitKuWhite,
            style = MaterialTheme.typography.displaySmall,
            maxLines = 1
        )
        if (types.isNotEmpty()) {
            Row(Modifier.padding(top = dimensionResource(R.dimen.wallet_types_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_types_gap))) {
                types.forEach { type ->
                    DuitKuPillBadge(
                        text = stringResource(walletTypes.firstOrNull { it.first == type }?.second ?: R.string.wallet_type_other),
                        backgroundColor = DuitKuWhite.copy(alpha = 0.14f),
                        contentColor = DuitKuWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletCard(wallet: WalletDto, balanceVisible: Boolean, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val typeText = stringResource(walletTypes.firstOrNull { it.first == wallet.type }?.second ?: R.string.wallet_type_other)
    val visual = walletVisual(wallet.type)
    DuitKuCard(
        modifier = modifier,
        radius = dimensionResource(R.dimen.wallet_card_radius),
        contentPadding = dimensionResource(R.dimen.wallet_card_padding)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_card_gap))) {
            DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground)
            Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
                Text(wallet.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                Text(typeText, Modifier.padding(top = dimensionResource(R.dimen.wallet_type_text_top)), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(if (balanceVisible) currency.format(wallet.balance) else stringResource(R.string.dashboard_balance_hidden), style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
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
        }
    }
}

@Composable
fun WalletFormScreen(viewModel: WalletViewModel, walletId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = walletId != null
    LaunchedEffect(walletId) { viewModel.beginForm(walletId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (isEdit) R.string.wallet_edit_title else R.string.wallet_form_title),
            onBack = onDone
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.wallet_page_padding))
        ) {
            Text(stringResource(if (isEdit) R.string.wallet_edit_subtitle else R.string.wallet_form_subtitle), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.wallet_name_label), Modifier.padding(top = dimensionResource(R.dimen.wallet_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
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
            Text(stringResource(R.string.wallet_type_label), Modifier.padding(top = dimensionResource(R.dimen.wallet_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
            walletTypes.chunked(2).forEach { rowTypes ->
                Row(Modifier.fillMaxWidth().padding(bottom = dimensionResource(R.dimen.spacing_small)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_type_chip_gap))) {
                    rowTypes.forEach { (value, label) ->
                        DuitKuPillChip(
                            text = stringResource(label),
                            selected = state.type == value,
                            onClick = { viewModel.setType(value) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowTypes.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            RupiahAmountField(state.balance, viewModel::setBalance, if (isEdit) R.string.wallet_balance_label else R.string.wallet_initial_balance_label, state.balanceErrorResId, Modifier.padding(top = dimensionResource(R.dimen.wallet_field_top)))
            DuitKuInfoBanner(text = stringResource(R.string.wallet_balance_help), modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_help_top)))
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(dimensionResource(R.dimen.wallet_bottom_spacing)))
        }
        Box(Modifier.padding(horizontal = dimensionResource(R.dimen.wallet_page_padding), vertical = dimensionResource(R.dimen.wallet_action_padding))) {
            DuitKuPrimaryButton(
                text = stringResource(R.string.wallet_save),
                loading = state.formSaving,
                onClick = viewModel::save
            )
        }
    }
}
