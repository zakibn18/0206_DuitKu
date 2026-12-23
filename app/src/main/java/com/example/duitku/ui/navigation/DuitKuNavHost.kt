package com.example.duitku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            PlaceholderScreen(titleResId = R.string.auth_login_title)
        }
        composable(Screen.Register.route) {
            PlaceholderScreen(titleResId = R.string.auth_register_title)
        }
        composable(Screen.Dashboard.route) {
            PlaceholderScreen(titleResId = R.string.nav_dashboard)
        }
        composable(Screen.Transactions.route) {
            PlaceholderScreen(titleResId = R.string.nav_transactions)
        }
        composable(Screen.Budgets.route) {
            PlaceholderScreen(titleResId = R.string.nav_budgets)
        }
        composable(Screen.Wallets.route) {
            PlaceholderScreen(titleResId = R.string.nav_wallets)
        }
        composable(Screen.AdminDashboard.route) {
            PlaceholderScreen(titleResId = R.string.nav_admin_dashboard)
        }
        composable(Screen.AdminCategories.route) {
            PlaceholderScreen(titleResId = R.string.nav_admin_categories)
        }
        composable(Screen.AdminUsers.route) {
            PlaceholderScreen(titleResId = R.string.nav_admin_users)
        }
        composable(Screen.AdminProfile.route) {
            PlaceholderScreen(titleResId = R.string.nav_admin_profile)
        }
    }
}
