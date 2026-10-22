package com.example.budgetpulse.ui.screens

import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.TransactionForm

@Composable
fun EditTransactionScreen(onBack: () -> Unit) {
    TransactionForm(
        title = "Edit Transaction",
        saveButtonText = "Save changes",
        onSave = onBack,
        onBack = onBack,
        showDeleteButton = true,
        onDelete = onBack
    )
}
