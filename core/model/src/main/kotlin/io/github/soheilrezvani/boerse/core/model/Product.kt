package io.github.soheilrezvani.boerse.core.model

import java.math.BigDecimal

public data class Product(
    val id: AssetId,
    val quoteIncrement: BigDecimal,
    val baseIncrement: BigDecimal,
){
    init {
        require(quoteIncrement.signum() >= 0){ "quoteIncrement must be positive"}
        require(baseIncrement.signum() >= 0){ "baseIncrement must be positive"}
    }

    /** Decimal places implied by the price tick, e.g. 0.01 -> 2. */
    val priceSale: Int get() = quoteIncrement.stripTrailingZeros().scale().coerceAtLeast(0)

    /** Decimal places implied by the quantity step, e.g. 0.00000001 -> 8. */
    val quantityScale: Int get() = baseIncrement.stripTrailingZeros().scale().coerceAtLeast(0)
}
