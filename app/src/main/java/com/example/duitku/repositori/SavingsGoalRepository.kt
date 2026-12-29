package com.example.duitku.repositori

import com.example.duitku.R
import com.example.duitku.apiservice.SavingsGoalApiService
import com.example.duitku.modeldata.ApiResponse
import com.example.duitku.modeldata.ApiResult
import com.example.duitku.modeldata.SavingsDepositRequest
import com.example.duitku.modeldata.SavingsGoalDto
import com.example.duitku.modeldata.SavingsGoalRequest
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class SavingsGoalRepository(private val api: SavingsGoalApiService) {
    suspend fun list(): ApiResult<List<SavingsGoalDto>> = request { api.goals().requireData().savingsGoals }
    suspend fun create(value: SavingsGoalRequest): ApiResult<SavingsGoalDto> = request { api.create(value).requireData().savingsGoal }
    suspend fun update(id: String, value: SavingsGoalRequest): ApiResult<SavingsGoalDto> = request { api.update(id, value).requireData().savingsGoal }
    suspend fun deposit(id: String, amount: Double): ApiResult<SavingsGoalDto> = request { api.deposit(id, SavingsDepositRequest(amount)).requireData().savingsGoal }
    suspend fun delete(id: String): ApiResult<Unit> = request { api.delete(id).requireSuccess(); Unit }

    private suspend fun <T> request(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: GoalFailure) {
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

    private fun failure(code: Int, message: String?) = GoalFailure(
        when (code) {
            400 -> R.string.error_bad_request
            401 -> R.string.error_unauthorized
            403 -> R.string.error_forbidden
            404 -> R.string.error_not_found
            409 -> R.string.error_conflict
            in 500..599 -> R.string.error_server
            else -> R.string.error_unknown
        }, message, code
    )

    private class GoalFailure(val resource: Int, override val message: String?, val code: Int) : Exception()
}
