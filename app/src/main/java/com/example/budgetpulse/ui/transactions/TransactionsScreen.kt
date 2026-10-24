package com.example.budgetpulse.ui.transactions

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.PlaceholderScreen

@Composable
fun TransactionsScreen(
    onAddClick: () -> Unit,
    onTransactionClick: (Long) -> Unit
) {
    PlaceholderScreen(title = "Transaction History") {
        Button(onClick = onAddClick) { Text("Add transaction") }
        Button(onClick = { onTransactionClick(1L) }) { Text("Edit transaction #1") }
    }
}
