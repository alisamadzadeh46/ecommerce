package com.example.ecommerce.ui.cart

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.OldPrice
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.QuantityStepper
import com.example.ecommerce.ui.common.StateContent
import com.example.ecommerce.ui.common.toDiscount
import com.example.ecommerce.ui.common.toPrice
import org.koin.androidx.compose.koinViewModel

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
    AppScaffold(stringResource(R.string.cart), viewModel = viewModel) { padding ->
        when (val current = page) {
            CartPage.SignedOut -> MessageBox(
                text = stringResource(R.string.cart_signed_out),
                icon = R.drawable.ic_cart,
                modifier = Modifier.padding(padding),
                button = stringResource(R.string.login),
                onClick = onLogin,
            )
            is CartPage.SignedIn -> StateContent(current.cart, viewModel::refresh, Modifier.padding(padding)) { cart ->
                if (cart.items.isEmpty()) {
                    MessageBox(
                        text = stringResource(R.string.cart_empty),
                        icon = R.drawable.ic_cart,
                        modifier = Modifier.padding(padding),
                        button = stringResource(R.string.start_shopping),
                        onClick = onShop,
                    )
                } else {
                    CartContent(cart, busy, viewModel::setCount, onProduct, onCheckout, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun CartContent(
    cart: Cart,
    busy: Boolean,
    onCount: (CartItem, Int) -> Unit,
    onProduct: (Int) -> Unit,
    onCheckout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        LazyColumn(Modifier.weight(1f)) {
            items(cart.items, key = { it.id }) { item ->
                CartRow(item, busy, onCount = { onCount(item, it) }, onClick = { onProduct(item.product.id) })
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
        }
        HorizontalDivider()
        Column(Modifier.padding(16.dp)) {
            CartSummary(cart)
            Button(onCheckout, Modifier.fillMaxWidth().padding(top = 12.dp), enabled = !busy) {
                Text(stringResource(R.string.checkout))
            }
        }
    }
}

@Composable
fun CartSummary(cart: Cart, modifier: Modifier = Modifier) {
    Column(modifier) {
        LabelRow(stringResource(R.string.items_price, cart.count), cart.price.toPrice())
        if (cart.discount > 0) LabelRow(stringResource(R.string.discount), cart.discount.toDiscount())
        LabelRow(stringResource(R.string.total), cart.totalPrice.toPrice(), strong = true)
    }
}

@Composable
private fun CartRow(item: CartItem, busy: Boolean, onCount: (Int) -> Unit, onClick: () -> Unit) {
    val product = item.product
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), Arrangement.spacedBy(16.dp)) {
        ProductPhoto(product.image, Modifier.size(96.dp).clip(MaterialTheme.shapes.medium))
        Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
            Text(
                product.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(product.color, style = MaterialTheme.typography.bodySmall)
            if (item.count > product.amount) {
                Text(
                    text = if (product.inStock) {
                        stringResource(R.string.only_left, product.amount)
                    } else {
                        stringResource(R.string.out_of_stock)
                    },
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                QuantityStepper(item.count, product.amount, enabled = !busy, onChange = onCount)
                Column(horizontalAlignment = Alignment.End) {
                    if (product.discount > 0) OldPrice(product.price * item.count)
                    Text(item.totalPrice.toPrice(), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
