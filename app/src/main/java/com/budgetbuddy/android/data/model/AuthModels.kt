package com.budgetbuddy.android.data.model

import java.math.BigDecimal

data class LoginRequest(
    val username: String,
    val password: String,
)

data class LoginResponse(
    val firstName: String,
    val lastName: String,
)

data class SignupRequest(
    val firstName: String,
    val lastName: String,
    val username: String,
    val password: String,
    val salary: BigDecimal,
)

data class SignupResponse(
    val created: Boolean,
)
