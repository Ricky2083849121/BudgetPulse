package com.example.budgetpulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.budgetpulse.domain.model.ChatMessage
import com.example.budgetpulse.domain.model.ChatRole
import com.example.budgetpulse.ui.screens.ChatViewModel

private val suggestions = listOf(
    "How do I start saving money?",
    "What is the 50/30/20 rule?",
    "How can I spend less on food?"
)

/** The chat with the budget coach. Put it inside a screen, like any other card. */
@Composable
fun ChatCard(model: ChatViewModel = viewModel(factory = ChatViewModel.Factory)) {
    val state by model.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }

    BudgetCard {
        Text("Ask the budget coach", color = BudgetColors.white, fontSize = 20.sp)
        Text(
            "Chat with an open-source AI model (GPT-OSS, running on Groq).",
            color = BudgetColors.muted, fontSize = 13.sp
        )

        if (state.messages.isEmpty()) {
            Text("Try one of these:", color = BudgetColors.muted, fontSize = 13.sp)
            suggestions.forEach { suggestion ->
                BudgetChip(
                    text = suggestion,
                    selected = false,
                    onClick = { model.send(suggestion) },
                    modifier = Modifier.fillMaxWidth().testTag("chat_suggestion")
                )
            }
        }

        state.messages.forEach { ChatBubble(it) }

        if (state.sending) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).semantics {
                        contentDescription = "Waiting for the coach's reply"
                    },
                    strokeWidth = 2.dp
                )
                Text("Thinking…", color = BudgetColors.muted)
            }
        }

        state.error?.let { message ->
            Text(message, color = BudgetColors.red, modifier = Modifier.testTag("chat_error"))
            BudgetButton("Retry", { model.retry() }, modifier = Modifier.testTag("chat_retry"))
        }

        BudgetTextField(
            label = "Ask a money question",
            value = input,
            onValueChange = { input = it },
            singleLine = false,
            modifier = Modifier.testTag("chat_input")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BudgetButton(
                text = "Send",
                onClick = {
                    model.send(input)
                    input = ""
                },
                enabled = input.isNotBlank() && !state.sending,
                modifier = Modifier.testTag("chat_send")
            )
            if (state.messages.isNotEmpty()) {
                TextButton(onClick = { model.clear() }) {
                    Text("Clear chat", color = BudgetColors.mint)
                }
            }
        }

        Text(
            "General educational tips, not personalised financial advice.",
            color = BudgetColors.muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isUser) BudgetColors.teal else BudgetColors.elevated)
                .padding(12.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = (if (isUser) "You said: " else "Coach said: ") + message.text
                }
                .testTag("chat_message")
        ) {
            Text(
                text = message.text,
                color = if (isUser) Color.White else BudgetColors.white,
                fontSize = 14.sp
            )
        }
    }
}
