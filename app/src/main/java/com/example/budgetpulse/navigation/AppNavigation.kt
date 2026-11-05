package com.example.budgetpulse.navigation

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.budgetpulse.BudgetPulseApp
import com.example.budgetpulse.data.auth.AuthState
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.screens.AddTransactionScreen
import com.example.budgetpulse.ui.screens.AnalyticsScreen
import com.example.budgetpulse.ui.screens.AuthViewModel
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

/**
 * Picks the first screen from the saved login state:
 * logged in -> Dashboard, logged out -> Login (Part 2c).
 */
@Composable
fun AppNavigation() {
    val authModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)

    // Decided once, then kept (also after rotating the phone).
    var startRoute by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (startRoute == null) {
            startRoute = if (authModel.isLoggedIn()) Routes.DASHBOARD else Routes.LOGIN
            Log.d("AppNavigation", "Start screen: $startRoute")
        }
    }

    val start = startRoute
    if (start == null) {
        // Shown for a moment while we read the saved login state.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.semantics { contentDescription = "Loading" }
            )
        }
    } else {
        AppNavGraph(startDestination = start, authModel = authModel)
    }
}

@Composable
private fun AppNavGraph(
    startDestination: String,
    authModel: AuthViewModel
) {
    val navController = rememberNavController()
    val application = LocalContext.current.applicationContext as BudgetPulseApp
    val authState by authModel.state.collectAsStateWithLifecycle()
    val account by application.container.authStore.authState.collectAsStateWithLifecycle(
        initialValue = AuthState()
    )
    // Separate Room data for every account. A signed-out session uses an empty database.
    val accountEmail = if (account.loggedIn) account.email else "signed-out"
    val repository = remember(application, accountEmail) {
        application.container.transactionRepositoryFor(accountEmail)
    }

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

    // After a good login or sign up: go to the Dashboard and remove Login from "Back".
    fun goToDashboard() {
        navController.navigate(Routes.DASHBOARD) {
            popUpTo(Routes.LOGIN) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { email, password ->
                    authModel.login(email, password) { goToDashboard() }
                },
                onSignUp = {
                    authModel.clearError()
                    navController.navigate(Routes.SIGN_UP)
                },
                busy = authState.busy,
                error = authState.error
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onCreateAccount = { name, email, password ->
                    authModel.register(name, email, password) { goToDashboard() }
                },
                onBackToLogin = {
                    authModel.clearError()
                    navController.popBackStack()
                },
                busy = authState.busy,
                error = authState.error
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
                    // Forget the login first, then clear the whole back stack.
                    authModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
