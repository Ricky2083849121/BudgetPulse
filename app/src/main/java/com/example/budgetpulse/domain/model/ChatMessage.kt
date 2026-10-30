package com.example.budgetpulse.domain.model

enum class ChatRole { USER, ASSISTANT }

/** One message in the chat. [id] is only used to tell messages apart. */
data class ChatMessage(
    val id: Long,
    val role: ChatRole,
    val text: String
)
