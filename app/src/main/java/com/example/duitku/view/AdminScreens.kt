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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.AdminCategory
import com.example.duitku.modeldata.AdminUser
import com.example.duitku.modeldata.UserSession
import com.example.duitku.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(viewModel: AdminViewModel, session: UserSession?) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadDashboard() }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.admin_page_padding))) {
        Text(stringResource(R.string.admin_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.admin_dashboard_title), Modifier.padding(top = dimensionResource(R.dimen.admin_heading_top)), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.admin_dashboard_subtitle), Modifier.padding(top = dimensionResource(R.dimen.admin_subtitle_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state.loading && state.stats == null) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error) }
        state.stats?.let { stats ->
            Column(Modifier.padding(top = dimensionResource(R.dimen.admin_grid_top)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                    AdminStatCard(R.string.admin_total_users, stats.totalUsers, Modifier.weight(1f))
                    AdminStatCard(R.string.admin_active_users, stats.activeUsers, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                    AdminStatCard(R.string.admin_inactive_users, stats.inactiveUsers, Modifier.weight(1f))
                    AdminStatCard(R.string.admin_default_categories, stats.totalDefaultCategories, Modifier.weight(1f))
                }
            }
        }
        Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_profile_top)), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_card_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))) {
                Surface(Modifier.size(dimensionResource(R.dimen.admin_avatar_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_avatar_radius)), color = MaterialTheme.colorScheme.primaryContainer) { Box(contentAlignment = Alignment.Center) { Text(session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback), color = MaterialTheme.colorScheme.onPrimaryContainer) } }
                Column {
                    Text(stringResource(R.string.admin_signed_in_as), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleSmall)
                    Text(session?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.admin_bottom_spacing)))
    }
}

@Composable
private fun AdminStatCard(title: Int, value: Int, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_stat_padding))) {
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(title), Modifier.padding(top = dimensionResource(R.dimen.admin_stat_label_top)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminCategoryScreen(viewModel: AdminViewModel, onAdd: () -> Unit, onEdit: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<AdminCategory?>(null) }
    LaunchedEffect(Unit) { viewModel.loadCategories() }
    val filtered = state.categories.filter { (state.categoryFilter == null || it.type == state.categoryFilter) && it.name.contains(state.categorySearch, true) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.admin_page_padding), vertical = dimensionResource(R.dimen.admin_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.admin_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.admin_categories_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.admin_categories_count, state.categories.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onAdd) { Text(stringResource(R.string.dashboard_add_icon), style = MaterialTheme.typography.titleLarge) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.admin_page_padding))) {
            OutlinedTextField(value = state.categorySearch, onValueChange = viewModel::setCategorySearch, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.admin_category_search)) })
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_filter_gap))) {
                FilterChip(state.categoryFilter == null, { viewModel.setCategoryFilter(null) }, label = { Text(stringResource(R.string.category_filter_all)) })
                FilterChip(state.categoryFilter == "income", { viewModel.setCategoryFilter("income") }, label = { Text(stringResource(R.string.category_filter_income)) })
                FilterChip(state.categoryFilter == "expense", { viewModel.setCategoryFilter("expense") }, label = { Text(stringResource(R.string.category_filter_expense)) })
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error) }
            if (state.loading && state.categories.isEmpty()) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            if (!state.loading && filtered.isEmpty()) Text(stringResource(if (state.categorySearch.isBlank()) R.string.admin_categories_empty else R.string.admin_categories_search_empty), Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)), color = MaterialTheme.colorScheme.onSurfaceVariant)
            filtered.forEach { category -> AdminCategoryRow(category, onEdit = { onEdit(category.id) }, onDelete = { deleteTarget = category }) }
            Text(stringResource(R.string.admin_categories_global_note), Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.admin_bottom_spacing)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    deleteTarget?.let { category ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text(stringResource(R.string.admin_category_delete_title)) }, text = { Text(stringResource(R.string.admin_category_delete_message, category.name)) }, confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.deleteCategory(category.id) }) { Text(stringResource(R.string.btn_delete)) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } })
    }
}

@Composable
private fun AdminCategoryRow(category: AdminCategory, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_item_gap)), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_item_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))) {
            Column(Modifier.weight(1f)) {
                Text(category.name, style = MaterialTheme.typography.titleSmall)
                Text(stringResource(if (category.type == "income") R.string.category_filter_income else R.string.category_filter_expense), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onEdit) { Text(stringResource(R.string.btn_edit)) }
            TextButton(onClick = onDelete) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun AdminCategoryFormScreen(viewModel: AdminViewModel, categoryId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val editing = categoryId != null
    LaunchedEffect(categoryId) { viewModel.beginCategoryForm(categoryId) }
    LaunchedEffect(state.categorySaved) { if (state.categorySaved) { viewModel.clearCategorySaved(); onDone() } }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.admin_page_padding), vertical = dimensionResource(R.dimen.admin_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(if (editing) R.string.admin_category_edit_title else R.string.admin_category_add_title), style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.admin_page_padding))) {
            Text(stringResource(R.string.admin_category_form_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(value = state.categoryName, onValueChange = viewModel::setCategoryName, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_field_top)), singleLine = true, label = { Text(stringResource(R.string.category_name_label)) }, isError = state.categoryNameErrorResId != null, supportingText = state.categoryNameErrorResId?.let { { Text(stringResource(it)) } })
            Text(stringResource(R.string.category_type_label), Modifier.padding(top = dimensionResource(R.dimen.admin_field_top)), style = MaterialTheme.typography.labelMedium)
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_filter_gap))) {
                FilterChip(state.categoryType == "income", { viewModel.setCategoryType("income") }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.category_filter_income)) })
                FilterChip(state.categoryType == "expense", { viewModel.setCategoryType("expense") }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.category_filter_expense)) })
            }
            state.categoryFormErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error) }
        }
        Button(onClick = viewModel::saveCategory, enabled = !state.categorySaving, modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_page_padding))) {
            if (state.categorySaving) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.admin_progress_size))) else Text(stringResource(R.string.admin_category_save))
        }
    }
}

@Composable
fun AdminUsersScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadUsers() }
    val filtered = state.users.filter { user -> (state.userFilter == null || user.isActive == (state.userFilter == "active")) && (state.userSearch.isBlank() || user.name.contains(state.userSearch, true) || user.email.contains(state.userSearch, true)) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.admin_page_padding), vertical = dimensionResource(R.dimen.admin_header_padding))) {
            Text(stringResource(R.string.admin_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.admin_users_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.admin_users_count, state.users.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.admin_page_padding))) {
            OutlinedTextField(value = state.userSearch, onValueChange = viewModel::setUserSearch, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.admin_users_search)) })
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_filter_gap))) {
                FilterChip(state.userFilter == null, { viewModel.setUserFilter(null) }, label = { Text(stringResource(R.string.admin_users_filter_all, state.users.size)) })
                FilterChip(state.userFilter == "active", { viewModel.setUserFilter("active") }, label = { Text(stringResource(R.string.admin_users_filter_active, state.users.count { it.isActive })) })
                FilterChip(state.userFilter == "inactive", { viewModel.setUserFilter("inactive") }, label = { Text(stringResource(R.string.admin_users_filter_inactive, state.users.count { !it.isActive })) })
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error) }
            if (state.loading && state.users.isEmpty()) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            if (!state.loading && filtered.isEmpty()) Text(stringResource(if (state.userSearch.isBlank()) R.string.admin_users_empty else R.string.admin_users_search_empty), Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)), color = MaterialTheme.colorScheme.onSurfaceVariant)
            filtered.forEach { user -> AdminUserRow(user, state.updatingUserId == user.id, onActiveChange = { active -> viewModel.setUserActive(user, active) }) }
            Text(stringResource(R.string.admin_users_security_note), Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.admin_bottom_spacing)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminUserRow(user: AdminUser, updating: Boolean, onActiveChange: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_item_gap)), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_item_padding)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))) {
            Column(Modifier.weight(1f)) {
                Text(user.name, style = MaterialTheme.typography.titleSmall)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(if (user.isActive) R.string.admin_user_active else R.string.admin_user_inactive), style = MaterialTheme.typography.labelSmall, color = if (user.isActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
            }
            if (updating) CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.admin_progress_size))) else Switch(checked = user.isActive, onCheckedChange = onActiveChange)
        }
    }
}

@Composable
fun AdminProfileScreen(session: UserSession?, stats: com.example.duitku.modeldata.AdminStats?, onDashboard: () -> Unit, onCategories: () -> Unit, onUsers: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.admin_page_padding))) {
        Text(stringResource(R.string.admin_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.admin_profile_title), Modifier.padding(top = dimensionResource(R.dimen.admin_heading_top)), style = MaterialTheme.typography.headlineSmall)
        Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_grid_top)), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.admin_card_padding))) {
                Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleLarge)
                Text(session?.email.orEmpty(), Modifier.padding(top = dimensionResource(R.dimen.admin_stat_label_top)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.admin_role_badge), Modifier.padding(top = dimensionResource(R.dimen.admin_stat_label_top)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.admin_profile_stats, stats?.totalUsers ?: 0, stats?.totalDefaultCategories ?: 0, stats?.activeUsers ?: 0), Modifier.padding(top = dimensionResource(R.dimen.admin_profile_top)), style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(stringResource(R.string.admin_profile_menu), Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.admin_filter_top)), style = MaterialTheme.typography.titleSmall)
        AdminProfileAction(R.string.admin_dashboard_title, onDashboard)
        AdminProfileAction(R.string.admin_categories_title, onCategories)
        AdminProfileAction(R.string.admin_users_title, onUsers)
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_profile_top), bottom = dimensionResource(R.dimen.admin_bottom_spacing))) { Text(stringResource(R.string.btn_logout)) }
    }
}

@Composable
private fun AdminProfileAction(title: Int, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_item_gap)).clickable(onClick = onClick), shape = RoundedCornerShape(dimensionResource(R.dimen.admin_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Text(stringResource(title), Modifier.padding(dimensionResource(R.dimen.admin_item_padding)), style = MaterialTheme.typography.titleSmall)
    }
}
