package com.example.budgetpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Tablet sidebar. Phones use the bottom navigation inside DashboardScreen.
@Composable
fun SideNavigation(
    onDashboard: () -> Unit,
    onTransactions: () -> Unit,
    onAnalytics: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
    active: String = "Dashboard"
) {
    Column(
        modifier = modifier
            .width(205.dp)
            .fillMaxHeight()
            .background(BudgetColors.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 22.dp)
        ) {
            Text("▥", fontSize = 26.sp, color = BudgetColors.mint)
            Spacer(Modifier.width(10.dp))
            Text(
                "BudgetPulse",
                color = BudgetColors.white,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
        SideMenuEntry("▦", "Dashboard", active == "Dashboard", onDashboard)
        SideMenuEntry("⇄", "Transactions", active == "Transactions", onTransactions)
        SideMenuEntry("◫", "Analytics", active == "Analytics", onAnalytics)
        SideMenuEntry("✦", "Insights", active == "Insights", onInsights)
        SideMenuEntry("⚙", "Settings", active == "Settings", onSettings)
        Spacer(Modifier.weight(1f))
        SideMenuEntry("+", "Add Transaction", false, onAddTransaction)
    }
}

@Composable
private fun SideMenuEntry(
    symbol: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) BudgetColors.elevated else Color.Transparent
    val textColor = if (selected) BudgetColors.mint else BudgetColors.muted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            symbol,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.width(12.dp))
        Text(title, color = textColor, fontSize = 13.sp)
    }
}
