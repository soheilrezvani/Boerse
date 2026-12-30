package io.github.soheilrezvani.boerse.core.data.market

import app.cash.turbine.test
import app.cash.turbine.turbineScope
import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.ConnectionState
import io.github.soheilrezvani.boerse.core.model.MarketPrice
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import io.github.soheilrezvani.boerse.core.testing.VirtualClock
import java.io.IOException
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

    private fun TestScope.repository(source: MarketDataSource, network: NetworkMonitor = FakeNetworkMonitor()) =
        DefaultMarketRepository(
            source = source,
            networkMonitor = network,
            assetIds = setOf(btc),
            backOff = BackoffPolicy(random = NoJitter),
            clock = VirtualClock(testScheduler),
            appScope = backgroundScope
        )

    @Test
    fun `two collectors share one connection`() = runTest {
        val source = FakeSource { currentTime }
        val repository = repository(source)

        turbineScope {
            val first = repository.prices.testIn(backgroundScope)
            val second = repository.prices.testIn(backgroundScope)
            assertEquals(emptyMap(), first.awaitItem())
            assertEquals(emptyMap(), second.awaitItem())
            runCurrent()

            source.send(tick(sequence = 1))

            assertEquals(mapOf(btc to MarketPrice(tick(sequence = 1), isStale = false)), first.awaitItem())
            assertEquals(mapOf(btc to MarketPrice(tick(sequence = 1), isStale = false)), second.awaitItem())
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
        assertEquals(listOf(0L, 500L, 1_500L, 3_500L), source.openedAt)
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
        delay(20.seconds)
        assertEquals(0, source.openNow)

        assertEquals(mapOf(btc to MarketPrice(tick(sequence = 1), isStale = true)), repository.prices.first())
        assertEquals(ConnectionState.Connecting, repository.connectionState.first())
    }

    @Test
    fun `losing the network closes the connection and stops retrying`() = runTest {
        val source = FakeSource { currentTime }
        val network = FakeNetworkMonitor()

        repository(source, network).connectionState.test {
            assertEquals(ConnectionState.Connecting, awaitItem())
            runCurrent()

            network.isOnline.value = false

            assertEquals(ConnectionState.Offline, awaitItem())
            delay(1.minutes)
            assertEquals(0, source.openNow)
            assertEquals(1, source.openedAt.size)
        }
    }

    @Test
    fun `network return reconnects at once and starts from the first attempt`() = runTest {
        val source = FakeSource(isDown = true) { currentTime }
        val network = FakeNetworkMonitor()

        repository(source, network).connectionState.test {
            assertEquals(ConnectionState.Connecting, awaitItem())
            (1..5).forEach { assertEquals(ConnectionState.Reconnecting(it), awaitItem()) }
            network.isOnline.value = false
            assertEquals(ConnectionState.Offline, awaitItem())

            val returnedAt = currentTime
            network.isOnline.value = true

            assertEquals(ConnectionState.Connecting, awaitItem())
            assertEquals(ConnectionState.Reconnecting(1), awaitItem())
            assertEquals(returnedAt, source.openedAt.last())
        }
    }

    @Test
    fun `starting without a network opens no connection`() = runTest {
        val source = FakeSource { currentTime }

        repository(source, FakeNetworkMonitor(online = false)).connectionState.test {
            assertEquals(ConnectionState.Offline, awaitItem())
            runCurrent()
            assertEquals(0, source.openedAt.size)
        }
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

    private class FakeNetworkMonitor(online: Boolean = true) : NetworkMonitor {
        override val isOnline = MutableStateFlow(online)
    }
}
