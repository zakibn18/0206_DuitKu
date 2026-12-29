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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duitku.R
import com.example.duitku.modeldata.AdminCategory
import com.example.duitku.modeldata.AdminStats
import com.example.duitku.modeldata.AdminUser
import com.example.duitku.modeldata.UserSession
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuError
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeContainer
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuOrangeText
import com.example.duitku.ui.theme.DuitKuRedContainer
import com.example.duitku.ui.theme.DuitKuRedText
import com.example.duitku.ui.theme.DuitKuSwitchOff
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.AdminViewModel
import java.util.Locale

@Composable
fun AdminDashboardScreen(viewModel: AdminViewModel, session: UserSession?) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
        viewModel.loadCategories()
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.admin_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.admin_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                Text(stringResource(R.string.admin_dashboard_title), Modifier.padding(top = dimensionResource(R.dimen.admin_heading_top)), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                Text(stringResource(R.string.admin_dashboard_subtitle), Modifier.padding(top = dimensionResource(R.dimen.admin_subtitle_top)), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
            }
            DuitKuIconBox(
                icon = Icons.Rounded.Shield,
                backgroundColor = DuitKuNavy,
                contentColor = DuitKuWhite,
                size = dimensionResource(R.dimen.dashboard_avatar_size),
                radius = dimensionResource(R.dimen.dashboard_avatar_radius),
                iconSize = dimensionResource(R.dimen.icon_size_medium)
            )
        }
        if (state.loading && state.stats == null) {
            Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
        }
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        state.stats?.let { stats ->
            val total = stats.totalUsers.coerceAtLeast(1)
            val activePct = String.format(Locale("id", "ID"), "%.1f%%", stats.activeUsers * 100f / total)
            val inactivePct = String.format(Locale("id", "ID"), "%.1f%%", stats.inactiveUsers * 100f / total)
            Column(Modifier.padding(top = dimensionResource(R.dimen.admin_grid_top)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                    AdminStatCard(
                        title = R.string.admin_total_users,
                        value = stats.totalUsers,
                        tag = stringResource(R.string.admin_stat_tag_user),
                        icon = Icons.Rounded.Group,
                        iconBg = DuitKuBlueContainer,
                        iconFg = DuitKuBlueText,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = R.string.admin_active_users,
                        value = stats.activeUsers,
                        tag = activePct,
                        icon = Icons.Rounded.Check,
                        iconBg = DuitKuGreenContainer,
                        iconFg = DuitKuGreenText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_grid_gap))) {
                    AdminStatCard(
                        title = R.string.admin_inactive_users,
                        value = stats.inactiveUsers,
                        tag = inactivePct,
                        icon = Icons.Rounded.Lock,
                        iconBg = DuitKuRedContainer,
                        iconFg = DuitKuRedText,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = R.string.admin_default_categories,
                        value = stats.totalDefaultCategories,
                        tag = stringResource(R.string.admin_stat_tag_global),
                        icon = Icons.Rounded.GridView,
                        iconBg = DuitKuOrangeContainer,
                        iconFg = DuitKuOrangeText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (state.categories.isNotEmpty()) {
            Text(
                stringResource(R.string.admin_recent_categories),
                Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.spacing_small)),
                style = MaterialTheme.typography.titleMedium,
                color = DuitKuNavy
            )
            DuitKuCard(
                radius = dimensionResource(R.dimen.ds_card_radius_compact),
                contentPadding = dimensionResource(R.dimen.admin_item_padding)
            ) {
                val preview = state.categories.take(3)
                preview.forEachIndexed { index, category ->
                    val visual = categoryVisual(category.name, isIncome = category.type == "income")
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_small)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
                    ) {
                        DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground)
                        Column(Modifier.weight(1f)) {
                            Text(category.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
                            Text(stringResource(if (category.type == "income") R.string.category_filter_income else R.string.category_filter_expense), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                        }
                        DuitKuPillBadge(text = stringResource(R.string.category_default_badge), backgroundColor = DuitKuBlueContainer, contentColor = DuitKuBlueText)
                    }
                    if (index != preview.lastIndex) HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                }
            }
        }
        DuitKuCard(
            modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_profile_top)),
            radius = dimensionResource(R.dimen.ds_card_radius_compact),
            contentPadding = dimensionResource(R.dimen.admin_card_padding)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))) {
                Box(
                    Modifier
                        .size(dimensionResource(R.dimen.admin_avatar_size))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.admin_avatar_radius)))
                        .background(Brush.linearGradient(listOf(DuitKuOrangeLight, DuitKuOrangeDark))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback), style = MaterialTheme.typography.titleMedium, color = DuitKuWhite)
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.admin_signed_in_as), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                    Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleSmall, color = DuitKuNavy)
                    Text(session?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                }
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.admin_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }
}

@Composable
private fun AdminStatCard(
    title: Int,
    value: Int,
    tag: String,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    modifier: Modifier = Modifier
) {
    DuitKuCard(
        modifier = modifier,
        radius = dimensionResource(R.dimen.ds_card_radius_compact),
        contentPadding = dimensionResource(R.dimen.admin_stat_padding)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            DuitKuIconBox(
                icon = icon,
                backgroundColor = iconBg,
                contentColor = iconFg,
                size = dimensionResource(R.dimen.ds_icon_box_size_sm),
                radius = dimensionResource(R.dimen.ds_icon_box_radius_sm),
                iconSize = dimensionResource(R.dimen.icon_size_small)
            )
            Text(tag, style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
        }
        Text(value.toString(), Modifier.padding(top = dimensionResource(R.dimen.spacing_item)), style = MaterialTheme.typography.headlineSmall, color = DuitKuNavy)
        Text(stringResource(title), Modifier.padding(top = dimensionResource(R.dimen.admin_stat_label_top)), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
    }
}

@Composable
fun AdminCategoryScreen(viewModel: AdminViewModel, onAdd: () -> Unit, onEdit: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<AdminCategory?>(null) }
    LaunchedEffect(Unit) { viewModel.loadCategories() }
    val filtered = state.categories.filter { (state.categoryFilter == null || it.type == state.categoryFilter) && it.name.contains(state.categorySearch, true) }

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.admin_page_padding))
        ) {
            Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.admin_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
                    Text(stringResource(R.string.admin_categories_title), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
                    Text(stringResource(R.string.admin_categories_count, state.categories.size), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                }
                DuitKuHeaderIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.admin_category_add_title),
                    onClick = onAdd,
                    containerColor = DuitKuOrange,
                    contentColor = DuitKuWhite,
                    bordered = false
                )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            DuitKuSearchBar(
                value = state.categorySearch,
                onValueChange = viewModel::setCategorySearch,
                placeholder = stringResource(R.string.admin_category_search)
            )
            Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_filter_gap))) {
                DuitKuPillChip(stringResource(R.string.category_filter_all), state.categoryFilter == null, { viewModel.setCategoryFilter(null) })
                DuitKuPillChip(stringResource(R.string.category_filter_income), state.categoryFilter == "income", { viewModel.setCategoryFilter("income") })
                DuitKuPillChip(stringResource(R.string.category_filter_expense), state.categoryFilter == "expense", { viewModel.setCategoryFilter("expense") })
            }
            state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (state.loading && state.categories.isEmpty()) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
            if (!state.loading && filtered.isEmpty()) {
                DuitKuCard(modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)), contentPadding = dimensionResource(R.dimen.padding_medium)) {
                    Text(stringResource(if (state.categorySearch.isBlank()) R.string.admin_categories_empty else R.string.admin_categories_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
                }
            } else if (filtered.isNotEmpty()) {
                DuitKuCard(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)),
                    radius = dimensionResource(R.dimen.ds_card_radius),
                    contentPadding = dimensionResource(R.dimen.admin_item_padding)
                ) {
                    filtered.forEachIndexed { index, category ->
                        AdminCategoryRow(category, onEdit = { onEdit(category.id) }, onDelete = { deleteTarget = category })
                        if (index != filtered.lastIndex) HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                    }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_item)))
            DuitKuDashedButton(text = stringResource(R.string.admin_category_add_title), onClick = onAdd)
            DuitKuInfoBanner(
                text = stringResource(R.string.admin_categories_global_note),
                modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.admin_bottom_spacing))
            )
        }
    }
    deleteTarget?.let { category ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.admin_category_delete_title)) },
            text = { Text(stringResource(R.string.admin_category_delete_message, category.name)) },
            confirmButton = { TextButton(onClick = { deleteTarget = null; viewModel.deleteCategory(category.id) }) { Text(stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.btn_cancel)) } }
        )
    }
}

@Composable
private fun AdminCategoryRow(category: AdminCategory, onEdit: () -> Unit, onDelete: () -> Unit) {
    val visual = categoryVisual(category.name, isIncome = category.type == "income")
    val typeLabel = stringResource(if (category.type == "income") R.string.category_filter_income else R.string.category_filter_expense)
    Row(
        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_small)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))
    ) {
        DuitKuIconBox(icon = visual.icon, backgroundColor = visual.background, contentColor = visual.foreground)
        Column(Modifier.weight(1f)) {
            Text(category.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
            Text(stringResource(R.string.common_meta_pair, typeLabel, stringResource(R.string.common_default_tag)), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted, maxLines = 1)
        }
        Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = stringResource(R.string.btn_edit),
            tint = DuitKuMuted,
            modifier = Modifier
                .size(dimensionResource(R.dimen.ds_small_icon_size))
                .clickable(onClick = onEdit)
        )
        Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.btn_delete),
            tint = DuitKuError,
            modifier = Modifier
                .size(dimensionResource(R.dimen.ds_small_icon_size))
                .clickable(onClick = onDelete)
        )
    }
}

@Composable
fun AdminCategoryFormScreen(viewModel: AdminViewModel, categoryId: String?, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val editing = categoryId != null
    LaunchedEffect(categoryId) { viewModel.beginCategoryForm(categoryId) }
    LaunchedEffect(state.categorySaved) { if (state.categorySaved) { viewModel.clearCategorySaved(); onDone() } }

    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(if (editing) R.string.admin_category_edit_title else R.string.admin_category_add_title),
            onBack = onDone
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.admin_page_padding))
        ) {
            DuitKuInfoBanner(text = stringResource(R.string.admin_category_form_note))
            Text(stringResource(R.string.category_name_label), Modifier.padding(top = dimensionResource(R.dimen.admin_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_extra_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
            OutlinedTextField(
                value = state.categoryName,
                onValueChange = viewModel::setCategoryName,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = DuitKuNavy, fontWeight = FontWeight.Bold),
                isError = state.categoryNameErrorResId != null,
                supportingText = state.categoryNameErrorResId?.let { { Text(stringResource(it)) } },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DuitKuOrange,
                    unfocusedBorderColor = DuitKuLine,
                    focusedContainerColor = DuitKuWhite,
                    unfocusedContainerColor = DuitKuWhite
                )
            )
            Text(stringResource(R.string.category_type_label), Modifier.padding(top = dimensionResource(R.dimen.admin_field_top), start = dimensionResource(R.dimen.padding_extra_small), bottom = dimensionResource(R.dimen.spacing_small)), style = MaterialTheme.typography.labelMedium, color = DuitKuNavy)
            DuitKuSegmentedControl(
                options = listOf(stringResource(R.string.category_filter_expense), stringResource(R.string.category_filter_income)),
                selectedIndex = if (state.categoryType == "expense") 0 else 1,
                onSelect = { index -> viewModel.setCategoryType(if (index == 0) "expense" else "income") }
            )
            state.categoryFormErrorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        Box(Modifier.padding(dimensionResource(R.dimen.admin_page_padding))) {
            DuitKuPrimaryButton(
                text = stringResource(R.string.admin_category_save),
                loading = state.categorySaving,
                onClick = viewModel::saveCategory
            )
        }
    }
}

@Composable
fun AdminUsersScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadUsers() }
    val filtered = state.users.filter { user ->
        (state.userFilter == null || user.isActive == (state.userFilter == "active")) &&
            (state.userSearch.isBlank() || user.name.contains(state.userSearch, true) || user.email.contains(state.userSearch, true))
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.admin_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Text(stringResource(R.string.admin_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
        Text(stringResource(R.string.admin_users_title), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
        Text(stringResource(R.string.admin_users_count, state.users.size), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        DuitKuSearchBar(
            value = state.userSearch,
            onValueChange = viewModel::setUserSearch,
            placeholder = stringResource(R.string.admin_users_search)
        )
        Row(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.admin_filter_top)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_filter_gap))) {
            DuitKuPillChip(stringResource(R.string.admin_users_filter_all, state.users.size), state.userFilter == null, { viewModel.setUserFilter(null) })
            DuitKuPillChip(stringResource(R.string.admin_users_filter_active, state.users.count { it.isActive }), state.userFilter == "active", { viewModel.setUserFilter("active") })
            DuitKuPillChip(stringResource(R.string.admin_users_filter_inactive, state.users.count { !it.isActive }), state.userFilter == "inactive", { viewModel.setUserFilter("inactive") })
        }
        state.errorResId?.let { Text(stringResource(it), Modifier.padding(top = dimensionResource(R.dimen.admin_message_top)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (state.loading && state.users.isEmpty()) Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_large)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = DuitKuNavy) }
        if (!state.loading && filtered.isEmpty()) {
            DuitKuCard(modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)), contentPadding = dimensionResource(R.dimen.padding_medium)) {
                Text(stringResource(if (state.userSearch.isBlank()) R.string.admin_users_empty else R.string.admin_users_search_empty), color = DuitKuMuted, style = MaterialTheme.typography.bodySmall)
            }
        } else if (filtered.isNotEmpty()) {
            DuitKuCard(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top)),
                radius = dimensionResource(R.dimen.ds_card_radius),
                contentPadding = dimensionResource(R.dimen.admin_item_padding)
            ) {
                filtered.forEachIndexed { index, user ->
                    AdminUserRow(user, index, state.updatingUserId == user.id, onActiveChange = { active -> viewModel.setUserActive(user, active) })
                    if (index != filtered.lastIndex) HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                }
            }
        }
        DuitKuInfoBanner(
            text = stringResource(R.string.admin_users_security_note),
            icon = Icons.Rounded.Shield,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.admin_bottom_spacing))
        )
    }
}

@Composable
private fun AdminUserRow(user: AdminUser, index: Int, updating: Boolean, onActiveChange: (Boolean) -> Unit) {
    val initials = user.name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" }
    val avatarBg = when (index % 3) {
        0 -> DuitKuOrange
        1 -> DuitKuGreen
        else -> DuitKuNavy
    }
    Row(
        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.padding_small)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.admin_card_gap))
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.ds_icon_box_size))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_icon_box_radius)))
                .background(avatarBg),
            contentAlignment = Alignment.Center
        ) {
            Text(initials, style = MaterialTheme.typography.labelLarge, color = DuitKuWhite)
        }
        Column(Modifier.weight(1f)) {
            Text(user.name, style = MaterialTheme.typography.titleSmall, color = DuitKuNavy, maxLines = 1)
            Text(user.email, style = MaterialTheme.typography.labelSmall, color = DuitKuMuted, maxLines = 1)
        }
        if (updating) {
            CircularProgressIndicator(Modifier.size(dimensionResource(R.dimen.admin_progress_size)), strokeWidth = dimensionResource(R.dimen.ds_stroke_medium), color = DuitKuGreen)
        } else {
            Switch(
                checked = user.isActive,
                onCheckedChange = onActiveChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DuitKuWhite,
                    checkedTrackColor = DuitKuGreen,
                    uncheckedThumbColor = DuitKuWhite,
                    uncheckedTrackColor = DuitKuSwitchOff,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun AdminProfileScreen(
    session: UserSession?,
    stats: AdminStats?,
    onDashboard: () -> Unit,
    onCategories: () -> Unit,
    onUsers: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(DuitKuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.admin_page_padding))
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.dashboard_top_spacing)))
        Text(stringResource(R.string.admin_eyebrow).uppercase(), style = MaterialTheme.typography.labelSmall, color = DuitKuMuted)
        Text(stringResource(R.string.admin_profile_title), Modifier.padding(top = dimensionResource(R.dimen.admin_heading_top)), style = MaterialTheme.typography.headlineMedium, color = DuitKuNavy)
        Spacer(Modifier.height(dimensionResource(R.dimen.admin_grid_top)))
        DuitKuCard(
            radius = dimensionResource(R.dimen.ds_card_radius),
            contentPadding = dimensionResource(R.dimen.admin_card_padding)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap))) {
                DuitKuIconBox(
                    icon = Icons.Rounded.Shield,
                    backgroundColor = DuitKuNavy,
                    contentColor = DuitKuWhite,
                    size = dimensionResource(R.dimen.profile_avatar_size),
                    radius = dimensionResource(R.dimen.profile_avatar_radius),
                    iconSize = dimensionResource(R.dimen.icon_size_medium)
                )
                Column(Modifier.weight(1f)) {
                    Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
                    Text(session?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                    Spacer(Modifier.height(dimensionResource(R.dimen.spacing_extra_small)))
                    DuitKuPillBadge(text = stringResource(R.string.admin_role_badge), backgroundColor = DuitKuGreenContainer, contentColor = DuitKuGreenText)
                }
            }
            Text(
                stringResource(R.string.admin_profile_stats, stats?.totalUsers ?: 0, stats?.totalDefaultCategories ?: 0, stats?.activeUsers ?: 0),
                Modifier.padding(top = dimensionResource(R.dimen.spacing_item)),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted
            )
        }
        Text(
            stringResource(R.string.admin_profile_menu).uppercase(),
            Modifier.padding(top = dimensionResource(R.dimen.admin_section_top), bottom = dimensionResource(R.dimen.spacing_small)),
            style = MaterialTheme.typography.labelSmall,
            color = DuitKuMuted
        )
        DuitKuCard(
            radius = dimensionResource(R.dimen.ds_card_radius),
            contentPadding = dimensionResource(R.dimen.profile_menu_padding)
        ) {
            AdminProfileRow(R.string.admin_dashboard_title, Icons.Rounded.BarChart, DuitKuBlueContainer, DuitKuBlueText, onDashboard)
            HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
            AdminProfileRow(R.string.admin_categories_title, Icons.Rounded.GridView, DuitKuOrangeContainer, DuitKuOrangeText, onCategories)
            HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
            AdminProfileRow(R.string.admin_users_title, Icons.Rounded.Group, DuitKuGreenContainer, DuitKuGreenText, onUsers)
            HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
            AdminProfileRow(R.string.btn_logout, Icons.AutoMirrored.Rounded.Logout, DuitKuRedContainer, DuitKuRedText, onLogout, titleColor = DuitKuError, showChevron = false)
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.admin_bottom_spacing) + dimensionResource(R.dimen.spacing_medium)))
    }
}

@Composable
private fun AdminProfileRow(
    title: Int,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    onClick: () -> Unit,
    titleColor: Color = DuitKuNavy,
    showChevron: Boolean = true
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = dimensionResource(R.dimen.profile_menu_row_padding)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DuitKuIconBox(
            icon = icon,
            backgroundColor = iconBg,
            contentColor = iconFg,
            size = dimensionResource(R.dimen.profile_menu_icon_size),
            radius = dimensionResource(R.dimen.profile_menu_icon_radius)
        )
        Text(stringResource(title), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = titleColor)
        if (showChevron) {
            Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, tint = DuitKuMuted, modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size)))
        }
    }
}
