package com.example.ecommerce.ui.order

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ButtonTone
import com.example.ecommerce.ui.common.ConfirmDialog
import com.example.ecommerce.ui.common.IconTile
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.LinePadding
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.ProductPhoto
import com.example.ecommerce.ui.common.TotalRow
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.priceString
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.navigation.OrderRoute
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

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
            PageList {
                item { StatusCard(order.status) }
                item { ItemsCard(order, onProduct) }
                item { DeliveryCard(order) }
                if (order.status == OrderStatus.PENDING) {
                    item {
                        AppButton(
                            stringResource(R.string.cancel_order),
                            onClick = { confirming = true },
                            modifier = Modifier.fillMaxWidth(),
                            busy = busy,
                            tone = ButtonTone.DANGER,
                        )
                    }
                }
            }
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

/** The steps of an order. */
private enum class Step(val status: OrderStatus, @param:DrawableRes val icon: Int, @param:StringRes val title: Int) {
    PREPARING(OrderStatus.PENDING, R.drawable.ic_box, R.string.step_preparing),
    SENT(OrderStatus.SENT, R.drawable.ic_truck, R.string.status_sent),
    DELIVERED(OrderStatus.DELIVERED, R.drawable.ic_home, R.string.status_delivered),
}

private val OrderStatus.note: Int
    @StringRes get() = when (this) {
        OrderStatus.PENDING -> R.string.order_pending_note
        OrderStatus.SENT -> R.string.order_sent_note
        OrderStatus.DELIVERED -> R.string.order_delivered_note
        OrderStatus.CANCELED -> R.string.order_canceled_note
    }

@Composable
private fun StatusCard(status: OrderStatus) {
    AppCard {
        if (status == OrderStatus.CANCELED) {
            StatusTag(status)
        } else {
            val current = Step.entries.first { it.status == status }
            Row { Step.entries.forEach { StepTile(it, current, Modifier.weight(1f)) } }
            HorizontalDivider()
        }
        Text(
            stringResource(status.note),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun StepTile(step: Step, current: Step, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val isCurrent = step == current
    val (background, content) = when {
        isCurrent -> colors.primary to colors.onPrimary
        step < current -> colors.primaryContainer to colors.onPrimaryContainer
        else -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Column(
        modifier.semantics(mergeDescendants = true) { selected = isCurrent },
        Arrangement.spacedBy(6.dp),
        Alignment.CenterHorizontally,
    ) {
        IconTile(step.icon, size = 52.dp, color = background, contentColor = content)
        Text(
            stringResource(step.title),
            color = if (isCurrent) colors.onSurface else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun ItemsCard(order: Order, onProduct: (Int) -> Unit) {
    AppCard(padding = PaddingValues(0.dp), spacing = 0.dp) {
        order.items.forEach { item ->
            // A product that is not sold any more has no page
            val click = item.product?.let { id -> Modifier.clickable { onProduct(id) } } ?: Modifier
            OrderItemRow(item, click.padding(LinePadding))
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
        }
        TotalRow(order.totalPrice, Modifier.padding(LinePadding))
    }
}

@Composable
private fun OrderItemRow(item: OrderItem, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        ProductPhoto(item.image, Modifier.size(56.dp), padding = 4.dp)
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.count_and_price, item.count, priceString(item.price)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Text(priceString(item.totalPrice), style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun DeliveryCard(order: Order) {
    AppCard {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(
                painterResource(R.drawable.ic_place),
                contentDescription = stringResource(R.string.delivery_address),
                tint = MaterialTheme.colorScheme.primary,
            )
            AddressText(order.fullName, order.phone, order.city, order.street, order.postalCode)
        }
        HorizontalDivider()
        LabelRow(stringResource(R.string.order_date), order.date.toDisplayDate())
        LabelRow(stringResource(R.string.payment), stringResource(R.string.on_delivery))
    }
}
