package com.budgetbuddy.android.domain.service

import com.budgetbuddy.android.data.local.dao.UserDao
import com.budgetbuddy.android.data.local.db.UserEntity
import com.budgetbuddy.android.util.PasswordUtil
import java.math.BigDecimal

class AuthService(private val userDao: UserDao) {
    suspend fun login(username: String, password: String): Result<Pair<String, String>> {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                Result.failure(IllegalArgumentException("Invalid username or password"))
            } else if (PasswordUtil.verifyPassword(password, user.passwordHash)) {
                Result.success(Pair(user.firstName, user.lastName))
            } else {
                Result.failure(IllegalArgumentException("Invalid username or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(firstName: String, lastName: String, username: String, password: String, salary: BigDecimal): Result<Unit> {
        return try {
            if (userDao.userExists(username)) {
                Result.failure(IllegalArgumentException("Username already exists"))
            } else {
                val passwordHash = PasswordUtil.hashPassword(password)
                val user = UserEntity(
                    username = username,
                    firstName = firstName,
                    lastName = lastName,
                    passwordHash = passwordHash,
                    monthlySalary = salary,
                )
                userDao.insertUser(user)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(username: String, newPassword: String): Result<Unit> {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                Result.failure(IllegalArgumentException("User not found"))
            } else {
                val passwordHash = PasswordUtil.hashPassword(newPassword)
                userDao.updateUser(user.copy(passwordHash = passwordHash))
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun validateDetails(username: String, salary: BigDecimal): Result<Boolean> {
        return try {
            val user = userDao.getUserByUsername(username)
            val isValid = user != null && user.monthlySalary == salary
            Result.success(isValid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun userExists(username: String): Result<Boolean> {
        return try {
            val exists = userDao.userExists(username)
            Result.success(exists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserDetails(username: String): Result<UserEntity> {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                Result.failure(IllegalArgumentException("User not found"))
            } else {
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(username: String, firstName: String, lastName: String, salary: BigDecimal, weeklyBudget: BigDecimal, currentPassword: String, newPassword: String?): Result<Unit> {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                Result.failure(IllegalArgumentException("User not found"))
            } else if (!PasswordUtil.verifyPassword(currentPassword, user.passwordHash)) {
                Result.failure(IllegalArgumentException("Current password is incorrect"))
            } else {
                val passwordHash = if (newPassword != null) PasswordUtil.hashPassword(newPassword) else user.passwordHash
                userDao.updateUser(
                    user.copy(
                        firstName = firstName,
                        lastName = lastName,
                        monthlySalary = salary,
                        weeklyBudget = weeklyBudget,
                        passwordHash = passwordHash,
                    )
                )
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMonthlySalary(username: String): Result<BigDecimal> {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                Result.failure(IllegalArgumentException("User not found"))
            } else {
                Result.success(user.monthlySalary)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
