package io.github.soheilrezvani.boerse.core.model

public data class MarketPrice(
    val ticker: Ticker,
    val isStale: Boolean,
)
