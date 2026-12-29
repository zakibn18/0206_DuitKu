package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class TransactionDto(
    val id: String,
    @SerializedName("wallet_id") val walletId: String,
    @SerializedName("wallet_name") val walletName: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String,
    val type: String,
    val amount: Double,
    @SerializedName("transaction_date") val transactionDate: String,
    val note: String?
)

data class TransactionRequest(
    @SerializedName("wallet_id") val walletId: String,
    @SerializedName("category_id") val categoryId: String,
    val type: String,
    val amount: Double,
    @SerializedName("transaction_date") val transactionDate: String,
    val note: String?
)

data class TransactionListData(val transactions: List<TransactionDto>)
data class TransactionSingleData(val transaction: TransactionDto)
data class WalletOption(@SerializedName("id") val id: String, val name: String, val type: String)
data class WalletOptionsData(val wallets: List<WalletOption>)
data class CategoryOption(
    val id: String,
    val name: String,
    val type: String,
    @SerializedName("is_default") val isDefault: Boolean = false,
    val icon: String = "category",
    val color: String = "#546E7A"
)
data class CategoryOptionsData(val categories: List<CategoryOption>)
data class TransactionFormOptions(val wallets: List<WalletOption>, val categories: List<CategoryOption>)
data class CategoryRequest(val name: String, val type: String)
data class CategorySingleData(val category: CategoryOption)
