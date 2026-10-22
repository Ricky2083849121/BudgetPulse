package com.example.budgetpulse.ui.screens

import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.TransactionForm

@Composable
fun AddTransactionScreen(onBack: () -> Unit) {
    TransactionForm(
        title = "Add Transaction",
        saveButtonText = "Save transaction",
        onSave = onBack,
        onBack = onBack
    )
}
