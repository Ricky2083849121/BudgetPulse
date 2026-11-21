package com.example.budgetpulse.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// ---- What we send to Groq, and what Groq sends back ----

@Serializable
data class GroqMessage(val role: String, val content: String)

@Serializable
data class GroqChatRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.7,
    @SerialName("max_tokens") val maxTokens: Int = 1024,
    // gpt-oss thinks before it answers. "low" keeps that short and fast.
    @SerialName("reasoning_effort") val reasoningEffort: String? = null
)

@Serializable
data class GroqChoice(val message: GroqMessage)

@Serializable
data class GroqChatResponse(val choices: List<GroqChoice> = emptyList())

/** Groq uses the same format as OpenAI, so the path is "chat/completions". */
interface GroqApi {
    @POST("chat/completions")
    suspend fun chat(@Body request: GroqChatRequest): GroqChatResponse
}

/** Builds the Retrofit client. The key is added to every request as a header. */
fun createGroqApi(apiKey: String): GroqApi {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true   // so temperature and max_tokens are really sent
        explicitNulls = false   // leave out fields that are null
    }

    val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC   // logs only the URL and result code
        redactHeader("Authorization")                // never print the key
    }

    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer $apiKey")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(logging)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()

    return Retrofit.Builder()
        .baseUrl("https://api.groq.com/openai/v1/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(GroqApi::class.java)
}
