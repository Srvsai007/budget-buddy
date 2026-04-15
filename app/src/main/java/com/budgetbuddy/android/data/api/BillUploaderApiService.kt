package com.budgetbuddy.android.data.api

import com.budgetbuddy.android.data.model.BillUploadResponse
import com.budgetbuddy.android.data.model.SpendingInsightsResponse
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface BillUploaderApiService {
    @Multipart
    @POST("upload-bill")
    suspend fun uploadBill(
        @Query("username") username: String,
        @Part file: MultipartBody.Part,
    ): BillUploadResponse

    @GET("spending-insights")
    suspend fun spendingInsights(
        @Query("username") username: String,
        @Query("month") month: String,
        @Query("year") year: Int,
    ): SpendingInsightsResponse
}
