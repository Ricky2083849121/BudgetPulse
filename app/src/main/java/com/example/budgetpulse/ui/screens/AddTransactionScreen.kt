package com.example.budgetpulse.ui.screens

import androidx.compose.runtime.Composable
import com.example.budgetpulse.data.repository.TransactionRepository
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.TransactionForm

@Composable
fun AddTransactionScreen(
    onBack: () -> Unit,
    actions: BudgetActions,
    repository: TransactionRepository
) {
    TransactionForm(
        heading = "Add transaction",
        onBack = onBack,
        actions = actions,
        onSave = { transaction ->
            repository.add(transaction)
            onBack()
        }
    )
}
