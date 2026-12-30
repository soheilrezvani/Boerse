package io.github.soheilrezvani.boerse.core.data.market

import app.cash.turbine.test
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import io.github.soheilrezvani.boerse.core.testing.VirtualClock
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StaleFlagsTest {

    private val btc = AssetId("BTC-USD")
    private val eth = AssetId("ETH-USD")

    private fun tick(assetId: AssetId, sequence: Long) = Ticker(assetId, Price.of("100.00"), sequence, Instant.EPOCH)

    private fun TestScope.cache() = PriceCache(VirtualClock(testScheduler))

    private fun TestScope.staleAssets(cache: PriceCache) = cache.prices
        .withStaleFlags(VirtualClock(testScheduler), staleAfter = 15.seconds)
        .map { prices -> prices.filterValues { it.isStale }.keys }

    @Test
    fun `price becomes stale when no tick arrives for fifteen seconds`() = runTest {
        val cache = cache()
        cache.put(tick(btc, sequence = 1))

        staleAssets(cache).test {
            assertEquals(emptySet(), awaitItem())
            assertEquals(setOf(btc), awaitItem())
            assertEquals(15_000, currentTime)
        }
    }

    @Test
    fun `new tick makes a stale price live again`() = runTest {
        val cache = cache()
        cache.put(tick(btc, sequence = 1))

        staleAssets(cache).test {
            assertEquals(emptySet(), awaitItem())
            assertEquals(setOf(btc), awaitItem())

            cache.put(tick(btc, sequence = 2))

            assertEquals(emptySet(), awaitItem())
        }
    }

    @Test
    fun `busy asset does not hide a silent one`() = runTest {
        val cache = cache()
        cache.put(tick(btc, sequence = 1))
        cache.put(tick(eth, sequence = 1))

        staleAssets(cache).test {
            assertEquals(emptySet(), awaitItem())
            delay(10.seconds)
            cache.put(tick(btc, sequence = 2))
            assertEquals(emptySet(), awaitItem())
        }
    }

    @Test
    fun `old price is stale from the first moment it is shown`() = runTest {
        val cache = cache()
        cache.put(tick(btc, sequence = 1))
        delay(20.seconds)

        assertEquals(setOf(btc), staleAssets(cache).first())
    }
}
