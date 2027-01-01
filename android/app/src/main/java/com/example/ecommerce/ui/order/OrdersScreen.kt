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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Order
import com.example.ecommerce.data.model.OrderStatus
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.common.toPrice
import org.koin.androidx.compose.koinViewModel

private const val MAX_PHOTOS = 4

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
                LazyColumn(Modifier.fillMaxSize()) {
                    items(orders, key = { it.id }) { order ->
                        OrderRow(order, onClick = { onOrder(order.id) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderRow(order: Order, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.order_number, order.id), style = MaterialTheme.typography.titleMedium)
                Text(
                    order.date.toDisplayDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusBadge(order.status)
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                order.items.take(MAX_PHOTOS).forEach { item ->
                    ProductPhoto(item.image, Modifier.size(48.dp).clip(MaterialTheme.shapes.small), padding = 4.dp)
                }
            }
            Text(order.totalPrice.toPrice(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun StatusBadge(status: OrderStatus) {
    val colors = MaterialTheme.colorScheme
    val (title, background, text) = when (status) {
        OrderStatus.PENDING -> Triple(R.string.status_pending, colors.secondaryContainer, colors.onSecondaryContainer)
        OrderStatus.SENT -> Triple(R.string.status_sent, colors.primaryContainer, colors.onPrimaryContainer)
        OrderStatus.DELIVERED -> Triple(R.string.status_delivered, colors.tertiaryContainer, colors.onTertiaryContainer)
        OrderStatus.CANCELED -> Triple(R.string.status_canceled, colors.surfaceVariant, colors.onSurfaceVariant)
    }
    Surface(shape = MaterialTheme.shapes.small, color = background, contentColor = text) {
        Text(
            stringResource(title),
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
