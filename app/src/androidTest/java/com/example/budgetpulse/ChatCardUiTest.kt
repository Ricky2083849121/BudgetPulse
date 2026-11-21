package com.example.budgetpulse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.data.repository.ChatException
import com.example.budgetpulse.data.repository.ChatRepository
import com.example.budgetpulse.domain.model.ChatMessage
import com.example.budgetpulse.ui.components.ChatCard
import com.example.budgetpulse.ui.screens.ChatViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the budget coach chat card. A fake repository gives the answers,
 * so no internet and no Groq key are needed.
 */
@RunWith(AndroidJUnit4::class)
class ChatCardUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** Hands out the prepared answers one by one and remembers what it was asked. */
    private class FakeChatRepository(answers: List<Result<String>>) : ChatRepository {
        private val queue = answers.toMutableList()
        val asked = mutableListOf<List<ChatMessage>>()

        override suspend fun ask(history: List<ChatMessage>): Result<String> {
            asked += history
            return queue.removeAt(0)
        }
    }

    private fun showChat(repo: ChatRepository) {
        val model = ChatViewModel(repo)
        composeRule.setContent {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                ChatCard(model = model)
            }
        }
    }

    private fun waitForBubbles(count: Int) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("chat_message").fetchSemanticsNodes().size == count
        }
    }

    @Test
    fun typingAQuestion_showsTheQuestionAndTheCoachReply() {
        showChat(FakeChatRepository(listOf(Result.success("Save a little each month."))))

        composeRule.onNodeWithTag("chat_input").performScrollTo().performTextInput("How do I save?")
        composeRule.onNodeWithTag("chat_send").performScrollTo().performClick()

        waitForBubbles(2)
        composeRule.onNodeWithText("How do I save?").assertExists()
        composeRule.onNodeWithText("Save a little each month.").assertExists()
    }

    @Test
    fun suggestionButton_sendsThatQuestion() {
        val repo = FakeChatRepository(listOf(Result.success("Pay yourself first.")))
        showChat(repo)

        composeRule.onNodeWithText("How do I start saving money?").performScrollTo().performClick()

        waitForBubbles(2)
        assertEquals("How do I start saving money?", repo.asked.first().last().text)
        composeRule.onNodeWithText("Pay yourself first.").assertExists()
    }

    @Test
    fun sendButton_isOffUntilYouTypeSomething() {
        showChat(FakeChatRepository(emptyList()))

        composeRule.onNodeWithTag("chat_send").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("chat_input").performTextInput("Hi")
        composeRule.onNodeWithTag("chat_send").assertIsEnabled()
    }

    @Test
    fun whenTheCoachFails_showsAnErrorAndRetryWorks() {
        val repo = FakeChatRepository(
            listOf(
                Result.failure(ChatException("No internet connection. Check your network and try again.")),
                Result.success("Back online.")
            )
        )
        showChat(repo)

        composeRule.onNodeWithTag("chat_input").performScrollTo().performTextInput("Any tips?")
        composeRule.onNodeWithTag("chat_send").performScrollTo().performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("chat_error").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("No internet connection. Check your network and try again.").assertExists()

        composeRule.onNodeWithTag("chat_retry").performScrollTo().performClick()

        waitForBubbles(2)                       // the question + the new reply
        composeRule.onNodeWithText("Back online.").assertExists()
        composeRule.onNodeWithTag("chat_error").assertDoesNotExist()
        assertEquals(2, repo.asked.size)        // it asked twice, but showed the question once
    }
}
