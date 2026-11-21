package com.example.budgetpulse

import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import com.example.budgetpulse.domain.usecase.bucketTotals
import com.example.budgetpulse.domain.usecase.spendingByCategory
import com.example.budgetpulse.domain.usecase.totalsForPeriod
import com.example.budgetpulse.domain.usecase.totalsOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TimeZone

/**
 * Tests the money math: balance, daily/weekly/monthly totals,
 * and spending by category. A fixed time zone (UTC) keeps the results the same on every computer.
 *
 * Handy dates: 28 Oct 2026 is a Wednesday. Its week is Mon 26 Oct to Sun 1 Nov.
 */
class BalanceCalculatorTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 12, minute: Int = 0): Long =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZoneId.of("UTC"))
            .toInstant().toEpochMilli()

    private val now = millis(2026, 10, 28)   // Wednesday noon

    private fun income(amount: Double, date: Long) =
        Transaction(title = "Pay", amount = amount, type = TransactionType.INCOME, category = "Salary", date = date)

    private fun expense(amount: Double, date: Long, category: String = "Food") =
        Transaction(title = "Buy", amount = amount, type = TransactionType.EXPENSE, category = category, date = date)

    // ---------- net balance ----------

    @Test
    fun totalsOf_netBalanceIsIncomeMinusExpenses() {
        val totals = totalsOf(
            listOf(income(100.0, now), income(50.0, now), expense(30.0, now), expense(20.0, now))
        )

        assertEquals(150.0, totals.income, 0.001)
        assertEquals(50.0, totals.expenses, 0.001)
        assertEquals(100.0, totals.net, 0.001)
    }

    @Test
    fun totalsOf_canBeNegativeWhenYouSpendMoreThanYouEarn() {
        val totals = totalsOf(listOf(income(10.0, now), expense(35.5, now)))

        assertEquals(-25.5, totals.net, 0.001)
    }

    @Test
    fun totalsOf_emptyListIsAllZero() {
        val totals = totalsOf(emptyList())

        assertEquals(0.0, totals.income, 0.001)
        assertEquals(0.0, totals.expenses, 0.001)
        assertEquals(0.0, totals.net, 0.001)
    }

    // ---------- daily / weekly / monthly ----------

    @Test
    fun daily_countsOnlyTodayAndIncludesTheEdges() {
        val records = listOf(
            expense(10.0, now),                              // today, counted
            expense(1.0, millis(2026, 10, 28, 0, 0)),        // midnight today, counted
            expense(99.0, millis(2026, 10, 27, 23, 59)),     // yesterday, left out
            expense(77.0, millis(2026, 10, 29, 0, 0))        // midnight tomorrow, left out
        )

        val totals = totalsForPeriod(records, "Daily", now, utc)

        assertEquals(11.0, totals.expenses, 0.001)
    }

    @Test
    fun weekly_startsOnMondayAndEndsOnSunday() {
        val records = listOf(
            expense(1.0, millis(2026, 10, 25, 23, 59)),   // Sunday before, left out
            expense(2.0, millis(2026, 10, 26, 0, 0)),     // Monday 00:00, counted
            expense(4.0, millis(2026, 11, 1, 23, 59)),    // Sunday night, counted
            expense(8.0, millis(2026, 11, 2, 0, 0))       // next Monday, left out
        )

        val totals = totalsForPeriod(records, "Weekly", now, utc)

        assertEquals(6.0, totals.expenses, 0.001)
    }

    @Test
    fun weekly_whenTodayIsSunday_stillUsesTheWeekThatStartedOnMonday() {
        val sunday = millis(2026, 11, 1)
        val records = listOf(
            expense(5.0, millis(2026, 10, 26, 9, 0)),     // Monday of that week, counted
            expense(9.0, millis(2026, 10, 25, 9, 0))      // Sunday before, left out
        )

        val totals = totalsForPeriod(records, "Weekly", sunday, utc)

        assertEquals(5.0, totals.expenses, 0.001)
    }

    @Test
    fun monthly_coversTheWholeCalendarMonth() {
        val records = listOf(
            income(1.0, millis(2026, 9, 30, 23, 59)),     // September, left out
            income(2.0, millis(2026, 10, 1, 0, 0)),       // 1 Oct 00:00, counted
            income(4.0, millis(2026, 10, 31, 23, 59)),    // 31 Oct, counted
            income(8.0, millis(2026, 11, 1, 0, 0))        // November, left out
        )

        val totals = totalsForPeriod(records, "Monthly", now, utc)

        assertEquals(6.0, totals.income, 0.001)
    }

    @Test
    fun monthly_februaryEndsOnTheRightDay() {
        val februaryNow = millis(2026, 2, 15)
        val records = listOf(
            expense(3.0, millis(2026, 2, 28, 23, 59)),    // last minute of February, counted
            expense(7.0, millis(2026, 3, 1, 0, 0))        // March, left out
        )

        val totals = totalsForPeriod(records, "Monthly", februaryNow, utc)

        assertEquals(3.0, totals.expenses, 0.001)
    }

    // ---------- spending by category ----------

    @Test
    fun spendingByCategory_groupsSortsAndGivesPercentages() {
        val records = listOf(
            expense(30.0, now, "Food"),
            expense(20.0, now, "Food"),
            expense(30.0, now, "Transport"),
            expense(20.0, now, "Shopping"),
            income(1000.0, now)                            // income must be ignored
        )

        val result = spendingByCategory(records)

        assertEquals(listOf("Food", "Transport", "Shopping"), result.map { it.category })
        assertEquals(listOf(50.0, 30.0, 20.0), result.map { it.amount })
        assertEquals(listOf(50, 30, 20), result.map { it.percent })
    }

    @Test
    fun spendingByCategory_roundsPercentagesDown() {
        val result = spendingByCategory(
            listOf(expense(1.0, now, "A"), expense(1.0, now, "B"), expense(1.0, now, "C"))
        )

        assertTrue(result.all { it.percent == 33 })
    }

    @Test
    fun spendingByCategory_noExpensesGivesAnEmptyList() {
        assertTrue(spendingByCategory(listOf(income(500.0, now))).isEmpty())
        assertTrue(spendingByCategory(emptyList()).isEmpty())
    }

    // ---------- chart bars ----------

    @Test
    fun bucketTotals_monthlyGivesSixBarsOldestFirst() {
        val records = listOf(
            expense(5.0, millis(2026, 8, 10)),             // August, the 4th bar (May..Oct)
            income(100.0, millis(2026, 10, 3)),            // October, the last bar
            expense(40.0, millis(2026, 10, 20))
        )

        val buckets = bucketTotals(records, "Monthly", now, utc)

        assertEquals(6, buckets.size)
        assertEquals(millis(2026, 5, 1, 0), buckets.first().startMillis)
        assertEquals(5.0, buckets[3].expenses, 0.001)
        assertEquals(100.0, buckets.last().income, 0.001)
        assertEquals(40.0, buckets.last().expenses, 0.001)
    }

    @Test
    fun bucketTotals_dailyLastBarIsToday() {
        val records = listOf(
            expense(9.0, now),
            expense(4.0, millis(2026, 10, 23, 8, 0))       // 5 days ago, the first bar
        )

        val buckets = bucketTotals(records, "Daily", now, utc)

        assertEquals(6, buckets.size)
        assertEquals(4.0, buckets.first().expenses, 0.001)
        assertEquals(9.0, buckets.last().expenses, 0.001)
        assertEquals(millis(2026, 10, 28, 0), buckets.last().startMillis)
    }
}
