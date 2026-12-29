package com.example.duitku.apiservice

import com.example.duitku.modeldata.AdminCategoriesData
import com.example.duitku.modeldata.AdminCategoryData
import com.example.duitku.modeldata.AdminCategoryRequest
import com.example.duitku.modeldata.AdminStats
import com.example.duitku.modeldata.AdminUserData
import com.example.duitku.modeldata.AdminUserStatusRequest
import com.example.duitku.modeldata.AdminUsersData
import com.example.duitku.modeldata.ApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AdminApiService {
    @GET("admin/stats") suspend fun stats(): Response<ApiResponse<AdminStats>>
    @GET("admin/categories") suspend fun categories(): Response<ApiResponse<AdminCategoriesData>>
    @POST("admin/categories") suspend fun createCategory(@Body body: AdminCategoryRequest): Response<ApiResponse<AdminCategoryData>>
    @PUT("admin/categories/{id}") suspend fun updateCategory(@Path("id") id: String, @Body body: AdminCategoryRequest): Response<ApiResponse<AdminCategoryData>>
    @DELETE("admin/categories/{id}") suspend fun deleteCategory(@Path("id") id: String): Response<ApiResponse<Any>>
    @GET("admin/users") suspend fun users(): Response<ApiResponse<AdminUsersData>>
    @PUT("admin/users/{id}/status") suspend fun setUserStatus(@Path("id") id: String, @Body body: AdminUserStatusRequest): Response<ApiResponse<AdminUserData>>
}
