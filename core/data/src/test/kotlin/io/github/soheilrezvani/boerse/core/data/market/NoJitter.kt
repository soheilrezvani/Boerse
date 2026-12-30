package io.github.soheilrezvani.boerse.core.data.market

import kotlin.random.Random

internal object NoJitter : Random() {
    override fun nextBits(bitCount: Int): Int = 0

    override fun nextDouble(): Double = 0.0
}
