package com.budgetbuddy.android.domain.service

import com.budgetbuddy.android.data.local.dao.PaymentDao
import com.budgetbuddy.android.data.local.dao.SpendingInsightDao
import com.budgetbuddy.android.data.local.db.SpendingInsightEntity
import java.text.SimpleDateFormat
import java.util.Locale

class SpendingInsightService(
    private val paymentDao: PaymentDao,
    private val insightDao: SpendingInsightDao,
) {
    suspend fun generateInsights(username: String, month: String, year: Int): Result<List<String>> {
        return try {
            val monthNumber = monthNameToNumber(month)
            val allPayments = paymentDao.getPaymentsByUsername(username)
            
            val payments = allPayments.filter { payment ->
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

            if (payments.isEmpty()) {
                val insights = listOf("No spending data available for this period.")
                return Result.success(insights)
            }

            val insights = mutableListOf<String>()

            val totalSpent = payments.sumOf { it.amount }
            insights.add("Total spent: ₹${totalSpent.toPlainString()}")

            val categorySpending = payments.groupBy { it.itemType }
                .mapValues { (_, items) -> items.sumOf { it.amount } }
                .toList()
                .sortedByDescending { it.second }

            if (categorySpending.isNotEmpty()) {
                val topCategory = categorySpending.first()
                insights.add("Top category: ${topCategory.first} (₹${topCategory.second.toPlainString()})")
            }

            val avgPerTransaction = if (payments.isNotEmpty()) {
                totalSpent / payments.size.toBigDecimal()
            } else {
                java.math.BigDecimal.ZERO
            }
            insights.add("Average per transaction: ₹${avgPerTransaction.toPlainString()}")

            if (categorySpending.size > 1) {
                val insightList = categorySpending.take(3).map { (cat, amt) ->
                    "$cat: ₹${amt.toPlainString()}"
                }
                insights.add("Top spends: ${insightList.joinToString(", ")}")
            }

            // Store insights
            val insightString = insights.joinToString(" | ")
            val entity = SpendingInsightEntity(
                username = username,
                month = month,
                year = year,
                insights = insightString,
            )
            insightDao.insertInsight(entity)

            Result.success(insights)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getInsights(username: String, month: String, year: Int): Result<List<String>> {
        return try {
            val entity = insightDao.getInsightByMonthYear(username, month, year)
            val insights = entity?.insights?.split(" | ") ?: listOf("No insights available")
            Result.success(insights)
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
