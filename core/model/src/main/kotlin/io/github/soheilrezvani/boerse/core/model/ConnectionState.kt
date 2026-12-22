package io.github.soheilrezvani.boerse.core.model

public sealed interface ConnectionState {
    public data object Connecting : ConnectionState

    public data object Live : ConnectionState

    public data class Reconnecting(val attempt: Int) : ConnectionState {
        init {
            require(attempt >= 1) { "attempt must start at 1: $attempt" }
        }
    }
    public data object Offline : ConnectionState
}
