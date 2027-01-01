package com.example.ecommerce.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Slider
import com.example.ecommerce.ui.common.DiscountTag
import com.example.ecommerce.ui.common.OldPrice
import com.example.ecommerce.ui.common.PagePadding
import com.example.ecommerce.ui.common.PagerDots
import com.example.ecommerce.ui.common.Price
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.theme.appColors
import kotlinx.coroutines.delay

private const val BANNER_TIME = 5_000L

/** The banners change by themselves. With [isInset] the page padding is inside the pager. */
@Composable
internal fun Banners(
    banners: List<Slider>,
    onProduct: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isInset: Boolean = true,
) {
    val pagerState = rememberPagerState { banners.size }
    // Starts counting again after every page change, also when the user swipes
    LaunchedEffect(pagerState.settledPage, banners.size) {
        delay(BANNER_TIME)
        pagerState.animateScrollToPage((pagerState.settledPage + 1) % banners.size)
    }
    Column(modifier, Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = if (isInset) PagePadding else 0.dp),
            pageSpacing = PagePadding,
        ) { page ->
            Banner(banners[page], onProduct)
        }
        PagerDots(pagerState)
    }
}

@Composable
private fun Banner(banner: Slider, onProduct: (Int) -> Unit) {
    val colors = MaterialTheme.appColors
    val product = banner.product
    val row = @Composable {
        Row(Modifier.height(IntrinsicSize.Min).heightIn(min = 212.dp).padding(12.dp), Arrangement.spacedBy(12.dp)) {
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
                Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    banner.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    banner.description,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.weight(1f))
                if (product != null) BannerPrice(product)
            }
            ProductPhoto(
                banner.image,
                Modifier.weight(0.9f).fillMaxHeight(),
                padding = 12.dp,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
    if (product == null) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colors.banner,
            contentColor = colors.onBanner,
            content = row,
        )
    } else {
        Surface(
            onClick = { onProduct(product.id) },
            shape = MaterialTheme.shapes.large,
            color = colors.banner,
            contentColor = colors.onBanner,
            content = row,
        )
    }
}

@Composable
private fun BannerPrice(product: Product) {
    Column {
        if (product.discount > 0) {
            OldPrice(
                product.price,
                text = priceString(product.price),
                color = MaterialTheme.appColors.onBanner.copy(alpha = 0.8f),
            )
        }
        Price(product.finalPrice, style = MaterialTheme.typography.displaySmall)
    }
    if (product.isLowestPrice) {
        Tag(
            text = stringResource(R.string.lowest_price),
            color = MaterialTheme.appColors.deal,
            contentColor = MaterialTheme.appColors.onDeal,
        )
    } else if (product.discount > 0) {
        DiscountTag(product.discount)
    }
}
