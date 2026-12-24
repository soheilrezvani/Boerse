package io.github.soheilrezvani.boerse.core.network.coinbase

import app.cash.turbine.test
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okio.IOException
import org.junit.Test

class CoinbaseSourceTest {

    private val server = FakeWebSocketFactory()
    private val source = CoinbaseSource(server)
    private val btc = setOf(AssetId("BTC-USD"))

    private fun tick(sequence: Long, price: String = "100.00") =
        """{"type":"ticker","sequence":$sequence,"product_id":"BTC-USD","price":"$price","time":"2026-12-21T14:00:00Z"}"""

    @Test
    fun `no socket opens until the flow is collected`() = runTest {
        val flow = source.tickers(btc)
        assertTrue(server.sockets.isEmpty())

        flow.test {
            assertEquals(1, server.sockets.size)
            cancel()
        }
    }

    @Test
    fun `subscription is sent only after the socket opens`() = runTest {
        source.tickers(setOf(AssetId("BTC-USD"), AssetId("ETH-USD"))).test {
            assertTrue(server.sockets.single().sent.isEmpty())

            server.open()

            assertEquals(
                """{"type":"subscribe","product_ids":["BTC-USD","ETH-USD"],"channels":["ticker"]}""",
                server.sockets.single().sent.single()
            )
            cancel()
        }
    }

    @Test
    fun `bad messages are skipped and the stream goes on`() = runTest {
        source.tickers(btc).test {
            server.open()
            server.message("not json")
            server.message(tick(sequence = 1, price = "abc"))
            server.message(tick(sequence = 2, price = "97234.50"))

            assertEquals(Price.of("97234.50"), awaitItem().price)
            cancel()
        }
    }

    @Test
    fun `cancelling the collector closes the socket normally`() = runTest {
        source.tickers(btc).test {
            server.open()
            assertNull(server.sockets.single().closeCode)
            cancel()
        }
        assertEquals(1000, server.sockets.single().closeCode)
    }

    @Test
    fun `lost connection fails the flow with the cause`() = runTest {
        val cause = IOException("connection reset")
        source.tickers(btc).test {
            server.fail(cause)
            assertEquals(cause.message, assertIs<IOException>(awaitError()).message)
        }
    }

    @Test
    fun `server close is a failure, not a normal end`() = runTest {
        source.tickers(btc).test {
            server.open()
            server.closing(code = 1001)
            assertIs<IOException>(awaitError())
        }
        assertEquals(1000, server.sockets.single().closeCode)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `slow collector loses old prices, never the newest`() = runTest {
        val received = mutableListOf<Long>()
        val job = launch {
            source.tickers(btc).collect {
                received += it.sequence
                delay(1_000.milliseconds)
            }
        }
        runCurrent()

        (1L..200L).forEach { server.message(tick(sequence = it)) }
        advanceUntilIdle()
        job.cancel()

        assertEquals(200, received.last())
        assertTrue(received.size < 200)
    }

    @Test
    fun `empty subscription is rejected`() {
        assertFailsWith<IllegalArgumentException> { source.tickers(emptySet()) }
    }
}
