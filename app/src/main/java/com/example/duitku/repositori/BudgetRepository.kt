package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.BudgetApiService
import com.example.duitku.apiservice.TransactionApiService
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.BudgetDto
import com.example.duitku.modeldata.BudgetRequest
import com.example.duitku.modeldata.CategoryOption
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class BudgetRepository(private val api: BudgetApiService, private val transactionApi: TransactionApiService) {
    suspend fun list(month: Int, year: Int): ApiResult<List<BudgetDto>> = request { api.budgets(month, year).requireData().budgets }
    suspend fun expenseCategories(): ApiResult<List<CategoryOption>> = request {
        transactionApi.categories().requireData().categories.filter { it.type == "expense" }
    }
    suspend fun create(value: BudgetRequest): ApiResult<BudgetDto> = request { api.create(value).requireData().budget }
    suspend fun update(id: String, amountLimit: Double): ApiResult<BudgetDto> = request {
        api.update(id, mapOf("amount_limit" to amountLimit)).requireData().budget
    }
    suspend fun delete(id: String): ApiResult<Unit> = request {
        api.delete(id).requireSuccess()
        Unit
    }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: BudgetFailure) {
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

    private fun failure(code: Int, message: String?): BudgetFailure {
        val resource = when (code) {
            400 -> R.string.error_bad_request
            401 -> R.string.error_unauthorized
            403 -> R.string.error_forbidden
            404 -> R.string.error_not_found
            409 -> R.string.error_conflict
            in 500..599 -> R.string.error_server
            else -> R.string.error_unknown
        }
        return BudgetFailure(resource, message, code)
    }

    private class BudgetFailure(val resource: Int, override val message: String?, val code: Int) : Exception()
}
