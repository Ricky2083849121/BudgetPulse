package com.example.budgetpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object BudgetColors {
    val background: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.background
    val card: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.surface
    val elevated: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
    val teal: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val mint: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.secondary
    val white: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val muted: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    val border: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.outline
    val red: Color @Composable get() = androidx.compose.material3.MaterialTheme.colorScheme.error
}

data class BudgetActions(
    val dashboard: () -> Unit,
    val transactions: () -> Unit,
    val analytics: () -> Unit,
    val insights: () -> Unit,
    val settings: () -> Unit,
    val add: () -> Unit
)

/**
 * Shared dark shell for pages other than Dashboard.
 * Wide screens get the Figma sidebar; phones get bottom tabs.
 */
@Composable
fun BudgetPageScaffold(
    activePage: String,
    actions: BudgetActions,
    modifier: Modifier = Modifier,
    showPhoneTabs: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(BudgetColors.background)
    ) {
        val tablet = maxWidth >= 700.dp
        if (tablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                SideNavigation(
                    onDashboard = actions.dashboard,
                    onTransactions = actions.transactions,
                    onAnalytics = actions.analytics,
                    onInsights = actions.insights,
                    onSettings = actions.settings,
                    onAddTransaction = actions.add,
                    active = activePage
                )
                Column(
                    modifier = Modifier.weight(1f).fillMaxSize().padding(horizontal = 28.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    content = content
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content
                )
                if (showPhoneTabs) {
                    PhoneTabs(activePage, actions)
                }
            }
        }
    }
}

@Composable
fun BudgetHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = BudgetColors.white, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = BudgetColors.muted, fontSize = 13.sp)
    }
}

@Composable
fun BudgetCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BudgetColors.card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
fun BudgetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BudgetColors.teal,
            contentColor = Color.White
        )
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BudgetTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    placeholder: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = BudgetColors.white,
            unfocusedTextColor = BudgetColors.white,
            focusedLabelColor = BudgetColors.mint,
            unfocusedLabelColor = BudgetColors.muted,
            focusedBorderColor = BudgetColors.teal,
            unfocusedBorderColor = BudgetColors.border,
            cursorColor = BudgetColors.mint,
            focusedContainerColor = BudgetColors.card,
            unfocusedContainerColor = BudgetColors.card,
            focusedPlaceholderColor = BudgetColors.muted,
            unfocusedPlaceholderColor = BudgetColors.muted
        )
    )
}

@Composable
fun BudgetChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) BudgetColors.teal else BudgetColors.elevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.White else BudgetColors.muted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun PhoneTabs(active: String, actions: BudgetActions) {
    Row(
        modifier = Modifier.fillMaxWidth().background(BudgetColors.card)
            .padding(vertical = 12.dp, horizontal = 3.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val tabs = listOf(
            Triple("▦", "Dashboard", actions.dashboard),
            Triple("⇄", "Transactions", actions.transactions),
            Triple("◫", "Analytics", actions.analytics),
            Triple("✦", "Insights", actions.insights),
            Triple("⚙", "Settings", actions.settings)
        )
        tabs.forEach { (icon, label, action) ->
            Column(
                modifier = Modifier.weight(1f).clickable(onClick = action),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    icon, fontSize = 19.sp,
                    color = if (active == label) BudgetColors.mint else BudgetColors.muted
                )
                Text(
                    if (label == "Transactions") "History" else label,
                    fontSize = 9.sp,
                    color = if (active == label) BudgetColors.mint else BudgetColors.muted
                )
            }
        }
    }
}
