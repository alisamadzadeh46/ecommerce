package com.example.ecommerce.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Slider
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageHost
import com.example.ecommerce.ui.common.PagerDots
import com.example.ecommerce.ui.common.ProductCard
import com.example.ecommerce.ui.common.ProductGridCells
import com.example.ecommerce.ui.common.SectionTitle
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

private const val SLIDE_TIME = 5_000L

@Composable
fun HomeScreen(
    onSearch: () -> Unit,
    onCategory: (Category) -> Unit,
    onProduct: (Int) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    Scaffold(
        topBar = { SearchBox(onSearch, Modifier.statusBarsPadding().padding(16.dp)) },
        snackbarHost = { MessageHost(viewModel) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { HomeContent(it, onCategory, onProduct) }
    }
}

@Composable
private fun HomeContent(content: HomeContent, onCategory: (Category) -> Unit, onProduct: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = ProductGridCells,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (content.sliders.isNotEmpty()) fullLine("sliders") { Sliders(content.sliders) }
        fullLine("categories") { Categories(content.categories, onCategory) }
        if (content.offers.isNotEmpty()) fullLine("offers") { Offers(content.offers, onProduct) }
        fullLine("title") { SectionTitle(stringResource(R.string.popular_products), Modifier.padding(top = 8.dp)) }
        items(content.products, key = { it.id }) { product ->
            ProductCard(product, onClick = { onProduct(product.id) })
        }
    }
}

private fun LazyGridScope.fullLine(key: String, content: @Composable () -> Unit) =
    item(key, span = { GridItemSpan(maxLineSpan) }) { content() }

@Composable
private fun SearchBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(Modifier.padding(12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            Text(stringResource(R.string.search_hint))
        }
    }
}

@Composable
private fun Sliders(sliders: List<Slider>) {
    val pagerState = rememberPagerState { sliders.size }
    // Starts counting again after every page change, also when the user swipes
    LaunchedEffect(pagerState.settledPage) {
        delay(SLIDE_TIME)
        pagerState.animateScrollToPage((pagerState.settledPage + 1) % sliders.size)
    }
    Box(Modifier.clip(MaterialTheme.shapes.large)) {
        HorizontalPager(pagerState) { page ->
            AsyncImage(
                model = sliders[page].image,
                contentDescription = sliders[page].name,
                modifier = Modifier.fillMaxWidth().aspectRatio(2f).background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop,
            )
        }
        PagerDots(pagerState, Modifier.align(Alignment.BottomCenter).padding(8.dp))
    }
}

@Composable
private fun Categories(categories: List<Category>, onCategory: (Category) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories, key = { it.id }) { category ->
            Column(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onCategory(category) }
                    .width(76.dp)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CategoryIcon(category)
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun CategoryIcon(category: Category, modifier: Modifier = Modifier) {
    Box(
        modifier.size(56.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
        Alignment.Center,
    ) {
        AsyncImage(
            model = category.image,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            // The icons are black lines, so they take the color of the theme
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer),
        )
    }
}

@Composable
private fun Offers(products: List<Product>, onProduct: (Int) -> Unit) {
    Column(
        Modifier.clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.primaryContainer)
            .padding(vertical = 16.dp),
        Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.amazing_offers),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(products, key = { it.id }) { product ->
                ProductCard(product, onClick = { onProduct(product.id) }, modifier = Modifier.width(170.dp))
            }
        }
    }
}
