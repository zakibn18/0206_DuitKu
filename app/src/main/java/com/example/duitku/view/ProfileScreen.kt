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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.duitku.R
import com.example.duitku.modeldata.UserSession
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuError
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuLineSoft
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrangeContainer
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuOrangeText
import com.example.duitku.ui.theme.DuitKuRedContainer
import com.example.duitku.ui.theme.DuitKuRedText
import com.example.duitku.ui.theme.DuitKuWhite

@Composable
fun ProfileScreen(
    session: UserSession?,
    onBack: () -> Unit,
    onWallets: () -> Unit,
    onCategories: () -> Unit,
    onReports: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(DuitKuCream)) {
        DuitKuFormAppBar(
            title = stringResource(R.string.profile_title),
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.profile_page_padding))
        ) {
            DuitKuCard(
                radius = dimensionResource(R.dimen.ds_card_radius),
                contentPadding = dimensionResource(R.dimen.profile_card_padding)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.profile_card_gap)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.profile_avatar_size))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.profile_avatar_radius)))
                            .background(Brush.linearGradient(listOf(DuitKuOrangeLight, DuitKuOrangeDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            session?.name?.firstOrNull()?.uppercase() ?: stringResource(R.string.dashboard_avatar_fallback),
                            style = MaterialTheme.typography.titleLarge,
                            color = DuitKuWhite
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(session?.name.orEmpty(), style = MaterialTheme.typography.titleMedium, color = DuitKuNavy)
                        Text(session?.email.orEmpty(), Modifier.padding(top = dimensionResource(R.dimen.profile_email_top)), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
                        Spacer(Modifier.height(dimensionResource(R.dimen.profile_role_top)))
                        DuitKuPillBadge(
                            text = stringResource(if (session?.isAdmin == true) R.string.profile_role_admin else R.string.profile_role_user),
                            backgroundColor = DuitKuGreenContainer,
                            contentColor = DuitKuGreenText
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.profile_menu_heading),
                Modifier.padding(
                    start = dimensionResource(R.dimen.profile_menu_inset),
                    top = dimensionResource(R.dimen.profile_menu_top),
                    bottom = dimensionResource(R.dimen.profile_menu_bottom)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted
            )
            DuitKuCard(
                radius = dimensionResource(R.dimen.ds_card_radius),
                contentPadding = dimensionResource(R.dimen.profile_menu_padding)
            ) {
                ProfileMenuRow(
                    title = R.string.profile_wallets_title,
                    subtitle = R.string.profile_wallets_subtitle,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconBg = DuitKuOrangeContainer,
                    iconFg = DuitKuOrangeText,
                    onClick = onWallets
                )
                HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                ProfileMenuRow(
                    title = R.string.profile_categories_title,
                    subtitle = R.string.profile_categories_subtitle,
                    icon = Icons.Rounded.GridView,
                    iconBg = DuitKuGreenContainer,
                    iconFg = DuitKuGreenText,
                    onClick = onCategories
                )
                HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                ProfileMenuRow(
                    title = R.string.profile_reports_title,
                    subtitle = R.string.profile_reports_subtitle,
                    icon = Icons.Rounded.Description,
                    iconBg = DuitKuBlueContainer,
                    iconFg = DuitKuBlueText,
                    onClick = onReports
                )
                HorizontalDivider(color = DuitKuLineSoft, thickness = dimensionResource(R.dimen.ds_hairline))
                ProfileMenuRow(
                    title = R.string.btn_logout,
                    subtitle = R.string.auth_logout_user_caption,
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    iconBg = DuitKuRedContainer,
                    iconFg = DuitKuRedText,
                    titleColor = DuitKuError,
                    showChevron = false,
                    onClick = onLogout
                )
            }
            Text(
                stringResource(R.string.profile_version_footer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.padding_large)),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    title: Int,
    subtitle: Int,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    titleColor: Color = DuitKuNavy,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.profile_menu_row_padding)),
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
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall, color = titleColor)
            Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = DuitKuMuted)
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = DuitKuMuted,
                modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
            )
        }
    }
}
