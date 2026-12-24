package io.github.soheilrezvani.boerse.core.network.coinbase

import io.github.soheilrezvani.boerse.core.domain.market.MarketDataSource
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Ticker
import java.io.IOError
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.IOException
import timber.log.Timber

internal class CoinbaseSource(
    private val websocketFactory: WebSocket.Factory,
    private val parser: CoinbaseParser = CoinbaseParser(),
    private val url: String = COINBASE_FEED_URL
) : MarketDataSource {
    override fun tickers(assetIds: Set<AssetId>): Flow<Ticker> {
        require(assetIds.isNotEmpty()) { "assetIds must not be empty" }
        return callbackFlow<Ticker> {
            val socket = websocketFactory.newWebSocket(
                Request.Builder().url(url).build(),
                TickerListener(assetIds, parser, this)
            )
            awaitClose { socket.close(NORMAL_CLOSURE, null) }
        }.buffer(BUFFER_SIZE, BufferOverflow.DROP_OLDEST)
    }

    private companion object {
        const val COINBASE_FEED_URL = "wss://ws-feed.exchange.coinbase.com"
        const val NORMAL_CLOSURE = 1000
        const val BUFFER_SIZE = 64
    }
}

private class TickerListener(
    private val assetIds: Set<AssetId>,
    private val parser: CoinbaseParser,
    private val scope: ProducerScope<Ticker>
) : WebSocketListener() {
    override fun onOpen(webSocket: WebSocket, response: Response) {
        webSocket.send(tickerSubscription(assetIds))
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        when (val message = parser.parse(text)) {
            is CoinbaseMessage.Ticker -> forward(message)

            is CoinbaseMessage.Error -> scope.close(IOException("Feed error: ${message.message}"))

            is CoinbaseMessage.Subscriptions -> Unit

            CoinbaseMessage.Unsupported -> Timber.w(
                "Dropped unreadable message: %s",
                text.take(MAX_LOGGED_CHARS)
            )
        }
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        scope.close(IOException("Feed closed by server: $code"))
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        scope.close(t as? IOException ?: java.io.IOException("Feed failed", t))
    }

    private fun forward(message: CoinbaseMessage.Ticker) {
        val tick = message.toDomainOrNull()
        if (tick == null) {
            Timber.w("Dropped invalid ticker: %s", message)
        } else {
            scope.trySend(tick)
        }
    }

    private companion object {
        const val MAX_LOGGED_CHARS = 200
    }
}
