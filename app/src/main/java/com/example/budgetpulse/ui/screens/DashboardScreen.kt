package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(
    onTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Dashboard")
        Button(onClick = onTransactions) { Text("Transactions") }
        Button(onClick = onAddTransaction) { Text("Add Transaction") }
        Button(onClick = onAnalytics) { Text("Analytics") }
        Button(onClick = onInsights) { Text("Insights") }
        Button(onClick = onSettings) { Text("Settings") }
    }
}
