package com.example.budgetpulse.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionForm(
    heading: String,
    onBack: () -> Unit,
    actions: BudgetActions,
    initial: DemoTransaction? = null
) {
    var transactionType by rememberSaveable { mutableStateOf(initial?.type ?: "Expense") }
    var amount by rememberSaveable { mutableStateOf(initial?.amount?.toString() ?: "") }
    var title by rememberSaveable { mutableStateOf(initial?.title ?: "") }
    var category by rememberSaveable { mutableStateOf(initial?.category ?: "Food") }
    var date by rememberSaveable {
        mutableStateOf(initial?.date ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var note by rememberSaveable { mutableStateOf(initial?.note ?: "") }
    var feedback by rememberSaveable { mutableStateOf("") }

    BudgetPageScaffold(
        activePage = "Transactions",
        actions = actions,
        showPhoneTabs = false
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            TextButton(onClick = onBack) {
                Text("←  Back to transactions", color = BudgetColors.mint)
            }
            Text("NEW ENTRY / DEMO FORM", color = BudgetColors.mint,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            BudgetHeading(
                heading,
                if (initial == null) "Record your income or expense" else "Update the selected transaction"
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
                text = if (initial == null) "Save transaction" else "Save changes",
                onClick = {
                    val valid = amount.toDoubleOrNull()?.let { it > 0.0 } == true &&
                        title.isNotBlank() &&
                        runCatching {
                            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(date)
                        }.getOrNull() != null
                    feedback = if (!valid) {
                        "Enter a description, positive amount, and a date in YYYY-MM-DD format."
                    } else {
                        "Preview only — connect Room to save this transaction."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (initial != null) {
                TextButton(onClick = {
                    feedback = "Preview only — connect Room before deleting records."
                }) {
                    Text("Delete transaction", color = BudgetColors.red)
                }
            }
            if (feedback.isNotEmpty()) {
                Text(feedback, color = BudgetColors.mint, fontSize = 13.sp)
            }
            Text(
                "This form is UI-only for now. Nothing is saved or deleted.",
                color = BudgetColors.muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
