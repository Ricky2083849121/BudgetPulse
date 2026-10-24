package com.example.budgetpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.BudgetButton
import com.example.budgetpulse.ui.components.BudgetCard
import com.example.budgetpulse.ui.components.BudgetColors
import com.example.budgetpulse.ui.components.BudgetHeading
import com.example.budgetpulse.ui.components.BudgetPageScaffold
import com.example.budgetpulse.ui.components.BudgetTextField

@Composable
fun InsightsScreen(onBack: () -> Unit, actions: BudgetActions) {
    var message by rememberSaveable { mutableStateOf("") }
    var lastQuestion by rememberSaveable { mutableStateOf("") }

    BudgetPageScaffold(activePage = "Insights", actions = actions) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BudgetHeading("Smart Insights", "Little tips for healthier money habits")
            Text("PREVIEW MODE · AI / REST API NOT CONNECTED",
                color = BudgetColors.mint, fontSize = 11.sp)

            BudgetCard {
                Text("✦   DAILY TIP", color = BudgetColors.mint,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Use the 24-hour rule", color = BudgetColors.white,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Before buying something you don't need right away, wait 24 hours. " +
                        "You might decide that saving the money feels better.",
                    color = BudgetColors.muted, fontSize = 14.sp
                )
                Text(
                    "Illustrative tip — real tips will be retrieved using an API.",
                    color = BudgetColors.mint, fontSize = 11.sp
                )
            }

            BudgetCard {
                Text("Suggested questions", color = BudgetColors.white,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                listOf(
                    "How can I save more each month?",
                    "What is a simple budgeting rule?",
                    "How do I avoid impulse spending?"
                ).forEach { question ->
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BudgetColors.elevated)
                            .clickable { message = question }
                            .padding(14.dp)
                    ) {
                        Text(question + "  ↗", color = BudgetColors.white, fontSize = 13.sp)
                    }
                }
            }

            BudgetCard {
                Text("✦ BudgetPulse AI Coach", color = BudgetColors.white,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BudgetColors.elevated)
                        .padding(14.dp)
                ) {
                    Text(
                        "Hi! Ask me a money question. The real AI assistant " +
                            "will be connected after the network layer is ready.",
                        color = BudgetColors.muted,
                        fontSize = 13.sp
                    )
                }
                if (lastQuestion.isNotEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF175A53))
                            .padding(14.dp)
                    ) {
                        Text(lastQuestion, color = Color.White, fontSize = 13.sp)
                    }
                    Text(
                        "Preview only — this message was not sent. API integration is still needed.",
                        color = BudgetColors.mint,
                        fontSize = 12.sp
                    )
                }
                BudgetTextField(
                    label = "Ask about budgeting",
                    value = message,
                    onValueChange = { message = it },
                    placeholder = "Type your question..."
                )
                BudgetButton(
                    text = "Send",
                    onClick = {
                        lastQuestion = message.trim()
                        message = ""
                    },
                    enabled = message.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
