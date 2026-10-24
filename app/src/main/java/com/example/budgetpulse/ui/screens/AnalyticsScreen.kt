package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetCard
import com.example.budgetpulse.ui.components.BudgetChip
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import kotlin.math.max

private data class AnalyticsTotals(val income: String, val expenses: String, val net: String)
private fun analyticsTotals(period: String) = when (period) {
    "Daily" -> AnalyticsTotals("+\$165.00", "-\$62.80", "+\$102.20")
    "Weekly" -> AnalyticsTotals("+\$1,020.00", "-\$207.60", "+\$812.40")
    else -> AnalyticsTotals("+\$3,730.00", "-\$883.20", "+\$2,846.80")
}

@Composable
fun AnalyticsScreen(onBack: () -> Unit, actions: BudgetActions) {
    var period by rememberSaveable { mutableStateOf("Monthly") }
    val totals = analyticsTotals(period)

    BudgetPageScaffold(activePage = "Analytics", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            BudgetHeading("Budget Analytics", "Understand where your money goes")
            Text("DEMO FINANCIAL DATA", color = BudgetColors.mint, fontSize = 11.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Daily", "Weekly", "Monthly").forEach { item ->
                    BudgetChip(
                        text = item,
                        selected = item == period,
                        onClick = { period = item },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            BudgetCard {
                Text("Financial overview", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                SummaryLine("Income", totals.income, BudgetColors.mint)
                SummaryLine("Expenses", totals.expenses, BudgetColors.red)
                Box(
                    Modifier.fillMaxWidth().height(1.dp).background(BudgetColors.border)
                )
                SummaryLine("Net balance", totals.net, BudgetColors.white)
            }

            BudgetCard {
                Text("Income vs Expenses", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Example monthly comparison", color = BudgetColors.muted, fontSize = 12.sp)
                val incomeHeights = listOf(.38f, .48f, .66f, .52f, .82f, 1f)
                val expenseHeights = listOf(.30f, .35f, .26f, .45f, .32f, .40f)
                Row(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    incomeHeights.indices.forEach { index ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Row(
                                modifier = Modifier.height(128.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    Modifier.width(12.dp)
                                        .height((112 * incomeHeights[index]).dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                        .background(BudgetColors.teal)
                                )
                                Box(
                                    Modifier.width(12.dp)
                                        .height((112 * expenseHeights[index]).dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                        .background(Color(0xFF647A78))
                                )
                            }
                            Text(
                                listOf("Dec", "Jan", "Feb", "Mar", "Apr", "May")[index],
                                color = BudgetColors.muted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("● Income", color = BudgetColors.mint, fontSize = 12.sp)
                    Text("● Expenses", color = BudgetColors.muted, fontSize = 12.sp)
                }
            }

            BudgetCard {
                Text("Spending by category", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val values = listOf(52f, 22f, 16f, 10f)
                    val colors = listOf(
                        BudgetColors.mint,
                        Color(0xFF328C86),
                        Color(0xFF537C9E),
                        Color(0xFF8E79A4)
                    )
                    Canvas(modifier = Modifier.size(145.dp)) {
                        var current = -90f
                        values.forEachIndexed { index, pct ->
                            val sweep = pct / 100f * 360f
                            drawArc(
                                color = colors[index],
                                startAngle = current,
                                sweepAngle = sweep - 2f,
                                useCenter = false,
                                style = Stroke(width = 25.dp.toPx(), cap = StrokeCap.Butt)
                            )
                            current += sweep
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        listOf("Housing", "Food", "Shopping", "Transport").forEachIndexed { idx, item ->
                            Text(
                                "● " + item + " " + values[idx].toInt().toString() + "%",
                                color = colors[idx],
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SummaryLine(label: String, amount: String, amountColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = BudgetColors.muted, fontSize = 13.sp)
        Text(amount, color = amountColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
