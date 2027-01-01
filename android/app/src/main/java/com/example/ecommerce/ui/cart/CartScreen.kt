package com.example.ecommerce.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.OldPrice
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.Price
import com.example.ecommerce.ui.common.ProductRow
import com.example.ecommerce.ui.common.QuantityStepper
import com.example.ecommerce.ui.common.StateContent
import com.example.ecommerce.ui.common.TotalRow
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.theme.appColors
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

@Composable
fun CartScreen(
    onProduct: (Int) -> Unit,
    onLogin: () -> Unit,
    onShop: () -> Unit,
    onCheckout: () -> Unit,
    viewModel: CartViewModel = koinViewModel(),
) {
    val page by viewModel.page.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    val hasItems = (page as? CartPage.SignedIn)?.cart?.dataOrNull?.items?.isNotEmpty() == true
    AppScaffold(
        title = stringResource(R.string.cart),
        viewModel = viewModel,
        bottomBar = {
            if (hasItems) {
                BottomAction {
                    AppButton(stringResource(R.string.checkout), onCheckout, Modifier.weight(1f), enabled = !busy)
                }
            }
        },
    ) { padding ->
        val content = Modifier.padding(padding)
        when (val current = page) {
            CartPage.SignedOut -> MessageBox(
                title = stringResource(R.string.cart_signed_out),
                icon = R.drawable.ic_cart,
                modifier = content,
                button = stringResource(R.string.login),
                onClick = onLogin,
            )
            is CartPage.SignedIn -> StateContent(current.cart, viewModel::refresh, content) { cart ->
                if (cart.items.isEmpty()) {
                    MessageBox(
                        title = stringResource(R.string.cart_empty),
                        icon = R.drawable.ic_cart,
                        modifier = content,
                        text = stringResource(R.string.cart_empty_note),
                        button = stringResource(R.string.start_shopping),
                        onClick = onShop,
                    )
                } else {
                    PageList(content) {
                        items(cart.items, key = { it.id }) { item ->
                            CartCard(
                                item = item,
                                busy = busy,
                                onCount = { viewModel.setCount(item, it) },
                                onClick = { onProduct(item.product.id) },
                            )
                        }
                        item { CartSummary(cart) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartCard(item: CartItem, busy: Boolean, onCount: (Int) -> Unit, onClick: () -> Unit) {
    val product = item.product
    val oldPrice = product.price * item.count
    val saving = oldPrice - item.totalPrice
    AppCard(onClick = onClick) {
        ProductRow(product) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Price(item.totalPrice)
                if (saving > 0) OldPrice(oldPrice)
            }
            if (item.count > product.amount) StockWarning(product)
        }
        Row(
            Modifier.fillMaxWidth(),
            Arrangement.spacedBy(12.dp),
            Alignment.CenterVertically,
        ) {
            QuantityStepper(item.count, product.amount, enabled = !busy, onChange = onCount)
            if (saving > 0) {
                Text(
                    stringResource(R.string.you_save, priceString(saving)),
                    Modifier.weight(1f),
                    color = MaterialTheme.appColors.onDealContainer,
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun StockWarning(product: Product) {
    Text(
        text = if (product.inStock) {
            stringResource(R.string.only_left, product.amount)
        } else {
            stringResource(R.string.out_of_stock)
        },
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
fun CartSummary(cart: Cart, modifier: Modifier = Modifier) {
    AppCard(modifier) {
        LabelRow(pluralStringResource(R.plurals.items_price, cart.count, cart.count), priceString(cart.price))
        if (cart.discount > 0) LabelRow(stringResource(R.string.discount), priceString(cart.discount))
        HorizontalDivider()
        TotalRow(cart.totalPrice)
    }
}
