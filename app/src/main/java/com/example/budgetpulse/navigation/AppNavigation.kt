package com.example.budgetpulse.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.budgetpulse.BudgetPulseApp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.budgetpulse.ui.components.BudgetActions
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
    const val EDIT_TRANSACTION = "edit_transaction/{id}"
    const val ANALYTICS = "analytics"
    const val INSIGHTS = "insights"
    const val SETTINGS = "settings"

    fun editTransaction(id: Long): String = "edit_transaction/" + id
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val application = LocalContext.current.applicationContext as BudgetPulseApp
    val repository = remember(application) { application.container.transactionRepository }

    // Shared tab actions for the phone bottom navigation and tablet sidebar.
    fun openTab(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(Routes.DASHBOARD) { saveState = true }
            restoreState = true
        }
    }

    val actions = BudgetActions(
        dashboard = { openTab(Routes.DASHBOARD) },
        transactions = { openTab(Routes.TRANSACTIONS) },
        analytics = { openTab(Routes.ANALYTICS) },
        insights = { openTab(Routes.INSIGHTS) },
        settings = { openTab(Routes.SETTINGS) },
        add = { navController.navigate(Routes.ADD_TRANSACTION) }
    )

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
                onTransactions = actions.transactions,
                onAddTransaction = actions.add,
                onAnalytics = actions.analytics,
                onInsights = actions.insights,
                onSettings = actions.settings,
                repository = repository
            )
        }

        composable(Routes.TRANSACTIONS) {
            TransactionsScreen(
                onBack = actions.dashboard,
                onAddTransaction = actions.add,
                onEditTransaction = { id ->
                    navController.navigate(Routes.editTransaction(id))
                },
                actions = actions,
                repository = repository
            )
        }

        composable(Routes.ADD_TRANSACTION) {
            AddTransactionScreen(
                onBack = { navController.popBackStack() },
                actions = actions,
                repository = repository
            )
        }

        composable(
            route = Routes.EDIT_TRANSACTION,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            EditTransactionScreen(
                transactionId = id,
                onBack = { navController.popBackStack() },
                actions = actions,
                repository = repository
            )
        }

        composable(Routes.ANALYTICS) {
            AnalyticsScreen(onBack = actions.dashboard, actions = actions, repository = repository)
        }

        composable(Routes.INSIGHTS) {
            InsightsScreen(onBack = actions.dashboard, actions = actions)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = actions.dashboard,
                actions = actions,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
