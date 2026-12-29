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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.duitku.R
import com.example.duitku.modeldata.UserSession

@Composable
fun ProfileScreen(session: UserSession?, onBack: () -> Unit, onWallets: () -> Unit, onCategories: () -> Unit, onReports: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.profile_page_padding), vertical = dimensionResource(R.dimen.profile_header_padding)), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
            Column {
                Text(stringResource(R.string.profile_eyebrow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.titleLarge)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = dimensionResource(R.dimen.profile_page_padding))) {
            Card(shape = RoundedCornerShape(dimensionResource(R.dimen.profile_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.profile_card_padding)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap)), verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.size(dimensionResource(R.dimen.profile_avatar_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.profile_avatar_radius)), color = MaterialTheme.colorScheme.primaryContainer) {
                        Box(contentAlignment = Alignment.Center) { Text(session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer) }
                    }
                    Column {
                        Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text(session?.email.orEmpty(), Modifier.padding(top = dimensionResource(R.dimen.profile_email_top)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(if (session?.isAdmin == true) R.string.profile_role_admin else R.string.profile_role_user), Modifier.padding(top = dimensionResource(R.dimen.profile_role_top)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
            Text(stringResource(R.string.profile_menu_heading), Modifier.padding(start = dimensionResource(R.dimen.profile_menu_inset), top = dimensionResource(R.dimen.profile_menu_top), bottom = dimensionResource(R.dimen.profile_menu_bottom)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Card(shape = RoundedCornerShape(dimensionResource(R.dimen.profile_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(horizontal = dimensionResource(R.dimen.profile_menu_padding))) {
                    ProfileMenuRow(R.string.profile_wallets_title, R.string.profile_wallets_subtitle, R.string.wallet_icon, onWallets)
                    ProfileMenuRow(R.string.profile_categories_title, R.string.profile_categories_subtitle, R.string.profile_categories_icon, onCategories)
                    ProfileMenuRow(R.string.profile_reports_title, R.string.profile_reports_subtitle, R.string.profile_reports_icon, onReports)
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.profile_logout_top)))
            Card(onClick = onLogout, shape = RoundedCornerShape(dimensionResource(R.dimen.profile_card_radius)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.profile_card_padding)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap)), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.auth_logout_icon), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                    Column {
                        Text(stringResource(R.string.btn_logout), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.auth_logout_user_caption), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.profile_bottom_spacing)))
        }
    }
}

@Composable
private fun ProfileMenuRow(title: Int, subtitle: Int, icon: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = dimensionResource(R.dimen.profile_menu_row_padding)), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap)), verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(dimensionResource(R.dimen.profile_menu_icon_size)), shape = RoundedCornerShape(dimensionResource(R.dimen.profile_menu_icon_radius)), color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) { Text(stringResource(icon), color = MaterialTheme.colorScheme.onPrimaryContainer) }
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(stringResource(R.string.profile_chevron), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
