package io.github.soheilrezvani.boerse.core.model

import java.math.BigDecimal

@JvmInline
public value class Quantity(public val value: BigDecimal) : Comparable<Quantity> {
    init {
        require(value.signum() >= 0) { "Quantity must not be negative: $value" }
    }

    override fun compareTo(other: Quantity): Int = value.compareTo(other.value)

    public companion object {
        public fun of(text: String): Quantity = Quantity(BigDecimal(text))
    }
}
