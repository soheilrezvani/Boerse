package io.github.soheilrezvani.boerse.core.data.market

import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Test

class BackoffPolicyTest {

    @Test
    fun `wait doubles with each attempt until the maximum`() {
        val policy = BackoffPolicy(baseDelay = 1.seconds, maxDelay = 30.seconds, random = NoJitter)

        val waits = (1..7).map(policy::delayFor)

        // With no jitter, each wait is half of 1, 2, 4, 8, 16, 30 and 30 seconds.
        assertEquals(
            listOf(500.milliseconds, 1.seconds, 2.seconds, 4.seconds, 8.seconds, 15.seconds, 15.seconds),
            waits
        )
    }

    @Test
    fun `jitter varies the wait between half and full`() {
        val policy = BackoffPolicy(baseDelay = 1.seconds, maxDelay = 30.seconds, random = Random(seed = 42))

        val waits = List(1_000) { policy.delayFor(attempt = 3) }

        assertTrue(waits.all { it in 2.seconds..4.seconds })
        assertTrue(waits.distinct().size > 1)
    }

    @Test
    fun `wait stays within the maximum after every many attempts`() {
        val policy = BackoffPolicy(baseDelay = 1.seconds, maxDelay = 30.seconds, random = Random(seed = 42))

        assertTrue(policy.delayFor(Int.MAX_VALUE) in 15.seconds..30.seconds)
    }

    @Test
    fun `attempt below one is rejected`() {
        assertFailsWith<IllegalArgumentException> { BackoffPolicy().delayFor(attempt = 0) }
    }

    private object NoJitter : Random() {
        override fun nextBits(bitCount: Int): Int = 0

        override fun nextDouble(): Double = 0.0
    }
}
