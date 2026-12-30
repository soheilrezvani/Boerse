package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class PriceCache {

    private val latest = MutableStateFlow<Map<AssetId, Ticker>>(emptyMap())

    val prices: StateFlow<Map<AssetId, Ticker>> = latest.asStateFlow()

    fun put(tick: Ticker) {
        latest.update { current ->
            val known = current[tick.assetId]
            if (known != null && tick.sequence <= known.sequence) current else current + (tick.assetId to tick)
        }
    }
}
