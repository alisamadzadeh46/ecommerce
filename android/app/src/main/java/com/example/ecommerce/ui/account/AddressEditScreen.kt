package com.example.ecommerce.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.SubmitButton
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.common.withLatinDigits
import com.example.ecommerce.ui.navigation.AddressEditRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class AddressEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: AccountRepository,
) : FormViewModel<Address>() {

    private val addressId = savedStateHandle.toRoute<AddressEditRoute>().id
    val isNew: Boolean = addressId == 0

    private val _isChecked = MutableStateFlow(false)

    /** Mistakes are shown after the first try to save, not while the user is still typing. */
    val isChecked: StateFlow<Boolean> = _isChecked.asStateFlow()

    init {
        load()
    }

    override suspend fun fetch(): Result<Address> =
        if (isNew) Result.success(Address()) else repository.address(addressId)

    fun save() {
        _isChecked.value = true
        if (state.value.dataOrNull?.hasValidPostalCode == true) submit { repository.saveAddress(it) }
    }
}

@Composable
fun AddressEditScreen(onBack: () -> Unit, viewModel: AddressEditViewModel = koinViewModel()) {
    val isChecked by viewModel.isChecked.collectAsStateWithLifecycle()
    AppScaffold(
        title = stringResource(if (viewModel.isNew) R.string.add_address else R.string.edit_address),
        onBack = onBack,
        bottomBar = {
            BottomAction {
                SubmitButton(
                    viewModel,
                    stringResource(R.string.save),
                    viewModel::save,
                    Modifier.weight(1f),
                ) { it.isComplete }
            }
        },
    ) { padding ->
        FormContent(viewModel, onDone = onBack, padding) { address ->
            FormField(address.fullName, { viewModel.edit { copy(fullName = it) } }, stringResource(R.string.full_name))
            FormField(
                value = address.phone,
                onValueChange = { viewModel.edit { copy(phone = it.onlyPhone()) } },
                label = stringResource(R.string.phone),
                keyboardType = KeyboardType.Phone,
            )
            FormField(address.city, { viewModel.edit { copy(city = it) } }, stringResource(R.string.city))
            FormField(address.street, { viewModel.edit { copy(street = it) } }, stringResource(R.string.street))
            FormField(
                value = address.postalCode,
                onValueChange = { viewModel.edit { copy(postalCode = it.withLatinDigits().filter(Char::isDigit)) } },
                label = stringResource(R.string.postal_code),
                keyboardType = KeyboardType.Number,
                error = stringResource(R.string.postal_code_error)
                    .takeIf { isChecked && !address.hasValidPostalCode },
            )
            FormError(viewModel)
        }
    }
}

/** A number that is pasted from the contacts may have spaces and lines in it. */
private fun String.onlyPhone(): String = withLatinDigits().filter { it.isDigit() || it == '+' }
