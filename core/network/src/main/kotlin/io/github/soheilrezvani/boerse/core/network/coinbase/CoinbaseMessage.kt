package io.github.soheilrezvani.boerse.core.network.coinbase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface CoinbaseMessage {
    @Serializable
    @SerialName("ticker")
    data class Ticker(
        val sequence: Long,
        @SerialName("product_id") val productId: String,
        val price: String,
        @SerialName("best_bid") val bestBid: String? = null,
        @SerialName("best_ask") val bestAsk: String? = null,
        @SerialName("open_24h") val open24h: String? = null,
        val time: String,
    ) : CoinbaseMessage


    @Serializable
    @SerialName("subscriptions")
    data class Subscriptions(val channels: List<Channel>) : CoinbaseMessage {
        @Serializable
        data class Channel(
            val name: String,
            @SerialName("product_ids")
            val productIds: List<String>,
        )
    }

    @Serializable
    @SerialName("error")
    data class Error(val message: String, val reason: String? = null): CoinbaseMessage

    data object Unsupported : CoinbaseMessage
}
