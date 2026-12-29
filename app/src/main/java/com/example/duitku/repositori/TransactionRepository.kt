package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.TransactionApiService
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.TransactionDto
import com.example.duitku.modeldata.TransactionFormOptions
import com.example.duitku.modeldata.TransactionRequest
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TransactionRepository(private val api: TransactionApiService) {
    suspend fun list(month: Int, year: Int): ApiResult<List<TransactionDto>> = request {
        api.transactions(month, year).requireData().transactions
    }

    suspend fun formOptions(): ApiResult<TransactionFormOptions> = request {
        coroutineScope {
            val wallets = async { api.wallets().requireData().wallets }
            val categories = async { api.categories().requireData().categories }
            TransactionFormOptions(wallets.await(), categories.await())
        }
    }

    suspend fun get(id: String): ApiResult<TransactionDto> = request { api.transaction(id).requireData().transaction }
    suspend fun save(id: String?, value: TransactionRequest): ApiResult<TransactionDto> = request {
        (if (id == null) api.create(value) else api.update(id, value)).requireData().transaction
    }

    suspend fun delete(id: String): ApiResult<Unit> = try {
        val response = api.delete(id)
        if (response.isSuccessful && response.body()?.success == true) ApiResult.Success(Unit, response.body()?.message)
        else ApiResult.Error(errorResource(response.code()), response.body()?.message ?: parseError(response.errorBody()?.string()), response.code())
    } catch (e: CancellationException) {
        throw e
    } catch (_: SocketTimeoutException) {
        ApiResult.Error(R.string.error_timeout)
    } catch (_: IOException) {
        ApiResult.Error(R.string.error_network)
    } catch (_: Exception) {
        ApiResult.Error(R.string.error_unknown)
    }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: TransactionFailure) {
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

    private fun <T> Response<ApiResponse<T>>.requireData(): T {
        val body = body()
        if (isSuccessful && body?.success == true && body.data != null) return body.data
        throw TransactionFailure(errorResource(code()), body?.message ?: parseError(errorBody()?.string()), code())
    }

    private fun errorResource(code: Int) = when (code) {
        400 -> R.string.error_bad_request
        401 -> R.string.error_unauthorized
        403 -> R.string.error_forbidden
        404 -> R.string.error_not_found
        409 -> R.string.transaction_error_insufficient_balance
        in 500..599 -> R.string.error_server
        else -> R.string.error_unknown
    }

    private fun parseError(value: String?): String? = try {
        if (value.isNullOrBlank()) null else Gson().fromJson(value, ApiResponse::class.java)?.message
    } catch (_: Exception) { null }

    private class TransactionFailure(val resource: Int, val serverMessage: String?, val code: Int) : Exception()
}
