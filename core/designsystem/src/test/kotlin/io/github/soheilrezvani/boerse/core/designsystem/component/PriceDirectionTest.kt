package io.github.soheilrezvani.boerse.core.designsystem.component

import io.github.soheilrezvani.boerse.core.model.Price
import org.junit.Test
import kotlin.test.assertEquals

class PriceDirectionTest {

    @Test
    fun `first price never flashes`() {
        assertEquals(PriceDirection.Unchanged, priceDirection(null, Price.of("100")))
    }

    @Test
    fun `higher price is up and lower price is down`() {
        assertEquals(PriceDirection.Up, priceDirection(Price.of("100"), Price.of("100.01")))
        assertEquals(PriceDirection.Down, priceDirection(Price.of("100"), Price.of("99.99")))
    }

    @Test
    fun `same value with different scale is unchanged`() {
        assertEquals(PriceDirection.Unchanged, priceDirection(Price.of("100.0"), Price.of("100.0")))
    }
}
