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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.budgetpulse.ui.components.SideNavigation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object DashboardPalette {
    val background = Color(0xFF0C1414)
    val card = Color(0xFF172222)
    val elevatedCard = Color(0xFF1C2A29)
    val mint = Color(0xFF43D6BC)
    val primary = Color(0xFF159F91)
    val muted = Color(0xFF9BB0AD)
    val white = Color(0xFFF6FAF8)
    val border = Color(0xFF2A3A38)
    val negative = Color(0xFFFFA39F)
}

// These numbers are demo data; Room will replace them after integration.
private data class SampleOverview(
    val netBalance: String,
    val income: String,
    val expenses: String
)

private fun sampleOverview(period: String) = when (period) {
    "Daily" -> SampleOverview("\$102.20", "+\$165.00", "-\$62.80")
    "Weekly" -> SampleOverview("\$812.40", "+\$1,020.00", "-\$207.60")
    else -> SampleOverview("\$2,846.80", "+\$3,730.00", "-\$883.20")
}

@Composable
fun DashboardScreen(
    onTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DashboardPalette.background)
    ) {
        val wideLayout = maxWidth >= 700.dp

        if (wideLayout) {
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
                    onTransactions = onTransactions,
                    onAddTransaction = onAddTransaction,
                    onAnalytics = onAnalytics,
                    onInsights = onInsights,
                    onSettings = onSettings
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                DashboardContent(
                    modifier = Modifier.weight(1f),
                    isTablet = false,
                    onTransactions = onTransactions,
                    onAddTransaction = onAddTransaction,
                    onAnalytics = onAnalytics,
                    onInsights = onInsights,
                    onSettings = onSettings
                )
                DashboardBottomNavigation(
                    onTransactions = onTransactions,
                    onAnalytics = onAnalytics,
                    onInsights = onInsights,
                    onSettings = onSettings
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    modifier: Modifier,
    isTablet: Boolean,
    onTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit
) {
    var selectedPeriod by rememberSaveable { mutableStateOf("Monthly") }
    val overview = sampleOverview(selectedPeriod)

    Column(
        modifier = modifier
            .fillMaxHeight()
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
                BalanceCard(
                    overview = overview,
                    period = selectedPeriod,
                    modifier = Modifier.weight(1.5f)
                )
                SavingsCard(modifier = Modifier.weight(1f))
            }
        } else {
            BalanceCard(overview = overview, period = selectedPeriod)
            SavingsCard()
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Recent transactions",
                color = DashboardPalette.white,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onTransactions) {
                Text("See all  →", color = DashboardPalette.mint, fontSize = 13.sp)
            }
        }
        TransactionList()
        DailyTipCard(onInsights)

        // Visible action to create transactions before Room integration.
        Box(
            modifier = Modifier
                .fillMaxWidth()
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
    val currentDate = SimpleDateFormat("EEEE, MMM d", Locale.ENGLISH)
        .format(Date())
        .uppercase(Locale.ENGLISH)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                currentDate,
                fontSize = 11.sp,
                color = DashboardPalette.mint,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "Good morning, Alex",
                color = DashboardPalette.white,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text("Here's your financial overview", color = DashboardPalette.muted, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(CircleShape)
                .background(DashboardPalette.elevatedCard)
                .clickable(onClick = onSettings),
            contentAlignment = Alignment.Center
        ) {
            Text("AM", color = DashboardPalette.mint, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PeriodSelector(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(DashboardPalette.card)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf("Daily", "Weekly", "Monthly").forEach { option ->
            val active = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) DashboardPalette.primary else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    option,
                    color = if (active) Color.White else DashboardPalette.muted,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(
    overview: SampleOverview,
    period: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1CBBA6), Color(0xFF08786E))
                )
            )
            .padding(22.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "$period net balance",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
            Text("↗", color = Color.White, fontSize = 24.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            overview.netBalance,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        )
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.25f))
        )
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("↗ Income", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(overview.income, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Column(Modifier.weight(1f)) {
                Text("↘ Expenses", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(overview.expenses, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun SavingsCard(modifier: Modifier = Modifier) {
    CardSurface(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(39.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF244A44)),
                contentAlignment = Alignment.Center
            ) {
                Text("◎", color = DashboardPalette.mint, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Monthly goal", color = DashboardPalette.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Savings target", color = DashboardPalette.muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("\$640", fontSize = 28.sp, color = DashboardPalette.white, fontWeight = FontWeight.Bold)
            Text(" / \$1,000", fontSize = 15.sp, color = DashboardPalette.muted, modifier = Modifier.padding(bottom = 3.dp))
        }
        Spacer(Modifier.height(13.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(DashboardPalette.border)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(0.64f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(7.dp))
                    .background(DashboardPalette.mint)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text("64% of your monthly goal", color = DashboardPalette.muted, fontSize = 12.sp)
    }
}

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DashboardPalette.card)
            .padding(18.dp),
        content = content
    )
}

@Composable
private fun TransactionList() {
    CardSurface {
        DashboardTransaction("◉", "Grocery shopping", "Food · Today", "-\$42.80", Color(0xFF265D4A))
        TransactionDivider()
        DashboardTransaction("⌂", "Monthly rent", "Housing · Yesterday", "-\$450.00", Color(0xFF4A3A62))
        TransactionDivider()
        DashboardTransaction("↗", "Salary payment", "Income · May 19", "+\$3,500.00", Color(0xFF205A55))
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
    icon: String,
    title: String,
    description: String,
    amount: String,
    iconBackground: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 22.sp, color = DashboardPalette.mint)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = DashboardPalette.white,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(description, color = DashboardPalette.muted, fontSize = 11.sp)
        }
        Text(
            amount,
            fontWeight = FontWeight.SemiBold,
            color = if (amount.startsWith("+")) DashboardPalette.mint else DashboardPalette.white,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun DailyTipCard(onInsights: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DashboardPalette.elevatedCard)
            .clickable(onClick = onInsights)
            .padding(18.dp)
    ) {
        Text("✦  SMART MONEY TIP", color = DashboardPalette.mint, letterSpacing = 1.sp, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            "Give every dollar a purpose.",
            color = DashboardPalette.white,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Try setting aside savings as soon as you receive your income.",
            color = DashboardPalette.muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(10.dp))
        Text("More tips  →", color = DashboardPalette.mint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DashboardBottomNavigation(
    onTransactions: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DashboardPalette.card)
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
    symbol: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            symbol,
            color = if (selected) DashboardPalette.mint else DashboardPalette.muted,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            title,
            color = if (selected) DashboardPalette.mint else DashboardPalette.muted,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
