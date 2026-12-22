package io.github.soheilrezvani.boerse.core.network.coinbase

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.testing.ReplaySource
import io.github.soheilrezvani.boerse.core.testing.readRecording
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoinbaseRecordingTest {

    private val parser = CoinbaseParser()

    private fun decode(line: String) =
        (parser.parse(line) as? CoinbaseMessage.Ticker)?.toDomainOrNull()

    @Test
    fun `every message in the real recording becomes a tick`() = runTest {
        val lines = readRecording("coinbase_ticker.jsonl")
        val assets = setOf(AssetId("BTC-USD"), AssetId("ETH-USD"))

        val ticks = ReplaySource(lines, ticksPerSecond = 50, decode = ::decode).tickers(assets).toList()

        assertTrue(lines.isNotEmpty())
        assertEquals(lines.size, ticks.size)
    }
}
