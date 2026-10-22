package com.example.budgetpulse.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.budgetpulse.ui.screens.AddTransactionScreen
import com.example.budgetpulse.ui.screens.AnalyticsScreen
import com.example.budgetpulse.ui.screens.DashboardScreen
import com.example.budgetpulse.ui.screens.EditTransactionScreen
import com.example.budgetpulse.ui.screens.InsightsScreen
import com.example.budgetpulse.ui.screens.LoginScreen
import com.example.budgetpulse.ui.screens.SettingsScreen
import com.example.budgetpulse.ui.screens.SignUpScreen
import com.example.budgetpulse.ui.screens.TransactionsScreen

object Routes {
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val ADD_TRANSACTION = "add_transaction"
    const val EDIT_TRANSACTION = "edit_transaction"
    const val ANALYTICS = "analytics"
    const val INSIGHTS = "insights"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSignUp = { navController.navigate(Routes.SIGN_UP) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onCreateAccount = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                onAddTransaction = { navController.navigate(Routes.ADD_TRANSACTION) },
                onAnalytics = { navController.navigate(Routes.ANALYTICS) },
                onInsights = { navController.navigate(Routes.INSIGHTS) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.TRANSACTIONS) {
            TransactionsScreen(
                onBack = { navController.popBackStack() },
                onAddTransaction = { navController.navigate(Routes.ADD_TRANSACTION) },
                onEditTransaction = { navController.navigate(Routes.EDIT_TRANSACTION) }
            )
        }

        composable(Routes.ADD_TRANSACTION) {
            AddTransactionScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.EDIT_TRANSACTION) {
            EditTransactionScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ANALYTICS) {
            AnalyticsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.INSIGHTS) {
            InsightsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                    }
                }
            )
        }
    }
}
