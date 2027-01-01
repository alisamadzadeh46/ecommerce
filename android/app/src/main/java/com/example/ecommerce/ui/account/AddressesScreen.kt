package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AddressText
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ConfirmDialog
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class AddressesViewModel(private val repository: AccountRepository) : LoadViewModel<List<Address>>() {

    override suspend fun fetch(): Result<List<Address>> = repository.addresses()

    fun delete(address: Address) = action {
        repository.deleteAddress(address.id).onSuccess { load() }.onFailure { show(it) }
    }
}

@Composable
fun AddressesScreen(onBack: () -> Unit, onAddress: (Int) -> Unit, viewModel: AddressesViewModel = koinViewModel()) {
    var deleting by remember { mutableStateOf<Address?>(null) }
    LoadOnResume(viewModel)
    AppScaffold(
        title = stringResource(R.string.addresses),
        onBack = onBack,
        viewModel = viewModel,
        actions = {
            AppIconButton(R.drawable.ic_add, stringResource(R.string.add_address), onClick = { onAddress(0) })
        },
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { addresses ->
            if (addresses.isEmpty()) {
                MessageBox(
                    title = stringResource(R.string.addresses_empty),
                    icon = R.drawable.ic_place,
                    button = stringResource(R.string.add_address),
                    onClick = { onAddress(0) },
                )
            } else {
                PageList {
                    items(addresses, key = { it.id }) { address ->
                        AddressCard(address, onEdit = { onAddress(address.id) }, onDelete = { deleting = address })
                    }
                }
            }
        }
    }
    deleting?.let { address ->
        ConfirmDialog(
            text = stringResource(R.string.delete_address_question),
            button = stringResource(R.string.remove),
            onConfirm = { viewModel.delete(address) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun AddressCard(address: Address, onEdit: () -> Unit, onDelete: () -> Unit) {
    AppCard(onClick = onEdit, padding = PaddingValues(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AddressText(
                address.fullName,
                address.phone,
                address.city,
                address.street,
                address.postalCode,
                Modifier.weight(1f),
            )
            AppIconButton(
                R.drawable.ic_delete,
                stringResource(R.string.remove),
                onDelete,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}
