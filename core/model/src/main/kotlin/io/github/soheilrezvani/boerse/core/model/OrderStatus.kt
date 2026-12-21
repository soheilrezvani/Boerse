package io.github.soheilrezvani.boerse.core.model

public sealed interface OrderStatus {
    public data object Draft : OrderStatus

    public data object AwaitingAuth : OrderStatus

    public data object Submitting : OrderStatus

    public data object Accepted : OrderStatus

    public data class Rejected(val reason: DomainError) : OrderStatus

    public data object Unknown : OrderStatus

    public val isFinal: Boolean
        get() = when (this) {
            Accepted, is Rejected -> true
            Draft, AwaitingAuth, Submitting, Unknown -> false
        }

    /** States that must be checked with the backend again after a restart. */
    public val needsCheckOnStart: Boolean
        get() = this == Submitting || this == Unknown
}
