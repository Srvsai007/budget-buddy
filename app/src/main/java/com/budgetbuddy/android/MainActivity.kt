package com.budgetbuddy.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.budgetbuddy.android.session.AppearancePreferences
import com.budgetbuddy.android.ui.BudgetBuddyApp
import com.budgetbuddy.android.ui.theme.BudgetBuddyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appearancePreferences = AppearancePreferences(applicationContext)
        setContent {
            var darkTheme by mutableStateOf(appearancePreferences.isDarkMode())
            BudgetBuddyTheme(darkTheme = darkTheme) {
                BudgetBuddyApp(
                    appContext = applicationContext,
                    isDarkTheme = darkTheme,
                    onToggleTheme = {
                        darkTheme = !darkTheme
                        appearancePreferences.setDarkMode(darkTheme)
                    },
                )
            }
        }
    }
}
