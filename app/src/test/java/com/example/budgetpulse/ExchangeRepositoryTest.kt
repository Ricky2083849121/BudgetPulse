package com.example.budgetpulse

import com.example.budgetpulse.data.network.ExchangeApi
import com.example.budgetpulse.data.network.ExchangeRate
import com.example.budgetpulse.data.repository.FrankfurterExchangeRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Tests the exchange-rate logic without the internet, using a fake API. */
class ExchangeRepositoryTest {

    private class FakeApi(
        private val rate: ExchangeRate? = null,
        private val error: Throwable? = null
    ) : ExchangeApi {
        override suspend fun latest(): ExchangeRate {
            error?.let { throw it }
            return rate!!
        }
    }

    private fun repo(api: ExchangeApi) = FrankfurterExchangeRepository(api, log = {})

    private val goodRate = ExchangeRate(date = "2026-10-30", base = "USD", quote = "MYR", rate = 4.2)

    @Test
    fun latestUsdMyr_returnsAGoodRate() = runTest {
        val result = repo(FakeApi(rate = goodRate)).latestUsdMyr()

        assertTrue(result.isSuccess)
        assertEquals(4.2, result.getOrNull()?.rate ?: 0.0, 0.0001)
    }

    @Test
    fun latestUsdMyr_rejectsTheWrongCurrencyPair() = runTest {
        val wrong = goodRate.copy(quote = "EUR")

        val result = repo(FakeApi(rate = wrong)).latestUsdMyr()

        assertTrue(result.isFailure)
        assertEquals(FrankfurterExchangeRepository.ERROR_MESSAGE, result.exceptionOrNull()?.message)
    }

    @Test
    fun latestUsdMyr_rejectsZeroOrNegativeRates() = runTest {
        assertTrue(repo(FakeApi(rate = goodRate.copy(rate = 0.0))).latestUsdMyr().isFailure)
        assertTrue(repo(FakeApi(rate = goodRate.copy(rate = -1.0))).latestUsdMyr().isFailure)
    }

    @Test
    fun latestUsdMyr_withNoInternet_givesAFriendlyMessage() = runTest {
        val result = repo(FakeApi(error = IOException("offline"))).latestUsdMyr()

        assertTrue(result.isFailure)
        assertEquals(FrankfurterExchangeRepository.ERROR_MESSAGE, result.exceptionOrNull()?.message)
    }

    @Test
    fun isValid_checksEveryField() {
        assertTrue(FrankfurterExchangeRepository.isValid(goodRate))
        assertFalse(FrankfurterExchangeRepository.isValid(goodRate.copy(date = " ")))
        assertFalse(FrankfurterExchangeRepository.isValid(goodRate.copy(rate = Double.NaN)))
        assertFalse(FrankfurterExchangeRepository.isValid(goodRate.copy(base = "EUR")))
    }
}
