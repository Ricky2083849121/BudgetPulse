package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.budgetpulse.ui.components.AuthFooter
import com.example.budgetpulse.ui.components.AuthPrimaryButton
import com.example.budgetpulse.ui.components.AuthScreenFrame
import com.example.budgetpulse.ui.components.AuthTextField
import com.example.budgetpulse.ui.components.BudgetColors

@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onSignUp: () -> Unit,
    busy: Boolean = false,
    error: String? = null
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AuthScreenFrame(
        title = "Welcome back",
        subtitle = "Sign in to take control of your finances",
        isSignUp = false,
        onLoginTab = {},
        onSignUpTab = onSignUp
    ) {
        AuthTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "Enter your email",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(16.dp))
        AuthTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Enter your password",
            isPassword = true
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(error, color = BudgetColors.red, modifier = Modifier.testTag("auth_error"))
        }
        Spacer(modifier = Modifier.height(24.dp))

        AuthPrimaryButton(
            text = if (busy) "Signing in…" else "Login",
            enabled = email.isNotBlank() && password.isNotBlank() && !busy,
            onClick = { onLogin(email, password) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        AuthFooter(
            question = "New to BudgetPulse?",
            actionText = "Create account",
            onClick = onSignUp
        )
    }
}
