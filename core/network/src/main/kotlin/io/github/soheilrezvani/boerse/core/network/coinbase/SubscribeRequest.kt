package io.github.soheilrezvani.boerse.core.network.coinbase

import io.github.soheilrezvani.boerse.core.model.AssetId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class SubscribeRequest(
    val type: String,
    @SerialName("product_ids") val productIds: List<String>,
    val channels: List<String>
)

internal fun tickerSubscription(assetIds: Set<AssetId>): String = Json.encodeToString(
    SubscribeRequest.serializer(),
    SubscribeRequest(
        type = "subscribe",
        productIds = assetIds.map { it.value },
        channels = listOf("ticker")
    )
)
