package io.github.soheilrezvani.boerse.core.model

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.Test

class StateTypesTest {

    private val allStatuses = listOf(
        OrderStatus.Draft,
        OrderStatus.AwaitingAuth,
        OrderStatus.Submitting,
        OrderStatus.Accepted,
        OrderStatus.Rejected(DomainError.PriceMoved),
        OrderStatus.Unknown
    )

    @Test
    fun `reconnect attempts are counted from one`() {
        assertEquals(1, ConnectionState.Reconnecting(1).attempt)
        assertFailsWith<IllegalArgumentException> { ConnectionState.Reconnecting(0) }
    }

    @Test
    fun `only accepted and rejected orders are final`() {
        val final = allStatuses.filter { it.isFinal }
        assertEquals(listOf(OrderStatus.Accepted, OrderStatus.Rejected(DomainError.PriceMoved)), final)
    }

    @Test
    fun `submitting and unknown orders are checked again on start`() {
        val toCheck = allStatuses.filter { it.needsCheckOnStart }
        assertEquals(listOf(OrderStatus.Submitting, OrderStatus.Unknown), toCheck)
    }

    @Test
    fun `an unknown order is never final`() {
        assertEquals(false, OrderStatus.Unknown.isFinal)
    }
}
