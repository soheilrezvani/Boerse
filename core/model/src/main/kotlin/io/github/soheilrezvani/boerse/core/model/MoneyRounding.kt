package io.github.soheilrezvani.boerse.core.model

import java.math.BigDecimal
import java.math.RoundingMode
import javax.swing.DropMode

/**
 * Rounds [raw] DOWN to a whole number of [Product.baseIncrement] steps.
 * Rounding down guarantees the order never asks for more than the user can afford.
 */
public fun Product.roundQuantity(raw: BigDecimal): Quantity =
    Quantity(raw.snapTo(baseIncrement, RoundingMode.DOWN).setScale(quantityScale,
        RoundingMode.UNNECESSARY))


/**
 * Rounds [price] HALF_EVEN to a whole number of [Product.quoteIncrement] ticks, for display only.
 * HALF_EVEN avoids the upward bias of HALF_UP across many values.
 */
public fun Product.displayPrice(price: Price): Price =
    Price(
        price.value.snapTo(quoteIncrement, RoundingMode.HALF_EVEN).setScale(
            priceScale,
            RoundingMode.UNNECESSARY
        )
    )

private fun BigDecimal.snapTo(step: BigDecimal, mode: RoundingMode): BigDecimal =
    divide(step, 0, mode).multiply(step)
