package com.example.ecommerce.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.ui.common.AddressText
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.ButtonTone
import com.example.ecommerce.ui.common.ChoiceCard
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.SectionTitle
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onAddAddress: () -> Unit,
    onOrdered: (Int) -> Unit,
    viewModel: CheckoutViewModel = koinViewModel(),
) {
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val orderId by viewModel.orderId.collectAsStateWithLifecycle()
    LoadOnResume(viewModel)
    LaunchedEffect(orderId) { orderId?.let(onOrdered) }

    AppScaffold(
        title = stringResource(R.string.checkout),
        onBack = onBack,
        viewModel = viewModel,
        bottomBar = {
            BottomAction {
                AppButton(
                    text = stringResource(R.string.place_order),
                    onClick = viewModel::order,
                    modifier = Modifier.weight(1f),
                    enabled = selectedId != null && !cart?.items.isNullOrEmpty(),
                    busy = busy,
                )
            }
        },
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { addresses ->
            val newAddress = stringResource(R.string.add_address)
            PageList {
                item {
                    SectionTitle(
                        stringResource(R.string.delivery_address),
                        link = newAddress.takeIf { addresses.isNotEmpty() },
                        onLink = onAddAddress,
                    )
                }
                if (addresses.isEmpty()) {
                    item { AppButton(newAddress, onAddAddress, Modifier.fillMaxWidth(), tone = ButtonTone.SOFT) }
                }
                items(addresses, key = { it.id }) { address ->
                    ChoiceCard(address.id == selectedId, onClick = { viewModel.select(address) }) {
                        AddressText(address.fullName, address.phone, address.city, address.street, address.postalCode)
                    }
                }
                item {
                    SectionTitle(stringResource(R.string.payment))
                    PaymentCard()
                }
                cart?.let { item { CartSummary(it, Modifier.padding(top = 8.dp)) } }
            }
        }
    }
}

@Composable
private fun PaymentCard() {
    AppCard {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_cash),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.cash_on_delivery), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.cash_on_delivery_note),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
