package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.theme.appColors

/** $379 or ۳۷۹ دلار */
@Composable
fun priceString(amount: Int): String = stringResource(R.string.price_value, amount.grouped())

/** $379 or ۳۷۹, for places where the currency is already clear. */
@Composable
fun shortPriceString(amount: Int): String = stringResource(R.string.price_short, amount.grouped())

/** A price with a smaller currency word after the number. */
@Composable
fun Price(
    amount: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = Color.Unspecified,
) {
    val number = amount.grouped()
    val text = stringResource(R.string.price_value, number)
    val word = SpanStyle(
        fontFamily = MaterialTheme.typography.titleSmall.fontFamily,
        fontWeight = MaterialTheme.typography.titleSmall.fontWeight,
        fontSize = 13.sp,
    )
    Text(
        text = buildAnnotatedString {
            append(text)
            addStyle(word, text.indexOf(number) + number.length, text.length)
        },
        modifier = modifier,
        color = color,
        maxLines = 1,
        style = style,
    )
}

@Composable
fun OldPrice(
    amount: Int,
    modifier: Modifier = Modifier,
    text: String = shortPriceString(amount),
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        textDecoration = TextDecoration.LineThrough,
        maxLines = 1,
        style = MaterialTheme.typography.labelMedium,
    )
}

/** The price of a product with its old price, or that it is sold out. */
@Composable
fun ProductPrice(
    product: Product,
    modifier: Modifier = Modifier,
    oldPrice: Int = product.price,
) {
    if (product.inStock) {
        FlowRow(
            modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Price(product.finalPrice)
            if (oldPrice > product.finalPrice) OldPrice(oldPrice)
        }
    } else {
        Text(
            stringResource(R.string.out_of_stock),
            modifier,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
fun DiscountTag(percent: Int, modifier: Modifier = Modifier) {
    Tag(
        text = stringResource(R.string.percent, percent),
        modifier = modifier,
        color = MaterialTheme.appColors.deal,
        contentColor = MaterialTheme.appColors.onDeal,
    )
}
