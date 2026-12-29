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
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.viewmodel.CategoryViewModel

@Composable
fun CategoryScreen(viewModel: CategoryViewModel, onBack: () -> Unit, onAdd: () -> Unit, onEdit: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<CategoryOption?>(null) }
    LaunchedEffect(Unit) { viewModel.loadCategories() }
    val filtered = state.items.filter { category ->
        (state.filter == null || category.type == state.filter) && category.name.contains(state.search, ignoreCase = true)
    }
    val defaults = filtered.filter { it.isDefault }
    val custom = filtered.filterNot { it.isDefault }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.category_page_padding), vertical = dimensionResource(R.dimen.category_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(R.string.category_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onAdd) { Text(stringResource(R.string.dashboard_add_icon), style = MaterialTheme.typography.titleLarge) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.category_page_padding))) {
            OutlinedTextField(value = state.search, onValueChange = viewModel::setSearch, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.category_search_label)) }, placeholder = { Text(stringResource(R.string.category_search_hint)) })
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.category_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.category_filter_gap))) {
                FilterChip(state.filter == null, { viewModel.setFilter(null) }, label = { Text(stringResource(R.string.category_filter_all)) })
                FilterChip(state.filter == "income", { viewModel.setFilter("income") }, label = { Text(stringResource(R.string.category_filter_income)) })
                FilterChip(state.filter == "expense", { viewModel.setFilter("expense") }, label = { Text(stringResource(R.string.category_filter_expense)) })
            }
            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadCategories, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
                }
                filtered.isEmpty() -> Text(stringResource(if (state.search.isBlank()) R.string.category_empty else R.string.category_search_empty), Modifier.padding(vertical = dimensionResource(R.dimen.padding_large)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> {
                    if (defaults.isNotEmpty()) {
                        CategorySectionHeading(R.string.category_default_heading, defaults.size)
                        CategoryList(defaults, onEdit = {}, onDelete = {})
                    }
                    if (custom.isNotEmpty()) {
                        CategorySectionHeading(R.string.category_custom_heading, custom.size)
                        CategoryList(custom, onEdit = onEdit, onDelete = { deleteTarget = it })
                    }
                }
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Text(stringResource(R.string.category_default_note), Modifier.padding(top = dimensionResource(R.dimen.category_note_top)), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(dimensionResource(R.dimen.category_bottom_spacing)))
        }
        TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.category_page_padding), vertical = dimensionResource(R.dimen.category_action_padding))) { Text(stringResource(R.string.category_add_action)) }
    }

    deleteTarget?.let { category ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text(stringResource(R.string.category_delete_title)) }, text = { Text(stringResource(R.string.category_delete_message, category.name)) }, confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(category.id) }) { Text(stringResource(R.string.btn_delete)) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } })
    }
}

@Composable
private fun CategorySectionHeading(title: Int, count: Int) {
    Row(Modifier.fillMaxWidth().padding(start = dimensionResource(R.dimen.category_heading_inset), top = dimensionResource(R.dimen.category_heading_top), bottom = dimensionResource(R.dimen.category_heading_bottom)), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.category_count, count), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CategoryList(categories: List<CategoryOption>, onEdit: (String) -> Unit, onDelete: (CategoryOption) -> Unit) {
    Card(shape = RoundedCornerShape(dimensionResource(R.dimen.category_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(horizontal = dimensionResource(R.dimen.category_card_padding))) {
            categories.forEachIndexed { index, category ->
                CategoryRow(category, onEdit = { onEdit(category.id) }, onDelete = { onDelete(category) })
                if (index != categories.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun CategoryRow(category: CategoryOption, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val categoryType = stringResource(if (category.type == "income") R.string.category_filter_income else R.string.category_filter_expense)
    Row(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.category_row_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.category_row_gap))) {
        Surface(Modifier.size(dimensionResource(R.dimen.category_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.category_icon_radius)), color = if (category.type == "income") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer) {
            Box(contentAlignment = Alignment.Center) { Text(stringResource(if (category.type == "income") R.string.dashboard_income_icon else R.string.dashboard_expense_icon), color = if (category.type == "income") MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer) }
        }
        Column(Modifier.weight(1f)) {
            Text(category.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(categoryType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (category.isDefault) Text(stringResource(R.string.category_default_badge), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
        else Box {
            Text(stringResource(R.string.transaction_more), Modifier.clickable { menuOpen = true }.padding(dimensionResource(R.dimen.category_menu_padding)), color = MaterialTheme.colorScheme.onSurfaceVariant)
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete)) }, onClick = { menuOpen = false; onDelete() })
            }
        }
    }
}

@Composable
fun CategoryFormScreen(viewModel: CategoryViewModel, categoryId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = categoryId != null
    LaunchedEffect(categoryId) { viewModel.beginForm(categoryId) }
    LaunchedEffect(state.formSaved) { if (state.formSaved) { viewModel.clearFormResult(); onDone() } }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.category_page_padding), vertical = dimensionResource(R.dimen.category_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (isEdit) R.string.category_edit_title else R.string.category_form_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.category_page_padding))) {
            Text(stringResource(R.string.category_form_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(value = state.name, onValueChange = viewModel::setName, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.category_field_top)), singleLine = true, label = { Text(stringResource(R.string.category_name_label)) }, isError = state.nameErrorResId != null, supportingText = state.nameErrorResId?.let { { Text(stringResource(it)) } })
            Text(stringResource(R.string.category_type_label), Modifier.padding(top = dimensionResource(R.dimen.category_field_top)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.category_type_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.category_filter_gap))) {
                FilterChip(state.type == "income", { viewModel.setType("income") }, label = { Text(stringResource(R.string.category_filter_income)) }, modifier = Modifier.weight(1f))
                FilterChip(state.type == "expense", { viewModel.setType("expense") }, label = { Text(stringResource(R.string.category_filter_expense)) }, modifier = Modifier.weight(1f))
            }
            Text(stringResource(R.string.category_custom_note), Modifier.padding(top = dimensionResource(R.dimen.category_note_top)), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(dimensionResource(R.dimen.category_bottom_spacing)))
        }
        Button(onClick = viewModel::save, enabled = !state.formSaving, modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.category_page_padding), vertical = dimensionResource(R.dimen.category_action_padding))) {
            if (state.formSaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.category_save_indicator_size))) else Text(stringResource(R.string.category_save))
        }
    }
}
