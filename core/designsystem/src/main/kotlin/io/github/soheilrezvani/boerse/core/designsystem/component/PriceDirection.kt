package io.github.soheilrezvani.boerse.core.designsystem.component

import io.github.soheilrezvani.boerse.core.model.Price


internal enum class PriceDirection { Up, Down, Unchanged }

internal fun priceDirection(previous: Price?, current: Price): PriceDirection = when {
    previous == null -> PriceDirection.Unchanged
    current > previous -> PriceDirection.Up
    current < previous -> PriceDirection.Down
    else -> PriceDirection.Unchanged
}
