package com.budgetbuddy.android.session

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("budget_buddy_session", Context.MODE_PRIVATE)

    fun saveSession(username: String, firstName: String, lastName: String) {
        prefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME, lastName)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = !prefs.getString(KEY_USERNAME, null).isNullOrBlank()

    fun username(): String = prefs.getString(KEY_USERNAME, "") ?: ""

    fun fullName(): String {
        val first = prefs.getString(KEY_FIRST_NAME, "") ?: ""
        val last = prefs.getString(KEY_LAST_NAME, "") ?: ""
        return listOf(first, last).filter { it.isNotBlank() }.joinToString(" ").ifBlank { username() }
    }

    companion object {
        private const val KEY_USERNAME = "username"
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
    }
}
