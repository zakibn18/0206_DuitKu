package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class AdminStats(
    @SerializedName("total_users") val totalUsers: Int,
    @SerializedName("active_users") val activeUsers: Int,
    @SerializedName("inactive_users") val inactiveUsers: Int,
    @SerializedName("total_default_categories") val totalDefaultCategories: Int
)
data class AdminStatsData(val stats: AdminStats? = null)
data class AdminStatsEnvelope(val success: Boolean, val data: AdminStats)
data class AdminCategory(
    val id: String,
    val name: String,
    val type: String,
    val icon: String?,
    val color: String?
)
data class AdminCategoriesData(val categories: List<AdminCategory>)
data class AdminCategoryData(val category: AdminCategory)
data class AdminCategoryRequest(val name: String, val type: String)
data class AdminUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean
)
data class AdminUsersData(val users: List<AdminUser>)
data class AdminUserData(val user: AdminUser)
data class AdminUserStatusRequest(@SerializedName("is_active") val isActive: Boolean)
