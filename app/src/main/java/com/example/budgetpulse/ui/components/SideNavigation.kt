package com.example.budgetpulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SideNavigation(
    onDashboard: () -> Unit,
    onTransactions: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit,
    onAddTransaction: () -> Unit
) {
    Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("BudgetPulse")
        Button(onClick = onDashboard) { Text("Dashboard") }
        Button(onClick = onTransactions) { Text("Transactions") }
        Button(onClick = onAnalytics) { Text("Analytics") }
        Button(onClick = onInsights) { Text("Insights") }
        Button(onClick = onSettings) { Text("Settings") }
        Button(onClick = onAddTransaction) { Text("+ Add Transaction") }
    }
}
