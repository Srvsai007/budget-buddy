package com.budgetbuddy.android.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val username: String,
    val firstName: String,
    val lastName: String,
    val passwordHash: String,
    val monthlySalary: BigDecimal,
    val weeklyBudget: BigDecimal = BigDecimal("3500"),
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val transactionDate: String,
    val paymentMode: String,
    val itemName: String,
    val itemType: String,
    val amount: BigDecimal,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "spending_insights")
data class SpendingInsightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val month: String,
    val year: Int,
    val insights: String,
    val createdAt: Long = System.currentTimeMillis(),
)
