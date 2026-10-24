package com.example.budgetpulse.ui.transactions

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.PlaceholderScreen

/** transactionId == null means "add new". Otherwise "edit this one". */
@Composable
fun TransactionFormScreen(
    transactionId: Long?,
    onBack: () -> Unit
) {
    val title = if (transactionId == null) "Add Transaction" else "Edit Transaction #$transactionId"
    PlaceholderScreen(title = title) {
        Button(onClick = onBack) { Text("Back") }
    }
}
