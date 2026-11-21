package com.example.budgetpulse

import com.example.budgetpulse.data.network.ExchangeRate
import com.example.budgetpulse.domain.model.savingsProgress
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PreferencesAndExchangeTest {
    @Test fun goalProgressHandlesDeficitsExcessAndInvalidTargets() {
        assertEquals(0.25f, savingsProgress(250.0, 1000.0))
        assertEquals(0f, savingsProgress(-100.0, 1000.0))
        assertEquals(1f, savingsProgress(2000.0, 1000.0))
        assertEquals(0f, savingsProgress(100.0, 0.0))
        assertEquals(0f, savingsProgress(100.0, Double.POSITIVE_INFINITY))
    }
    @Test fun parsesActualExchangeResponseShapeWithAdditionalFields() {
        val json = Json { ignoreUnknownKeys = true }
        val rate = json.decodeFromString<ExchangeRate>("""{"date":"2026-10-25","base":"USD","quote":"MYR","rate":4.0833,"extra":true}""")
        assertEquals("MYR", rate.quote)
        assertEquals(408.33, 100 * rate.rate, 0.00001)
        assertEquals(100.0, (100 * rate.rate) / rate.rate, 0.00001)
    }
}
