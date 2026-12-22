package io.github.soheilrezvani.boerse.core.model

import java.math.BigDecimal

@JvmInline
public value class Price(public val value: BigDecimal) : Comparable<Price> {
    init {
        require(value.signum() >= 0) { "Price must not be negative: $value" }
    }

    override fun compareTo(other: Price): Int = value.compareTo(other.value)

    public companion object {
        public fun of(text: String): Price = Price(BigDecimal(text))
    }
}
