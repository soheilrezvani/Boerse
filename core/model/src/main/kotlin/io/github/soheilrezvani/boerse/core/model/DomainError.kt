package io.github.soheilrezvani.boerse.core.model

public sealed interface DomainError {
    public data object Network : DomainError

    public data object Timeout : DomainError

    public data object Unauthorized : DomainError

    public data object RateLimited : DomainError

    public data class InvalidOrder(val message: String) : DomainError

    public data object PriceMoved : DomainError

    public data class Unexpected(val description: String) : DomainError
}
