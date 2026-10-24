package com.example.budgetpulse.ui.settings

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.PlaceholderScreen

@Composable
fun SettingsScreen(onLogout: () -> Unit) {
    PlaceholderScreen(title = "Settings") {
        Button(onClick = onLogout) { Text("Log out") }
    }
}
