package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetButton
import com.example.budgetpulse.ui.components.BudgetCard
import com.example.budgetpulse.ui.components.BudgetChip
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import com.example.budgetpulse.ui.components.BudgetTextField

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    actions: BudgetActions
) {
    var currency by rememberSaveable { mutableStateOf("USD ($)") }
    var theme by rememberSaveable { mutableStateOf("Dark") }
    var savingsTarget by rememberSaveable { mutableStateOf("1000") }
    var feedback by rememberSaveable { mutableStateOf("") }

    BudgetPageScaffold(activePage = "Settings", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BudgetHeading("Settings", "Make BudgetPulse feel like yours")
            Text("LOCAL PREVIEW · DATASTORE NOT CONNECTED",
                color = BudgetColors.mint, fontSize = 11.sp)

            BudgetCard {
                Text("Preferences", color = BudgetColors.white,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Preferred currency", color = BudgetColors.muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("USD ($)", "MYR (RM)").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = currency == option,
                            onClick = { currency = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Appearance", color = BudgetColors.muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Light", "Dark", "System").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = theme == option,
                            onClick = { theme = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    "Theme selection is a preview; app-wide theme switching comes with DataStore integration.",
                    color = BudgetColors.muted,
                    fontSize = 11.sp
                )
            }

            BudgetCard {
                Text("Monthly savings target", color = BudgetColors.white,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Set an amount you'd like to save each month.",
                    color = BudgetColors.muted, fontSize = 13.sp)
                BudgetTextField(
                    label = "Target amount",
                    value = savingsTarget,
                    onValueChange = { savingsTarget = it.filter { c -> c.isDigit() || c == '.' } },
                    placeholder = "1000"
                )
                BudgetButton(
                    text = "Save preferences",
                    onClick = {
                        feedback = if (savingsTarget.toDoubleOrNull()?.let { it > 0 } == true) {
                            "Preview only — preferences won't persist until DataStore is connected."
                        } else {
                            "Please enter a positive savings target."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (feedback.isNotEmpty()) {
                    Text(feedback, color = BudgetColors.mint, fontSize = 12.sp)
                }
            }

            BudgetCard {
                Text("Account", color = BudgetColors.white,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("You're currently using a UI demo.",
                    color = BudgetColors.muted, fontSize = 13.sp)
                TextButton(onClick = onLogout) {
                    Text("Log out", color = BudgetColors.red,
                        fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                "BudgetPulse  ·  Version 1.0.0",
                color = BudgetColors.muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
