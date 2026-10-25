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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.budgetpulse.data.repository.TransactionRepository
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetCard
import com.example.budgetpulse.ui.components.BudgetChip
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private data class AnalyticsTotals(
    val income: Double,
    val expenses: Double
) {
    val net: Double get() = income - expenses
}

private data class ChartBucket(
    val label: String,
    val income: Double,
    val expenses: Double
)

private val categoryColors: List<Color> @Composable get() = listOf(
    BudgetColors.mint,
    Color(0xFF328C86),
    Color(0xFF537C9E),
    Color(0xFF8E79A4),
    Color(0xFFB59A66)
)

private fun formatAmount(value: Double): String =
    (if (value < 0.0) "-\$" else "\$") +
        String.format(Locale.US, "%,.2f", abs(value))

private fun periodStart(period: String, millis: Long): Calendar =
    Calendar.getInstance().apply {
        timeInMillis = millis
        when (period) {
            "Weekly" -> {
                val daysSinceMonday =
                    (get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
                add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
            }
            "Monthly" -> set(Calendar.DAY_OF_MONTH, 1)
        }
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

private fun advancePeriod(calendar: Calendar, period: String, count: Int) {
    when (period) {
        "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, count)
        "Weekly" -> calendar.add(Calendar.DAY_OF_YEAR, 7 * count)
        else -> calendar.add(Calendar.MONTH, count)
    }
}

/** Dates are stored as epoch milliseconds; filter using local calendar boundaries. */
private fun recordsInPeriod(
    records: List<Transaction>,
    period: String,
    now: Long
): List<Transaction> {
    val start = periodStart(period, now)
    val end = start.clone() as Calendar
    advancePeriod(end, period, 1)
    return records.filter { it.date >= start.timeInMillis && it.date < end.timeInMillis }
}

private fun sumTransactions(records: List<Transaction>): AnalyticsTotals =
    AnalyticsTotals(
        income = records.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
        expenses = records.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    )

/** Six historical buckets including the current day/week/month, not dummy chart heights. */
private fun chartBuckets(records: List<Transaction>, period: String, now: Long): List<ChartBucket> {
    val currentStart = periodStart(period, now)
    val labelFormat = when (period) {
        "Daily" -> SimpleDateFormat("EEE", Locale.US)
        "Weekly" -> SimpleDateFormat("MMM d", Locale.US)
        else -> SimpleDateFormat("MMM", Locale.US)
    }
    return (5 downTo 0).map { periodsAgo ->
        val start = currentStart.clone() as Calendar
        advancePeriod(start, period, -periodsAgo)
        val end = start.clone() as Calendar
        advancePeriod(end, period, 1)
        val bucketRecords = records.filter {
            it.date >= start.timeInMillis && it.date < end.timeInMillis
        }
        val totals = sumTransactions(bucketRecords)
        ChartBucket(
            label = labelFormat.format(Date(start.timeInMillis)),
            income = totals.income,
            expenses = totals.expenses
        )
    }
}

@Composable
fun AnalyticsScreen(
    onBack: () -> Unit,
    actions: BudgetActions,
    repository: TransactionRepository
) {
    var period by rememberSaveable { mutableStateOf("Monthly") }
    val transactionFlow = remember(repository) { repository.observeAll() }
    val transactions by transactionFlow.collectAsState(initial = emptyList())
    val now = System.currentTimeMillis()
    val currentRecords = recordsInPeriod(transactions, period, now)
    val totals = sumTransactions(currentRecords)
    val buckets = chartBuckets(transactions, period, now)
    val spending = currentRecords
        .filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, records) -> records.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }
    val chartColors = categoryColors
    val expenseTotal = spending.sumOf { it.second }

    BudgetPageScaffold(activePage = "Analytics", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            BudgetHeading("Budget Analytics", "Understand where your money goes")
            Text("LIVE TRANSACTION DATA · ROOM", color = BudgetColors.mint, fontSize = 11.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Daily", "Weekly", "Monthly").forEach { option ->
                    BudgetChip(
                        text = option,
                        selected = option == period,
                        onClick = { period = option },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            BudgetCard {
                Text("Financial overview", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                SummaryLine("Income", "+" + formatAmount(totals.income), BudgetColors.mint)
                SummaryLine("Expenses", "-" + formatAmount(totals.expenses), BudgetColors.red)
                Box(
                    Modifier.fillMaxWidth().height(1.dp).background(BudgetColors.border)
                )
                SummaryLine(
                    "Net balance",
                    formatAmount(totals.net),
                    if (totals.net < 0) BudgetColors.red else BudgetColors.white
                )
            }

            BudgetCard {
                Text("Income vs Expenses", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                val comparisonLabel = when (period) {
                    "Daily" -> "Last 6 days (including today)"
                    "Weekly" -> "Last 6 weeks (Monday–Sunday)"
                    else -> "Last 6 months"
                }
                Text(comparisonLabel, color = BudgetColors.muted, fontSize = 12.sp)
                val maxAmount = buckets.maxOfOrNull { maxOf(it.income, it.expenses) } ?: 0.0
                if (maxAmount <= 0.0) {
                    Text(
                        "No income or expenses in this chart range yet.",
                        color = BudgetColors.muted,
                        fontSize = 13.sp
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        buckets.forEach { bucket ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Row(
                                    modifier = Modifier.height(128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    val incomeHeight = if (bucket.income > 0.0)
                                        maxOf(3f, (112.0 * bucket.income / maxAmount).toFloat())
                                    else 0f
                                    val expenseHeight = if (bucket.expenses > 0.0)
                                        maxOf(3f, (112.0 * bucket.expenses / maxAmount).toFloat())
                                    else 0f
                                    Box(
                                        Modifier.width(12.dp)
                                            .height(incomeHeight.dp)
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(BudgetColors.teal)
                                    )
                                    Box(
                                        Modifier.width(12.dp)
                                            .height(expenseHeight.dp)
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(Color(0xFF647A78))
                                    )
                                }
                                Text(bucket.label, color = BudgetColors.muted, fontSize = 10.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Text("● Income", color = BudgetColors.mint, fontSize = 12.sp)
                        Text("● Expenses", color = BudgetColors.muted, fontSize = 12.sp)
                    }
                }
            }

            BudgetCard {
                Text("Spending by category", color = BudgetColors.white,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                if (expenseTotal <= 0.0) {
                    Text("No expenses recorded in this period.",
                        color = BudgetColors.muted, fontSize = 13.sp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Canvas(modifier = Modifier.size(125.dp)) {
                            var startAngle = -90f
                            spending.forEachIndexed { index, pair ->
                                val sweep = (pair.second / expenseTotal * 360.0).toFloat()
                                val arcSweep = (sweep - if (spending.size == 1) 0f else 2f)
                                    .coerceAtLeast(0f)
                                if (arcSweep > 0f) {
                                    drawArc(
                                        color = chartColors[index % chartColors.size],
                                        startAngle = startAngle,
                                        sweepAngle = arcSweep,
                                        useCenter = false,
                                        style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
                                    )
                                }
                                startAngle += sweep
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            spending.forEachIndexed { index, pair ->
                                val percentage = (pair.second / expenseTotal * 100.0).toInt()
                                Text(
                                    "● " + pair.first + " " + percentage + "%",
                                    color = chartColors[index % chartColors.size],
                                    fontSize = 12.sp
                                )
                            }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = BudgetColors.muted, fontSize = 13.sp)
        Text(amount, color = amountColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
