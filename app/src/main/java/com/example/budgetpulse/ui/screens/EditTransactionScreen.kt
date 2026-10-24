package com.example.budgetpulse.ui.screens

import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.TransactionForm
import com.example.budgetpulse.ui.components.demoTransactions

@Composable
fun EditTransactionScreen(
    transactionId: Int,
    onBack: () -> Unit,
    actions: BudgetActions
) {
    val sample = demoTransactions.find { it.id == transactionId }
    TransactionForm(
        heading = "Edit transaction",
        initial = sample,
        onBack = onBack,
        actions = actions
    )
}
