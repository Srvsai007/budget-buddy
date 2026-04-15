package com.budgetbuddy.android.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.budgetbuddy.android.data.local.db.PaymentEntity
import com.budgetbuddy.android.data.local.db.SpendingInsightEntity
import com.budgetbuddy.android.data.local.db.UserEntity

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
    suspend fun userExists(username: String): Boolean

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface PaymentDao {
    @Insert
    suspend fun insertPayment(payment: PaymentEntity)

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    suspend fun getPaymentById(id: Int): PaymentEntity?

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Query("SELECT * FROM payments WHERE username = :username ORDER BY transactionDate DESC")
    suspend fun getPaymentsByUsername(username: String): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE username = :username ORDER BY transactionDate DESC LIMIT 20")
    suspend fun getRecentPayments(username: String): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE username = :username ORDER BY transactionDate DESC")
    suspend fun getAllPayments(username: String): List<PaymentEntity>
}

@Dao
interface SpendingInsightDao {
    @Insert
    suspend fun insertInsight(insight: SpendingInsightEntity)

    @Query("SELECT * FROM spending_insights WHERE username = :username AND month = :month AND year = :year LIMIT 1")
    suspend fun getInsightByMonthYear(username: String, month: String, year: Int): SpendingInsightEntity?

    @Query("SELECT * FROM spending_insights WHERE username = :username ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestInsight(username: String): SpendingInsightEntity?
}
