package io.github.soheilrezvani.boerse.core.model

import java.math.BigDecimal
import junit.framework.TestCase.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.Test

class ValueTypesTest {

    @Test
    fun `asset id exposes base and quote currencies`() {
        val id = AssetId("BTC-USD")
        assertEquals("BTC", id.base)
        assertEquals("USD", id.quote)
    }

    @Test
    fun `asset id rejects lowercase or malformed values`() {
        listOf("btc-usd", "BTCUSD", "", "BTC-", "-USD").forEach { bad ->
            assertFailsWith<IllegalArgumentException> { AssetId(bad) }
        }
    }

    @Test
    fun `price rejects negative values`() {
        assertFailsWith<IllegalArgumentException> { Price.of("-0.01") }
    }

    @Test
    fun `quantity rejects negative values`() {
        assertFailsWith<IllegalArgumentException> { Quantity.of("-1") }
    }

    @Test
    fun `prices compare by numeric value regardless of scale`() {
        assertEquals(0, Price.of("1.0").compareTo(Price.of("1.00")))
        assertTrue(Price.of("100.01") > Price.of("100.009"))
    }

    @Test
    fun `price keeps full precision from text`() {
        assertEquals(BigDecimal("0.00000001"), Price.of("0.00000001").value)
    }
}
