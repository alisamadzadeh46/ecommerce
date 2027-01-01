package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ecommerce.data.model.Product

/** Two columns on a phone. The cards are bigger when there is a lot of space. */
object ProductGridCells : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val minSize = if (availableSize.toDp() < 840.dp) 136.dp else 220.dp
        return with(GridCells.Adaptive(minSize)) { calculateCrossAxisCellSizes(availableSize, spacing) }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, onClick, padding = PaddingValues(0.dp), spacing = 0.dp) {
        Box {
            ProductPhoto(
                product.image,
                Modifier.fillMaxWidth().height(136.dp),
                shape = MaterialTheme.shapes.large,
                faded = !product.inStock,
            )
            if (product.discount > 0 && product.inStock) {
                DiscountTag(product.discount, Modifier.align(Alignment.TopStart).padding(8.dp))
            }
        }
        Column(Modifier.padding(12.dp), Arrangement.spacedBy(6.dp)) {
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            ProductPrice(product, Modifier.heightIn(min = 28.dp).wrapContentHeight())
        }
    }
}

@Composable
fun ProductGrid(
    products: List<Product>,
    onProduct: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(start = PagePadding, end = PagePadding, bottom = 24.dp),
    header: @Composable (() -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = ProductGridCells,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) item(span = { GridItemSpan(maxLineSpan) }) { header() }
        items(products, key = { it.id }) { product ->
            ProductCard(product, onClick = { onProduct(product.id) })
        }
    }
}

/** A photo with the name and price of a product next to it. */
@Composable
fun ProductRow(
    product: Product,
    modifier: Modifier = Modifier,
    photoSize: Dp = 72.dp,
    titleLines: Int = 2,
    faded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = { ProductPrice(product) },
) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        ProductPhoto(product.image, Modifier.size(photoSize), padding = 4.dp, faded = faded)
        Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
            Text(
                product.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = titleLines,
                overflow = TextOverflow.Ellipsis,
            )
            content()
        }
    }
}
