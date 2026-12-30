package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.Instant


internal data class ReceivedTick(val ticker: Ticker, val receivedAt: Instant)
internal class PriceCache(private val clock: Clock) {

    private val latest = MutableStateFlow<Map<AssetId, ReceivedTick>>(emptyMap())

    val prices: StateFlow<Map<AssetId, ReceivedTick>> = latest.asStateFlow()

    fun put(tick: Ticker) {
        val received = ReceivedTick(tick, clock.instant())
        latest.update { current ->
            val known = current[tick.assetId]?.ticker
            if (known != null && tick.sequence <= known.sequence) current else current + (tick.assetId to received)
        }
    }
}
