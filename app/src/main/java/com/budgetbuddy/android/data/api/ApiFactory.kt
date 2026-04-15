package com.budgetbuddy.android.data.api

import com.budgetbuddy.android.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiFactory {
    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logger)
        .build()

    private fun springRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.SPRING_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private fun pythonRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.PYTHON_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApiService = springRetrofit().create(AuthApiService::class.java)
    val usersApi: UsersApiService = springRetrofit().create(UsersApiService::class.java)
    val paymentsApi: PaymentsApiService = springRetrofit().create(PaymentsApiService::class.java)
    val billUploaderApi: BillUploaderApiService = pythonRetrofit().create(BillUploaderApiService::class.java)
}
