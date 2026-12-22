package io.github.soheilrezvani.boerse.core.testing

import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration.Companion.seconds

class ReplaySource(
    private val lines: List<String>,
    private val ticksPerSecond: Int,
    private val decode: (String) -> Ticker?,
) : MarketDataSource {

    init {
        require(ticksPerSecond > 0) { "ticksPerSecond must be positive: $ticksPerSecond" }
    }

    override fun tickers(assetIds: Set<AssetId>): Flow<Ticker> = flow {
        val interval = 1.seconds / ticksPerSecond
        lines.forEach { line ->
            val tick = decode(line)
            if (tick != null && tick.assetId in assetIds) {
                emit(tick)
                delay(interval)
            }
        }
    }
}

fun readRecording(name: String): List<String> =
    requireNotNull(ReplaySource::class.java.getResource("/replay/$name")) { "missing recording $name" }
        .readText()
        .lines()
        .filter { it.isNotBlank() }
