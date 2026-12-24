package io.github.soheilrezvani.boerse.core.network.coinbase

import java.lang.AutoCloseable
import kotlinx.coroutines.channels.Channel
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

internal class FakeCoinbaseServer : AutoCloseable {

    private val server = MockWebServer()
    private val connections = Channel<WebSocket>(Channel.UNLIMITED)
    private val subscriptions = Channel<String>(Channel.UNLIMITED)
    private val closeCodes = Channel<Int>(Channel.UNLIMITED)

    fun start() {
        server.enqueue(MockResponse.Builder().webSocketUpgrade(FeedListener()).build())
        server.start()
    }

    val url: String get() = server.url("/").toString()

    suspend fun awaitConnection(): WebSocket = connections.receive()

    suspend fun awaitSubscription(): String = subscriptions.receive()

    suspend fun awaitCloseCode(): Int = closeCodes.receive()

    override fun close() = server.close()

    private inner class FeedListener : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            connections.trySend(webSocket)
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            webSocket.send(CONFIRMATION)
            subscriptions.trySend(text)
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(code, null)
            closeCodes.trySend(code)
        }
    }
    private companion object {
        const val CONFIRMATION =
            """{"type":"subscriptions","channels":[{"name":"ticker","product_ids":["BTC-USD"]}]}"""
    }
}
