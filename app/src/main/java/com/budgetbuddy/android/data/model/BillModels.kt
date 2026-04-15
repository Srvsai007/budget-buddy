package com.budgetbuddy.android.data.model

import com.google.gson.annotations.SerializedName

data class BillDetails(
    @SerializedName("transaction_date") val transactionDate: String?,
    @SerializedName("payment_mode") val paymentMode: String?,
    @SerializedName("item_name") val itemName: String?,
    @SerializedName("item_type") val itemType: String?,
    @SerializedName("amount") val amount: Double?,
)

data class BillUploadResponse(
    val success: Boolean,
    val filename: String,
    val data: BillDetails?,
    val raw_text: String?,
    val error: String?,
)

data class SpendingInsightsResponse(
    val insights: List<String>,
    val month: String,
    val year: Int,
    val username: String,
)
