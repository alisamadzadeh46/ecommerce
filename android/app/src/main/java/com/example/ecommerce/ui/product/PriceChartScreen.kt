package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.remote.apiCall
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LinePadding
import com.example.ecommerce.ui.common.LinesCard
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.Price
import com.example.ecommerce.ui.common.ProductPrice
import com.example.ecommerce.ui.common.ProductRow
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.common.shortPriceString
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.navigation.PriceChartRoute
import com.example.ecommerce.ui.theme.appColors
import kotlin.math.abs
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel

data class PricePage(val product: Product, val history: PriceHistory)

class PriceChartViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<PricePage>() {

    private val productId = savedStateHandle.toRoute<PriceChartRoute>().productId

    init {
        load()
    }

    override suspend fun fetch(): Result<PricePage> = apiCall {
        coroutineScope {
            val product = async { repository.product(productId) }
            val prices = async { repository.prices(productId) }
            PricePage(product.await().getOrThrow().products.first(), PriceHistory(prices.await().getOrThrow()))
        }
    }
}

@Composable
fun PriceChartScreen(onBack: () -> Unit, viewModel: PriceChartViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.price_chart), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { (product, history) ->
            if (history.points.isEmpty()) {
                MessageBox(stringResource(R.string.prices_empty), R.drawable.ic_chart)
            } else {
                PageList {
                    item { ProductLine(product) }
                    if (history.hasChart) {
                        item {
                            AppCard {
                                PriceChart(history.recent, Modifier.fillMaxWidth().height(230.dp), showValues = true)
                            }
                        }
                        item { PriceNumbers(history) }
                    }
                    item {
                        SectionTitle(stringResource(R.string.price_changes))
                        LinesCard(history.changes) { PriceChangeRow(it, Modifier.padding(LinePadding)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductLine(product: Product) {
    ProductRow(product) {
        if (product.isLowestPrice) {
            Text(
                stringResource(R.string.lowest_price),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            ProductPrice(product)
        }
    }
}

@Composable
private fun PriceNumbers(history: PriceHistory) {
    val numbers = listOf(
        R.string.price_lowest to history.lowest,
        R.string.price_average to history.average,
        R.string.price_highest to history.highest,
    )
    Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp)) {
        numbers.forEach { (title, price) ->
            AppCard(Modifier.weight(1f).fillMaxHeight(), padding = PaddingValues(12.dp), spacing = 4.dp) {
                Text(
                    stringResource(title),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Price(price)
            }
        }
    }
}

@Composable
private fun PriceChangeRow(change: PriceChange, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Text(change.point.date.toDisplayDate(), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        val amount = shortPriceString(abs(change.difference))
        if (change.difference < 0) {
            Tag(stringResource(R.string.price_less, amount))
        } else if (change.difference > 0) {
            Tag(
                stringResource(R.string.price_more, amount),
                color = MaterialTheme.appColors.dealContainer,
                contentColor = MaterialTheme.appColors.onDealContainer,
            )
        }
        Text(
            priceString(change.point.price),
            Modifier.widthIn(min = 84.dp),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
