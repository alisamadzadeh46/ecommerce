package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R

/** Changes how many of a product are in the cart. Going below one removes the product. */
@Composable
fun QuantityStepper(count: Int, max: Int, enabled: Boolean, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier, MaterialTheme.shapes.medium, MaterialTheme.colorScheme.surfaceVariant) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (count > 1) {
                AppIconButton(
                    R.drawable.ic_remove,
                    stringResource(R.string.less),
                    { onChange(count - 1) },
                    enabled = enabled,
                )
            } else {
                AppIconButton(
                    R.drawable.ic_delete,
                    stringResource(R.string.remove),
                    { onChange(0) },
                    enabled = enabled,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            Text(
                text = count.grouped(),
                modifier = Modifier.widthIn(min = 24.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
            )
            AppIconButton(
                R.drawable.ic_add,
                stringResource(R.string.more_items),
                { onChange(count + 1) },
                enabled = enabled && count < max,
            )
        }
    }
}
