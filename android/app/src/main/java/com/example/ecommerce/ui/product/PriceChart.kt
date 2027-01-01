package com.example.ecommerce.ui.product

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.PricePoint
import com.example.ecommerce.ui.common.grouped
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.common.toMonthName
import com.example.ecommerce.ui.common.toShortMonthName
import com.example.ecommerce.ui.theme.appColors
import kotlinx.coroutines.flow.first
import androidx.compose.ui.graphics.Path

/**
 * A line from the oldest price to the newest, with the months under it.
 * Time goes from left to right in every language.
 */
@Composable
fun PriceChart(points: List<PricePoint>, modifier: Modifier = Modifier, showValues: Boolean = false) {
    val colors = ChartColors(
        line = MaterialTheme.colorScheme.primary,
        last = MaterialTheme.appColors.deal,
        background = MaterialTheme.colorScheme.surface,
        axis = MaterialTheme.colorScheme.outlineVariant,
    )
    val label = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val lastLabel = label.copy(color = MaterialTheme.colorScheme.onSurface)
    val lastValue = MaterialTheme.typography.titleSmall
        .copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    val textMeasurer = rememberTextMeasurer()
    val description = stringResource(
        R.string.price_range,
        priceString(points.first().price),
        priceString(points.last().price),
    )

    Canvas(modifier.semantics { contentDescription = description }) {
        val months = points.mapIndexed { index, point ->
            // A month with more than one price is written once
            val isNew = index == 0 || points[index - 1].date.toMonthName() != point.date.toMonthName()
            val style = if (index == points.lastIndex) lastLabel else label
            textMeasurer.measure(if (isNew) point.date.toShortMonthName() else "", style)
        }
        val values = points.mapIndexed { index, point ->
            textMeasurer.measure(point.price.grouped(), if (index == points.lastIndex) lastValue else label)
        }
        val side = (months + values).maxOf { it.size.width } / 2f + 4.dp.toPx()
        val axisY = size.height - months.maxOf { it.size.height } - 10.dp.toPx()
        val valueSpace = if (showValues) values.maxOf { it.size.height } + 4.dp.toPx() else 0f
        val offsets = points.chartOffsets(
            left = side,
            right = size.width - side,
            top = 6.dp.toPx() + valueSpace,
            bottom = axisY - 12.dp.toPx() - valueSpace,
        )

        drawLine(colors.axis, Offset(0f, axisY), Offset(size.width, axisY), 1.dp.toPx())
        drawPrices(offsets, colors, withDots = showValues)
        offsets.forEachIndexed { index, offset ->
            val month = months[index]
            drawText(month, topLeft = Offset(offset.x - month.size.width / 2f, axisY + 8.dp.toPx()))
            if (showValues) {
                val value = values[index]
                val gap = 8.dp.toPx()
                val y = if (points.isLowAt(index)) offset.y + gap else offset.y - value.size.height - gap
                drawText(value, topLeft = Offset(offset.x - value.size.width / 2f, y))
            }
        }
    }
}

/** The line comes from above on both sides, so there is only room for the value under the point. */
private fun List<PricePoint>.isLowAt(index: Int): Boolean =
    index > 0 && this[index].price < this[index - 1].price &&
        (index == lastIndex || this[index].price < this[index + 1].price)

private class ChartColors(val line: Color, val last: Color, val background: Color, val axis: Color)

private fun List<PricePoint>.chartOffsets(left: Float, right: Float, top: Float, bottom: Float): List<Offset> {
    val low = minOf { it.price }
    val high = maxOf { it.price }
    return mapIndexed { index, point ->
        Offset(
            x = if (size == 1) (left + right) / 2 else left + (right - left) * index / (size - 1),
            y = if (high == low) (top + bottom) / 2 else top + (bottom - top) * (high - point.price) / (high - low),
        )
    }
}

private fun DrawScope.drawPrices(offsets: List<Offset>, colors: ChartColors, withDots: Boolean) {
    val path = Path().apply {
        moveTo(offsets.first().x, offsets.first().y)
        offsets.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(path, colors.line, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    if (withDots) {
        offsets.dropLast(1).forEach { offset ->
            drawCircle(colors.background, 4.dp.toPx(), offset)
            drawCircle(colors.line, 3.dp.toPx(), offset, style = Stroke(2.dp.toPx()))
        }
    }
    // Yellow on white is hard to see, so the last price also has a ring
    drawCircle(colors.background, 8.dp.toPx(), offsets.last())
    drawCircle(colors.last, 5.dp.toPx(), offsets.last())
    drawCircle(colors.line, 5.dp.toPx(), offsets.last(), style = Stroke(2.dp.toPx()))
}
