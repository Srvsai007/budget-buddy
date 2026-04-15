package com.budgetbuddy.android.data.repository

import com.budgetbuddy.android.data.model.ChangePasswordRequest
import com.budgetbuddy.android.data.model.ChangePasswordResponse
import com.budgetbuddy.android.data.model.CreatePaymentRequest
import com.budgetbuddy.android.data.model.CreatePaymentResponse
import com.budgetbuddy.android.data.model.LoginResponse
import com.budgetbuddy.android.data.model.MonthlySalaryResponse
import com.budgetbuddy.android.data.model.PaymentRecordResponse
import com.budgetbuddy.android.data.model.SignupRequest
import com.budgetbuddy.android.data.model.SignupResponse
import com.budgetbuddy.android.data.model.SpendingInsightsResponse
import com.budgetbuddy.android.data.model.UpdatePaymentRequest
import com.budgetbuddy.android.data.model.UpdatePaymentResponse
import com.budgetbuddy.android.data.model.UpdateUserRequest
import com.budgetbuddy.android.data.model.UpdateUserResponse
import com.budgetbuddy.android.data.model.UserDetailsResponse
import com.budgetbuddy.android.data.model.UserExistsResponse
import com.budgetbuddy.android.data.model.ValidateUserDetailsResponse
import com.budgetbuddy.android.domain.service.AuthService
import com.budgetbuddy.android.domain.service.BillService
import com.budgetbuddy.android.domain.service.PaymentService
import com.budgetbuddy.android.domain.service.SpendingInsightService

class AppRepository(
    private val authService: AuthService,
    private val paymentService: PaymentService,
    private val billService: BillService,
    private val insightService: SpendingInsightService,
) {
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return authService.login(username, password).mapCatching { (firstName, lastName) ->
            LoginResponse(firstName = firstName, lastName = lastName)
        }
    }

    suspend fun signup(request: SignupRequest): Result<SignupResponse> {
        return authService.signup(request.firstName, request.lastName, request.username, request.password, request.salary)
            .mapCatching { SignupResponse(created = true) }
    }

    suspend fun userExists(username: String): Result<UserExistsResponse> {
        return authService.userExists(username).mapCatching { exists ->
            UserExistsResponse(exists = exists)
        }
    }

    suspend fun validateDetails(username: String, salary: java.math.BigDecimal): Result<ValidateUserDetailsResponse> {
        return authService.validateDetails(username, salary).mapCatching { isValid ->
            ValidateUserDetailsResponse(isValid = isValid)
        }
    }

    suspend fun changePassword(username: String, newPassword: String): Result<ChangePasswordResponse> {
        return authService.changePassword(username, newPassword).mapCatching {
            ChangePasswordResponse(changed = true)
        }
    }

    suspend fun userDetails(username: String): Result<UserDetailsResponse> {
        return authService.getUserDetails(username).mapCatching { user ->
            UserDetailsResponse(
                firstName = user.firstName,
                lastName = user.lastName,
                username = user.username,
                salary = user.monthlySalary,
                weeklyBudget = user.weeklyBudget,
            )
        }
    }

    suspend fun monthlySalary(username: String): Result<MonthlySalaryResponse> {
        return authService.getMonthlySalary(username).mapCatching { salary ->
            MonthlySalaryResponse(salary = salary)
        }
    }

    suspend fun updateUser(request: UpdateUserRequest): Result<UpdateUserResponse> {
        return authService.updateUser(
            request.username,
            request.firstName,
            request.lastName,
            request.salary,
            request.weeklyBudget,
            request.currentPassword,
            request.newPassword,
        ).mapCatching {
            UpdateUserResponse(updated = true)
        }
    }

    suspend fun recentPayments(username: String): Result<List<PaymentRecordResponse>> {
        return paymentService.getRecentPayments(username).mapCatching { payments ->
            payments.map {
                PaymentRecordResponse(
                    id = it.id,
                    transactionDate = it.transactionDate,
                    paymentMode = it.paymentMode,
                    itemName = it.itemName,
                    itemType = it.itemType,
                    amount = it.amount.toDouble(),
                )
            }
        }
    }

    suspend fun paymentsByMonth(username: String, month: String, year: Int): Result<List<PaymentRecordResponse>> {
        return paymentService.getPaymentsByMonth(username, month, year).mapCatching { payments ->
            payments.map {
                PaymentRecordResponse(
                    id = it.id,
                    transactionDate = it.transactionDate,
                    paymentMode = it.paymentMode,
                    itemName = it.itemName,
                    itemType = it.itemType,
                    amount = it.amount.toDouble(),
                )
            }
        }
    }

    suspend fun createPayment(request: CreatePaymentRequest): Result<CreatePaymentResponse> {
        return paymentService.createPayment(
            request.username,
            request.transactionDate,
            request.paymentMode,
            request.itemName,
            request.itemType,
            request.amount,
        ).mapCatching {
            CreatePaymentResponse(created = true, message = "Payment recorded successfully")
        }
    }

    suspend fun updatePayment(request: UpdatePaymentRequest): Result<UpdatePaymentResponse> {
        return paymentService.updatePayment(
            request.username,
            request.id,
            request.transactionDate,
            request.paymentMode,
            request.itemName,
            request.itemType,
            request.amount,
        ).mapCatching {
            UpdatePaymentResponse(updated = true, message = "Payment updated successfully")
        }
    }

    suspend fun uploadBill(username: String, fileName: String, bytes: ByteArray): Result<CreatePaymentResponse> {
        return billService.processBillFromBytes(bytes, username, fileName).mapCatching { (count, summary) ->
            CreatePaymentResponse(created = true, message = summary)
        }
    }

    suspend fun spendingInsights(username: String, month: String, year: Int): Result<SpendingInsightsResponse> {
        return insightService.generateInsights(username, month, year).mapCatching { insights ->
            SpendingInsightsResponse(
                insights = insights,
                month = month,
                year = year,
                username = username,
            )
        }
    }
}
