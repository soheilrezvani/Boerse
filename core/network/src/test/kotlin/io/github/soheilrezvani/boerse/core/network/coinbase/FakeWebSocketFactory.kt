package io.github.soheilrezvani.boerse.core.network.coinbase

import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString

internal class FakeWebSocketFactory : WebSocket.Factory {

    val sockets = mutableListOf<FakeWebSocket>()
    private lateinit var listener: WebSocketListener

    private val socket get() = sockets.last()

    override fun newWebSocket(request: Request, listener: WebSocketListener): WebSocket {
        this.listener = listener
        return FakeWebSocket(request).also { sockets += it }
    }

    fun open() {
        val response = Response.Builder()
            .request(socket.request())
            .protocol(Protocol.HTTP_1_1)
            .code(101)
            .message("Switching Protocols")
            .build()
        listener.onOpen(socket, response)
    }

    fun message(text: String) = listener.onMessage(socket, text)

    fun closing(code: Int) = listener.onClosing(socket, code, "")

    fun fail(cause: Throwable) = listener.onFailure(socket, cause, null)
}

internal class FakeWebSocket(private val request: Request) : WebSocket {

    val sent = mutableListOf<String>()
    var closeCode: Int? = null
        private set

    override fun request(): Request = request

    override fun queueSize(): Long = 0

    override fun send(text: String): Boolean = sent.add(text)

    override fun send(bytes: ByteString): Boolean = error("Coinbase message are text")

    override fun close(code: Int, reason: String?): Boolean {
        closeCode = code
        return true
    }

    override fun cancel() = Unit
}
