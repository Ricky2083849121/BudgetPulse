package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.data.repository.TransactionRepository
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import com.example.budgetpulse.ui.components.SideNavigation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private object DashboardPalette {
    val background: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.background
    val card: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.card
    val elevatedCard: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.elevated
    val mint: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.mint
    val primary: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.teal
    val muted: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.muted
    val white: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.white
    val border: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.border
    val negative: Color @Composable get() = com.example.budgetpulse.ui.components.BudgetColors.red
}

private data class BalanceOverview(
    val net: Double,
    val income: Double,
    val expenses: Double
)

private fun money(amount: Double): String =
    (if (amount < 0.0) "-\$" else "\$") +
        String.format(Locale.US, "%,.2f", abs(amount))

/** Calendar-day boundaries use the device's local time zone; the week starts Monday. */
private fun periodBounds(period: String, nowMillis: Long): Pair<Long, Long> {
    val start = Calendar.getInstance().apply {
        timeInMillis = nowMillis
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
    val end = (start.clone() as Calendar).apply {
        when (period) {
            "Daily" -> add(Calendar.DAY_OF_YEAR, 1)
            "Weekly" -> add(Calendar.DAY_OF_YEAR, 7)
            else -> add(Calendar.MONTH, 1)
        }
    }
    return start.timeInMillis to end.timeInMillis
}

private fun overviewFor(
    records: List<Transaction>,
    period: String,
    nowMillis: Long
): BalanceOverview {
    val (start, end) = periodBounds(period, nowMillis)
    val recordsInPeriod = records.filter { it.date >= start && it.date < end }
    val income = recordsInPeriod.filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }
    val expenses = recordsInPeriod.filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
    return BalanceOverview(income - expenses, income, expenses)
}

@Composable
fun DashboardScreen(
    onTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit,
    repository: TransactionRepository
) {
    val transactionFlow = remember(repository) { repository.observeAll() }
    val transactions by transactionFlow.collectAsState(initial = emptyList())

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(DashboardPalette.background)
    ) {
        val tablet = maxWidth >= 700.dp
        if (tablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                SideNavigation(
                    onDashboard = {},
                    onTransactions = onTransactions,
                    onAnalytics = onAnalytics,
                    onInsights = onInsights,
                    onSettings = onSettings,
                    onAddTransaction = onAddTransaction
                )
                DashboardContent(
                    modifier = Modifier.weight(1f),
                    isTablet = true,
                    transactions = transactions,
                    onTransactions = onTransactions,
                    onAddTransaction = onAddTransaction,
                    onInsights = onInsights,
                    onSettings = onSettings
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                DashboardContent(
                    modifier = Modifier.weight(1f),
                    isTablet = false,
                    transactions = transactions,
                    onTransactions = onTransactions,
                    onAddTransaction = onAddTransaction,
                    onInsights = onInsights,
                    onSettings = onSettings
                )
                DashboardBottomNavigation(onTransactions, onAnalytics, onInsights, onSettings)
            }
        }
    }
}

@Composable
private fun DashboardContent(
    modifier: Modifier,
    isTablet: Boolean,
    transactions: List<Transaction>,
    onTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit
) {
    var selectedPeriod by rememberSaveable { mutableStateOf("Monthly") }
    val currentTime = System.currentTimeMillis()
    val overview = overviewFor(transactions, selectedPeriod, currentTime)
    val monthlyNet = overviewFor(transactions, "Monthly", currentTime).net
    val recent = transactions
        .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.id })
        .take(3)

    Column(
        modifier = modifier.fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isTablet) 28.dp else 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        DashboardHeader(onSettings)
        PeriodSelector(selectedPeriod) { selectedPeriod = it }

        if (isTablet) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BalanceCard(overview, selectedPeriod, modifier = Modifier.weight(1.5f))
                MonthlyGoalCard(monthlyNet, modifier = Modifier.weight(1f))
            }
        } else {
            BalanceCard(overview, selectedPeriod)
            MonthlyGoalCard(monthlyNet)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Recent transactions", color = DashboardPalette.white,
                fontSize = 19.sp, fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onTransactions) {
                Text("See all  →", color = DashboardPalette.mint, fontSize = 13.sp)
            }
        }
        RecentTransactionList(recent)
        DailyTipCard(onInsights)
        Box(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DashboardPalette.primary)
                .clickable(onClick = onAddTransaction)
                .padding(15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("+  Add Transaction", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun DashboardHeader(onSettings: () -> Unit) {
    val date = SimpleDateFormat("EEEE, MMM d", Locale.ENGLISH)
        .format(Date()).uppercase(Locale.ENGLISH)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(date, fontSize = 11.sp, color = DashboardPalette.mint,
                letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Welcome back", color = DashboardPalette.white,
                fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Your financial overview · Ledger in USD", color = DashboardPalette.muted, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier.size(43.dp).clip(CircleShape)
                .background(DashboardPalette.elevatedCard)
                .clickable(onClick = onSettings),
            contentAlignment = Alignment.Center
        ) {
            Text("BP", color = DashboardPalette.mint, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PeriodSelector(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
            .background(DashboardPalette.card).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf("Daily", "Weekly", "Monthly").forEach { period ->
            val active = period == selected
            Box(
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) DashboardPalette.primary else Color.Transparent)
                    .clickable { onSelect(period) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(period, color = if (active) Color.White else DashboardPalette.muted,
                    fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun BalanceCard(
    overview: BalanceOverview,
    period: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF08786E), Color(0xFF06594F))))
            .padding(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(period + " net balance", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Text("↗", color = Color.White, fontSize = 24.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(money(overview.net), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 32.sp)
        Spacer(Modifier.height(22.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.25f)))
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("↗ Income", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("+" + money(overview.income), color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Column(Modifier.weight(1f)) {
                Text("↘ Expenses", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("-" + money(overview.expenses), color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun MonthlyGoalCard(monthlyNet: Double, modifier: Modifier = Modifier) {
    val target = com.example.budgetpulse.data.settings.LocalUserSettings.current.monthlyTarget
    val progress = com.example.budgetpulse.domain.model.savingsProgress(monthlyNet, target)
    CardSurface(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(39.dp).clip(RoundedCornerShape(11.dp))
                    .background(DashboardPalette.elevatedCard),
                contentAlignment = Alignment.Center
            ) { Text("◎", color = DashboardPalette.mint, fontSize = 24.sp) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Monthly goal", color = DashboardPalette.white,
                    fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Real net cashflow", color = DashboardPalette.muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(money(monthlyNet),
            fontSize = 28.sp,
            color = if (monthlyNet < 0.0) DashboardPalette.negative else DashboardPalette.white,
            fontWeight = FontWeight.Bold
        )
        Text("Compared with " + money(target) + " USD goal",
            color = DashboardPalette.muted, fontSize = 12.sp)
        Spacer(Modifier.height(13.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(9.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(DashboardPalette.border)
        ) {
            Box(
                Modifier.fillMaxWidth(progress).fillMaxHeight()
                    .clip(RoundedCornerShape(7.dp))
                    .background(DashboardPalette.mint)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text("Monthly net income / saved USD target · " + (progress * 100).toInt() + "%",
            color = DashboardPalette.muted, fontSize = 11.sp)
    }
}

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(DashboardPalette.card).padding(18.dp),
        content = content
    )
}

@Composable
private fun RecentTransactionList(recent: List<Transaction>) {
    CardSurface {
        if (recent.isEmpty()) {
            Text("No transactions yet", color = DashboardPalette.white,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Tap Add Transaction to record your first income or expense.",
                color = DashboardPalette.muted, fontSize = 12.sp)
        } else {
            recent.forEachIndexed { index, transaction ->
                val income = transaction.type == TransactionType.INCOME
                val icon = when (transaction.category) {
                    "Food" -> "◉"
                    "Housing" -> "⌂"
                    "Transport" -> "↗"
                    "Shopping" -> "◇"
                    else -> if (income) "+" else "●"
                }
                val date = SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH)
                    .format(Date(transaction.date))
                DashboardTransaction(
                    icon = icon,
                    title = transaction.title,
                    description = transaction.category + " · " + date,
                    amount = (if (income) "+" else "-") + money(transaction.amount),
                    iconBackground = DashboardPalette.elevatedCard
                )
                if (index < recent.lastIndex) TransactionDivider()
            }
        }
    }
}

@Composable
private fun TransactionDivider() {
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(DashboardPalette.border))
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun DashboardTransaction(
    icon: String, title: String, description: String, amount: String, iconBackground: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 22.sp, color = DashboardPalette.mint) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = DashboardPalette.white, fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(description, color = DashboardPalette.muted, fontSize = 11.sp)
        }
        Text(amount, fontWeight = FontWeight.SemiBold,
            color = if (amount.startsWith("+")) DashboardPalette.mint else DashboardPalette.white,
            fontSize = 14.sp)
    }
}

@Composable
private fun DailyTipCard(onInsights: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(DashboardPalette.elevatedCard)
            .clickable(onClick = onInsights).padding(18.dp)
    ) {
        Text("✦  SMART MONEY TIP", color = DashboardPalette.mint,
            letterSpacing = 1.sp, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Text("Give every dollar a purpose.", color = DashboardPalette.white,
            fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(6.dp))
        Text("Try setting aside savings as soon as you receive your income.",
            color = DashboardPalette.muted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Text("More tips  →", color = DashboardPalette.mint,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DashboardBottomNavigation(
    onTransactions: () -> Unit, onAnalytics: () -> Unit,
    onInsights: () -> Unit, onSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(DashboardPalette.card)
            .padding(top = 10.dp, bottom = 12.dp, start = 5.dp, end = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BottomNavItem("▦", "Home", true, {}, Modifier.weight(1f))
        BottomNavItem("⇄", "History", false, onTransactions, Modifier.weight(1f))
        BottomNavItem("◫", "Analytics", false, onAnalytics, Modifier.weight(1f))
        BottomNavItem("✦", "Insights", false, onInsights, Modifier.weight(1f))
        BottomNavItem("⚙", "Settings", false, onSettings, Modifier.weight(1f))
    }
}

@Composable
private fun BottomNavItem(
    symbol: String, title: String, selected: Boolean,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(symbol, color = if (selected) DashboardPalette.mint else DashboardPalette.muted,
            fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(title, color = if (selected) DashboardPalette.mint else DashboardPalette.muted,
            fontSize = 10.sp, maxLines = 1)
    }
}
