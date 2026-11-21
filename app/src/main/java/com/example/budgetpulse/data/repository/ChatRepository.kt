package com.example.budgetpulse.data.repository

import android.util.Log
import com.example.budgetpulse.data.network.GroqApi
import com.example.budgetpulse.data.network.GroqChatRequest
import com.example.budgetpulse.data.network.GroqMessage
import com.example.budgetpulse.domain.model.ChatMessage
import com.example.budgetpulse.domain.model.ChatRole
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** An error with a message that is safe to show to the user. */
class ChatException(message: String) : Exception(message)

interface ChatRepository {
    /** Sends the chat so far and returns the coach's next reply. */
    suspend fun ask(history: List<ChatMessage>): Result<String>
}

class GroqChatRepository(
    private val api: GroqApi,
    private val hasApiKey: Boolean,
    private val model: String = DEFAULT_MODEL,
    private val reasoningEffort: String? = "low",
    // Logging is a parameter so unit tests can switch it off.
    private val log: (String) -> Unit = { Log.d(TAG, it) }
) : ChatRepository {

    override suspend fun ask(history: List<ChatMessage>): Result<String> {
        if (!hasApiKey) {
            log("Chat blocked: GROQ_API_KEY is empty")
            return Result.failure(
                ChatException("The chat key is missing. Add GROQ_API_KEY to local.properties and rebuild the app.")
            )
        }

        val messages = buildList {
            add(GroqMessage("system", SYSTEM_PROMPT))
            history.takeLast(MAX_HISTORY_MESSAGES).forEach {
                add(GroqMessage(if (it.role == ChatRole.USER) "user" else "assistant", it.text))
            }
        }

        log("Chat request: ${messages.size} messages, model=$model")
        return try {
            val response = api.chat(GroqChatRequest(model = model, messages = messages, reasoningEffort = reasoningEffort))
            val text = response.choices.firstOrNull()?.message?.content?.trim().orEmpty()
            if (text.isEmpty()) {
                log("Chat failed: empty reply")
                Result.failure(ChatException("The coach sent an empty answer. Please try again."))
            } else {
                log("Chat reply received: ${text.length} characters")
                Result.success(text)
            }
        } catch (e: CancellationException) {
            throw e   // never swallow a cancelled coroutine
        } catch (e: HttpException) {
            log("Chat failed: HTTP ${e.code()}")
            Result.failure(ChatException(messageForHttpCode(e.code())))
        } catch (e: IOException) {
            log("Chat failed: no connection (${e.javaClass.simpleName})")
            Result.failure(ChatException("No internet connection. Check your network and try again."))
        } catch (e: Exception) {
            log("Chat failed: ${e.javaClass.simpleName}")
            Result.failure(ChatException("Something went wrong. Please try again."))
        }
    }

    private fun messageForHttpCode(code: Int): String = when (code) {
        401, 403 -> "The chat API key was rejected. Check GROQ_API_KEY in local.properties."
        429 -> "Too many questions too quickly. Wait a moment and try again."
        in 500..599 -> "The chat service is having problems. Please try again later."
        else -> "The chat service returned an error ($code). Please try again."
    }

    companion object {
        private const val TAG = "ChatRepo"
        const val DEFAULT_MODEL = "openai/gpt-oss-20b"
        const val MAX_HISTORY_MESSAGES = 10

        const val SYSTEM_PROMPT =
            "You are the friendly budgeting coach inside the BudgetPulse app. " +
                "Give short, practical tips about budgeting, saving and spending. " +
                "Use simple words. Reply in plain text only: no markdown, no bullet symbols, " +
                "and fewer than 120 words. You give general education, not personal financial advice. " +
                "If a question is not about money, politely bring the user back to budgeting."
    }
}
