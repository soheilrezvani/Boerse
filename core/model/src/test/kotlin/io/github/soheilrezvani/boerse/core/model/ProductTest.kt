package io.github.soheilrezvani.boerse.core.model

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ProductTest {

    private fun product(quote: String, base: String) =
        Product(AssetId("BTS-USD"), BigDecimal(quote), BigDecimal(base))

    @Test
    fun `scales are derived from increments`() {
        val btc = product(quote = "0.01", base = "0.00000001")
        assertEquals(2, btc.priceScale)
        assertEquals(8, btc.quantityScale)
    }

    @Test
    fun `whole-number increments give a scale of zero`(){
        assertEquals(0, product(quote = "1", base = "1").priceScale)
        assertEquals(0, product(quote = "1E+1", base = "1").priceScale)
    }

    @Test
    fun `product rejects zero or negative increments`(){
        assertFailsWith<IllegalArgumentException> {product(quote = "0", base = "0.01")  }
        assertFailsWith<IllegalArgumentException> { product(quote = "0.01", base = "-1") }
    }
}
