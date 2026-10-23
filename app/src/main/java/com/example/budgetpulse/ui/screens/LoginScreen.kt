package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.ui.components.AuthFooter
import com.example.budgetpulse.ui.components.AuthPrimaryButton
import com.example.budgetpulse.ui.components.AuthScreenFrame
import com.example.budgetpulse.ui.components.AuthTextField

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onSignUp: () -> Unit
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
        Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
        AuthTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Enter your password",
            isPassword = true
        )
        Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))

        // UI-only sign in for now: real authentication has not been implemented.
        AuthPrimaryButton(
            text = "Login",
            enabled = email.isNotBlank() && password.isNotBlank(),
            onClick = onLogin
        )
        Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
        AuthFooter(
            question = "New to BudgetPulse?",
            actionText = "Create account",
            onClick = onSignUp
        )
    }
}
