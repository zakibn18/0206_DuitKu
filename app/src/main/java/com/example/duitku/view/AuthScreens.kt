package com.example.duitku.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.duitku.R
import com.example.duitku.ui.theme.DuitKuMintShape
import com.example.duitku.ui.theme.DuitKuMintShapeInner
import com.example.duitku.ui.theme.DuitKuNavyMid
import com.example.duitku.ui.theme.DuitKuNavyStripe
import com.example.duitku.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(state: AuthUiState, onLogin: (String, String) -> Unit, onRegister: () -> Unit, modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    AuthPage(modifier) {
        BrandHeader()
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_gap_small))) {
            Text(buildAnnotatedString {
                append(stringResource(R.string.auth_login_heading_first))
                append("\n")
                append(stringResource(R.string.auth_login_heading_second))
                append(" ")
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) { append(stringResource(R.string.auth_login_heading_accent)) }
            }, style = authTextStyle(R.dimen.auth_heading_size, FontWeight.ExtraBold), lineHeight = dimensionResource(R.dimen.auth_heading_line_height).value.sp)
            Text(stringResource(R.string.auth_login_subtitle), style = authTextStyle(R.dimen.auth_subtitle_size, FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = dimensionResource(R.dimen.auth_subtitle_line_height).value.sp)
        }
        WalletIllustration()
        AuthField(R.string.auth_email_label, email, { email = it }, AuthGlyph.Email)
        AuthField(R.string.auth_password_label, password, { password = it }, AuthGlyph.Lock, password = true, visible = showPassword, onToggle = { showPassword = !showPassword })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
                Checkbox(checked = true, onCheckedChange = {}, modifier = Modifier.size(dimensionResource(R.dimen.auth_check_size)))
                Text(stringResource(R.string.auth_remember_me), style = authTextStyle(R.dimen.auth_small_text_size, FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = {}, contentPadding = PaddingValues(dimensionResource(R.dimen.padding_extra_small))) {
                Text(stringResource(R.string.auth_forgot_password), style = authTextStyle(R.dimen.auth_small_text_size, FontWeight.ExtraBold), color = MaterialTheme.colorScheme.secondary)
            }
        }
        AuthError(state)
        AuthButton(R.string.auth_login_title, state.isLoading) { onLogin(email, password) }
        AuthLink(R.string.auth_no_account_prefix, R.string.auth_register_link, onRegister)
        SecurityCaption()
        FeatureCards()
    }
}

@Composable
fun RegisterScreen(state: AuthUiState, onRegister: (String, String, String, String) -> Unit, onLogin: () -> Unit, onRegistered: () -> Unit, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    LaunchedEffect(state.registered) { if (state.registered) onRegistered() }
    AuthPage(modifier, compact = true) {
        Row(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.auth_appbar_height)), verticalAlignment = Alignment.CenterVertically) {
            val backDescription = stringResource(R.string.btn_back)
            IconButton(onClick = onLogin, modifier = Modifier.size(dimensionResource(R.dimen.auth_back_button_size)).semantics { contentDescription = backDescription }) {
                AuthBackGlyph(Modifier.size(dimensionResource(R.dimen.auth_field_icon_size)), MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text(stringResource(R.string.auth_register_title), style = authTextStyle(R.dimen.auth_appbar_text_size, FontWeight.ExtraBold))
        }
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_gap_small))) {
            Text(stringResource(R.string.auth_register_heading_first) + "\n" + stringResource(R.string.auth_register_heading_second), style = authTextStyle(R.dimen.auth_heading_size, FontWeight.ExtraBold), lineHeight = dimensionResource(R.dimen.auth_heading_line_height).value.sp)
            Text(stringResource(R.string.auth_register_subtitle), style = authTextStyle(R.dimen.auth_subtitle_size, FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = dimensionResource(R.dimen.auth_subtitle_line_height).value.sp)
        }
        AuthField(R.string.auth_name_label, name, { name = it }, AuthGlyph.Person)
        AuthField(R.string.auth_email_label, email, { email = it }, AuthGlyph.Email)
        AuthField(R.string.auth_password_label, password, { password = it }, AuthGlyph.Lock, password = true, visible = showPassword, onToggle = { showPassword = !showPassword })
        Text(stringResource(R.string.auth_password_hint), Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small)), style = authTextStyle(R.dimen.auth_hint_text_size, FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary)
        AuthField(R.string.auth_confirm_password, confirmation, { confirmation = it }, AuthGlyph.Lock, password = true, visible = showPassword, onToggle = { showPassword = !showPassword })
        AuthError(state)
        Text(stringResource(R.string.auth_terms), style = authTextStyle(R.dimen.auth_hint_text_size, FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = dimensionResource(R.dimen.auth_terms_line_height).value.sp)
        AuthButton(R.string.auth_register_action, state.isLoading) { onRegister(name, email, password, confirmation) }
        AuthLink(R.string.auth_have_account_prefix, R.string.auth_login_link, onLogin)
        Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.auth_note_radius)), color = MaterialTheme.colorScheme.tertiaryContainer) {
            Text(stringResource(R.string.auth_register_note), Modifier.padding(dimensionResource(R.dimen.auth_note_padding)), style = authTextStyle(R.dimen.auth_hint_text_size, FontWeight.Bold), color = MaterialTheme.colorScheme.onTertiaryContainer, lineHeight = dimensionResource(R.dimen.auth_note_line_height).value.sp)
        }
    }
}

@Composable
private fun AuthPage(modifier: Modifier, compact: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val cream = MaterialTheme.colorScheme.background
    val mint = MaterialTheme.colorScheme.tertiaryContainer
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(mint, cream, cream)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
                horizontal = dimensionResource(R.dimen.auth_page_horizontal_padding),
                vertical = dimensionResource(if (compact) R.dimen.auth_page_top_compact else R.dimen.auth_page_top)
            ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(if (compact) R.dimen.auth_section_gap_compact else R.dimen.auth_section_gap)),
            content = content
        )
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
        Box(Modifier.size(dimensionResource(R.dimen.auth_brand_logo_size)).clip(RoundedCornerShape(dimensionResource(R.dimen.auth_brand_logo_radius))).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
            WalletGlyph(Modifier.size(dimensionResource(R.dimen.auth_brand_glyph_size)), Color.White)
        }
        Column {
            Text(stringResource(R.string.app_name), style = authTextStyle(R.dimen.auth_brand_title_size, FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.auth_brand_subtitle), style = authTextStyle(R.dimen.auth_brand_subtitle_size, FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WalletIllustration() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.auth_illustration_height))) {
        val sx = size.width / 310f
        val sy = size.height / 126f
        fun point(x: Float, y: Float) = Offset(x * sx, y * sy)
        drawOval(DuitKuMintShape, topLeft = point(36f, 5f), size = Size(244f * sx, 116f * sy))
        drawOval(DuitKuMintShapeInner, topLeft = point(72f, 30f), size = Size(172f * sx, 80f * sy))
        drawCircle(secondary.copy(alpha = 0.55f), 9f * sx, point(52f, 40f))
        drawCircle(secondary.copy(alpha = 0.45f), 6f * sx, point(262f, 96f))
        drawRoundRect(primary, point(88f, 38f), Size(112f * sx, 66f * sy), androidx.compose.ui.geometry.CornerRadius(18f * sx))
        drawRoundRect(DuitKuNavyMid, point(88f, 38f), Size(112f * sx, 26f * sy), androidx.compose.ui.geometry.CornerRadius(13f * sx))
        drawRoundRect(DuitKuNavyStripe, point(100f, 72f), Size(42f * sx, 7f * sy), androidx.compose.ui.geometry.CornerRadius(4f * sx))
        drawCircle(secondary, 10f * sx, point(182f, 70f))
        drawCircle(primary, 3.5f * sx, point(182f, 70f))
        drawCircle(Color.White, 17f * sx, point(218f, 46f))
        drawCircle(secondary, 12.5f * sx, point(218f, 46f))
        drawRoundRect(Color.White, point(52f, 70f), Size(46f * sx, 32f * sy), androidx.compose.ui.geometry.CornerRadius(9f * sx))
        drawRoundRect(outlineVariant, point(60f, 78f), Size(18f * sx, 4f * sy), androidx.compose.ui.geometry.CornerRadius(2f * sx))
        drawRoundRect(outlineVariant, point(60f, 86f), Size(26f * sx, 4f * sy), androidx.compose.ui.geometry.CornerRadius(2f * sx))
        drawRoundRect(secondary, point(60f, 94f), Size(14f * sx, 4f * sy), androidx.compose.ui.geometry.CornerRadius(2f * sx))
        val sparkle = Path().apply { moveTo(250f * sx, 26f * sy); lineTo(250f * sx, 38f * sy); moveTo(244f * sx, 32f * sy); lineTo(256f * sx, 32f * sy) }
        drawPath(sparkle, tertiary, style = Stroke(width = 2.4f * sx))
    }
}

private enum class AuthGlyph { Person, Email, Lock }

@Composable
private fun AuthField(labelRes: Int, value: String, onValueChange: (String) -> Unit, glyph: AuthGlyph, password: Boolean = false, visible: Boolean = false, onToggle: () -> Unit = {}) {
    val toggleDescription = stringResource(if (visible) R.string.auth_hide_password else R.string.auth_show_password)
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_field_label_gap))) {
        Text(stringResource(labelRes), style = authTextStyle(R.dimen.auth_label_text_size, FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.auth_input_height)),
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.auth_input_radius)),
            textStyle = authTextStyle(R.dimen.auth_input_text_size, FontWeight.SemiBold),
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            leadingIcon = { AuthGlyphIcon(glyph) },
            trailingIcon = if (password) ({ IconButton(onClick = onToggle, modifier = Modifier.size(dimensionResource(R.dimen.auth_password_toggle_size)).semantics { contentDescription = toggleDescription }) { AuthEyeGlyph(visible, MaterialTheme.colorScheme.onSurfaceVariant) } }) else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }
}

@Composable
private fun AuthGlyphIcon(glyph: AuthGlyph) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(dimensionResource(R.dimen.auth_field_icon_size))) {
        val unit = size.minDimension / 24f
        when (glyph) {
            AuthGlyph.Person -> {
                drawCircle(color, 4f * unit, Offset(size.width / 2f, 7f * unit), style = Stroke(1.8f * unit))
                val body = Path().apply { moveTo(4.5f * unit, 20f * unit); cubicTo(5f * unit, 10f * unit, 19f * unit, 10f * unit, 19.5f * unit, 20f * unit) }
                drawPath(body, color, style = Stroke(1.8f * unit))
            }
            AuthGlyph.Email -> {
                drawRoundRect(color, Offset(3f * unit, 5f * unit), Size(18f * unit, 14f * unit), androidx.compose.ui.geometry.CornerRadius(3f * unit), style = Stroke(1.8f * unit))
                val flap = Path().apply { moveTo(4.5f * unit, 7.5f * unit); lineTo(12f * unit, 13f * unit); lineTo(19.5f * unit, 7.5f * unit) }
                drawPath(flap, color, style = Stroke(1.8f * unit))
            }
            AuthGlyph.Lock -> {
                drawRoundRect(color, Offset(5f * unit, 10f * unit), Size(14f * unit, 10f * unit), androidx.compose.ui.geometry.CornerRadius(3f * unit), style = Stroke(1.8f * unit))
                val arch = Path().apply { moveTo(8.5f * unit, 10f * unit); lineTo(8.5f * unit, 7.5f * unit); cubicTo(8.5f * unit, 3f * unit, 15.5f * unit, 3f * unit, 15.5f * unit, 7.5f * unit); lineTo(15.5f * unit, 10f * unit) }
                drawPath(arch, color, style = Stroke(1.8f * unit))
            }
        }
    }
}

@Composable
private fun WalletGlyph(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        drawRoundRect(color, Offset(3f * u, 6f * u), Size(18f * u, 14f * u), androidx.compose.ui.geometry.CornerRadius(2f * u), style = Stroke(1.8f * u))
        drawLine(color, Offset(3f * u, 8f * u), Offset(19f * u, 8f * u), 1.8f * u)
        drawLine(color, Offset(16f * u, 13f * u), Offset(20f * u, 13f * u), 1.8f * u)
        drawCircle(color, 1f * u, Offset(16f * u, 13f * u))
    }
}

@Composable
private fun AuthEyeGlyph(visible: Boolean, color: Color) {
    Canvas(Modifier.size(dimensionResource(R.dimen.auth_field_icon_size))) {
        val u = size.minDimension / 24f
        val eye = Path().apply {
            moveTo(2.5f * u, 12f * u)
            cubicTo(5f * u, 7f * u, 8f * u, 5.5f * u, 12f * u, 5.5f * u)
            cubicTo(16f * u, 5.5f * u, 19f * u, 7f * u, 21.5f * u, 12f * u)
            cubicTo(19f * u, 17f * u, 16f * u, 18.5f * u, 12f * u, 18.5f * u)
            cubicTo(8f * u, 18.5f * u, 5f * u, 17f * u, 2.5f * u, 12f * u)
        }
        drawPath(eye, color, style = Stroke(1.8f * u))
        drawCircle(color, 3f * u, Offset(12f * u, 12f * u), style = Stroke(1.8f * u))
        if (!visible) drawLine(color, Offset(4f * u, 20f * u), Offset(20f * u, 4f * u), 1.8f * u)
    }
}

@Composable
private fun AuthBackGlyph(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val arrow = Path().apply { moveTo(14f * u, 6f * u); lineTo(8f * u, 12f * u); lineTo(14f * u, 18f * u) }
        drawPath(arrow, color, style = Stroke(1.8f * u))
    }
}

@Composable
private fun AuthButton(labelRes: Int, loading: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.auth_button_height)), shape = RoundedCornerShape(dimensionResource(R.dimen.auth_button_radius)), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary)) {
        if (loading) CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)), strokeWidth = dimensionResource(R.dimen.border_width), color = MaterialTheme.colorScheme.onSecondary)
        else Text(stringResource(labelRes), style = authTextStyle(R.dimen.auth_button_text_size, FontWeight.ExtraBold))
    }
}

@Composable
private fun AuthLink(prefixRes: Int, linkRes: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(prefixRes), style = authTextStyle(R.dimen.auth_link_text_size, FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_extra_small))) {
            Text(stringResource(linkRes), style = authTextStyle(R.dimen.auth_link_text_size, FontWeight.ExtraBold), color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun SecurityCaption() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.auth_security_caption), style = authTextStyle(R.dimen.auth_hint_text_size, FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FeatureCards() {
    val items = listOf(R.string.auth_feature_quick, R.string.auth_feature_budget, R.string.auth_feature_savings)
    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.auth_feature_gap))) {
        items.forEachIndexed { index, label ->
            Column(Modifier.weight(1f).height(dimensionResource(R.dimen.auth_feature_card_height)).clip(RoundedCornerShape(dimensionResource(R.dimen.auth_feature_radius))).background(MaterialTheme.colorScheme.surface).padding(dimensionResource(R.dimen.auth_feature_padding)), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(dimensionResource(R.dimen.auth_feature_icon_size)).clip(RoundedCornerShape(dimensionResource(R.dimen.auth_feature_icon_radius))).background(if (index == 1) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                    Text(stringResource(listOf(R.string.auth_feature_icon_quick, R.string.auth_feature_icon_budget, R.string.auth_feature_icon_savings)[index]), style = authTextStyle(R.dimen.auth_feature_icon_text_size, FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                }
                Text(stringResource(label), style = authTextStyle(R.dimen.auth_feature_text_size, FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AuthError(state: AuthUiState) {
    if (state.errorResId != null) Text(state.errorMessage ?: stringResource(state.errorResId), color = MaterialTheme.colorScheme.error, style = authTextStyle(R.dimen.auth_error_text_size, FontWeight.SemiBold))
}

@Composable
private fun authTextStyle(sizeRes: Int, weight: FontWeight) = MaterialTheme.typography.bodyMedium.copy(fontSize = dimensionResource(sizeRes).value.sp, fontWeight = weight)
