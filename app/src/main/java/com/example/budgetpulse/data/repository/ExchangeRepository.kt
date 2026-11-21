package com.example.budgetpulse.data.repository

import android.util.Log
import com.example.budgetpulse.data.network.ExchangeApi
import com.example.budgetpulse.data.network.ExchangeRate
import kotlinx.coroutines.CancellationException

/** An error with a message that is safe to show to the user. */
class ExchangeException(message: String) : Exception(message)

interface ExchangeRepository {
    suspend fun latestUsdMyr(): Result<ExchangeRate>
}

class FrankfurterExchangeRepository(
    private val api: ExchangeApi,
    // Logging is a parameter so unit tests can switch it off.
    private val log: (String) -> Unit = { Log.d(TAG, it) }
) : ExchangeRepository {

    override suspend fun latestUsdMyr(): Result<ExchangeRate> {
        log("Exchange request: USD/MYR")
        return try {
            val rate = api.latest()
            if (isValid(rate)) {
                log("Exchange rate received: ${rate.rate} on ${rate.date}")
                Result.success(rate)
            } else {
                log("Exchange failed: unexpected data")
                Result.failure(ExchangeException(ERROR_MESSAGE))
            }
        } catch (e: CancellationException) {
            throw e   // never swallow a cancelled coroutine
        } catch (e: Exception) {
            log("Exchange failed: ${e.javaClass.simpleName}")
            Result.failure(ExchangeException(ERROR_MESSAGE))
        }
    }

    companion object {
        private const val TAG = "ExchangeRepo"
        const val ERROR_MESSAGE = "Unable to load exchange rates. Check your connection and retry."

        /** We only accept a real USD to MYR rate. */
        fun isValid(rate: ExchangeRate): Boolean =
            rate.base == "USD" && rate.quote == "MYR" &&
                rate.rate.isFinite() && rate.rate > 0 && rate.date.isNotBlank()
    }
}
