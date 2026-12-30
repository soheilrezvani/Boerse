package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Test

class PriceCacheTest {

    private val btc = AssetId("BTC-USD")
    private val eth = AssetId("ETH-USD")
    private val now = Instant.parse("2026-12-30T12:00:00Z")
    private val cache = PriceCache(Clock.fixed(now, ZoneOffset.UTC))

    private fun tick(assetId: AssetId, sequence: Long, price: String = "100.00") =
        Ticker(assetId, Price.of(price), sequence, Instant.EPOCH)

    @Test
    fun `newer tick replaces the older one`() {
        cache.put(tick(btc, sequence = 1, price = "100.00"))
        cache.put(tick(btc, sequence = 2, price = "101.00"))

        assertEquals(Price.of("101.00"), cache.prices.value[btc]?.ticker?.price)
    }

    @Test
    fun `out-of-order tick is dropped`() {
        cache.put(tick(btc, sequence = 5, price = "105.00"))
        cache.put(tick(btc, sequence = 4, price = "104.00"))

        assertEquals(Price.of("105.00"), cache.prices.value[btc]?.ticker?.price)
    }

    @Test
    fun `repeated sequence keeps the first tick`() {
        cache.put(tick(btc, sequence = 4, price = "100.00"))
        cache.put(tick(btc, sequence = 4, price = "101.00"))

        assertEquals(Price.of("100.00"), cache.prices.value[btc]?.ticker?.price)
    }

    @Test
    fun `each asset has its own sequence`() {
        cache.put(tick(btc, sequence = 900))
        cache.put(tick(eth, sequence = 1))

        assertEquals(setOf(btc, eth), cache.prices.value.keys)
    }

    @Test
    fun `newest tick wins when many threads write at once`() = runTest {
        val ticks = (1..1_000L).flatMap { listOf(tick(btc, it), tick(eth, it)) }.shuffled()

        withContext(Dispatchers.Default) {
            ticks.forEach { launch { cache.put(it) } }
        }

        assertEquals(
            mapOf(btc to 1_000L, eth to 1_000L),
            cache.prices.value.mapValues {
                it.value.ticker.sequence
            }
        )
    }

    @Test
    fun `arrival time comes the device clock, not the exchange`() {
        cache.put(tick(btc, sequence = 1))

        assertEquals(now, cache.prices.value[btc]?.receivedAt)
    }
}
