package com.example.budgetpulse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.budgetpulse.ui.analytics.AnalyticsScreen
import com.example.budgetpulse.ui.auth.LoginScreen
import com.example.budgetpulse.ui.dashboard.DashboardScreen
import com.example.budgetpulse.ui.insights.InsightsScreen
import com.example.budgetpulse.ui.settings.SettingsScreen
import com.example.budgetpulse.ui.transactions.TransactionFormScreen
import com.example.budgetpulse.ui.transactions.TransactionsScreen

@Composable
fun BudgetPulseNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Later: start at Dashboard if the user is already logged in (Part 2c).
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        // Remove Login so "Back" does not return to it.
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onAddClick = { navController.navigate(Screen.TransactionForm.createRoute()) },
                onTransactionClick = { id ->
                    navController.navigate(Screen.TransactionForm.createRoute(id))
                }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionsScreen(
                onAddClick = { navController.navigate(Screen.TransactionForm.createRoute()) },
                onTransactionClick = { id ->
                    navController.navigate(Screen.TransactionForm.createRoute(id))
                }
            )
        }

        composable(Screen.Analytics.route) { AnalyticsScreen() }
        composable(Screen.Insights.route) { InsightsScreen() }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        // Clear everything, so Back cannot return to the app.
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        // This is how we pass data between screens (Part 2b).
        composable(
            route = Screen.TransactionForm.route,
            arguments = listOf(
                navArgument(Screen.TransactionForm.ARG_ID) {
                    type = NavType.LongType
                    defaultValue = Screen.TransactionForm.NEW
                }
            )
        ) { entry ->
            val id = entry.arguments?.getLong(Screen.TransactionForm.ARG_ID)
                ?: Screen.TransactionForm.NEW
            TransactionFormScreen(
                transactionId = id.takeIf { it != Screen.TransactionForm.NEW },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
