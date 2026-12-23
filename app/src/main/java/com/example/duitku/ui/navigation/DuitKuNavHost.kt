package com.example.duitku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import kotlinx.coroutines.launch
import com.example.duitku.DuitKuApplication
import com.example.duitku.data.model.UserSession
import com.example.duitku.ui.screen.LoginScreen
import com.example.duitku.ui.screen.RegisterScreen
import com.example.duitku.ui.viewmodel.AuthViewModel
import com.example.duitku.R
import com.example.duitku.ui.screen.LoadingScreen
import com.example.duitku.ui.screen.PlaceholderScreen
import com.example.duitku.ui.viewmodel.SessionUiState
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun DuitKuNavHost(
    sessionState: SessionUiState,
    sessionExpiredEvent: SharedFlow<Unit>,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    if (sessionState.isLoading) {
        LoadingScreen(modifier = modifier)
        return
    }

    LaunchedEffect(sessionExpiredEvent) {
        sessionExpiredEvent.collect {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val startDestination = when {
        sessionState.session == null -> Screen.Login.route
        sessionState.session.isAdmin -> Screen.AdminDashboard.route
        else -> Screen.Dashboard.route
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = (context.applicationContext as DuitKuApplication).authRepository
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(repository))
    val authState by authViewModel.uiState.collectAsState()
    LaunchedEffect(sessionState.session) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (sessionState.session == null && currentRoute !in listOf(Screen.Login.route, Screen.Register.route)) {
            navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
        }
        sessionState.session?.let { session -> if (currentRoute in listOf(Screen.Login.route, Screen.Register.route)) {
            navController.navigate(if (session.isAdmin) Screen.AdminDashboard.route else Screen.Dashboard.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
                launchSingleTop = true
            }
        } }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(authState, authViewModel::login, {
                authViewModel.clearResult()
                navController.navigate(Screen.Register.route)
            })
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                state = authState,
                onRegister = authViewModel::register,
                onLogin = { navController.popBackStack() },
                onRegistered = {
                    authViewModel.clearResult()
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Dashboard.route) {
            UserPanel(Screen.Dashboard, sessionState.session, repository, navController)
        }
        composable(Screen.Transactions.route) {
            UserPanel(Screen.Transactions, sessionState.session, repository, navController)
        }
        composable(Screen.Budgets.route) {
            UserPanel(Screen.Budgets, sessionState.session, repository, navController)
        }
        composable(Screen.Wallets.route) {
            UserPanel(Screen.Wallets, sessionState.session, repository, navController)
        }
        composable(Screen.AdminDashboard.route) {
            AdminPanel(Screen.AdminDashboard, sessionState.session, repository, navController)
        }
        composable(Screen.AdminCategories.route) {
            AdminPanel(Screen.AdminCategories, sessionState.session, repository, navController)
        }
        composable(Screen.AdminUsers.route) {
            AdminPanel(Screen.AdminUsers, sessionState.session, repository, navController)
        }
        composable(Screen.AdminProfile.route) {
            AdminPanel(Screen.AdminProfile, sessionState.session, repository, navController)
        }
    }
}

@Composable
private fun UserPanel(current: Screen, session: UserSession?, repository: com.example.duitku.data.repository.AuthRepository, navController: NavHostController) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val labels = listOf(Screen.Dashboard to R.string.nav_dashboard, Screen.Transactions to R.string.nav_transactions, Screen.Budgets to R.string.nav_budgets, Screen.Wallets to R.string.nav_wallets)
    Scaffold(bottomBar = { NavigationBar(modifier = Modifier.height(dimensionResource(R.dimen.bottom_nav_height))) {
        labels.forEach { (route, label) -> NavigationBarItem(selected = current == route, onClick = { navController.navigate(route.route) { launchSingleTop = true } }, icon = { }, label = { Text(stringResource(label)) }) }
    } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (current == Screen.Wallets) TextButton(onClick = { scope.launch { repository.logout() } }) { Text(stringResource(R.string.btn_logout)) }
            PlaceholderScreen(titleResId = when (current) { Screen.Dashboard -> R.string.nav_dashboard; Screen.Transactions -> R.string.nav_transactions; Screen.Budgets -> R.string.nav_budgets; else -> R.string.nav_wallets }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AdminPanel(current: Screen, session: UserSession?, repository: com.example.duitku.data.repository.AuthRepository, navController: NavHostController) {
    val labels = listOf(Screen.AdminDashboard to R.string.nav_admin_dashboard, Screen.AdminCategories to R.string.nav_admin_categories, Screen.AdminUsers to R.string.nav_admin_users, Screen.AdminProfile to R.string.nav_admin_profile)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Scaffold(bottomBar = { NavigationBar(modifier = Modifier.height(dimensionResource(R.dimen.bottom_nav_height))) {
        labels.forEach { (route, label) -> NavigationBarItem(selected = current == route, onClick = { navController.navigate(route.route) { launchSingleTop = true } }, icon = { }, label = { Text(stringResource(label)) }) }
    } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (current == Screen.AdminProfile) TextButton(onClick = { scope.launch { repository.logout() } }) { Text(stringResource(R.string.btn_logout)) }
            PlaceholderScreen(titleResId = labels.first { it.first == current }.second, modifier = Modifier.weight(1f))
        }
    }
}
