package io.github.soheilrezvani.boerse.core.designsystem.component

import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price
import org.junit.Test
import kotlin.test.assertEquals

class AssetRowTest {

    @Test
    fun `screen reader hears the pair and the price as one sentence`(){
        assertEquals(
            "BTC to USD, 97234.50",
            assetRowDescription(AssetId("BTC-USD"), Price.of("97234.50")),
        )
    }


    @Test
    fun `screen reader is told when the price is still loading`(){
        assertEquals(
            "ETH to USD, price loading",
            assetRowDescription(AssetId("ETH-USD"), price = null),
        )
    }
}
