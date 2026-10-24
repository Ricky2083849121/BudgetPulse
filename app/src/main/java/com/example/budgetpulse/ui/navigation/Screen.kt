package com.example.budgetpulse.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** Every screen has one route (its "address"). */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object Analytics : Screen("analytics")
    data object Insights : Screen("insights")
    data object Settings : Screen("settings")

    /** Add/Edit form. The id is optional: no id = new transaction. */
    data object TransactionForm : Screen("transaction_form?id={id}") {
        const val ARG_ID = "id"
        const val NEW = -1L
        fun createRoute(id: Long = NEW) =
            if (id == NEW) "transaction_form" else "transaction_form?id=$id"
    }
}

/** The 5 tabs shown in the bottom bar (phone) or side rail (tablet). */
data class TopLevelDestination(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopLevelDestination(Screen.Dashboard, "Dashboard", Icons.Filled.Home),
    TopLevelDestination(Screen.Transactions, "History", Icons.Filled.ReceiptLong),
    TopLevelDestination(Screen.Analytics, "Analytics", Icons.Filled.BarChart),
    TopLevelDestination(Screen.Insights, "Insights", Icons.Filled.Lightbulb),
    TopLevelDestination(Screen.Settings, "Settings", Icons.Filled.Settings),
)
