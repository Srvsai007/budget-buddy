package com.budgetbuddy.android.domain.service

import com.budgetbuddy.android.data.local.dao.PaymentDao
import com.budgetbuddy.android.data.local.db.PaymentEntity
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale

class PaymentService(private val paymentDao: PaymentDao) {
    suspend fun createPayment(
        username: String,
        transactionDate: String,
        paymentMode: String,
        itemName: String,
        itemType: String,
        amount: BigDecimal,
    ): Result<Unit> {
        return try {
            val payment = PaymentEntity(
                username = username,
                transactionDate = transactionDate,
                paymentMode = paymentMode,
                itemName = itemName,
                itemType = itemType,
                amount = amount,
            )
            paymentDao.insertPayment(payment)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPaymentsByMonth(username: String, month: String, year: Int): Result<List<PaymentEntity>> {
        return try {
            val monthNumber = monthNameToNumber(month)
            val allPayments = paymentDao.getPaymentsByUsername(username)
            
            val filteredPayments = allPayments.filter { payment ->
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
                    val date = sdf.parse(payment.transactionDate)
                    if (date != null) {
                        val cal = java.util.Calendar.getInstance()
                        cal.time = date
                        cal.get(java.util.Calendar.MONTH) + 1 == monthNumber && 
                        cal.get(java.util.Calendar.YEAR) == year
                    } else {
                        false
                    }
                } catch (e: Exception) {
                    false
                }
            }
            
            Result.success(filteredPayments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecentPayments(username: String): Result<List<PaymentEntity>> {
        return try {
            val payments = paymentDao.getRecentPayments(username)
            Result.success(payments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllPayments(username: String): Result<List<PaymentEntity>> {
        return try {
            val payments = paymentDao.getAllPayments(username)
            Result.success(payments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePayment(
        username: String,
        paymentId: Int,
        transactionDate: String,
        paymentMode: String,
        itemName: String,
        itemType: String,
        amount: BigDecimal,
    ): Result<Unit> {
        return try {
            val existing = paymentDao.getPaymentById(paymentId)
                ?: return Result.failure(IllegalArgumentException("Payment not found"))

            if (existing.username != username) {
                return Result.failure(IllegalArgumentException("Unauthorized payment update"))
            }

            paymentDao.updatePayment(
                existing.copy(
                    transactionDate = transactionDate,
                    paymentMode = paymentMode,
                    itemName = itemName,
                    itemType = itemType,
                    amount = amount,
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun monthNameToNumber(monthName: String): Int {
        return when (monthName.lowercase()) {
            "january" -> 1
            "february" -> 2
            "march" -> 3
            "april" -> 4
            "may" -> 5
            "june" -> 6
            "july" -> 7
            "august" -> 8
            "september" -> 9
            "october" -> 10
            "november" -> 11
            "december" -> 12
            else -> {
                val sdf = SimpleDateFormat("MMMM", Locale.ENGLISH)
                try {
                    val date = sdf.parse(monthName)
                    if (date != null) {
                        val cal = java.util.Calendar.getInstance()
                        cal.time = date
                        cal.get(java.util.Calendar.MONTH) + 1
                    } else 1
                } catch (e: Exception) {
                    1
                }
            }
        }
    }
}
