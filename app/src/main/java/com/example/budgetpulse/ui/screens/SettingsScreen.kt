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
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.budgetpulse.data.settings.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetpulse.BudgetPulseApp
import com.example.budgetpulse.data.auth.AuthState
import android.util.Log

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    actions: BudgetActions
) {
    val settings = LocalUserSettings.current
    val context = LocalContext.current
    val store = remember { (context.applicationContext as BudgetPulseApp).container.settingsStore }
    val account by (context.applicationContext as BudgetPulseApp).container.authStore.authState
        .collectAsStateWithLifecycle(initialValue = AuthState())
    val scope = rememberCoroutineScope()
    var savingsTarget by rememberSaveable(settings.monthlyTarget) { mutableStateOf(settings.monthlyTarget.toString()) }
    var saving by remember { mutableStateOf(false) }
    var feedback by rememberSaveable { mutableStateOf("") }

    BudgetPageScaffold(activePage = "Settings", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BudgetHeading("Settings", "Make BudgetPulse feel like yours")
            Text("PREFERENCES SAVED ON THIS DEVICE",
                color = BudgetColors.mint, fontSize = 11.sp)

            BudgetCard {
                Text("Preferences", color = BudgetColors.white,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Preferred currency", color = BudgetColors.muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("USD ($)", "MYR (RM)").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = settings.currency == option.substringBefore(" "),
                            onClick = { scope.launch { try { store.setCurrency(option.substringBefore(" ")); feedback = "Currency preference saved." } catch(e: CancellationException) { throw e } catch(e: Exception) { feedback = "Could not save preference. Try again." } } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Appearance", color = BudgetColors.muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Light", "Dark", "System").forEach { option ->
                        BudgetChip(
                            text = option,
                            selected = settings.theme == option,
                            onClick = { scope.launch { try {
                                store.setTheme(option)
                                Log.d("SettingsDebug", "Theme changed to $option")
                            } catch(e: CancellationException) { throw e } catch(e: Exception) { feedback = "Could not save theme. Try again." } } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    "Currency is a saved display preference for the exchange summary. All ledger entries and savings targets remain USD; selecting MYR does not convert or relabel them. See Insights for the dated reference rate.",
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
                    label = "Target amount (USD)",
                    value = savingsTarget,
                    onValueChange = { savingsTarget = it.filter { c -> c.isDigit() || c == '.' } },
                    placeholder = "1000"
                )
                BudgetButton(
                    text = if (saving) "Saving…" else "Save savings target",
                    enabled = !saving,
                    onClick = {
                        val amount = savingsTarget.toDoubleOrNull()
                        if (amount == null || !amount.isFinite() || amount <= 0) {
                            feedback = "Enter a finite positive USD target."
                        } else {
                            saving = true
                            scope.launch {
                                try {
                                    store.setTarget(amount)
                                    Log.d("SavingsTargetDebug", "Savings target saved: $amount USD")
                                    feedback = "Savings target saved."
                                }
                                catch(e: CancellationException) { throw e }
                                catch(e: Exception) { feedback = "Could not save target. Try again." }
                                finally { saving = false }
                            }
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
                Text(
                    if (account.loggedIn) "Signed in as " + account.name + " (" + account.email + ")"
                    else "Not signed in",
                    color = BudgetColors.muted, fontSize = 13.sp
                )
                Text("Your account and transactions are saved on this phone only.",
                    color = BudgetColors.muted, fontSize = 12.sp)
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
