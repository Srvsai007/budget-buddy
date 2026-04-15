package com.budgetbuddy.android.session

import android.content.Context

class AppearancePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("budget_buddy_appearance", Context.MODE_PRIVATE)

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
    }
}