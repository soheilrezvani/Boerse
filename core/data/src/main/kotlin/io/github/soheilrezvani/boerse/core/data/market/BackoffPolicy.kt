package io.github.soheilrezvani.boerse.core.data.market

import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class BackoffPolicy(
    private val baseDelay: Duration = 1.seconds,
    private val maxDelay: Duration = 30.seconds,
    private val random: Random = Random.Default
) {

    init {
        require(baseDelay.isPositive()) { "baseDelay must be positive" }
        require(baseDelay.isFinite() && maxDelay >= baseDelay) { "maxDelay must be finite at least baseDelay" }
    }

    fun delayFor(attempt: Int): Duration {
        require(attempt >= 1) { "attempt starts at 1, was $attempt" }
        val doublings = (attempt - 1).coerceAtMost(MAX_DOUBLINGS)
        val fullWait = (baseDelay * (1 shl doublings)).coerceAtMost(maxDelay)
        val half = fullWait / 2
        return half + half * random.nextDouble()
    }

    private companion object {
        const val MAX_DOUBLINGS = 20
    }
}
