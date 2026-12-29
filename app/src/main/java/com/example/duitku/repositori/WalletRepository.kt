package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.WalletApiService
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.WalletDto
import com.example.duitku.modeldata.WalletListData
import com.example.duitku.modeldata.WalletRequest
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class WalletRepository(private val api: WalletApiService) {
    suspend fun list(): ApiResult<WalletListData> = request { api.wallets().requireData() }
    suspend fun create(value: WalletRequest): ApiResult<WalletDto> = request { api.create(value).requireData().wallet }
    suspend fun update(id: String, value: WalletRequest): ApiResult<WalletDto> = request { api.update(id, value).requireData().wallet }
    suspend fun delete(id: String): ApiResult<Unit> = request { api.delete(id).requireSuccess(); Unit }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: WalletFailure) {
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

    private fun failure(code: Int, message: String?) = WalletFailure(
        when (code) {
            400 -> R.string.error_bad_request
            401 -> R.string.error_unauthorized
            403 -> R.string.error_forbidden
            404 -> R.string.error_not_found
            409 -> R.string.wallet_error_has_transactions
            in 500..599 -> R.string.error_server
            else -> R.string.error_unknown
        }, message, code
    )

    private class WalletFailure(val resource: Int, override val message: String?, val code: Int) : Exception()
}
