package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.ConnectionState
import io.github.soheilrezvani.boerse.core.model.MarketPrice
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlinx.coroutines.flow.Flow

public interface MarketRepository {

    public val prices: Flow<Map<AssetId, MarketPrice>>

    public val connectionState: Flow<ConnectionState>
}
