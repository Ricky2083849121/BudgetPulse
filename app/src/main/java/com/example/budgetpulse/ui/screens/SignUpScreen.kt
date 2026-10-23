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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.budgetpulse.ui.components.AuthColors
import com.example.budgetpulse.ui.components.AuthFooter
import com.example.budgetpulse.ui.components.AuthPrimaryButton
import com.example.budgetpulse.ui.components.AuthScreenFrame
import com.example.budgetpulse.ui.components.AuthTextField

@Composable
fun SignUpScreen(
    onCreateAccount: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    val passwordsMatch = password == confirmPassword
    val canContinue = fullName.isNotBlank() &&
        email.isNotBlank() &&
        password.isNotBlank() &&
        confirmPassword.isNotBlank() &&
        passwordsMatch

    AuthScreenFrame(
        title = "Create account",
        subtitle = "Start your journey to better money habits",
        isSignUp = true,
        onLoginTab = onBackToLogin,
        onSignUpTab = {}
    ) {
        AuthTextField(
            label = "Full name",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Enter your full name"
        )
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "Enter your email",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Create a password",
            isPassword = true
        )
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            label = "Confirm password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Confirm your password",
            isPassword = true
        )
        if (confirmPassword.isNotBlank() && !passwordsMatch) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Passwords don't match", color = AuthColors.MutedText)
        }
        Spacer(modifier = Modifier.height(24.dp))

        // UI-only account flow until actual authentication is added.
        AuthPrimaryButton(
            text = "Sign Up",
            enabled = canContinue,
            onClick = onCreateAccount
        )
        Spacer(modifier = Modifier.height(16.dp))
        AuthFooter(
            question = "Already have an account?",
            actionText = "Login",
            onClick = onBackToLogin
        )
    }
}
