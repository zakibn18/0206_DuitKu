package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class BudgetDto(
    val id: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String,
    val month: Int,
    val year: Int,
    @SerializedName("amount_limit") val amountLimit: Double,
    val spent: Double,
    val remaining: Double,
    val percentage: Double,
    val status: String
)

data class BudgetListData(val budgets: List<BudgetDto>)
data class BudgetSingleData(val budget: BudgetDto)
data class BudgetRequest(
    @SerializedName("category_id") val categoryId: String,
    val month: Int,
    val year: Int,
    @SerializedName("amount_limit") val amountLimit: Double
)
