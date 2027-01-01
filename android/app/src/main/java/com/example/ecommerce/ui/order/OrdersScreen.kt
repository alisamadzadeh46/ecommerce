package com.example.ecommerce.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Order
import com.example.ecommerce.data.model.OrderStatus
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.Price
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.toDisplayDate
import kotlinx.coroutines.flow.take
import org.koin.androidx.compose.koinViewModel

private const val MAX_PHOTOS = 3

class OrdersViewModel(private val repository: CartRepository) : LoadViewModel<List<Order>>() {
    override suspend fun fetch(): Result<List<Order>> = repository.orders()
}

@Composable
fun OrdersScreen(onBack: () -> Unit, onOrder: (Int) -> Unit, viewModel: OrdersViewModel = koinViewModel()) {
    LoadOnResume(viewModel)
    AppScaffold(stringResource(R.string.orders), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { orders ->
            if (orders.isEmpty()) {
                MessageBox(stringResource(R.string.orders_empty), R.drawable.ic_order)
            } else {
                PageList {
                    items(orders, key = { it.id }) { order -> OrderCard(order, onClick = { onOrder(order.id) }) }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.order_number, order.id), style = MaterialTheme.typography.titleSmall)
                Text(
                    order.date.toDisplayDate(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            StatusTag(order.status)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                order.items.take(MAX_PHOTOS).forEach { ProductPhoto(it.image, Modifier.size(56.dp), padding = 4.dp) }
            }
            Price(order.totalPrice)
        }
    }
}

@Composable
internal fun StatusTag(status: OrderStatus) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        OrderStatus.PENDING -> Tag(stringResource(R.string.status_pending))
        OrderStatus.SENT -> Tag(stringResource(R.string.status_sent))
        OrderStatus.DELIVERED ->
            Tag(
                stringResource(R.string.status_delivered),
                color = colors.surfaceVariant,
                contentColor = colors.onSurface,
            )
        OrderStatus.CANCELED ->
            Tag(
                stringResource(R.string.status_canceled),
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            )
    }
}
