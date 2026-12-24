package io.github.soheilrezvani.boerse.core.domain.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlinx.coroutines.flow.Flow

public interface MarketDataSource {
    public fun tickers(assetIds: Set<AssetId>): Flow<Ticker>
}
