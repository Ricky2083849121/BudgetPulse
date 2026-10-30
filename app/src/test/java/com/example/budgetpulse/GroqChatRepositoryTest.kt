package com.example.budgetpulse

import com.example.budgetpulse.data.network.GroqApi
import com.example.budgetpulse.data.network.GroqChatRequest
import com.example.budgetpulse.data.network.GroqChatResponse
import com.example.budgetpulse.data.network.GroqChoice
import com.example.budgetpulse.data.network.GroqMessage
import com.example.budgetpulse.data.repository.GroqChatRepository
import com.example.budgetpulse.domain.model.ChatMessage
import com.example.budgetpulse.domain.model.ChatRole
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** Tests the chat logic without the internet, using a fake Groq. */
class GroqChatRepositoryTest {

    private class FakeApi(
        private val reply: String = "Save a little each month.",
        private val error: Throwable? = null
    ) : GroqApi {
        var lastRequest: GroqChatRequest? = null

        override suspend fun chat(request: GroqChatRequest): GroqChatResponse {
            lastRequest = request
            error?.let { throw it }
            return GroqChatResponse(listOf(GroqChoice(GroqMessage("assistant", reply))))
        }
    }

    private fun repo(api: GroqApi, hasApiKey: Boolean = true) =
        GroqChatRepository(api = api, hasApiKey = hasApiKey, model = "test-model", log = {})

    private fun userMessage(id: Long, text: String) = ChatMessage(id, ChatRole.USER, text)

    @Test
    fun ask_returnsTheReplyText() = runTest {
        val result = repo(FakeApi(reply = "  Save 20% first.  ")).ask(listOf(userMessage(1, "Hi")))

        assertTrue(result.isSuccess)
        assertEquals("Save 20% first.", result.getOrNull())
    }

    @Test
    fun ask_withoutApiKey_failsAndDoesNotCallTheApi() = runTest {
        val api = FakeApi()

        val result = repo(api, hasApiKey = false).ask(listOf(userMessage(1, "Hi")))

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("key", ignoreCase = true))
        assertNull(api.lastRequest)
    }

    @Test
    fun ask_sendsSystemPromptFirst_andOnlyTheLastMessages() = runTest {
        val api = FakeApi()
        val history = (1L..15L).map { userMessage(it, "question $it") }

        repo(api).ask(history)

        val sent = api.lastRequest!!.messages
        assertEquals("system", sent.first().role)
        assertEquals(1 + GroqChatRepository.MAX_HISTORY_MESSAGES, sent.size)
        assertEquals("question 15", sent.last().content)
    }

    @Test
    fun ask_whenKeyIsRejected_showsAFriendlyKeyMessage() = runTest {
        val body = "{}".toResponseBody("application/json".toMediaType())
        val api = FakeApi(error = HttpException(Response.error<String>(401, body)))

        val result = repo(api).ask(listOf(userMessage(1, "Hi")))

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("key", ignoreCase = true))
    }

    @Test
    fun ask_withNoInternet_showsAFriendlyNetworkMessage() = runTest {
        val api = FakeApi(error = IOException("offline"))

        val result = repo(api).ask(listOf(userMessage(1, "Hi")))

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("internet", ignoreCase = true))
    }
}
