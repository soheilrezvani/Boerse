package io.github.soheilrezvani.boerse.core.testing

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ReplaySourceTest {

    private val btc = AssetId("BTC-USD")
    private val eth = AssetId("ETH-USD")

    private fun decode(line: String): Ticker? {
        val (id, sequence) = line.split(" ").takeIf { it.size == 2 } ?: return null
        return Ticker(AssetId(id), Price.of("100"), sequence.toLong(), Instant.EPOCH)
    }

    private fun replay(vararg lines: String, ticksPerSecond: Int = 50) =
        ReplaySource(lines.toList(), ticksPerSecond, ::decode)

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `fifty ticks a second means one tick every 20 ms`() = runTest {
        val emittedAt = replay("BTC-USD 1", "BTC-USD 2", "BTC-USD 3")
            .tickers(setOf(btc))
            .map { currentTime }
            .toList()

        assertEquals(listOf(0L, 20L, 40L), emittedAt)
    }

    @Test
    fun `recorded order is kept and unreadable lines are skipped`() = runTest {
        val ticks = replay("BTC-USD 1", "garbage", "BTC-USD 2").tickers(setOf(btc)).toList()
        assertEquals(listOf(1L, 2L), ticks.map { it.sequence })
    }

    @Test
    fun `only requested assets are replayed`() = runTest {
        val ticks = replay("BTC-USD 1", "ETH-USD 2", "BTC-USD 3").tickers(setOf(eth)).toList()
        assertEquals(listOf(eth), ticks.map { it.assetId })
    }

    @Test
    fun `speed must be positive`() {
        assertFailsWith<IllegalArgumentException> { replay(ticksPerSecond = 0) }
    }
}
