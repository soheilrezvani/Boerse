package io.github.soheilrezvani.boerse.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
public data class PriceColors(
    val gain: Color,
    val loss: Color,
    val neutral: Color,
)

internal val LightPriceColors = PriceColors(
    gain = Color(0xFF1B7F3B),
    loss = Color(0xFFC62828),
    neutral = Color(0xFF44474E),
)

internal val DarkPriceColors = PriceColors(
    gain = Color(0xFF4CC37A),
    loss = Color(0xFFFF6B6B),
    neutral = Color(0xFFC4C6D0),
)

internal val LocalPriceColors = staticCompositionLocalOf { LightPriceColors }
