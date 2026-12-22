package io.github.soheilrezvani.boerse.core.network.coinbase

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlin.time.Instant

internal fun CoinbaseMessage.Ticker.toDomainOrNull(): Ticker? =
    try {
        Ticker(
            assetId = AssetId(productId),
            price = Price.of(price),
            sequence = sequence,
            time = Instant.parse(time),
        )
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
