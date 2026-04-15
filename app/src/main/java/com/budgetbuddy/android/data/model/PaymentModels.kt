package com.budgetbuddy.android.data.model

import java.math.BigDecimal

data class CreatePaymentRequest(
    val username: String,
    val transactionDate: String,
    val paymentMode: String,
    val itemName: String,
    val itemType: String,
    val amount: BigDecimal,
)

data class CreatePaymentResponse(
    val created: Boolean,
    val message: String? = null,
)

data class UpdatePaymentRequest(
    val id: Int,
    val username: String,
    val transactionDate: String,
    val paymentMode: String,
    val itemName: String,
    val itemType: String,
    val amount: BigDecimal,
)

data class UpdatePaymentResponse(
    val updated: Boolean,
    val message: String? = null,
)

data class PaymentRecordResponse(
    val id: Int = 0,
    val transactionDate: String,
    val paymentMode: String,
    val itemName: String,
    val itemType: String,
    val amount: Double,
)
