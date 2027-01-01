package com.example.ecommerce.ui.product

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.PricePoint
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.common.toPrice
import com.example.ecommerce.ui.navigation.PriceChartRoute
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate

class PriceChartViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<List<PricePoint>>() {

    private val productId = savedStateHandle.toRoute<PriceChartRoute>().productId

    init {
        load()
    }

    /** From the oldest price to the newest. */
    override suspend fun fetch(): Result<List<PricePoint>> =
        repository.prices(productId).map { prices -> prices.sortedWith(compareBy({ it.date }, { it.id })) }
}

@Composable
fun PriceChartScreen(onBack: () -> Unit, viewModel: PriceChartViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.price_chart), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { prices ->
            if (prices.isEmpty()) {
                MessageBox(stringResource(R.string.prices_empty), R.drawable.ic_chart)
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    if (prices.size > 1) {
                        item {
                            PriceChart(prices, Modifier.fillMaxWidth().height(240.dp).padding(vertical = 16.dp))
                            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), Arrangement.SpaceBetween) {
                                DateLabel(prices.first())
                                DateLabel(prices.last())
                            }
                        }
                    }
                    items(prices.asReversed(), key = { it.id }) { point ->
                        LabelRow(point.date.toDisplayDate(), point.price.toPrice())
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DateLabel(point: PricePoint) {
    Text(
        point.date.toDisplayDate(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Time always goes from the start of the line of text to its end, so it is mirrored in Persian. */
@Composable
private fun PriceChart(prices: List<PricePoint>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val textMeasurer = rememberTextMeasurer()
    val low = prices.minOf { it.price }
    val high = prices.maxOf { it.price }
    val description = stringResource(R.string.price_range, low.toPrice(), high.toPrice())

    Canvas(modifier.semantics { contentDescription = description }) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val labels = listOf(high, (low + high) / 2, low).distinct().map { textMeasurer.measure(it.toPrice(), labelStyle) }
        val labelWidth = labels.maxOf { it.size.width } + 8.dp.toPx()
        val radius = 4.dp.toPx()
        val top = labels.first().size.height / 2f
        val chartHeight = size.height - 2 * top
        val start = labelWidth + radius
        val chartWidth = size.width - start - radius

        fun mirrored(x: Float) = if (isRtl) size.width - x else x

        labels.forEachIndexed { index, label ->
            val y = if (labels.size == 1) size.height / 2 else top + chartHeight * index / (labels.size - 1)
            drawLine(gridColor, Offset(mirrored(labelWidth), y), Offset(mirrored(size.width), y), 1.dp.toPx())
            val x = if (isRtl) size.width - label.size.width else 0f
            drawText(label, topLeft = Offset(x, y - label.size.height / 2))
        }

        val firstDay = LocalDate.parse(prices.first().date).toEpochDay()
        val days = LocalDate.parse(prices.last().date).toEpochDay() - firstDay
        val points = prices.mapIndexed { index, point ->
            // Prices of one day are put next to each other
            val position = if (days == 0L) {
                index / (prices.size - 1f)
            } else {
                (LocalDate.parse(point.date).toEpochDay() - firstDay) / days.toFloat()
            }
            val y = if (high == low) size.height / 2 else top + chartHeight * (high - point.price) / (high - low)
            Offset(mirrored(start + chartWidth * position), y)
        }
        // A price stays the same until the next change, so the line has steps
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.zipWithNext { before, after ->
                lineTo(after.x, before.y)
                lineTo(after.x, after.y)
            }
        }
        drawPath(path, lineColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        points.forEach { drawCircle(lineColor, radius, it) }
    }
}
