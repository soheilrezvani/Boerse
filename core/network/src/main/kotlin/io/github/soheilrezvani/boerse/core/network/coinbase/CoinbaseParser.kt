package io.github.soheilrezvani.boerse.core.network.coinbase

import kotlinx.serialization.json.Json

internal class CoinbaseParser(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
    }
) {

    fun parse(text: String): CoinbaseMessage = try {
        json.decodeFromString(CoinbaseMessage.serializer(), text)
    } catch (_: IllegalArgumentException) {
        CoinbaseMessage.Unsupported
    }
}
