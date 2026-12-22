package io.github.soheilrezvani.boerse.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import io.github.soheilrezvani.boerse.core.designsystem.theme.BoerseTheme
import io.github.soheilrezvani.boerse.core.designsystem.theme.Spacing
import io.github.soheilrezvani.boerse.core.model.Price

private const val FLASH_MILLIS = 600
private const val FLASH_ALPHA = 0.25f

@Composable
public fun PriceText(
    price: Price,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val colors = BoerseTheme.priceColors
    val previous = remember { PreviousPrice() }
    val flash = remember { Animatable(Color.Transparent) }

    LaunchedEffect(price) {
        val target = when (priceDirection(previous.value, price)) {
            PriceDirection.Up -> colors.gain
            PriceDirection.Down -> colors.loss
            PriceDirection.Unchanged -> null
        }
        previous.value = price
        if (target != null) {
            flash.snapTo(target.copy(alpha = FLASH_ALPHA))
            flash.animateTo(Color.Transparent, tween(FLASH_MILLIS))
        }
    }
    Text(
        text = price.value.toPlainString(),
        modifier = modifier
            .drawBehind { drawRect(flash.value) }
            .padding(horizontal = Spacing.xs),
        style = style.copy(fontFeatureSettings = "tnum")

    )
}

/** Plain holder: writing it must not trigger recomposition. */
private class PreviousPrice(var value: Price? = null)

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Large font", fontScale = 2f)
@Composable
private fun PriceTextPreview() {
    BoerseTheme {
        Surface { PriceText(Price.of("97234.50")) }
    }
}
