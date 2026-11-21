package com.example.budgetpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared colours for the light authentication screens.
// Main application colours will be styled separately later.
object AuthColors {
    val Mint: Color @Composable get() = BudgetColors.background
    val Teal: Color @Composable get() = BudgetColors.teal
    val DarkText: Color @Composable get() = BudgetColors.white
    val MutedText: Color @Composable get() = BudgetColors.muted
    val InputBorder: Color @Composable get() = BudgetColors.border
    val TabBackground: Color @Composable get() = BudgetColors.elevated
}

@Composable
fun AuthScreenFrame(
    title: String,
    subtitle: String,
    isSignUp: Boolean,
    onLoginTab: () -> Unit,
    onSignUpTab: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthColors.Mint)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(28.dp))
                .background(BudgetColors.card, RoundedCornerShape(28.dp))
                .padding(horizontal = 26.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BudgetPulseLogo()
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "BUDGETPULSE",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = AuthColors.DarkText
            )
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AuthColors.DarkText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = AuthColors.MutedText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            AuthTabs(
                isSignUp = isSignUp,
                onLogin = onLoginTab,
                onSignUp = onSignUpTab
            )
            Spacer(modifier = Modifier.height(24.dp))
            content()
        }
    }
}

@Composable
private fun BudgetPulseLogo() {
    Row(
        modifier = Modifier
            .size(54.dp)
            .background(AuthColors.Teal, RoundedCornerShape(16.dp))
            .padding(horizontal = 13.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(13.dp)
                .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(22.dp)
                .background(Color.White, RoundedCornerShape(3.dp))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(17.dp)
                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun AuthTabs(
    isSignUp: Boolean,
    onLogin: () -> Unit,
    onSignUp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AuthColors.TabBackground, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AuthTab(
            label = "Login",
            selected = !isSignUp,
            onClick = onLogin,
            modifier = Modifier.weight(1f)
        )
        AuthTab(
            label = "Sign Up",
            selected = isSignUp,
            onClick = onSignUp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AuthTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                if (selected) BudgetColors.card else AuthColors.TabBackground,
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) AuthColors.Teal else AuthColors.MutedText,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            color = AuthColors.DarkText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 14.sp,
                    color = AuthColors.MutedText
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            visualTransformation = if (isPassword && !showPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    TextButton(onClick = { showPassword = !showPassword }) {
                        Text(
                            if (showPassword) "Hide" else "Show",
                            fontSize = 12.sp,
                            color = AuthColors.Teal
                        )
                    }
                }
            } else {
                null
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuthColors.Teal,
                unfocusedBorderColor = AuthColors.InputBorder,
                focusedContainerColor = BudgetColors.card,
                unfocusedContainerColor = BudgetColors.card,
                focusedTextColor = AuthColors.DarkText,
                unfocusedTextColor = AuthColors.DarkText,
                cursorColor = AuthColors.Teal
            )
        )
    }
}

@Composable
fun AuthPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthColors.Teal,
            contentColor = Color.White,
            disabledContainerColor = AuthColors.Teal.copy(alpha = 0.4f),
            disabledContentColor = Color.White
        )
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AuthFooter(
    question: String,
    actionText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            question,
            fontSize = 13.sp,
            color = AuthColors.MutedText
        )
        TextButton(onClick = onClick) {
            Text(
                actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AuthColors.Teal
            )
        }
    }
}
