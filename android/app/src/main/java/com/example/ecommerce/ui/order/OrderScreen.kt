package com.example.ecommerce.ui.order

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Order
import com.example.ecommerce.data.model.OrderItem
import com.example.ecommerce.data.model.OrderStatus
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.ui.common.AddressText
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ConfirmDialog
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.common.toPrice
import com.example.ecommerce.ui.navigation.OrderRoute
import org.koin.androidx.compose.koinViewModel

class OrderViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CartRepository,
) : LoadViewModel<Order>() {

    val orderId: Int = savedStateHandle.toRoute<OrderRoute>().id

    init {
        load()
    }

    override suspend fun fetch(): Result<Order> = repository.order(orderId)

    fun cancel() = action {
        repository.cancelOrder(orderId)
            .onSuccess {
                mutableState.value = UiState.Success(it)
                show(R.string.order_canceled)
            }
            .onFailure { show(it) }
    }
}

@Composable
fun OrderScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: OrderViewModel = koinViewModel()) {
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    var confirming by remember { mutableStateOf(false) }
    AppScaffold(
        title = stringResource(R.string.order_number, viewModel.orderId),
        onBack = onBack,
        viewModel = viewModel,
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { order ->
            OrderContent(order, busy, onProduct, onCancel = { confirming = true })
        }
    }
    if (confirming) {
        ConfirmDialog(
            text = stringResource(R.string.cancel_order_question),
            button = stringResource(R.string.cancel_order),
            onConfirm = viewModel::cancel,
            onDismiss = { confirming = false },
        )
    }
}

@Composable
private fun OrderContent(order: Order, busy: Boolean, onProduct: (Int) -> Unit, onCancel: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(order.date.toDisplayDate())
                StatusBadge(order.status)
            }
            HorizontalDivider()
        }
        items(order.items, key = { it.id }) { item ->
            // A product that is not sold any more has no page
            val modifier = item.product?.let { id -> Modifier.clickable { onProduct(id) } } ?: Modifier
            OrderItemRow(item, modifier)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
        }
        item {
            Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
                LabelRow(stringResource(R.string.total), order.totalPrice.toPrice(), strong = true)
                SectionTitle(stringResource(R.string.delivery_address))
                AddressText(order.fullName, order.phone, order.city, order.street, order.postalCode)
                if (order.status == OrderStatus.PENDING) {
                    OutlinedButton(onCancel, Modifier.fillMaxWidth(), enabled = !busy) {
                        Text(stringResource(R.string.cancel_order))
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderItemRow(item: OrderItem, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        ProductPhoto(item.image, Modifier.size(64.dp).clip(MaterialTheme.shapes.small), padding = 4.dp)
        Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.count_and_price, item.count, item.price.toPrice()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(item.totalPrice.toPrice(), style = MaterialTheme.typography.titleSmall)
    }
}
