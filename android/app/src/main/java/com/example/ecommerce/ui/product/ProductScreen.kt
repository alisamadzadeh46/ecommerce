package com.example.ecommerce.ui.product

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.DiscountTag
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageHost
import com.example.ecommerce.ui.common.OldPrice
import com.example.ecommerce.ui.common.Price
import com.example.ecommerce.ui.common.QuantityStepper
import com.example.ecommerce.ui.common.StatusBarIcons
import com.example.ecommerce.ui.common.TextLink
import com.example.ecommerce.ui.common.TopBar
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.common.pageInsets
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.theme.appColors
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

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

    // The photo is light in every theme and goes up behind the status bar
    StatusBarIcons(dark = true)
    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.appColors.photo, contentColor = MaterialTheme.appColors.onPhoto) {
                TopBar(title = "", onBack = onBack) {
                    if (product != null) {
                        ProductActions(
                            product = product,
                            onCompare = { onCompare(product.id) },
                            onFavorite = { signedIn(viewModel::toggleFavorite) },
                        )
                    }
                }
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
        snackbarHost = { MessageHost(viewModel) },
        contentWindowInsets = pageInsets,
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { content ->
            ProductContent(
                content = content,
                onProperties = { onProperties(content.product.id) },
                onPriceChart = { onPriceChart(content.product.id) },
                onWriteComment = { signedIn { onWriteComment(content.product.id) } },
            )
        }
    }
}

@Composable
private fun ProductActions(product: Product, onCompare: () -> Unit, onFavorite: () -> Unit) {
    val context = LocalContext.current
    val sharedText = "${product.title} - ${priceString(product.finalPrice)}"
    AppIconButton(R.drawable.ic_compare, stringResource(R.string.compare), onCompare)
    AppIconButton(R.drawable.ic_share, stringResource(R.string.share), onClick = { context.share(sharedText) })
    if (product.isFavorite) {
        AppIconButton(R.drawable.ic_favorite, stringResource(R.string.remove_favorite), onFavorite)
    } else {
        AppIconButton(R.drawable.ic_favorite_border, stringResource(R.string.add_favorite), onFavorite)
    }
}

private fun Context.share(text: String) {
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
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
        // With big letters the buttons go under the price
        FlowRow(
            Modifier.weight(1f),
            Arrangement.SpaceBetween,
            Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            BarPrice(product)
            if (cartItem != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextLink(stringResource(R.string.view_cart), onCart)
                    QuantityStepper(cartItem.count, product.amount, enabled = !busy, onChange = onCount)
                }
            } else {
                AppButton(
                    text = stringResource(if (product.inStock) R.string.add_to_cart else R.string.out_of_stock),
                    onClick = onAdd,
                    enabled = product.inStock,
                    busy = busy,
                )
            }
        }
    }
}

@Composable
private fun BarPrice(product: Product) {
    Column {
        if (product.discount > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OldPrice(product.price)
                DiscountTag(product.discount)
            }
        }
        Price(product.finalPrice)
    }
}
