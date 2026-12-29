package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class SavingsGoalDto(
    val id: String,
    val name: String,
    @SerializedName("target_amount") val targetAmount: Double,
    @SerializedName("current_amount") val currentAmount: Double,
    val remaining: Double,
    val percentage: Double,
    val deadline: String
)

data class SavingsGoalListData(@SerializedName("savings_goals") val savingsGoals: List<SavingsGoalDto>)
data class SavingsGoalSingleData(@SerializedName("savings_goal") val savingsGoal: SavingsGoalDto)
data class SavingsGoalRequest(
    val name: String,
    @SerializedName("target_amount") val targetAmount: Double,
    @SerializedName("current_amount") val currentAmount: Double,
    val deadline: String
)
data class SavingsDepositRequest(val amount: Double)
