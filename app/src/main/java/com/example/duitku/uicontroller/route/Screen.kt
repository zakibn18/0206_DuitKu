package com.example.duitku.uicontroller.route

sealed class Screen(val route: String) {
    // Auth
    data object Login : Screen("login")
    data object Register : Screen("register")

    // User Bottom Nav
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object TransactionForm : Screen("transaction/form/{id}") {
        fun create(id: String? = null) = "transaction/form/${id ?: "new"}"
    }
    data object Budgets : Screen("budgets")
    data object BudgetForm : Screen("budget/form/{id}") {
        fun create(id: String? = null) = "budget/form/${id ?: "new"}"
    }
    data object SavingsGoals : Screen("savings-goals")
    data object SavingsGoalForm : Screen("savings-goals/form/{id}") {
        fun create(id: String? = null) = "savings-goals/form/${id ?: "new"}"
    }
    data object Wallets : Screen("wallets")
    data object Profile : Screen("profile")
    data object Categories : Screen("categories")
    data object CategoryForm : Screen("categories/form/{id}") {
        fun create(id: String? = null) = "categories/form/${id ?: "new"}"
    }
    data object Reports : Screen("reports")
    data object ReportPreview : Screen("reports/preview/{file}") {
        fun create(file: String) = "reports/preview/$file"
    }
    data object WalletForm : Screen("wallets/form/{id}") {
        fun create(id: String? = null) = "wallets/form/${id ?: "new"}"
    }

    // Admin Bottom Nav
    data object AdminDashboard : Screen("admin/dashboard")
    data object AdminCategories : Screen("admin/categories")
    data object AdminCategoryForm : Screen("admin/categories/form/{id}") {
        fun create(id: String? = null) = "admin/categories/form/${id ?: "new"}"
    }
    data object AdminUsers : Screen("admin/users")
    data object AdminProfile : Screen("admin/profile")
}
