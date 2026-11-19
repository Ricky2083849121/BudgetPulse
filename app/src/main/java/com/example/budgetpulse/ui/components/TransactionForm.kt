package com.example.budgetpulse.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private fun formatTransactionDate(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

private fun parseTransactionDate(input: String): Long? {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(input)) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }.parse(input)?.time
    }.getOrNull()
}

/**
 * This form persists through TransactionRepository callbacks.
 * New transactions use id=0; editing preserves the original Room id.
 */
@Composable
fun TransactionForm(
    heading: String,
    onBack: () -> Unit,
    actions: BudgetActions,
    onSave: suspend (Transaction) -> Unit,
    initial: Transaction? = null,
    onDelete: (suspend (Long) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var transactionType by rememberSaveable(initial?.id) {
        mutableStateOf(if (initial?.type == TransactionType.INCOME) "Income" else "Expense")
    }
    var amount by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.amount?.toString() ?: "")
    }
    var title by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.title ?: "")
    }
    var category by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.category ?: "Food")
    }
    var date by rememberSaveable(initial?.id) {
        mutableStateOf(formatTransactionDate(initial?.date ?: System.currentTimeMillis()))
    }
    var note by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.note ?: "")
    }
    var feedback by rememberSaveable(initial?.id) { mutableStateOf("") }
    var busy by rememberSaveable(initial?.id) { mutableStateOf(false) }

    BudgetPageScaffold(
        activePage = "Transactions",
        actions = actions,
        showPhoneTabs = false
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            TextButton(onClick = onBack, enabled = !busy) {
                Text("←  Back to transactions", color = BudgetColors.mint)
            }
            Text(
                if (initial == null) "NEW ENTRY" else "EDIT ENTRY",
                color = BudgetColors.mint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            BudgetHeading(
                heading,
                if (initial == null) "Record your income or expense"
                else "Update the selected transaction"
            )
            BudgetCard {
                Text("TRANSACTION TYPE", color = BudgetColors.muted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("Expense", "Income").forEach { item ->
                        BudgetChip(
                            text = item,
                            selected = transactionType == item,
                            onClick = { transactionType = item },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                BudgetTextField(
                    label = "Amount (USD)",
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    placeholder = "0.00"
                )
                BudgetTextField(
                    label = "Description",
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "What was this transaction for?"
                )
                Spacer(Modifier.height(4.dp))
                Text("CATEGORY", color = BudgetColors.muted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf("Food", "Transport", "Shopping", "Housing", "Other").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = category == option,
                            onClick = { category = option }
                        )
                    }
                }
                BudgetTextField(
                    label = "Date",
                    value = date,
                    onValueChange = { date = it },
                    placeholder = "YYYY-MM-DD"
                )
                BudgetTextField(
                    label = "Note (optional)",
                    value = note,
                    onValueChange = { note = it },
                    singleLine = false,
                    placeholder = "Add a note"
                )
            }

            BudgetButton(
                text = if (busy) "Saving..." else if (initial == null)
                    "Save transaction" else "Save changes",
                enabled = !busy,
                onClick = {
                    val amountNumber = amount.toDoubleOrNull()
                    val timestamp = parseTransactionDate(date)
                    if (amountNumber == null || !amountNumber.isFinite() ||
                        amountNumber <= 0.0 || title.isBlank() || timestamp == null
                    ) {
                        feedback = "Enter a description, positive amount, and valid date (YYYY-MM-DD)."
                    } else {
                        val transaction = Transaction(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            amount = amountNumber,
                            type = if (transactionType == "Income")
                                TransactionType.INCOME else TransactionType.EXPENSE,
                            category = category,
                            date = timestamp,
                            note = note.trim()
                        )
                        busy = true
                        feedback = ""
                        scope.launch {
                            try {
                                onSave(transaction)
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                feedback = "Couldn't save the transaction. Please try again."
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (initial != null && onDelete != null) {
                TextButton(
                    enabled = !busy,
                    onClick = { confirmDelete = true },
                    modifier = Modifier.testTag("delete_transaction")
                ) {
                    Text("Delete transaction", color = BudgetColors.red)
                }
                // Ask first, so one wrong tap cannot remove a transaction for good.
                if (confirmDelete) {
                    AlertDialog(
                        onDismissRequest = { confirmDelete = false },
                        title = { Text("Delete this transaction?") },
                        text = { Text("\"" + initial.title + "\" will be removed. This can't be undone.") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    confirmDelete = false
                                    busy = true
                                    feedback = ""
                                    scope.launch {
                                        try {
                                            onDelete(initial.id)
                                        } catch (error: CancellationException) {
                                            throw error
                                        } catch (error: Exception) {
                                            feedback = "Couldn't delete the transaction. Please try again."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("confirm_delete")
                            ) {
                                Text("Delete", color = BudgetColors.red)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { confirmDelete = false },
                                modifier = Modifier.testTag("cancel_delete")
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
            if (feedback.isNotEmpty()) {
                Text(feedback, color = BudgetColors.red, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
