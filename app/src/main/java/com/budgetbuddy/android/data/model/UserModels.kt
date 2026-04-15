package com.budgetbuddy.android.data.model

import java.math.BigDecimal

data class UserExistsResponse(
    val exists: Boolean,
)

data class ValidateUserDetailsRequest(
    val username: String,
    val salary: BigDecimal,
)

data class ValidateUserDetailsResponse(
    val isValid: Boolean,
)

data class ChangePasswordRequest(
    val username: String,
    val password: String,
)

data class ChangePasswordResponse(
    val changed: Boolean,
)

data class UserDetailsResponse(
    val firstName: String,
    val lastName: String,
    val username: String,
    val salary: BigDecimal,
    val weeklyBudget: BigDecimal,
)

data class MonthlySalaryResponse(
    val salary: BigDecimal,
)

data class UpdateUserRequest(
    val firstName: String,
    val lastName: String,
    val username: String,
    val salary: BigDecimal,
    val weeklyBudget: BigDecimal,
    val currentPassword: String,
    val newPassword: String? = null,
)

data class UpdateUserResponse(
    val updated: Boolean,
)
