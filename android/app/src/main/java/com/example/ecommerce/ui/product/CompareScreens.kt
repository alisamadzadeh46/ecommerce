package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LinePadding
import com.example.ecommerce.ui.common.LinesCard
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.ProductGrid
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.ProductPrice
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.toScore
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel

/** Asks for the second product of the comparison. */
@Composable
fun ComparePickerScreen(
    onBack: () -> Unit,
    onPicked: (first: Int, second: Int) -> Unit,
    viewModel: ComparePickerViewModel = koinViewModel(),
) {
    AppScaffold(stringResource(R.string.compare_with), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { products ->
            if (products.isEmpty()) {
                MessageBox(stringResource(R.string.compare_empty), R.drawable.ic_compare)
            } else {
                ProductGrid(products, onProduct = { onPicked(viewModel.productId, it) })
            }
        }
    }
}

@Composable
fun CompareScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: CompareViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.compare), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { comparison ->
            val (first, second) = comparison
            val groups = listOf(generalGroup(first, second)) + comparison.groups
            PageList {
                item {
                    Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(12.dp)) {
                        val card = Modifier.weight(1f).fillMaxHeight()
                        ComparedProduct(first, first.finalPrice < second.finalPrice, onProduct, card)
                        ComparedProduct(second, second.finalPrice < first.finalPrice, onProduct, card)
                    }
                }
                items(groups) { group ->
                    if (group.title.isNotEmpty()) SectionTitle(group.title)
                    LinesCard(group.properties) { ComparedValues(it, Modifier.padding(LinePadding)) }
                }
            }
        }
    }
}

/** What the shop knows about every product. */
@Composable
private fun generalGroup(first: Product, second: Product) = ComparedGroup(
    title = stringResource(R.string.general),
    properties = listOf(
        ComparedProperty(stringResource(R.string.score), scoreText(first), scoreText(second)),
        ComparedProperty(stringResource(R.string.color), first.color, second.color),
        ComparedProperty(stringResource(R.string.warranty), first.warranty, second.warranty),
    ),
)

@Composable
private fun scoreText(product: Product): String =
    if (product.score > 0) {
        stringResource(R.string.score_text, product.score.toScore())
    } else {
        stringResource(R.string.no_comments)
    }

@Composable
private fun ComparedProduct(
    product: Product,
    isCheaper: Boolean,
    onProduct: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier, onClick = { onProduct(product.id) }, padding = PaddingValues(12.dp), spacing = 8.dp) {
        ProductPhoto(product.image, Modifier.fillMaxWidth().height(112.dp), padding = 4.dp, faded = !product.inStock)
        Text(product.title, style = MaterialTheme.typography.titleSmall)
        ProductPrice(product)
        if (isCheaper && product.inStock) Tag(stringResource(R.string.cheaper))
    }
}

@Composable
private fun ComparedValues(property: ComparedProperty, modifier: Modifier = Modifier) {
    Column(modifier, Arrangement.spacedBy(4.dp)) {
        Text(
            property.title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(property.first, property.second).forEach { value ->
                Text(
                    value.orEmpty().ifBlank { stringResource(R.string.no_value) },
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}
