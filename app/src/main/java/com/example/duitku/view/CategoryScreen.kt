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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuWhite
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

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(R.string.category_title),
            onBack = onBack,
            trailing = {
                DuitKuHeaderIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.category_add_action),
                    onClick = onAdd,
                    containerColor = DuitKuOrange,
                    contentColor = DuitKuWhite,
                    bordered = false
                )
            }
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.category_page_padding))
        ) {
            DuitKuSearchBar(
                value = state.search,
                onValueChange = viewModel::setSearch,
                placeholder = stringResource(R.string.category_search_hint)
            )
            Row(
                Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.category_filter_top)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.category_filter_gap))
            ) {
                DuitKuPillChip(stringResource(R.string.category_filter_all), state.filter == null, { viewModel.setFilter(null) })
                DuitKuPillChip(stringResource(R.string.category_filter_income), state.filter == "income", { viewModel.setFilter("income") })
                DuitKuPillChip(stringResource(R.string.category_filter_expense), state.filter == "expense", { viewModel.setFilter("expense") })
            }
            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
                state.errorResId != null && state.items.isEmpty() -> Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_large)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(state.errorResId!!), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadCategories, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_small))) { Text(stringResource(R.string.btn_retry)) }
                }
                filtered.isEmpty() -> DuitKuCard(contentPadding = dimensionResource(R.dimen.padding_medium), modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_medium))) {
                    Text(stringResource(if (state.search.isBlank()) R.string.category_empty else R.string.category_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
                }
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
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
            DuitKuDashedButton(text = stringResource(R.string.category_add_action), onClick = onAdd)
            DuitKuInfoBanner(text = stringResource(R.string.category_default_note), modifier = Modifier.padding(top = dimensionResource(R.dimen.category_note_top)))
            Spacer(Modifier.height(dimensionResource(R.dimen.category_bottom_spacing)))
        }
    }

    deleteTarget?.let { category ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.category_delete_title)) },
            text = { Text(stringResource(R.string.category_delete_message, category.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.delete(category.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun CategorySectionHeading(title: Int, count: Int) {
    Row(
        Modifier.fillMaxWidth().padding(
            start = dimensionResource(R.dimen.category_heading_inset),
            top = dimensionResource(R.dimen.category_heading_top),
            bottom = dimensionResource(R.dimen.category_heading_bottom)
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(title).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
        Text(stringResource(R.string.category_count, count), color = DuitKuMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CategoryList(categories: List<CategoryOption>, onEdit: (String) -> Unit, onDelete: (CategoryOption) -> Unit) {
    DuitKuCard(
        radius = dimensionResource(R.dimen.category_card_radius),
        contentPadding = dimensionResource(R.dimen.category_card_padding)
    ) {
        categories.forEachIndexed { index, category ->
            CategoryRow(category, onEdit = { onEdit(category.id) }, onDelete = { onDelete(category) })
            if (index != categories.lastIndex) HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
        }
    }
}

@Composable
private fun CategoryRow(category: CategoryOption, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val categoryType = stringResource(if (category.type == "income") R.string.category_filter_income else R.string.category_filter_expense)
    val visual = categoryVisual(category.name, isIncome = category.type == "income")
    Row(
        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.category_row_padding)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.category_row_gap))
    ) {
        DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground)
        Column(Modifier.weight(1f)) {
            Text(category.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
            Text(categoryType, style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
        }
        if (category.isDefault) {
            DuitKuPillBadge(text = stringResource(R.string.category_default_badge), backgroundColor = DuitKuBlueContainer, contentColor = DuitKuBlueText)
        } else {
            Box {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.transaction_more_description),
                    tint = DuitKuMuted,
                    modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size)).clickable { menuOpen = true }
                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.btn_edit)) }, onClick = { menuOpen = false; onEdit() })
                    DropdownMenuItem(text = { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onDelete() })
                }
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

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (isEdit) R.string.category_edit_title else R.string.category_form_title),
            onBack = onDone
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.category_page_padding))
        ) {
            Text(stringResource(R.string.category_form_subtitle), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.category_name_label), Modifier.padding(top = dimensionResource(R.dimen.category_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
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
            Text(stringResource(R.string.category_type_label), Modifier.padding(top = dimensionResource(R.dimen.category_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
            DuitKuSegmentedControl(
                options = listOf(stringResource(R.string.category_filter_expense), stringResource(R.string.category_filter_income)),
                selectedIndex = if (state.type == "expense") 0 else 1,
                onSelect = { index -> viewModel.setType(if (index == 0) "expense" else "income") }
            )
            DuitKuInfoBanner(text = stringResource(R.string.category_custom_note), modifier = Modifier.padding(top = dimensionResource(R.dimen.category_note_top)))
            state.formErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.spacing_small)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(dimensionResource(R.dimen.category_bottom_spacing)))
        }
        Box(Modifier.padding(horizontal = dimensionResource(R.dimen.category_page_padding), vertical = dimensionResource(R.dimen.category_action_padding))) {
            DuitKuPrimaryButton(
                text = stringResource(R.string.category_save),
                loading = state.formSaving,
                onClick = viewModel::save
            )
        }
    }
}
