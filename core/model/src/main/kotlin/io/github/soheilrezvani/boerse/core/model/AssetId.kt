package io.github.soheilrezvani.boerse.core.model

@JvmInline
public value class AssetId(public val value: String) {
    init {
        require(PATTERN.matches(value)) { "Invalid asset id: $value" }
    }

    // such as `BTC-USD`
    public val base: String get() = value.substringBefore("-")
    public val quote: String get() = value.substringAfter("-")

    override fun toString(): String = value

    private companion object {
        val PATTERN = Regex("^[A-Z0-9]{2,10}-[A-Z]{3,5}\$")
    }
}
