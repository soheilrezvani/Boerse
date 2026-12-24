package io.github.soheilrezvani.boerse.debug

import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import kotlinx.coroutines.flow.catch
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

internal class TickLogger @Inject constructor(
    private val source: MarketDataSource,
) {
    suspend fun logTicks(assetIds: Set<AssetId>) {
        source.tickers(assetIds)
            .catch { cause ->
                if (cause !is IOException) throw cause
                Timber.w(cause, "Feed lost")
            }
            .collect { Timber.d("Tick %s %s", it.assetId.value, it.price.value.toPlainString()) }
    }
}
