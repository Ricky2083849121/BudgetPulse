package com.example.budgetpulse.ui.auth

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.budgetpulse.ui.components.PlaceholderScreen

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    PlaceholderScreen(title = "Login") {
        Button(onClick = onLoginSuccess) { Text("Log in (test)") }
    }
}
