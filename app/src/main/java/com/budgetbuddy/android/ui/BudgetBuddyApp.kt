package com.budgetbuddy.android.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.budgetbuddy.android.data.local.db.BudgetBuddyDatabase
import com.budgetbuddy.android.data.repository.AppRepository
import com.budgetbuddy.android.domain.service.AuthService
import com.budgetbuddy.android.domain.service.BillService
import com.budgetbuddy.android.domain.service.PaymentService
import com.budgetbuddy.android.domain.service.SpendingInsightService
import com.budgetbuddy.android.session.SessionManager
import com.budgetbuddy.android.ui.navigation.Routes
import com.budgetbuddy.android.ui.screens.DashboardScreen
import com.budgetbuddy.android.ui.screens.ForgotPasswordScreen
import com.budgetbuddy.android.ui.screens.LoginScreen
import com.budgetbuddy.android.ui.screens.SignupScreen
import com.budgetbuddy.android.ui.screens.UploadBillScreen
import com.budgetbuddy.android.ui.screens.UserDetailsScreen
import androidx.compose.material3.Text

@Composable
fun BudgetBuddyApp(
    appContext: Context,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val navController = rememberNavController()
    val sessionManager = remember { SessionManager(appContext) }

    val repositoryResult = remember {
        runCatching {
            val database = BudgetBuddyDatabase.getInstance(appContext)
            val authService = AuthService(database.userDao())
            val paymentService = PaymentService(database.paymentDao())
            val billService = BillService(appContext, database.paymentDao())
            val insightService = SpendingInsightService(database.paymentDao(), database.spendingInsightDao())
            AppRepository(authService, paymentService, billService, insightService)
        }
    }

    val repository = repositoryResult.getOrElse {
        Text("App initialization failed. Please reinstall the app.")
        return
    }

    val startDestination = if (sessionManager.isLoggedIn()) Routes.DASHBOARD else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                repository = repository,
                sessionManager = sessionManager,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateSignup = { navController.navigate(Routes.SIGNUP) },
                onNavigateForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                repository = repository,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBackToLogin = { navController.popBackStack() },
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                repository = repository,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBackToLogin = { navController.popBackStack() },
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                repository = repository,
                sessionManager = sessionManager,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onLogout = {
                    sessionManager.clearSession()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                    }
                },
                onOpenUploadBill = { navController.navigate(Routes.UPLOAD_BILL) },
                onOpenUserDetails = { navController.navigate(Routes.USER_DETAILS) },
            )
        }

        composable(Routes.UPLOAD_BILL) {
            UploadBillScreen(
                repository = repository,
                sessionManager = sessionManager,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.USER_DETAILS) {
            UserDetailsScreen(
                repository = repository,
                sessionManager = sessionManager,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
