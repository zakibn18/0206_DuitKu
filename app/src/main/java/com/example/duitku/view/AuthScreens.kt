package com.example.duitku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitku.R
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuCream
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenInk
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuMintShape
import com.example.duitku.ui.theme.DuitKuMintShapeInner
import com.example.duitku.ui.theme.DuitKuMintStrong
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuNavyMid
import com.example.duitku.ui.theme.DuitKuNavyStripe
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeContainer
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeText
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    AuthPage(modifier = modifier, isRegister = false) {
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        BrandHeader()
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_gap_small))) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.auth_login_heading_first))
                    append("\n")
                    append(stringResource(R.string.auth_login_heading_second))
                    append(" ")
                    withStyle(SpanStyle(color = DuitKuOrangeDark)) {
                        append(stringResource(R.string.auth_login_heading_accent))
                    }
                },
                style = MaterialTheme.typography.headlineMedium,
                color = DuitKuNavy
            )
            Text(
                text = stringResource(R.string.auth_login_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = DuitKuMuted
            )
        }
        WalletIllustration()
        AuthField(
            labelRes = R.string.auth_email_label,
            value = email,
            onValueChange = { email = it },
            icon = Icons.Rounded.MailOutline,
            showValidCheck = email.contains("@") && email.contains(".")
        )
        AuthField(
            labelRes = R.string.auth_password_label,
            value = password,
            onValueChange = { password = it },
            icon = Icons.Rounded.Lock,
            password = true,
            visible = showPassword,
            onToggle = { showPassword = !showPassword }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    modifier = Modifier.size(dimensionResource(R.dimen.auth_check_size)),
                    colors = CheckboxDefaults.colors(checkedColor = DuitKuNavy)
                )
                Text(
                    text = stringResource(R.string.auth_remember_me),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuNavy
                )
            }
            TextButton(
                onClick = {},
                contentPadding = PaddingValues(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Text(
                    text = stringResource(R.string.auth_forgot_password),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuitKuOrangeDark
                )
            }
        }
        AuthError(state)
        DuitKuPrimaryButton(
            text = stringResource(R.string.auth_login_cta),
            loading = state.isLoading,
            onClick = { onLogin(email, password) }
        )
        AuthLink(R.string.auth_no_account_prefix, R.string.auth_register_link, onRegister)
        SecurityCaption()
        FeatureCards()
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
    }
}

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (String, String, String, String) -> Unit,
    onLogin: () -> Unit,
    onRegistered: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var agreed by remember { mutableStateOf(true) }

    LaunchedEffect(state.registered) {
        if (state.registered) onRegistered()
    }

    AuthPage(modifier = modifier, isRegister = true) {
        DuitKuFormAppBar(
            title = stringResource(R.string.auth_register_eyebrow),
            onBack = onLogin,
            modifier = Modifier.padding(0.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_gap_small))) {
            Text(
                text = stringResource(R.string.auth_register_heading_first) + "\n" + stringResource(R.string.auth_register_heading_second),
                style = MaterialTheme.typography.headlineMedium,
                color = DuitKuNavy
            )
            Text(
                text = stringResource(R.string.auth_register_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = DuitKuMuted
            )
        }
        AuthField(
            labelRes = R.string.auth_name_label,
            value = name,
            onValueChange = { name = it },
            icon = Icons.Rounded.PersonOutline
        )
        AuthField(
            labelRes = R.string.auth_email_label,
            value = email,
            onValueChange = { email = it },
            icon = Icons.Rounded.MailOutline,
            showValidCheck = email.contains("@") && email.contains(".")
        )
        AuthField(
            labelRes = R.string.auth_password_label,
            value = password,
            onValueChange = { password = it },
            icon = Icons.Rounded.Lock,
            password = true,
            visible = showPassword,
            onToggle = { showPassword = !showPassword }
        )
        Row(
            modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = if (password.length >= 6) DuitKuGreen else DuitKuMuted,
                modifier = Modifier.size(dimensionResource(R.dimen.ds_xs_icon_size))
            )
            Text(
                text = stringResource(R.string.auth_password_min_ok),
                style = MaterialTheme.typography.labelSmall,
                color = if (password.length >= 6) DuitKuGreen else DuitKuMuted
            )
        }
        AuthField(
            labelRes = R.string.auth_confirm_password,
            value = confirmation,
            onValueChange = { confirmation = it },
            icon = Icons.Rounded.Lock,
            password = true,
            visible = showPassword,
            onToggle = { showPassword = !showPassword },
            showValidCheck = confirmation.isNotEmpty() && confirmation == password
        )
        AuthError(state)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = { agreed = it },
                modifier = Modifier.size(dimensionResource(R.dimen.auth_check_size)),
                colors = CheckboxDefaults.colors(checkedColor = DuitKuNavy)
            )
            Text(
                text = stringResource(R.string.auth_terms),
                style = MaterialTheme.typography.bodySmall,
                color = DuitKuMuted,
                modifier = Modifier.weight(1f)
            )
        }
        DuitKuPrimaryButton(
            text = stringResource(R.string.auth_register_action),
            loading = state.isLoading,
            onClick = { onRegister(name, email, password, confirmation) }
        )
        AuthLink(R.string.auth_have_account_prefix, R.string.auth_login_link, onLogin)
        DuitKuInfoBanner(
            text = stringResource(R.string.auth_register_note),
            icon = Icons.Rounded.Shield
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
    }
}

@Composable
private fun AuthPage(
    modifier: Modifier,
    isRegister: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DuitKuCream)
    ) {
        if (isRegister) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = dimensionResource(R.dimen.ds_register_blob_offset_x),
                        y = dimensionResource(R.dimen.ds_register_blob_offset_y)
                    )
                    .size(dimensionResource(R.dimen.ds_register_blob_size))
                    .clip(CircleShape)
                    .background(DuitKuMintStrong.copy(alpha = 0.65f))
            )
        } else {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(
                        x = dimensionResource(R.dimen.ds_login_blob_offset_x),
                        y = dimensionResource(R.dimen.ds_login_blob_offset_y)
                    )
                    .size(dimensionResource(R.dimen.ds_login_blob_size))
                    .clip(CircleShape)
                    .background(DuitKuMintStrong.copy(alpha = 0.7f))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = dimensionResource(R.dimen.auth_page_horizontal_padding),
                    vertical = dimensionResource(R.dimen.auth_page_top)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item)),
            content = content
        )
    }
}

@Composable
private fun BrandHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.auth_brand_logo_size))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.auth_brand_logo_radius)))
                .background(DuitKuNavy),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = DuitKuWhite,
                modifier = Modifier.size(dimensionResource(R.dimen.auth_brand_glyph_size))
            )
        }
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = DuitKuNavy
            )
            Text(
                text = stringResource(R.string.auth_brand_subtitle).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = DuitKuMuted
            )
        }
    }
}

@Composable
private fun WalletIllustration() {
    val primary = DuitKuNavy
    val secondary = DuitKuOrange
    val tertiary = DuitKuGreen
    val outlineVariant = DuitKuLine
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.auth_illustration_height))
    ) {
        val sx = size.width / 310f
        val sy = size.height / 126f
        fun point(x: Float, y: Float) = Offset(x * sx, y * sy)
        drawOval(DuitKuMintShape, topLeft = point(36f, 5f), size = Size(244f * sx, 116f * sy))
        drawOval(DuitKuMintShapeInner, topLeft = point(72f, 30f), size = Size(172f * sx, 80f * sy))
        drawCircle(secondary.copy(alpha = 0.55f), 9f * sx, point(52f, 40f))
        drawCircle(secondary.copy(alpha = 0.45f), 6f * sx, point(262f, 96f))
        drawRoundRect(primary, point(88f, 38f), Size(112f * sx, 66f * sy), CornerRadius(18f * sx))
        drawRoundRect(DuitKuNavyMid, point(88f, 38f), Size(112f * sx, 26f * sy), CornerRadius(13f * sx))
        drawRoundRect(DuitKuNavyStripe, point(100f, 72f), Size(42f * sx, 7f * sy), CornerRadius(4f * sx))
        drawCircle(secondary, 10f * sx, point(182f, 70f))
        drawCircle(primary, 3.5f * sx, point(182f, 70f))
        drawCircle(DuitKuWhite, 17f * sx, point(218f, 46f))
        drawCircle(secondary, 12.5f * sx, point(218f, 46f))
        drawRoundRect(DuitKuWhite, point(52f, 70f), Size(46f * sx, 32f * sy), CornerRadius(9f * sx))
        drawRoundRect(outlineVariant, point(60f, 78f), Size(18f * sx, 4f * sy), CornerRadius(2f * sx))
        drawRoundRect(outlineVariant, point(60f, 86f), Size(26f * sx, 4f * sy), CornerRadius(2f * sx))
        drawRoundRect(secondary, point(60f, 94f), Size(14f * sx, 4f * sy), CornerRadius(2f * sx))
        val sparkle = Path().apply {
            moveTo(250f * sx, 26f * sy)
            lineTo(250f * sx, 38f * sy)
            moveTo(244f * sx, 32f * sy)
            lineTo(256f * sx, 32f * sy)
        }
        drawPath(sparkle, tertiary, style = Stroke(width = 2.4f * sx))
    }
}

@Composable
private fun AuthField(
    labelRes: Int,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    password: Boolean = false,
    visible: Boolean = false,
    showValidCheck: Boolean = false,
    onToggle: () -> Unit = {}
) {
    val toggleDescription = stringResource(if (visible) R.string.auth_hide_password else R.string.auth_show_password)
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_field_label_gap))) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = DuitKuNavy,
            modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small))
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.auth_input_height)),
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = DuitKuNavy,
                fontWeight = FontWeight.Bold
            ),
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DuitKuMuted,
                    modifier = Modifier.size(dimensionResource(R.dimen.auth_field_icon_size))
                )
            },
            trailingIcon = when {
                password -> ({
                    IconButton(
                        onClick = onToggle,
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.auth_password_toggle_size))
                            .semantics { contentDescription = toggleDescription }
                    ) {
                        Icon(
                            imageVector = if (visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = DuitKuMuted,
                            modifier = Modifier.size(dimensionResource(R.dimen.auth_field_icon_size))
                        )
                    }
                })
                showValidCheck -> ({
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = DuitKuGreen,
                        modifier = Modifier.size(dimensionResource(R.dimen.auth_field_icon_size))
                    )
                })
                else -> null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DuitKuOrange,
                unfocusedBorderColor = DuitKuLine,
                focusedContainerColor = DuitKuWhite,
                unfocusedContainerColor = DuitKuWhite,
                cursorColor = DuitKuOrange
            )
        )
    }
}

@Composable
private fun AuthLink(prefixRes: Int, linkRes: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(prefixRes),
            style = MaterialTheme.typography.bodySmall,
            color = DuitKuMuted
        )
        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_extra_small))
        ) {
            Text(
                text = stringResource(linkRes),
                style = MaterialTheme.typography.labelMedium,
                color = DuitKuOrangeDark
            )
        }
    }
}

@Composable
private fun SecurityCaption() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = stringResource(R.string.cd_security),
            tint = DuitKuMuted,
            modifier = Modifier.size(dimensionResource(R.dimen.ds_xs_icon_size))
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_extra_small)))
        Text(
            text = stringResource(R.string.auth_security_caption),
            style = MaterialTheme.typography.labelSmall,
            color = DuitKuMuted
        )
    }
}

@Composable
private fun FeatureCards() {
    val items = listOf(
        Triple(R.string.auth_feature_quick, Icons.Rounded.ReceiptLong, DuitKuGreenContainer to DuitKuGreenInk),
        Triple(R.string.auth_feature_budget, Icons.Rounded.TrackChanges, DuitKuOrangeContainer to DuitKuOrangeText),
        Triple(R.string.auth_feature_savings, Icons.Rounded.TrendingUp, DuitKuBlueContainer to DuitKuBlueText)
    )
    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_feature_gap))) {
        items.forEach { (label, icon, colors) ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.auth_feature_card_height)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.auth_feature_radius)),
                color = DuitKuWhite,
                border = BorderStroke(dimensionResource(R.dimen.ds_hairline), DuitKuLine)
            ) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.auth_feature_padding)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small), Alignment.CenterVertically)
                ) {
                    DuitKuIconBox(
                        icon = icon,
                        backgroundColor = colors.first,
                        contentColor = colors.second,
                        size = dimensionResource(R.dimen.auth_feature_icon_size),
                        radius = dimensionResource(R.dimen.auth_feature_icon_radius),
                        iconSize = dimensionResource(R.dimen.ds_xs_icon_size)
                    )
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = DuitKuNavy,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthError(state: AuthUiState) {
    if (state.errorResId != null) {
        Text(
            text = state.errorMessage ?: stringResource(state.errorResId),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
