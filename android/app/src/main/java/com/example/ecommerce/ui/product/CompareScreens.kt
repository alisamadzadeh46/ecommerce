package com.example.ecommerce.ui.product

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductGrid
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.toPrice
import com.example.ecommerce.ui.common.toScore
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
            LazyColumn(Modifier.fillMaxSize()) {
                item {
                    Row(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
                        ComparedProduct(first, Modifier.weight(1f).clickable { onProduct(first.id) })
                        ComparedProduct(second, Modifier.weight(1f).clickable { onProduct(second.id) })
                    }
                }
                item {
                    CompareRow(
                        stringResource(R.string.price),
                        first.finalPrice.toPrice(),
                        second.finalPrice.toPrice(),
                    )
                }
                if (first.score > 0 || second.score > 0) {
                    item { CompareRow(stringResource(R.string.score), first.scoreText, second.scoreText) }
                }
                item { CompareRow(stringResource(R.string.color), first.color, second.color) }
                item { CompareRow(stringResource(R.string.warranty), first.warranty, second.warranty) }
                items(comparison.properties) { CompareRow(it.title, it.first, it.second) }
            }
        }
    }
}

private val Product.scoreText: String? get() = if (score > 0) score.toScore() else null

@Composable
private fun ComparedProduct(product: Product, modifier: Modifier = Modifier) {
    Column(modifier, Arrangement.spacedBy(8.dp)) {
        ProductPhoto(product.image, Modifier.fillMaxWidth().height(140.dp).clip(MaterialTheme.shapes.medium))
        Text(product.title, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun CompareRow(title: String, first: String?, second: String?) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        HorizontalDivider()
        Text(
            title,
            Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.padding(top = 2.dp, bottom = 10.dp), Arrangement.spacedBy(16.dp)) {
            val none = stringResource(R.string.no_value)
            Text(first ?: none, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(second ?: none, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
