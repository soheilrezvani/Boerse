package io.github.soheilrezvani.boerse.core.network.coinbase

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import io.github.soheilrezvani.boerse.core.model.Ticker
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import org.junit.Test

class CoinbaseMapperTest {

    private val message = CoinbaseMessage.Ticker(
        sequence = 42,
        productId = "BTC-USD",
        price = "97234.50",
        time = "2026-12-21T14:00:00.123456Z"
    )

    @Test
    fun `valid message keeps exact price, sequence and exchange time`() {
        val expected = Ticker(
            assetId = AssetId("BTC-USD"),
            price = Price.of("97234.50"),
            sequence = 42,
            time = Instant.parse("2026-12-21T14:00:00.123456Z")
        )
        assertEquals(expected, message.toDomainOrNull())
    }

    @Test
    fun `message with an invalid price is dropped`() {
        listOf("", "abc", "-1").forEach { bad ->
            assertNull(message.copy(price = bad).toDomainOrNull(), "price, '$bad'")
        }
    }

    @Test
    fun `message with an invalid product id is dropped`() {
        assertNull(message.copy(productId = "btcusd").toDomainOrNull())
    }

    @Test
    fun `message with an invalid time is dropped`() {
        assertNull(message.copy(time = "yesterday").toDomainOrNull())
    }
}
