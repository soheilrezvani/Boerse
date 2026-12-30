package io.github.soheilrezvani.boerse.core.data.market

import app.cash.turbine.test
import app.cash.turbine.turbineScope
import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.ConnectionState
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import java.io.IOException
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMarketRepositoryTest {

    private val btc = AssetId("BTC-USD")

    private fun tick(sequence: Long) = Ticker(btc, Price.of("100.00"), sequence, Instant.EPOCH)

    private fun TestScope.repository(source: MarketDataSource) = DefaultMarketRepository(
        source,
        setOf(btc),
        BackoffPolicy(random = NoJitter),
        backgroundScope
    )

    @Test
    fun `two collectors share on connection`() = runTest {
        val source = FakeSource { currentTime }
        val repository = repository(source)

        turbineScope {
            val first = repository.prices.testIn(backgroundScope)
            val second = repository.prices.testIn(backgroundScope)
            assertEquals(emptyMap(), first.awaitItem())
            assertEquals(emptyMap(), second.awaitItem())
            runCurrent()

            source.send(tick(sequence = 1))

            assertEquals(mapOf(btc to tick(sequence = 1)), first.awaitItem())
            assertEquals(mapOf(btc to tick(sequence = 1)), second.awaitItem())
            assertEquals(1, source.openedAt.size)
        }
    }

    @Test
    fun `each failed attempt waits twice as long as the one before`() = runTest {
        val source = FakeSource(isDown = true) { currentTime }

        repository(source).connectionState.test {
            assertEquals(ConnectionState.Connecting, awaitItem())
            (1..4).forEach { assertEquals(ConnectionState.Reconnecting(it), awaitItem()) }
        }
    }

    @Test
    fun `a tick after a reconnect makes the stream live and resets the attempts`() = runTest {
        val source = FakeSource { currentTime }

        repository(source).connectionState.test {
            assertEquals(ConnectionState.Connecting, awaitItem())

            repeat(2) {
                runCurrent()
                source.send(tick(sequence = 1L + it))
                assertEquals(ConnectionState.Live, awaitItem())
                source.disconnect()
                assertEquals(ConnectionState.Reconnecting(1), awaitItem())
                delay(1.seconds)
            }
        }
    }

    @Test
    fun `connection survives a short break and closes after five seconds without collectors`() = runTest {
        val source = FakeSource { currentTime }
        val repository = repository(source)

        repository.prices.first()
        delay(4.seconds)
        repository.prices.first()
        delay(4.seconds)
        assertEquals(1, source.openNow)
        assertEquals(1, source.openedAt.size)

        delay(2.seconds)
        assertEquals(0, source.openNow)
    }

    @Test
    fun `last known prices are still there after the connection closed`() = runTest {
        val source = FakeSource { currentTime }
        val repository = repository(source)
        repository.prices.test {
            awaitItem()
            runCurrent()
            source.send(tick(sequence = 1))
            awaitItem()
        }
        delay(10.seconds)
        assertEquals(0, source.openNow)

        assertEquals(mapOf(btc to tick(sequence = 1)), repository.prices.first())
        assertEquals(ConnectionState.Connecting, repository.connectionState.first())
    }

    private class FakeSource(private val isDown: Boolean = false, private val now: () -> Long) : MarketDataSource {

        val openedAt = mutableListOf<Long>()
        var openNow = 0
            private set
        private var connection = Channel<Ticker>()

        override fun tickers(assetIds: Set<AssetId>): Flow<Ticker> = flow {
            openedAt += now()
            if (isDown) throw IOException("server is down")
            connection = Channel(Channel.UNLIMITED)
            openNow++
            try {
                emitAll(connection.consumeAsFlow())
            } finally {
                openNow--
            }
        }

        fun send(tick: Ticker) {
            connection.trySend(tick)
        }

        fun disconnect() {
            connection.close(IOException("connection reset"))
        }
    }
}
