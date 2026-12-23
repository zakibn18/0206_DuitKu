package com.example.duitku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Alignment
import com.example.duitku.R
import com.example.duitku.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(state: AuthUiState, onLogin: (String, String) -> Unit, onRegister: () -> Unit, modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    AuthPage(modifier) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.auth_login_heading), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.auth_login_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        AuthField(R.string.auth_email_label, email, { email = it }, false)
        AuthField(R.string.auth_password_label, password, { password = it }, true, showPassword) { showPassword = !showPassword }
        AuthError(state)
        Button(onClick = { onLogin(email, password) }, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.button_height))) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)), strokeWidth = dimensionResource(R.dimen.border_width)) else Text(stringResource(R.string.auth_login_title))
        }
        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.auth_no_account)) }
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
    AuthPage(modifier) {
        TextButton(onClick = onLogin) { Text(stringResource(R.string.btn_back)) }
        Text(stringResource(R.string.auth_register_heading), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.auth_register_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        AuthField(R.string.auth_name_label, name, { name = it }, false)
        AuthField(R.string.auth_email_label, email, { email = it }, false)
        AuthField(R.string.auth_password_label, password, { password = it }, true, showPassword) { showPassword = !showPassword }
        AuthField(R.string.auth_confirm_password, confirmation, { confirmation = it }, true, showPassword) { showPassword = !showPassword }
        AuthError(state)
        Button(onClick = { onRegister(name, email, password, confirmation) }, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.button_height))) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)), strokeWidth = dimensionResource(R.dimen.border_width)) else Text(stringResource(R.string.auth_register_action))
        }
        TextButton(onClick = onLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.auth_have_account)) }
    }
}

@Composable
private fun AuthPage(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.padding_large)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)), content = content)
}

@Composable
private fun AuthField(labelRes: Int, value: String, onValueChange: (String) -> Unit, password: Boolean, visible: Boolean = false, onToggle: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))) {
        Text(stringResource(labelRes), style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(value, onValueChange, modifier = Modifier.fillMaxWidth(), singleLine = true,
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (password) ({ TextButton(onClick = onToggle) { Text(stringResource(if (visible) R.string.auth_hide_password else R.string.auth_show_password)) } }) else null)
    }
}

@Composable
private fun AuthError(state: AuthUiState) {
    if (state.errorResId != null) Text(state.errorMessage ?: stringResource(state.errorResId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}
