package com.solagotchi

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DeviceTest {
    @Test fun qrRoundTrip() {
        coinBook.keys.forEach { mint -> assertEquals(mint, readMintCode(mintCode(mint))) }
    }

    // The wrapped SOL mint is a public account with rent lamports.
    @Test fun mainnetAndProxy() = runBlocking {
        withMarketStorage {
            prefs.edit().putString("watch", SOL).apply()
            val report = updateMarket(force = true)
            assertTrue(report.coins.any { it.mint == SOL && it.units > 0.0 && it.price > 0.0 })
            assertEquals(report.coins.map { it.symbol + " " + it.spark.size }.toString(), 25, report.timeline().size)
            assertFalse(report.fromCache)
            assertEquals(SOL, forecast().wallet)
            val check = inspect(listOf(SKR)).single()
            assertEquals(SKR, check.mint)
            assertTrue(check.reserve!! > 0)
        }
    }

    @Test fun knownMintScansEvenIfPoolQuotaIsExhausted() = runBlocking {
        withMarketStorage {
            val coin = checkNotNull(scanToken(SKR))
            assertEquals(SKR, coin.mint)
            assertTrue(coin.price > 0)
            if (coin.marketScan) assertNull(coin.reserve)
        }
    }

    @Test fun failedMarketRunDiscardsItsOwnState() = runBlocking {
        val interruption = IllegalStateException("Interrupted test")
        val result = runCatching {
            withMarketStorage {
                assertNotSame(InstrumentationRegistry.getInstrumentation().targetContext.prefs, prefs)
                check(prefs.edit().putString("watch", SOL).putString("focus", SKR).commit())
                assertEquals(SOL, prefs.getString("watch", null))
                throw interruption
            }
        }
        assertSame(interruption, result.exceptionOrNull())
        assertTrue(testPreferences().all.isEmpty())
    }

    private fun testPreferences(): SharedPreferences = InstrumentationRegistry.getInstrumentation()
        .targetContext.getSharedPreferences("market_network_test", Context.MODE_PRIVATE)

    // updateMarket writes the price batch and day history as well as wallet state.
    // A separate store also protects the app when instrumentation is killed before finally.
    private suspend fun withMarketStorage(block: suspend Context.() -> Unit) {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        require(!target.prefs.contains("watch")) { "Use a fresh emulator without a connected portfolio." }
        val scratch = testPreferences()
        val isolated = object : ContextWrapper(target) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = scratch
        }
        check(isolated.prefs === scratch && scratch !== target.prefs)
        check(scratch.edit().clear().commit())
        try {
            isolated.block()
        } finally {
            check(scratch.edit().clear().commit())
        }
    }
}
