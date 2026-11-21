package com.example.budgetpulse.ui.screens

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.budgetpulse.data.repository.TransactionRepository
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import com.example.budgetpulse.ui.components.TransactionForm
import kotlinx.coroutines.CancellationException

@Composable
fun EditTransactionScreen(
    transactionId: Long,
    onBack: () -> Unit,
    actions: BudgetActions,
    repository: TransactionRepository
) {
    var record by remember(transactionId) { mutableStateOf<Transaction?>(null) }
    var loading by remember(transactionId) { mutableStateOf(true) }
    var loadError by remember(transactionId) { mutableStateOf(false) }

    LaunchedEffect(transactionId, repository) {
        loading = true
        loadError = false
        try {
            record = repository.getById(transactionId)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            loadError = true
        } finally {
            loading = false
        }
    }

    val currentRecord = record
    if (!loading && currentRecord != null) {
        TransactionForm(
            heading = "Edit transaction",
            initial = currentRecord,
            onBack = onBack,
            actions = actions,
            onSave = { updated ->
                repository.update(updated)
                onBack()
            },
            onDelete = { id ->
                repository.delete(id)
                onBack()
            }
        )
    } else {
        BudgetPageScaffold(
            activePage = "Transactions",
            actions = actions,
            showPhoneTabs = false
        ) {
            TextButton(onClick = onBack) {
                Text("←  Back to transactions", color = BudgetColors.mint)
            }
            BudgetHeading(
                "Edit transaction",
                when {
                    loading -> "Loading saved transaction..."
                    loadError -> "Couldn't load the transaction. Try again."
                    else -> "This transaction no longer exists."
                }
            )
        }
    }
}
