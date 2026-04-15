package com.budgetbuddy.android.data.api

import com.budgetbuddy.android.data.model.CreatePaymentRequest
import com.budgetbuddy.android.data.model.CreatePaymentResponse
import com.budgetbuddy.android.data.model.PaymentRecordResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PaymentsApiService {
    @GET("api/payments/{username}")
    suspend fun paymentsByMonth(
        @Path("username") username: String,
        @Query("month") month: String,
        @Query("year") year: Int,
    ): List<PaymentRecordResponse>

    @GET("api/payments/{username}/recent")
    suspend fun recentPayments(@Path("username") username: String): List<PaymentRecordResponse>

    @POST("api/payments/create")
    suspend fun createPayment(@Body request: CreatePaymentRequest): CreatePaymentResponse
}
