package io.github.soheilrezvani.boerse.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.github.soheilrezvani.boerse.core.designsystem.theme.BoerseTheme
import io.github.soheilrezvani.boerse.core.designsystem.theme.Spacing
import io.github.soheilrezvani.boerse.core.model.AssetId
import io.github.soheilrezvani.boerse.core.model.Price


private const val NO_PRICE = "-"
private val MinRowHeight = 56.dp

@Composable
public fun AssetRow(
    assetId: AssetId,
    price: Price?,
    onClick: (AssetId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinRowHeight)
            .clickable { onClick(assetId) }
            .clearAndSetSemantics {
                contentDescription = assetRowDescription(assetId, price)
                role = Role.Button
            }
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(assetId.base, style = MaterialTheme.typography.titleMedium)
            Text(
                assetId.quote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (price != null) PriceText(price) else Text(NO_PRICE)
    }
}

internal fun assetRowDescription(assetId: AssetId, price: Price?): String {
    val pair = "${assetId.base} to ${assetId.quote}"
    return if (price == null) "$pair, price loading" else "$pair, ${price.value.toPlainString()}"
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Large font", fontScale = 2f)
@Composable
private fun AssetRowPreview() {
    BoerseTheme {
        Surface {
            Column {
                AssetRow(AssetId("BTC-USD"), Price.of("97234.50"), onClick = {})
                AssetRow(AssetId("ETH-USD"), price = null, onClick = {})
            }
        }
    }
}
