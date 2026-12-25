package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.DashboardSummary
import com.example.duitku.apiservice.DashboardApiService
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException

class DashboardRepository(private val api: DashboardApiService) {
    suspend fun load(month: Int, year: Int): ApiResult<DashboardSummary> = try {
        coroutineScope {
            val wallets = async { api.wallets() }
            val transactions = async { api.transactions(month, year) }
            val budgets = async { api.budgets(month, year) }
            val walletData = wallets.await().dataOrThrow()
            val transactionData = transactions.await().dataOrThrow()
            val budgetData = budgets.await().dataOrThrow()
            ApiResult.Success(DashboardSummary(
                walletData.totalBalance,
                walletData.wallets.size,
                transactionData.transactions.filter { it.type == "income" }.sumOf { it.amount },
                transactionData.transactions.filter { it.type == "expense" }.sumOf { it.amount },
                budgetData.budgets,
                transactionData.transactions.take(3)
            ))
        }
    } catch (e: DashboardFailure) {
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

    private fun <T> Response<ApiResponse<T>>.dataOrThrow(): T {
        val body = body()
        if (isSuccessful && body?.success == true && body.data != null) return body.data
        val code = code()
        val resource = when (code) {
            400 -> R.string.error_bad_request
            401 -> R.string.error_unauthorized
            403 -> R.string.error_forbidden
            404 -> R.string.error_not_found
            409 -> R.string.error_conflict
            in 500..599 -> R.string.error_server
            else -> R.string.error_unknown
        }
        val serverMessage = body?.message ?: Gson().fromJson(errorBody()?.string(), ApiResponse::class.java)?.message
        throw DashboardFailure(resource, serverMessage, code)
    }

    private class DashboardFailure(val resource: Int, override val message: String?, val code: Int) : Exception()
}
