package com.example.duitku.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T? = null
)

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>
    data class Error(
        val messageResId: Int,
        val serverMessage: String? = null,
        val code: Int? = null
    ) : ApiResult<Nothing>
}
