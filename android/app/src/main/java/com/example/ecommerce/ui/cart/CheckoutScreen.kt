package com.example.ecommerce.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Address
import com.example.ecommerce.ui.common.AddressText
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.SectionTitle
import org.koin.androidx.compose.koinViewModel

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
                BusyButton(
                    text = stringResource(R.string.place_order),
                    busy = busy,
                    onClick = viewModel::order,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedId != null && !cart?.items.isNullOrEmpty(),
                )
            }
        },
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { addresses ->
            LazyColumn(Modifier.fillMaxSize()) {
                item { SectionTitle(stringResource(R.string.delivery_address), Modifier.padding(16.dp)) }
                items(addresses, key = { it.id }) { address ->
                    AddressOption(address, address.id == selectedId, onClick = { viewModel.select(address) })
                }
                item {
                    OutlinedButton(onAddAddress, Modifier.fillMaxWidth().padding(16.dp)) {
                        Icon(painterResource(R.drawable.ic_add), contentDescription = null)
                        Text(stringResource(R.string.add_address), Modifier.padding(start = 8.dp))
                    }
                    HorizontalDivider()
                }
                item {
                    Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                        SectionTitle(stringResource(R.string.payment))
                        Text(stringResource(R.string.cash_on_delivery))
                        Text(
                            stringResource(R.string.cash_on_delivery_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider()
                }
                cart?.let { item { CartSummary(it, Modifier.padding(16.dp)) } }
            }
        }
    }
}

@Composable
private fun AddressOption(address: Address, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterVertically,
    ) {
        RadioButton(selected, onClick = null)
        AddressText(address.fullName, address.phone, address.city, address.street, address.postalCode)
    }
}
