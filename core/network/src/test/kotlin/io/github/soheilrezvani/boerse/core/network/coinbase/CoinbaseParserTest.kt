package io.github.soheilrezvani.boerse.core.network.coinbase

import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.serialization.json.Json
import org.junit.Test

class CoinbaseParserTest {

    private val parser = CoinbaseParser()

    private fun fixture(name: String): String =
        requireNotNull(javaClass.getResource("/coinbase/$name")) { "missing fixture $name" }
            .readText()

    @Test
    fun `recorded ticker parses with prices kept as exact text`() {
        val ticker = assertIs<CoinbaseMessage.Ticker>(
            parser.parse(fixture("ticker_btc_usd.json"))
        )
        assertEquals("BTC-USD", ticker.productId)
        assertEquals("45394.38", ticker.price)
        assertEquals(142454180214, ticker.sequence)
    }

    @Test
    fun `fields the app does not use are ignored`() {
        assertIs<CoinbaseMessage.Ticker>(parser.parse(fixture("ticker_btc_usd.json")))
    }

    @Test
    fun `subscription confirmation lists the products`() {
        val subs = assertIs<CoinbaseMessage.Subscriptions>(parser.parse(fixture("subscriptions.json")))
        assertEquals(listOf("BTC-USD", "ETH-USD"), subs.channels.single().productIds)
    }

    @Test
    fun `error message is parsed, not thrown`() {
        val error = assertIs<CoinbaseMessage.Error>(
            parser.parse(
                """{"type":"error","message":"Failed to subscribe","reason":"BAD-PAIR is not a valid product"}"""
            )
        )
        assertEquals("Failed to subscribe", error.message)
    }

    @Test
    fun `unknown message types are unsupported`() {
        assertEquals(CoinbaseMessage.Unsupported, parser.parse("""{"type":"heartbeat","sequence":1}"""))
    }

    @Test
    fun `malformed json is unsupported , not a crash`() {
        assertEquals(CoinbaseMessage.Unsupported, parser.parse("""{"type":"ticker","price":"""))
        assertEquals(CoinbaseMessage.Unsupported, parser.parse("not json"))
    }
}
