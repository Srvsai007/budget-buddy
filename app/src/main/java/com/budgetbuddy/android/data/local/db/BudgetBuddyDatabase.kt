package com.budgetbuddy.android.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.budgetbuddy.android.data.local.dao.PaymentDao
import com.budgetbuddy.android.data.local.dao.SpendingInsightDao
import com.budgetbuddy.android.data.local.dao.UserDao

@Database(
    entities = [UserEntity::class, PaymentEntity::class, SpendingInsightEntity::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class BudgetBuddyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun paymentDao(): PaymentDao
    abstract fun spendingInsightDao(): SpendingInsightDao

    companion object {
        @Volatile
        private var instance: BudgetBuddyDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE users ADD COLUMN weeklyBudget TEXT NOT NULL DEFAULT '3500'"
                )
            }
        }

        fun getInstance(context: Context): BudgetBuddyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BudgetBuddyDatabase::class.java,
                    "budgetbuddy.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build().also { instance = it }
            }
        }
    }
}
