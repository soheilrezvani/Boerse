package io.github.soheilrezvani.boerse.debug

import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.Test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import timber.log.Timber
import java.io.IOException
import java.time.Instant


class TickLoggerTest {

    private val btc = AssetId("BTC-USD")
    private val tick = Ticker(btc, Price.of("45394.38"), sequence = 1, time = Instant.EPOCH)


    @Test
    fun `lost feed is logged after the last tick, not thrown`() = runTest {
        val logger = TickLogger(FailingSource(tick, IOException("connection reset")))

        val logs = recordLogs { logger.logTicks(setOf(btc)) }

        assertEquals("Tick BTC-USD 45394.38", logs.first())
        assertTrue(logs.last().startsWith("Feed lost"))
    }

    @Test
    fun `programming errors are not swallowed`() = runTest {
        val logger = TickLogger(FailingSource(tick, IllegalStateException("bug")))

        assertFailsWith<IllegalStateException> { logger.logTicks(setOf(btc)) }
    }

    private class FailingSource(private val tick: Ticker, private val cause: Exception) : MarketDataSource {
        override fun tickers(assetIds: Set<AssetId>): Flow<Ticker> = flow {
            emit(tick)
            throw cause
        }
    }

    private suspend fun recordLogs(block: suspend () -> Unit): List<String> {
        val logs = mutableListOf<String>()
        val tree = object : Timber.Tree() {
            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                logs += message
            }
        }
        Timber.plant(tree)
        try {
            block()
        } finally {
            Timber.uproot(tree)
        }
        return logs
    }
}
