package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetButton
import com.example.budgetpulse.ui.components.BudgetCard
import com.example.budgetpulse.ui.components.BudgetChip
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import com.example.budgetpulse.ui.components.BudgetTextField
import com.example.budgetpulse.ui.components.DemoTransaction
import com.example.budgetpulse.ui.components.demoTransactions
import java.util.Locale

@Composable
fun TransactionsScreen(
    onBack: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Int) -> Unit,
    actions: BudgetActions
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }

    val filtered = demoTransactions.filter { transaction ->
        (filter == "All" || transaction.type == filter) &&
            (transaction.title.contains(query, ignoreCase = true) ||
                transaction.category.contains(query, ignoreCase = true))
    }

    BudgetPageScaffold(activePage = "Transactions", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BudgetHeading("Transactions", "View and manage your activity")
                }
                BudgetButton("+ Add", onClick = onAddTransaction)
            }

            BudgetCard {
                BudgetTextField(
                    label = "Search transactions",
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search by name or category"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Income", "Expense").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = filter == option,
                            onClick = { filter = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("MAY ACTIVITY  ·  DEMO DATA", fontSize = 11.sp, color = BudgetColors.muted)
                Text(
                    demoTransactions.size.toString() + " transactions",
                    fontSize = 20.sp,
                    color = BudgetColors.white,
                    fontWeight = FontWeight.Bold
                )
            }

            val groups = filtered.groupBy { it.group }
            if (groups.isEmpty()) {
                BudgetCard {
                    Text("No transactions match your search.", color = BudgetColors.muted)
                }
            } else {
                groups.forEach { (group, records) ->
                    Text(
                        group,
                        color = BudgetColors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    BudgetCard {
                        records.forEachIndexed { index, transaction ->
                            TransactionRow(transaction) {
                                onEditTransaction(transaction.id)
                            }
                            if (index < records.lastIndex) {
                                Box(
                                    Modifier.fillMaxWidth().height(1.dp)
                                        .background(BudgetColors.border)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: DemoTransaction,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val income = transaction.type == "Income"
        val symbol = when (transaction.category) {
            "Food" -> "◉"
            "Housing" -> "⌂"
            "Transport" -> "↗"
            "Shopping" -> "◇"
            else -> if (income) "＋" else "●"
        }
        Box(
            modifier = Modifier.size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (income) Color(0xFF23584D) else Color(0xFF283E39)),
            contentAlignment = Alignment.Center
        ) {
            Text(symbol, color = BudgetColors.mint, fontSize = 21.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                transaction.title,
                color = BudgetColors.white,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(transaction.category + " · " + transaction.date,
                color = BudgetColors.muted, fontSize = 11.sp)
        }
        Text(
            (if (income) "+\$" else "-\$") +
                String.format(Locale.US, "%,.2f", transaction.amount),
            fontSize = 13.sp,
            color = if (income) BudgetColors.mint else BudgetColors.white,
            fontWeight = FontWeight.Bold
        )
    }
}
