package io.github.soheilrezvani.boerse.core.data.market

import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.ConnectionState
import io.github.soheilrezvani.boerse.core.model.MarketPrice
import io.github.soheilrezvani.boerse.core.model.Ticker
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import java.time.Clock

internal class DefaultMarketRepository(
    private val source: MarketDataSource,
    private val networkMonitor: NetworkMonitor,
    private val assetIds: Set<AssetId>,
    private val backOff: BackoffPolicy,
    private val clock: Clock,
    appScope: CoroutineScope
) : MarketRepository {

    private val cache = PriceCache(clock)
    override val connectionState: Flow<ConnectionState> =
        connect().shareIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(
                stopTimeout = 5.seconds,
                replayExpiration = Duration.ZERO
            ),
            replay = 1
        )

    override val prices: Flow<Map<AssetId, MarketPrice>> =
        combine(connectionState, cache.prices) { _, prices -> prices }
            .distinctUntilChanged()
            .withStaleFlags(clock)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun connect(): Flow<ConnectionState> = networkMonitor.isOnline
        .distinctUntilChanged()
        .flatMapLatest { isOnline ->
            if (isOnline) {
                stream()
            } else {
                flowOf(ConnectionState.Offline)
            }
        }.distinctUntilChanged()

    private fun stream(): Flow<ConnectionState> = flow {
        var failures = 0
        emit(ConnectionState.Connecting)
        emitAll(
            source.tickers(assetIds)
                .onEach { tick ->
                    cache.put(tick)
                    failures = 0
                }
                .map<Ticker, ConnectionState> { ConnectionState.Live }
                .retryWhen { cause, _ ->
                    if (cause !is IOException) return@retryWhen false
                    failures++
                    emit(ConnectionState.Reconnecting(failures))
                    delay(backOff.delayFor(failures))
                    true
                }
        )
    }
}
