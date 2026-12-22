package io.github.soheilrezvani.boerse.core.network.coinbase

import app.cash.turbine.test
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

class CoinbaseSourceIntegrationTest {

    private val server = FakeCoinbaseServer()
    private val client = OkHttpClient()
    private val btc = AssetId("BTC-USD")

    @Before
    fun startServer() = server.start()

    @After
    fun stopServer() {
        client.dispatcher.executorService.shutdown()
        server.close()
    }

    private fun source() = CoinbaseSource(client, url = server.url)

    private fun tick(sequence: Long, price: String) =
        """{"type":"ticker","sequence":$sequence,"product_id":"BTC-USD","price":"$price","time":"2026-12-21T14:00:00Z"}"""

    @Test
    fun `ticks sent by the server arrive in order with exact prices`() = runTest {
        source().tickers(setOf(btc)).test {
            val connection = server.awaitConnection()
            assertEquals(
                """{"type":"subscribe","product_ids":["BTC-USD"],"channels":["ticker"]}""",
                server.awaitSubscription(),
            )

            connection.send(tick(sequence = 1, price = "45394.38"))
            connection.send(tick(sequence = 2, price = "45394.40"))

            val ticks = listOf(awaitItem(), awaitItem())
            assertEquals(listOf(1L, 2L), ticks.map { it.sequence })
            assertEquals(listOf(Price.of("45394.38"), Price.of("45394.40")), ticks.map { it.price })

            cancel()
        }
    }

    @Test
    fun `cancelling the collector closes the connection on the server`() = runTest {
        source().tickers(setOf(btc)).test {
            server.awaitSubscription()
            cancel()
        }
        assertEquals(1000, server.awaitCloseCode())
    }
}
