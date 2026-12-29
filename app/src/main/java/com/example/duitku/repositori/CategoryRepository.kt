package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.TransactionApiService
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.CategoryOption
import com.example.duitku.modeldata.CategoryRequest
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class CategoryRepository(private val api: TransactionApiService) {
    suspend fun list(): ApiResult<List<CategoryOption>> = request { api.categories().requireData().categories }
    suspend fun create(value: CategoryRequest): ApiResult<CategoryOption> = request { api.createCategory(value).requireData().category }
    suspend fun update(id: String, value: CategoryRequest): ApiResult<CategoryOption> = request { api.updateCategory(id, value).requireData().category }
    suspend fun delete(id: String): ApiResult<Unit> = request { api.deleteCategory(id).requireSuccess(); Unit }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: CategoryFailure) {
        ApiResult.Error(e.resource, e.message, e.code)
    } catch (e: CancellationException) {
        throw e
    } catch (_: SocketTimeoutException) {
        ApiResult.Error(R.string.error_timeout)
    } catch (_: IOException) {
        ApiResult.Error(R.string.error_network)
    } catch (_: Exception) {
        ApiResult.Error(R.string.error_unknown)
    }

    private fun <T> Response<ApiResponse<T>>.requireData(): T {
        val body = body()
        if (isSuccessful && body?.success == true && body.data != null) return body.data
        throw failure(code(), body?.message ?: parseError())
    }

    private fun <T> Response<ApiResponse<T>>.requireSuccess() {
        val body = body()
        if (isSuccessful && body?.success == true) return
        throw failure(code(), body?.message ?: parseError())
    }

    private fun <T> Response<ApiResponse<T>>.parseError() = try {
        Gson().fromJson(errorBody()?.string(), ApiResponse::class.java)?.message
    } catch (_: Exception) { null }

    private fun failure(code: Int, message: String?) = CategoryFailure(
        when (code) {
            400 -> R.string.error_bad_request
            401 -> R.string.error_unauthorized
            403 -> R.string.category_error_default_locked
            404 -> R.string.error_not_found
            409 -> R.string.category_error_in_use
            in 500..599 -> R.string.error_server
            else -> R.string.error_unknown
        }, message, code
    )

    private class CategoryFailure(val resource: Int, override val message: String?, val code: Int) : Exception()
}
