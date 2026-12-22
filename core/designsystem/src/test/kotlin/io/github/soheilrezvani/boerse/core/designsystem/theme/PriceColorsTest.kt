package io.github.soheilrezvani.boerse.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Test

class PriceColorsTest {

    private fun contrast(a: Color, b: Color): Double {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    @Test
    fun `gain and loss are distinct in both themes`() {
        assertNotEquals(LightPriceColors.gain, LightPriceColors.loss)
        assertNotEquals(DarkPriceColors.gain, DarkPriceColors.loss)
    }

    @Test
    fun `price colors meet WCAG AA contrast on the light background`() {
        with(LightPriceColors) {
            listOf(gain, loss, neutral).forEach {
                assertTrue(contrast(it, LightColors.background) >= 4.5, "low contrast: $it")
            }
        }
    }

    @Test
    fun `price colors meet WCAG AA contrast on the dark background`() {
        with(DarkPriceColors) {
            listOf(gain, loss, neutral).forEach {
                assertTrue(contrast(it, DarkColors.background) >= 4.5, "low contrast: $it")
            }
        }
    }
}
