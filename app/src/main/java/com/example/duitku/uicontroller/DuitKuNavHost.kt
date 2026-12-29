package com.example.duitku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import kotlinx.coroutines.launch
import com.example.duitku.DuitKuApplication
import com.example.duitku.modeldata.UserSession
import com.example.duitku.view.LoginScreen
import com.example.duitku.view.RegisterScreen
import com.example.duitku.viewmodel.AuthViewModel
import com.example.duitku.R
import com.example.duitku.view.LoadingScreen
import com.example.duitku.view.PlaceholderScreen
import com.example.duitku.view.DashboardScreen
import com.example.duitku.viewmodel.DashboardViewModel
import com.example.duitku.viewmodel.SessionUiState
import com.example.duitku.viewmodel.TransactionViewModel
import com.example.duitku.viewmodel.BudgetViewModel
import com.example.duitku.viewmodel.SavingsGoalViewModel
import com.example.duitku.viewmodel.WalletViewModel
import com.example.duitku.view.TransactionFormScreen
import com.example.duitku.view.TransactionScreen
import com.example.duitku.view.BudgetFormScreen
import com.example.duitku.view.BudgetScreen
import com.example.duitku.view.SavingsGoalFormScreen
import com.example.duitku.view.SavingsGoalScreen
import com.example.duitku.view.WalletFormScreen
import com.example.duitku.view.WalletScreen
import com.example.duitku.view.ProfileScreen
import com.example.duitku.view.CategoryScreen
import com.example.duitku.view.CategoryFormScreen
import com.example.duitku.viewmodel.CategoryViewModel
import com.example.duitku.viewmodel.ReportViewModel
import com.example.duitku.view.ReportScreen
import com.example.duitku.view.ReportPreviewScreen
import com.example.duitku.viewmodel.AdminViewModel
import com.example.duitku.view.AdminDashboardScreen
import com.example.duitku.view.AdminCategoryScreen
import com.example.duitku.view.AdminCategoryFormScreen
import com.example.duitku.view.AdminUsersScreen
import com.example.duitku.view.AdminProfileScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.duitku.ui.theme.DuitKuNavBorder
import com.example.duitku.ui.theme.DuitKuNavInactive
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeLight
import com.example.duitku.ui.theme.DuitKuWhite
import com.example.duitku.uicontroller.route.Screen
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
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val repository = (context.applicationContext as DuitKuApplication).authRepository
    val dashboardRepository = (context.applicationContext as DuitKuApplication).dashboardRepository
    val transactionRepository = (context.applicationContext as DuitKuApplication).transactionRepository
    val budgetRepository = (context.applicationContext as DuitKuApplication).budgetRepository
    val savingsGoalRepository = (context.applicationContext as DuitKuApplication).savingsGoalRepository
    val walletRepository = (context.applicationContext as DuitKuApplication).walletRepository
    val categoryRepository = (context.applicationContext as DuitKuApplication).categoryRepository
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(repository))
    val transactionViewModel: TransactionViewModel = viewModel(factory = TransactionViewModel.factory(transactionRepository))
    val budgetViewModel: BudgetViewModel = viewModel(factory = BudgetViewModel.factory(budgetRepository))
    val savingsGoalViewModel: SavingsGoalViewModel = viewModel(factory = SavingsGoalViewModel.factory(savingsGoalRepository))
    val walletViewModel: WalletViewModel = viewModel(factory = WalletViewModel.factory(walletRepository))
    val categoryViewModel: CategoryViewModel = viewModel(factory = CategoryViewModel.factory(categoryRepository))
    val reportUserId = sessionState.session?.userId.orEmpty()
    val reportViewModel: ReportViewModel = viewModel(key = "reports-$reportUserId", factory = ReportViewModel.factory(transactionRepository, java.io.File(context.filesDir, "reports/$reportUserId")))
    val adminRepository = (context.applicationContext as DuitKuApplication).adminRepository
    val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModel.factory(adminRepository))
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
            UserPanel(Screen.Dashboard, sessionState.session, repository, dashboardRepository, transactionViewModel, budgetViewModel, savingsGoalViewModel, walletViewModel, navController)
        }
        composable(Screen.Transactions.route) {
            UserPanel(Screen.Transactions, sessionState.session, repository, dashboardRepository, transactionViewModel, budgetViewModel, savingsGoalViewModel, walletViewModel, navController)
        }
        composable(Screen.Budgets.route) {
            UserPanel(Screen.Budgets, sessionState.session, repository, dashboardRepository, transactionViewModel, budgetViewModel, savingsGoalViewModel, walletViewModel, navController)
        }
        composable(Screen.SavingsGoals.route) {
            UserPanel(Screen.SavingsGoals, sessionState.session, repository, dashboardRepository, transactionViewModel, budgetViewModel, savingsGoalViewModel, walletViewModel, navController)
        }
        composable(Screen.Wallets.route) {
            UserPanel(Screen.Wallets, sessionState.session, repository, dashboardRepository, transactionViewModel, budgetViewModel, savingsGoalViewModel, walletViewModel, navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                session = sessionState.session,
                onBack = { navController.popBackStack() },
                onWallets = { navController.navigate(Screen.Wallets.route) { launchSingleTop = true } },
                onCategories = { navController.navigate(Screen.Categories.route) { launchSingleTop = true } },
                onReports = { navController.navigate(Screen.Reports.route) { launchSingleTop = true } },
                onLogout = { scope.launch { repository.logout() } }
            )
        }
        composable(Screen.Categories.route) {
            CategoryScreen(
                categoryViewModel,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Screen.CategoryForm.create()) },
                onEdit = { id -> navController.navigate(Screen.CategoryForm.create(id)) }
            )
        }
        composable(Screen.CategoryForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            CategoryFormScreen(categoryViewModel, id) { navController.popBackStack() }
        }
        composable(Screen.Reports.route) {
            ReportScreen(reportViewModel, onBack = { navController.popBackStack() }, onPreview = { file -> navController.navigate(Screen.ReportPreview.create(file)) })
        }
        composable(Screen.ReportPreview.route, arguments = listOf(navArgument("file") { type = NavType.StringType })) { entry ->
            ReportPreviewScreen(reportViewModel, entry.arguments?.getString("file").orEmpty(), onBack = { navController.popBackStack() })
        }
        composable(Screen.TransactionForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            TransactionFormScreen(transactionViewModel, id) { navController.popBackStack() }
        }
        composable(Screen.BudgetForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            BudgetFormScreen(budgetViewModel, id) { navController.popBackStack() }
        }
        composable(Screen.SavingsGoalForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            SavingsGoalFormScreen(savingsGoalViewModel, id) { navController.popBackStack() }
        }
        composable(Screen.WalletForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            WalletFormScreen(walletViewModel, id) { navController.popBackStack() }
        }
        composable(Screen.AdminDashboard.route) {
            AdminPanel(Screen.AdminDashboard, sessionState.session, repository, adminViewModel, navController)
        }
        composable(Screen.AdminCategories.route) {
            AdminPanel(Screen.AdminCategories, sessionState.session, repository, adminViewModel, navController)
        }
        composable(Screen.AdminUsers.route) {
            AdminPanel(Screen.AdminUsers, sessionState.session, repository, adminViewModel, navController)
        }
        composable(Screen.AdminProfile.route) {
            AdminPanel(Screen.AdminProfile, sessionState.session, repository, adminViewModel, navController)
        }
        composable(Screen.AdminCategoryForm.route, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("id")?.takeUnless { it == "new" }
            AdminCategoryFormScreen(adminViewModel, id) { navController.popBackStack() }
        }
    }
}

@Composable
private fun UserPanel(current: Screen, session: UserSession?, repository: com.example.duitku.repositori.AuthRepository, dashboardRepository: com.example.duitku.repositori.DashboardRepository, transactionViewModel: TransactionViewModel, budgetViewModel: BudgetViewModel, savingsGoalViewModel: SavingsGoalViewModel, walletViewModel: WalletViewModel, navController: NavHostController) {
    Scaffold(bottomBar = {
        UserBottomBar(current, onNavigate = { route -> navController.navigate(route.route) { launchSingleTop = true } }, onAdd = { navController.navigate(Screen.TransactionForm.create()) })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (current == Screen.Dashboard) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.factory(dashboardRepository))
                DashboardScreen(
                    session = session,
                    viewModel = dashboardViewModel,
                    onSeeBudgets = { navController.navigate(Screen.Budgets.route) { launchSingleTop = true } },
                    onSeeTransactions = { navController.navigate(Screen.Transactions.route) { launchSingleTop = true } },
                    onOpenProfile = { navController.navigate(Screen.Profile.route) { launchSingleTop = true } },
                    modifier = Modifier.weight(1f)
                )
            } else if (current == Screen.Transactions) {
                TransactionScreen(
                    viewModel = transactionViewModel,
                    onEdit = { id -> navController.navigate(Screen.TransactionForm.create(id)) },
                    modifier = Modifier.weight(1f)
                )
            } else if (current == Screen.Budgets) {
                BudgetScreen(
                    viewModel = budgetViewModel,
                    onEdit = { id -> navController.navigate(Screen.BudgetForm.create(id)) },
                    onAdd = { navController.navigate(Screen.BudgetForm.create()) },
                    onGoals = { navController.navigate(Screen.SavingsGoals.route) { launchSingleTop = true } },
                    modifier = Modifier.weight(1f)
                )
            } else if (current == Screen.SavingsGoals) {
                SavingsGoalScreen(
                    viewModel = savingsGoalViewModel,
                    onEdit = { id -> navController.navigate(Screen.SavingsGoalForm.create(id)) },
                    onAdd = { navController.navigate(Screen.SavingsGoalForm.create()) },
                    onBudgets = { navController.navigate(Screen.Budgets.route) { launchSingleTop = true } },
                    modifier = Modifier.weight(1f)
                )
            } else if (current == Screen.Wallets) {
                WalletScreen(
                    viewModel = walletViewModel,
                    onEdit = { id -> navController.navigate(Screen.WalletForm.create(id)) },
                    onAdd = { navController.navigate(Screen.WalletForm.create()) },
                    modifier = Modifier.weight(1f)
                )
            } else PlaceholderScreen(titleResId = R.string.nav_wallets, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun UserBottomBar(current: Screen, onNavigate: (Screen) -> Unit, onAdd: () -> Unit) {
    val routes = listOf(
        Triple(Screen.Dashboard, R.string.nav_dashboard_short, Icons.Rounded.Home),
        Triple(Screen.Transactions, R.string.nav_transactions_short, Icons.Rounded.ReceiptLong),
        Triple(Screen.Budgets, R.string.nav_budgets_short, Icons.Rounded.TrackChanges),
        Triple(Screen.Wallets, R.string.nav_wallets_short, Icons.Rounded.AccountBalanceWallet)
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.dashboard_nav_height))
            .background(DuitKuWhite)
    ) {
        HorizontalDivider(
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter),
            color = DuitKuNavBorder,
            thickness = dimensionResource(R.dimen.ds_hairline)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.dashboard_nav_horizontal_padding),
                    vertical = dimensionResource(R.dimen.dashboard_nav_top_padding)
                ),
            verticalAlignment = androidx.compose.ui.Alignment.Top
        ) {
            UserNavItem(routes[0].first, routes[0].second, routes[0].third, current == routes[0].first, onNavigate, Modifier.weight(1f))
            UserNavItem(routes[1].first, routes[1].second, routes[1].third, current == routes[1].first, onNavigate, Modifier.weight(1f))
            Spacer(Modifier.width(dimensionResource(R.dimen.dashboard_fab_size)))
            UserNavItem(routes[2].first, routes[2].second, routes[2].third, current == routes[2].first || current == Screen.SavingsGoals, onNavigate, Modifier.weight(1f))
            UserNavItem(routes[3].first, routes[3].second, routes[3].third, current == routes[3].first, onNavigate, Modifier.weight(1f))
        }
        Surface(
            onClick = onAdd,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.TopCenter)
                .offset(y = -dimensionResource(R.dimen.dashboard_fab_offset))
                .size(dimensionResource(R.dimen.dashboard_fab_size)),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = DuitKuOrange,
            shadowElevation = dimensionResource(R.dimen.dashboard_fab_elevation),
            border = BorderStroke(dimensionResource(R.dimen.dashboard_fab_border), DuitKuWhite)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(DuitKuOrangeLight, DuitKuOrangeDark))),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.btn_add_content_desc),
                    tint = DuitKuWhite,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                )
            }
        }
    }
}

@Composable
private fun UserNavItem(route: Screen, labelRes: Int, icon: ImageVector, selected: Boolean, onNavigate: (Screen) -> Unit, modifier: Modifier) {
    val tint = if (selected) DuitKuNavy else DuitKuNavInactive
    Column(
        modifier = modifier
            .clickable { onNavigate(route) }
            .padding(top = dimensionResource(R.dimen.padding_extra_small)),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_nav_item_gap))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(labelRes),
            tint = tint,
            modifier = Modifier.size(dimensionResource(R.dimen.ds_nav_icon_size))
        )
        Text(
            stringResource(labelRes),
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
        if (selected) {
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.dashboard_nav_indicator_size))
                    .background(DuitKuOrange, androidx.compose.foundation.shape.CircleShape)
            )
        }
    }
}

@Composable
private fun AdminPanel(current: Screen, session: UserSession?, repository: com.example.duitku.repositori.AuthRepository, viewModel: AdminViewModel, navController: NavHostController) {
    val labels = listOf(
        Triple(Screen.AdminDashboard, R.string.nav_admin_dashboard, Icons.Rounded.BarChart),
        Triple(Screen.AdminCategories, R.string.nav_admin_categories, Icons.Rounded.GridView),
        Triple(Screen.AdminUsers, R.string.nav_admin_users, Icons.Rounded.Group),
        Triple(Screen.AdminProfile, R.string.nav_admin_profile, Icons.Rounded.Shield)
    )
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Scaffold(bottomBar = {
        Column(
            Modifier
                .fillMaxWidth()
                .background(DuitKuWhite)
        ) {
            HorizontalDivider(color = DuitKuNavBorder, thickness = dimensionResource(R.dimen.ds_hairline))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.bottom_nav_height))
                    .padding(horizontal = dimensionResource(R.dimen.dashboard_nav_horizontal_padding), vertical = dimensionResource(R.dimen.dashboard_nav_top_padding)),
                verticalAlignment = androidx.compose.ui.Alignment.Top
            ) {
                labels.forEach { (route, label, icon) ->
                    val selected = current == route
                    val tint = if (selected) DuitKuNavy else DuitKuNavInactive
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate(route.route) { launchSingleTop = true } }
                            .padding(top = dimensionResource(R.dimen.padding_extra_small)),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dashboard_nav_item_gap))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = stringResource(label),
                            tint = tint,
                            modifier = Modifier.size(dimensionResource(R.dimen.ds_nav_icon_size))
                        )
                        Text(
                            stringResource(label),
                            color = tint,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                        if (selected) {
                            Box(
                                Modifier
                                    .size(dimensionResource(R.dimen.dashboard_nav_indicator_size))
                                    .background(DuitKuOrange, androidx.compose.foundation.shape.CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (current) {
                Screen.AdminDashboard -> AdminDashboardScreen(viewModel, session)
                Screen.AdminCategories -> AdminCategoryScreen(viewModel, onAdd = { navController.navigate(Screen.AdminCategoryForm.create()) }, onEdit = { id -> navController.navigate(Screen.AdminCategoryForm.create(id)) })
                Screen.AdminUsers -> AdminUsersScreen(viewModel)
                Screen.AdminProfile -> AdminProfileScreen(
                    session = session,
                    stats = viewModel.uiState.collectAsState().value.stats,
                    onDashboard = { navController.navigate(Screen.AdminDashboard.route) { launchSingleTop = true } },
                    onCategories = { navController.navigate(Screen.AdminCategories.route) { launchSingleTop = true } },
                    onUsers = { navController.navigate(Screen.AdminUsers.route) { launchSingleTop = true } },
                    onLogout = { scope.launch { repository.logout() } }
                )
                else -> Unit
            }
        }
    }
}
