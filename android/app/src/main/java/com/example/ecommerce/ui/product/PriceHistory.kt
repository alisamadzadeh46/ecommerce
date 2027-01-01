package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.size
import com.example.ecommerce.data.model.PricePoint
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.map

/** More points than this do not fit under each other on a phone. */
private const val CHART_POINTS = 6

/** One price of a product and how much it is above (or below) the price before it. */
data class PriceChange(val point: PricePoint, val difference: Int)

/** The prices of a product, from the oldest to the newest. */
class PriceHistory(prices: List<PricePoint>) {

    val points: List<PricePoint> = prices.sortedWith(compareBy({ it.date }, { it.id }))

    /** The newest prices, for the chart. */
    val recent: List<PricePoint> = points.takeLast(CHART_POINTS)

    /** From the newest to the oldest. The oldest price has no difference. */
    val changes: List<PriceChange> = points.mapIndexed { index, point ->
        PriceChange(point, if (index == 0) 0 else point.price - points[index - 1].price)
    }.asReversed()

    val hasChart: Boolean get() = recent.size > 1
    val lowest: Int get() = points.minOf { it.price }
    val highest: Int get() = points.maxOf { it.price }
    val average: Int get() = points.map { it.price }.average().roundToInt()
}
