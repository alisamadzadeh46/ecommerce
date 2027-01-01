package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.formWidth
import com.example.ecommerce.ui.navigation.AddressEditRoute
import org.koin.androidx.compose.koinViewModel

class AddressEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: AccountRepository,
) : FormViewModel<Address>() {

    private val addressId = savedStateHandle.toRoute<AddressEditRoute>().id
    val isNew: Boolean = addressId == 0

    init {
        load()
    }

    override suspend fun fetch(): Result<Address> =
        if (isNew) Result.success(Address()) else repository.address(addressId)

    fun save() = submit { repository.saveAddress(it) }
}

@Composable
fun AddressEditScreen(onBack: () -> Unit, viewModel: AddressEditViewModel = koinViewModel()) {
    val title = stringResource(if (viewModel.isNew) R.string.add_address else R.string.edit_address)
    AppScaffold(title, onBack = onBack) { padding ->
        FormContent(viewModel, onDone = onBack, Modifier.padding(padding)) { address, busy ->
            FormField(address.fullName, { viewModel.edit { copy(fullName = it) } }, stringResource(R.string.full_name))
            FormField(
                address.phone,
                { viewModel.edit { copy(phone = it) } },
                stringResource(R.string.phone),
                keyboardType = KeyboardType.Phone,
            )
            FormField(address.city, { viewModel.edit { copy(city = it) } }, stringResource(R.string.city))
            FormField(
                address.street,
                { viewModel.edit { copy(street = it) } },
                stringResource(R.string.street),
                singleLine = false,
            )
            FormField(
                address.postalCode,
                { viewModel.edit { copy(postalCode = it) } },
                stringResource(R.string.postal_code),
                keyboardType = KeyboardType.Number,
            )
            FormError(viewModel)
            BusyButton(stringResource(R.string.save), busy, viewModel::save, Modifier.formWidth(), address.isComplete)
        }
    }
}
