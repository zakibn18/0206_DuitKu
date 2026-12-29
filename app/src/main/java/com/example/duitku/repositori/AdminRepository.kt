package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.AdminApiService
import com.example.duitku.modeldata.AdminCategoriesData
import com.example.duitku.modeldata.AdminCategory
import com.example.duitku.modeldata.AdminCategoryData
import com.example.duitku.modeldata.AdminCategoryRequest
import com.example.duitku.modeldata.AdminStats
import com.example.duitku.modeldata.AdminUser
import com.example.duitku.modeldata.AdminUserData
import com.example.duitku.modeldata.AdminUserStatusRequest
import com.example.duitku.modeldata.AdminUsersData
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class AdminRepository(private val api: AdminApiService) {
    suspend fun stats(): ApiResult<AdminStats> = request { api.stats().data() }
    suspend fun categories(): ApiResult<List<AdminCategory>> = request { api.categories().data().categories }
    suspend fun saveCategory(id: String?, body: AdminCategoryRequest): ApiResult<AdminCategory> = request {
        (if (id == null) api.createCategory(body) else api.updateCategory(id, body)).data().category
    }
    suspend fun deleteCategory(id: String): ApiResult<Unit> = request { api.deleteCategory(id).success(); Unit }
    suspend fun users(): ApiResult<List<AdminUser>> = request { api.users().data().users }
    suspend fun setUserStatus(id: String, active: Boolean): ApiResult<AdminUser> = request { api.setUserStatus(id, AdminUserStatusRequest(active)).data().user }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: Failure) {
        ApiResult.Error(e.resource, e.serverMessage, e.code)
    } catch (e: CancellationException) {
        throw e
    } catch (_: SocketTimeoutException) {
        ApiResult.Error(R.string.error_timeout)
    } catch (_: IOException) {
        ApiResult.Error(R.string.error_network)
    } catch (_: Exception) {
        ApiResult.Error(R.string.error_unknown)
    }

    private fun <T> Response<ApiResponse<T>>.data(): T {
        val response = body()
        if (isSuccessful && response?.success == true && response.data != null) return response.data
        throw Failure(errorResource(code()), response?.message ?: parseError(), code())
    }

    private fun <T> Response<ApiResponse<T>>.success() {
        val response = body()
        if (isSuccessful && response?.success == true) return
        throw Failure(errorResource(code()), response?.message ?: parseError(), code())
    }

    private fun <T> Response<ApiResponse<T>>.parseError(): String? = try {
        Gson().fromJson(errorBody()?.string(), ApiResponse::class.java)?.message
    } catch (_: Exception) { null }

    private fun errorResource(code: Int) = when (code) {
        400 -> R.string.error_bad_request
        401 -> R.string.error_unauthorized
        403 -> R.string.error_forbidden
        404 -> R.string.error_not_found
        409 -> R.string.admin_category_error_conflict
        in 500..599 -> R.string.error_server
        else -> R.string.error_unknown
    }

    private class Failure(val resource: Int, val serverMessage: String?, val code: Int) : Exception()
}
