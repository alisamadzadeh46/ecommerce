package com.example.ecommerce.ui.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Rating
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.ButtonTone
import com.example.ecommerce.ui.common.PagePadding
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.Stars
import com.example.ecommerce.ui.common.pageWidth
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.common.toMonthName
import com.example.ecommerce.ui.common.toScore
import com.example.ecommerce.ui.common.toShortDate
import com.example.ecommerce.ui.navigation.Tab
import com.example.ecommerce.ui.theme.appColors
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val LOW_STOCK = 5

@Composable
internal fun ProductContent(
    content: ProductContent,
    onProperties: () -> Unit,
    onPriceChart: () -> Unit,
    onWriteComment: () -> Unit,
) {
    val product = content.product
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { Gallery(content.photos, product.title) }
        item { Summary(product, content.comments.size, Modifier.pageWidth().padding(vertical = 8.dp)) }
        if (content.prices.hasChart) {
            item { PriceCard(product, content.prices, onPriceChart, Modifier.pageWidth()) }
        }
        item { Facts(product, Modifier.pageWidth()) }
        item {
            Column(Modifier.pageWidth(), Arrangement.spacedBy(12.dp)) {
                if (product.detail.isNotBlank()) About(product.detail)
                AppButton(
                    stringResource(R.string.all_properties),
                    onProperties,
                    Modifier.fillMaxWidth(),
                    tone = ButtonTone.SOFT,
                )
            }
        }
        if (content.ratings.isNotEmpty()) item { Ratings(content.ratings, Modifier.pageWidth()) }
        item {
            Column(Modifier.pageWidth()) {
                SectionTitle(
                    stringResource(R.string.comments),
                    link = stringResource(R.string.write_comment),
                    onLink = onWriteComment,
                )
                if (content.comments.isEmpty()) SecondaryText(stringResource(R.string.comments_empty))
            }
        }
        items(content.comments, key = { it.id }) { CommentCard(it, Modifier.pageWidth()) }
    }
}

@Composable
private fun SecondaryText(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun Gallery(photos: List<String>, title: String) {
    val pagerState = rememberPagerState { photos.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.background(MaterialTheme.appColors.photo), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pagerState) { page ->
            ProductPhoto(
                photos[page],
                Modifier.fillMaxWidth().height(272.dp),
                description = title,
                shape = RectangleShape,
            )
        }
        if (photos.size > 1) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = PagePadding, vertical = 16.dp),
                Arrangement.spacedBy(8.dp),
            ) {
                photos.forEachIndexed { index, photo ->
                    Thumbnail(
                        photo = photo,
                        description = stringResource(R.string.photo_number, index + 1, photos.size),
                        selected = index == pagerState.currentPage,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun Thumbnail(photo: String, description: String, selected: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.appColors.onPhoto
    val border = if (selected) BorderStroke(2.dp, color) else BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ProductPhoto(
        photo,
        Modifier
            .size(60.dp, 48.dp)
            .border(border, MaterialTheme.shapes.small)
            .selectable(selected, role = Role.Tab, onClick = onClick),
        description = description,
        padding = 4.dp,
        shape = MaterialTheme.shapes.small,
    )
}

@Composable
private fun Summary(product: Product, commentCount: Int, modifier: Modifier = Modifier) {
    Column(modifier, Arrangement.spacedBy(8.dp)) {
        Text(product.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        if (product.score > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_star),
                    contentDescription = stringResource(R.string.score),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.appColors.star,
                )
                Text(product.score.toScore(), style = MaterialTheme.typography.titleSmall)
                if (commentCount > 0) {
                    SecondaryText(pluralStringResource(R.plurals.comment_count, commentCount, commentCount))
                }
            }
        }
        if (product.description.isNotBlank()) SecondaryText(product.description)
        if (product.amount in 1..LOW_STOCK) {
            Text(
                stringResource(R.string.low_stock, product.amount),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}

@Composable
private fun PriceCard(product: Product, prices: PriceHistory, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val oldest = prices.recent.first()
    val difference = prices.recent.last().price - oldest.price
    Box(modifier) {
        AppCard(onClick = onClick) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(if (product.isLowestPrice) R.string.lowest_price else R.string.price_chart),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (difference != 0) {
                        Text(
                            stringResource(
                                if (difference < 0) R.string.less_than_in else R.string.more_than_in,
                                priceString(abs(difference)),
                                oldest.date.toMonthName(),
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PriceChart(prices.recent, Modifier.fillMaxWidth().height(128.dp))
        }
    }
}

@Composable
private fun Facts(product: Product, modifier: Modifier = Modifier) {
    val facts = listOf(
        Triple(R.drawable.ic_color, R.string.color, product.color),
        Triple(R.drawable.ic_warranty, R.string.warranty, product.warranty),
        Triple(R.drawable.ic_gift, R.string.club, product.club),
    ).filter { (_, _, value) -> value.isNotBlank() }
    Row(modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp)) {
        facts.forEach { (icon, label, value) ->
            AppCard(Modifier.weight(1f).fillMaxHeight(), padding = PaddingValues(12.dp), spacing = 4.dp) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(label),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(value, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun About(text: String) {
    Column {
        SectionTitle(stringResource(R.string.about_product))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Ratings(ratings: List<Rating>, modifier: Modifier = Modifier) {
    Column(modifier) {
        SectionTitle(stringResource(R.string.ratings))
        ratings.forEach { rating ->
            Row(
                Modifier.padding(vertical = 6.dp),
                Arrangement.spacedBy(12.dp),
                Alignment.CenterVertically,
            ) {
                Text(
                    rating.title,
                    Modifier.widthIn(min = 70.dp, max = 140.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LinearProgressIndicator(
                    progress = { rating.value / 5 },
                    modifier = Modifier.weight(1f).height(8.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
                Text(rating.value.toScore(), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun CommentCard(comment: Comment, modifier: Modifier = Modifier) {
    Box(modifier) {
        AppCard(spacing = 6.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    Text(
                        comment.username,
                        Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Stars(comment.score)
                }
                Text(
                    comment.date.toShortDate(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
