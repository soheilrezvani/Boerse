package io.github.soheilrezvani.boerse.core.model

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class MoneyRoundingTest {

    private val btcUsd = Product(
        id = AssetId("BTC-USD"),
        quoteIncrement = BigDecimal("0.01"),
        baseIncrement = BigDecimal("0.00000001"),
    )

    private fun product(quote: String = "0.01", base: String = "0.00000001") =
        Product(AssetId("BTC-USD"), BigDecimal(quote), BigDecimal(base))


    @Test
    fun `quantity is truncated to the base increment`() {
        val q = btcUsd.roundQuantity(BigDecimal("0.123456789"))
        assertEquals(BigDecimal("0.12345678"), q.value)
    }

    @Test
    fun `quantity never round up even just below the next step`() {
        val q = btcUsd.roundQuantity(BigDecimal("0.999999999"))
        assertEquals(BigDecimal("0.99999999"), q.value)
    }

    @Test
    fun `quantity snaps to non decimal steps`() {
        val q = product(base = "0.5").roundQuantity(BigDecimal("1.9"))
        assertEquals(BigDecimal("1.5"), q.value)
    }

    @Test
    fun `quantity below one step becomes zero`() {
        val q = product(base = "0.01").roundQuantity(BigDecimal("0.009"))
        assertEquals(0, q.value.signum())
    }

    @Test
    fun `quantity carries the product scale`() {
        val q = product(base = "0.001").roundQuantity(BigDecimal("1"))
        assertEquals(BigDecimal("1.000"), q.value)
    }

    @Test
    fun `display price rounds an exact half to the even tick`() {
        assertEquals(BigDecimal("100.00"), btcUsd.displayPrice(Price.of("100.005")).value)
        assertEquals(BigDecimal("100.02"), btcUsd.displayPrice(Price.of("100.015")).value)
    }

    @Test
    fun `display price rounds above half up`() {
        assertEquals(BigDecimal("100.02"), btcUsd.displayPrice(Price.of("100.0151")).value)
    }

    @Test
    fun `display price pads to the tick scale`(){
        assertEquals(BigDecimal("42.00"), btcUsd.displayPrice(Price.of("42")).value)
    }

    @Test
    fun `display price handles ticks larger than one`(){
        val p = product(quote = "1E+1").displayPrice(Price.of("12345"))
        assertEquals(BigDecimal("12340"), p.value)
    }
}
