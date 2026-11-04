package com.example.budgetpulse.domain.usecase

import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import java.util.Calendar
import java.util.TimeZone

/*
 * The money math of the app: balance, daily/weekly/monthly totals and
 * spending by category. No Android code here, so it can be unit tested.
 *
 * Periods are the words "Daily", "Weekly" and "Monthly".
 * A week starts on Monday. Dates are milliseconds, and days start at midnight
 * in the given time zone (the phone's own time zone by default).
 */

/** Money in and out. [net] is the balance: income minus expenses. */
data class PeriodTotals(val income: Double, val expenses: Double) {
    val net: Double get() = income - expenses
}

/** One slice of the "spending by category" chart. */
data class CategorySpending(val category: String, val amount: Double, val percent: Int)

/** Totals for one bar of the income vs expenses chart. */
data class BucketTotals(val startMillis: Long, val income: Double, val expenses: Double)

/** Adds up income and expenses. */
fun totalsOf(records: List<Transaction>): PeriodTotals = PeriodTotals(
    income = records.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
    expenses = records.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
)

/** The first moment (midnight) of the day, week or month that contains [nowMillis]. */
fun periodStart(
    period: String,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): Calendar = Calendar.getInstance(timeZone).apply {
    timeInMillis = nowMillis
    when (period) {
        "Weekly" -> {
            val daysSinceMonday = (get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        }
        "Monthly" -> set(Calendar.DAY_OF_MONTH, 1)
    }
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

/** Moves a calendar forward (or back, with a negative count) by whole periods. */
fun advancePeriod(calendar: Calendar, period: String, count: Int) {
    when (period) {
        "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, count)
        "Weekly" -> calendar.add(Calendar.DAY_OF_YEAR, 7 * count)
        else -> calendar.add(Calendar.MONTH, count)
    }
}

/** Start (included) and end (not included) of the current period. */
fun periodBounds(
    period: String,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): Pair<Long, Long> {
    val start = periodStart(period, nowMillis, timeZone)
    val end = start.clone() as Calendar
    advancePeriod(end, period, 1)
    return start.timeInMillis to end.timeInMillis
}

fun transactionsInPeriod(
    records: List<Transaction>,
    period: String,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): List<Transaction> {
    val (start, end) = periodBounds(period, nowMillis, timeZone)
    return records.filter { it.date >= start && it.date < end }
}

fun totalsForPeriod(
    records: List<Transaction>,
    period: String,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): PeriodTotals = totalsOf(transactionsInPeriod(records, period, nowMillis, timeZone))

/**
 * Expenses grouped by category, biggest first, with each share as a whole percent.
 * Income is ignored. Returns an empty list when there is nothing spent.
 */
fun spendingByCategory(records: List<Transaction>): List<CategorySpending> {
    val spending = records
        .filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, items) -> items.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }
    val total = spending.sumOf { it.second }
    if (total <= 0.0) return emptyList()
    return spending.map { (category, amount) ->
        CategorySpending(category, amount, (amount / total * 100.0).toInt())
    }
}

/** Six bars for the chart: the current period and the 5 before it, oldest first. */
fun bucketTotals(
    records: List<Transaction>,
    period: String,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): List<BucketTotals> {
    val currentStart = periodStart(period, nowMillis, timeZone)
    return (5 downTo 0).map { periodsAgo ->
        val start = currentStart.clone() as Calendar
        advancePeriod(start, period, -periodsAgo)
        val end = start.clone() as Calendar
        advancePeriod(end, period, 1)
        val totals = totalsOf(records.filter {
            it.date >= start.timeInMillis && it.date < end.timeInMillis
        })
        BucketTotals(start.timeInMillis, totals.income, totals.expenses)
    }
}
