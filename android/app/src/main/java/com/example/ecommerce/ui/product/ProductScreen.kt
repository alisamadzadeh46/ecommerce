package com.example.ecommerce.ui.product

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Rating
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.DiscountBadge
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.OldPrice
import com.example.ecommerce.ui.common.PagerDots
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.QuantityStepper
import com.example.ecommerce.ui.common.Score
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.Stars
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.common.toPrice
import com.example.ecommerce.ui.common.toScore
import org.koin.androidx.compose.koinViewModel

private const val LOW_STOCK = 5

@Composable
fun ProductScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onCart: () -> Unit,
    onProperties: (Int) -> Unit,
    onPriceChart: (Int) -> Unit,
    onCompare: (Int) -> Unit,
    onWriteComment: (Int) -> Unit,
    viewModel: ProductViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val cartItem by viewModel.cartItem.collectAsStateWithLifecycle()
    val product = state.dataOrNull?.product
    // These buttons need an account
    val signedIn: (() -> Unit) -> Unit = { action -> if (isLoggedIn) action() else onLogin() }

    AppScaffold(
        title = "",
        onBack = onBack,
        viewModel = viewModel,
        actions = {
            if (product != null) {
                FavoriteButton(product.isFavorite, onClick = { signedIn(viewModel::toggleFavorite) })
                MoreMenu(product, onPriceChart = { onPriceChart(product.id) }, onCompare = { onCompare(product.id) })
            }
        },
        bottomBar = {
            if (product != null) {
                CartBar(
                    product = product,
                    cartItem = cartItem,
                    busy = busy,
                    onAdd = { signedIn(viewModel::addToCart) },
                    onCount = viewModel::setCount,
                    onCart = onCart,
                )
            }
        },
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { content ->
            ProductContent(
                content = content,
                onProperties = { onProperties(content.product.id) },
                onWriteComment = { signedIn { onWriteComment(content.product.id) } },
            )
        }
    }
}

@Composable
private fun FavoriteButton(favorite: Boolean, onClick: () -> Unit) {
    if (favorite) {
        AppIconButton(
            R.drawable.ic_favorite,
            stringResource(R.string.remove_favorite),
            onClick,
            tint = MaterialTheme.colorScheme.primary,
        )
    } else {
        AppIconButton(R.drawable.ic_favorite_border, stringResource(R.string.add_favorite), onClick)
    }
}

@Composable
private fun MoreMenu(product: Product, onPriceChart: () -> Unit, onCompare: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    @Composable
    fun Item(text: Int, icon: Int, onClick: () -> Unit) = DropdownMenuItem(
        text = { Text(stringResource(text)) },
        onClick = {
            expanded = false
            onClick()
        },
        leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
    )

    Box {
        AppIconButton(R.drawable.ic_more, stringResource(R.string.more), onClick = { expanded = true })
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            Item(R.string.price_chart, R.drawable.ic_chart, onPriceChart)
            Item(R.string.compare, R.drawable.ic_compare, onCompare)
            Item(R.string.share, R.drawable.ic_share) { context.share(product) }
        }
    }
}

private fun Context.share(product: Product) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "${product.title} - ${product.finalPrice.toPrice()}")
    startActivity(Intent.createChooser(intent, null))
}

@Composable
private fun CartBar(
    product: Product,
    cartItem: CartItem?,
    busy: Boolean,
    onAdd: () -> Unit,
    onCount: (Int) -> Unit,
    onCart: () -> Unit,
) {
    BottomAction {
        Column(Modifier.weight(1f)) {
            if (product.discount > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OldPrice(product.price)
                    DiscountBadge(product.discount)
                }
            }
            Text(product.finalPrice.toPrice(), style = MaterialTheme.typography.titleLarge)
        }
        if (cartItem != null) {
            TextButton(onCart) { Text(stringResource(R.string.view_cart)) }
            QuantityStepper(cartItem.count, product.amount, enabled = !busy, onChange = onCount)
        } else {
            BusyButton(
                text = stringResource(if (product.inStock) R.string.add_to_cart else R.string.out_of_stock),
                busy = busy,
                onClick = onAdd,
                enabled = product.inStock,
            )
        }
    }
}

@Composable
private fun ProductContent(content: ProductContent, onProperties: () -> Unit, onWriteComment: () -> Unit) {
    val product = content.product
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Gallery(content.photos, product.title) }
        item {
            Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
                Text(product.title, style = MaterialTheme.typography.headlineSmall)
                if (product.score > 0) Score(product.score)
                if (product.description.isNotBlank()) {
                    Text(product.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (product.amount in 1..LOW_STOCK) {
                    Text(stringResource(R.string.low_stock, product.amount), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item { Facts(product) }
        item {
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.properties)) },
                modifier = Modifier.clickable(onClick = onProperties),
                trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null) },
            )
            HorizontalDivider()
        }
        if (product.detail.isNotBlank()) {
            item {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    SectionTitle(stringResource(R.string.about_product))
                    Text(product.detail, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (content.ratings.isNotEmpty()) item { Ratings(content.ratings) }
        item { CommentsHeader(content.comments.size, onWriteComment) }
        items(content.comments, key = { it.id }) { CommentRow(it) }
    }
}

@Composable
private fun Gallery(photos: List<String>, title: String) {
    val pagerState = rememberPagerState { photos.size }
    Box {
        HorizontalPager(pagerState) { page ->
            ProductPhoto(photos[page], Modifier.fillMaxWidth().height(300.dp), description = title, padding = 24.dp)
        }
        PagerDots(pagerState, Modifier.align(Alignment.BottomCenter).padding(12.dp))
    }
}

@Composable
private fun Facts(product: Product) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
        Fact(R.drawable.ic_palette, R.string.color, product.color)
        Fact(R.drawable.ic_warranty, R.string.warranty, product.warranty)
        if (product.club.isNotBlank()) Fact(R.drawable.ic_star, R.string.club, product.club)
    }
}

@Composable
private fun Fact(icon: Int, label: Int, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(label), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value)
    }
}

@Composable
private fun Ratings(ratings: List<Rating>) {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
        SectionTitle(stringResource(R.string.ratings))
        ratings.forEach { rating ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rating.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(
                    progress = { rating.value / 5 },
                    modifier = Modifier.weight(1f),
                    drawStopIndicator = {},
                )
                Text(rating.value.toScore(), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CommentsHeader(count: Int, onWriteComment: () -> Unit) {
    Column(Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(stringResource(R.string.comments), Modifier.weight(1f))
            TextButton(onWriteComment) { Text(stringResource(R.string.write_comment)) }
        }
        if (count == 0) {
            Text(stringResource(R.string.comments_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(comment.username, style = MaterialTheme.typography.labelLarge)
            Stars(comment.score)
        }
        Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        Text(
            comment.date.toDisplayDate(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
