package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class WalletSummaryData(@SerializedName("wallets") val wallets: List<WalletSummaryItem>, @SerializedName("total_balance") val totalBalance: Double)
data class WalletSummaryItem(val id: String)
data class TransactionSummaryData(val transactions: List<TransactionSummaryItem>)
data class TransactionSummaryItem(
    val type: String,
    val amount: Double,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("wallet_name") val walletName: String,
    val note: String?
)
data class BudgetSummaryData(val budgets: List<BudgetSummaryItem>)
data class BudgetSummaryItem(
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("amount_limit") val amountLimit: Double,
    val spent: Double,
    val percentage: Double,
    val status: String
)

data class DashboardSummary(
    val totalBalance: Double,
    val walletCount: Int,
    val income: Double,
    val expense: Double,
    val budgets: List<BudgetSummaryItem>,
    val recentTransactions: List<TransactionSummaryItem>
)
