package com.example.budgetpulse.data.network
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit
@Serializable
data class ExchangeRate(val date: String, val base: String, val quote: String, val rate: Double)
interface ExchangeApi {
    @GET("v2/rate/USD/MYR") suspend fun latest(): ExchangeRate
}
object ExchangeService {
    val api: ExchangeApi = Retrofit.Builder().baseUrl("https://api.frankfurter.dev/")
        .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build().create(ExchangeApi::class.java)
}
