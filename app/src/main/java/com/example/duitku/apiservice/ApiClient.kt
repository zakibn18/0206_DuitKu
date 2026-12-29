package com.example.duitku.apiservice

import com.example.duitku.BuildConfig
import com.example.duitku.repositori.TokenStorage
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(
    tokenStorage: TokenStorage,
    baseUrl: String = BuildConfig.BASE_URL
) {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // Separate client without AuthInterceptor/TokenAuthenticator to avoid recursive 401 refresh.
    private val refreshOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val refreshRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(refreshOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val refreshApiService: AuthApiService =
        refreshRetrofit.create(AuthApiService::class.java)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenStorage))
        .authenticator(TokenAuthenticator(tokenStorage, refreshApiService))
        .addInterceptor(loggingInterceptor)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)
    val dashboardApiService: DashboardApiService = retrofit.create(DashboardApiService::class.java)
    val transactionApiService: TransactionApiService = retrofit.create(TransactionApiService::class.java)
    val budgetApiService: BudgetApiService = retrofit.create(BudgetApiService::class.java)
    val savingsGoalApiService: SavingsGoalApiService = retrofit.create(SavingsGoalApiService::class.java)
    val walletApiService: WalletApiService = retrofit.create(WalletApiService::class.java)
    val adminApiService: AdminApiService = retrofit.create(AdminApiService::class.java)

    companion object {
        private const val TIMEOUT_SECONDS = 30L
    }
}
