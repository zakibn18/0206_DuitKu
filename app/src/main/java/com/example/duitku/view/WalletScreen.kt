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
import com.example.duitku.modeldata.WalletDto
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
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 } }
    val addDescription = stringResource(R.string.wallet_add_description)
    LaunchedEffect(Unit) { viewModel.loadWallets() }
    val filtered = state.items.filter { it.name.contains(state.search, ignoreCase = true) }

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.wallet_page_padding))) {
            Spacer(Modifier.height(dimensionResource(R.dimen.wallet_top_spacing)))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.wallet_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.nav_wallets), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(stringResource(R.string.wallet_count, state.items.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(onClick = onAdd, shape = RoundedCornerShape(dimensionResource(R.dimen.wallet_add_radius)), color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(dimensionResource(R.dimen.wallet_add_size)).semantics { contentDescription = addDescription }) {
                    Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.dashboard_add_icon), style = MaterialTheme.typography.titleLarge) }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.wallet_summary_top)))
            WalletSummaryCard(state.totalBalance, state.items.map { it.type }.distinct(), currency)
            OutlinedTextField(value = state.search, onValueChange = viewModel::setSearch, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.wallet_search_top)), singleLine = true, label = { Text(stringResource(R.string.wallet_search_label)) }, placeholder = { Text(stringResource(R.string.wallet_search_hint)) })
            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadWallets, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
                }
                filtered.isEmpty() -> Text(stringResource(if (state.search.isBlank()) R.string.wallet_empty else R.string.wallet_search_empty), Modifier.padding(vertical = dimensionResource(R.dimen.padding_large)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> filtered.forEach { wallet ->
                    WalletCard(wallet, currency, onEdit = { onEdit(wallet.id) }, onDelete = { deleteTarget = wallet }, modifier = Modifier.padding(top = dimensionResource(R.dimen.wallet_card_top)))
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            if (state.loading && state.items.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(stringResource(R.string.wallet_balance_note), Modifier.padding(top = dimensionResource(R.dimen.wallet_note_top)), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(dimensionResource(R.dimen.wallet_bottom_spacing)))
        }
        TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.wallet_page_padding), vertical = dimensionResource(R.dimen.wallet_action_padding))) { Text(stringResource(R.string.wallet_add_action)) }
    }

    deleteTarget?.let { wallet ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.wallet_delete_title)) },
            text = { Text(stringResource(R.string.wallet_delete_message, wallet.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(wallet.id) }) { Text(stringResource(R.string.btn_delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun WalletSummaryCard(total: Double, types: List<String>, currency: NumberFormat) {
    Card(shape = RoundedCornerShape(dimensionResource(R.dimen.wallet_summary_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(dimensionResource(R.dimen.wallet_summary_padding))) {
            Text(stringResource(R.string.wallet_summary_title), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
            Text(currency.format(total), Modifier.padding(top = dimensionResource(R.dimen.wallet_summary_amount_top)), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineSmall)
            Row(Modifier.padding(top = dimensionResource(R.dimen.wallet_types_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_types_gap))) {
                types.forEach { type -> Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.wallet_type_radius)), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)) {
                    Text(stringResource(walletTypes.firstOrNull { it.first == type }?.second ?: R.string.wallet_type_other), Modifier.padding(horizontal = dimensionResource(R.dimen.wallet_type_horizontal_padding), vertical = dimensionResource(R.dimen.wallet_type_vertical_padding)), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                } }
            }
        }
    }
}

@Composable
private fun WalletCard(wallet: WalletDto, currency: NumberFormat, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val typeText = stringResource(walletTypes.firstOrNull { it.first == wallet.type }?.second ?: R.string.wallet_type_other)
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.wallet_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.wallet_card_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_card_gap))) {
            Surface(Modifier.size(dimensionResource(R.dimen.wallet_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.wallet_icon_radius)), color = MaterialTheme.colorScheme.primaryContainer) { Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.wallet_icon), color = MaterialTheme.colorScheme.onPrimaryContainer) } }
            Column(Modifier.weight(1f)) {
                Text(wallet.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(typeText, Modifier.padding(top = dimensionResource(R.dimen.wallet_type_text_top)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(currency.format(wallet.balance), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Box {
                    Text(stringResource(R.string.transaction_more), Modifier.clickable { menuOpen = true }.padding(dimensionResource(R.dimen.wallet_menu_padding)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete)) }, onClick = { menuOpen = false; onDelete() })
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

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.wallet_page_padding), vertical = dimensionResource(R.dimen.wallet_form_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (isEdit) R.string.wallet_edit_title else R.string.wallet_form_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.wallet_page_padding))) {
            Text(stringResource(if (isEdit) R.string.wallet_edit_subtitle else R.string.wallet_form_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(value = state.name, onValueChange = viewModel::setName, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.wallet_field_top)), singleLine = true, label = { Text(stringResource(R.string.wallet_name_label)) }, isError = state.nameErrorResId != null, supportingText = state.nameErrorResId?.let { { Text(stringResource(it)) } })
            Text(stringResource(R.string.wallet_type_label), Modifier.padding(top = dimensionResource(R.dimen.wallet_field_top)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            walletTypes.chunked(2).forEach { rowTypes ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.wallet_type_chip_gap))) {
                    rowTypes.forEach { (value, label) -> FilterChip(selected = state.type == value, onClick = { viewModel.setType(value) }, label = { Text(stringResource(label)) }, modifier = Modifier.weight(1f)) }
                    if (rowTypes.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            OutlinedTextField(value = state.balance, onValueChange = viewModel::setBalance, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.wallet_field_top)), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(stringResource(if (isEdit) R.string.wallet_balance_label else R.string.wallet_initial_balance_label)) }, isError = state.balanceErrorResId != null, supportingText = state.balanceErrorResId?.let { { Text(stringResource(it)) } })
            Text(stringResource(R.string.wallet_balance_help), Modifier.padding(top = dimensionResource(R.dimen.wallet_help_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.wallet_bottom_spacing)))
        }
        Button(onClick = viewModel::save, enabled = !state.formSaving, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.wallet_page_padding), vertical = dimensionResource(R.dimen.wallet_action_padding))) {
            if (state.formSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.wallet_save_indicator_size))) else Text(stringResource(R.string.wallet_save))
        }
    }
}
