package com.example.ecommerce.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.CategoryIcon
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageHost
import com.example.ecommerce.ui.common.PagePadding
import com.example.ecommerce.ui.common.ProductCard
import com.example.ecommerce.ui.common.ProductGridCells
import com.example.ecommerce.ui.common.ProductPrice
import com.example.ecommerce.ui.common.ProductRow
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.barInsets
import com.example.ecommerce.ui.common.isWideWindow
import com.example.ecommerce.ui.common.pageInsets
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.theme.appColors
import kotlinx.coroutines.flow.take
import org.koin.androidx.compose.koinViewModel

/** How many price drops fit next to the banner of a tablet. */
private const val WIDE_CHEAPER_COUNT = 4

@Composable
fun HomeScreen(
    onSearch: () -> Unit,
    onCategory: (Category) -> Unit,
    onProduct: (Int) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    Scaffold(
        topBar = {
            SearchBox(
                onSearch,
                Modifier.windowInsetsPadding(barInsets).padding(horizontal = PagePadding, vertical = 12.dp),
            )
        },
        snackbarHost = { MessageHost(viewModel) },
        contentWindowInsets = pageInsets,
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { HomeContent(it, onCategory, onProduct) }
    }
}

@Composable
private fun HomeContent(content: HomeContent, onCategory: (Category) -> Unit, onProduct: (Int) -> Unit) {
    val isWide = isWideWindow()
    LazyVerticalGrid(
        columns = ProductGridCells,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = PagePadding, end = PagePadding, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isWide) {
            line("top") { WideTop(content, onProduct) }
            line("categories") { WideCategories(content.categories, onCategory) }
        } else {
            if (content.sliders.isNotEmpty()) line("banners") {
                Banners(content.sliders, onProduct, Modifier.fullBleed())
            }
            line("categories") { Categories(content.categories, onCategory) }
            if (content.cheaper.isNotEmpty()) line("cheaper") { Cheaper(content.cheaper, onProduct) }
        }
        line("title") { SectionTitle(stringResource(R.string.popular_products)) }
        items(content.products, key = { it.id }) { product ->
            ProductCard(product, onClick = { onProduct(product.id) })
        }
    }
}

/** An item as wide as the page. */
private fun LazyGridScope.line(key: String, content: @Composable () -> Unit) =
    item(key, span = { GridItemSpan(maxLineSpan) }) { content() }

/** Takes the side padding of the page back, so a row can scroll to the edge of the screen. */
private fun Modifier.fullBleed() = layout { measurable, constraints ->
    val side = PagePadding.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = 2 * side))
    layout(placeable.width - 2 * side, placeable.height) { placeable.place(-side, 0) }
}

@Composable
private fun SearchBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(onClick, modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, contentColor = color) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            Arrangement.spacedBy(12.dp),
            Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            Text(stringResource(R.string.search_hint), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun Categories(categories: List<Category>, onCategory: (Category) -> Unit) {
    LazyRow(
        modifier = Modifier.fullBleed(),
        contentPadding = PaddingValues(horizontal = PagePadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(categories, key = { it.id }) { category ->
            Column(
                modifier = Modifier
                    .width(64.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(role = Role.Button) { onCategory(category) },
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(64.dp).background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large),
                    Alignment.Center,
                ) {
                    CategoryIcon(category, MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = category.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun Cheaper(products: List<Product>, onProduct: (Int) -> Unit) {
    Column {
        SectionTitle(stringResource(R.string.just_got_cheaper))
        LazyRow(
            modifier = Modifier.fullBleed(),
            contentPadding = PaddingValues(horizontal = PagePadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(products, key = { it.id }) { product ->
                CheaperCard(product, onClick = { onProduct(product.id) }, Modifier.width(290.dp))
            }
        }
    }
}

@Composable
private fun CheaperCard(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, onClick, padding = PaddingValues(12.dp)) {
        ProductRow(product, photoSize = 92.dp, titleLines = 1) {
            ProductPrice(product, oldPrice = product.highestPrice)
            Tag(
                text = stringResource(R.string.cheaper_by, priceString(product.priceDrop)),
                color = MaterialTheme.appColors.dealContainer,
                contentColor = MaterialTheme.appColors.onDealContainer,
            )
        }
    }
}

@Composable
private fun WideTop(content: HomeContent, onProduct: (Int) -> Unit) {
    val cheaper = content.cheaper.take(WIDE_CHEAPER_COUNT).chunked(2)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (content.sliders.isNotEmpty()) Banners(content.sliders, onProduct, Modifier.weight(1f), isInset = false)
        if (cheaper.isNotEmpty()) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(12.dp)) {
                cheaper.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { CheaperCard(it, onClick = { onProduct(it.id) }, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WideCategories(categories: List<Category>, onCategory: (Category) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        categories.forEach { category ->
            Surface({ onCategory(category) }, Modifier.weight(1f), shape = MaterialTheme.shapes.large) {
                Row(
                    Modifier.padding(16.dp),
                    Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    Alignment.CenterVertically,
                ) {
                    CategoryIcon(category, MaterialTheme.colorScheme.primary)
                    Text(category.title, maxLines = 1, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
