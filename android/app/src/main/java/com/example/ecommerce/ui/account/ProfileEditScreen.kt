package com.example.ecommerce.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.datastore.preferences.core.edit
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.SubmitButton
import kotlinx.coroutines.flow.map
import org.koin.androidx.compose.koinViewModel

data class ProfileForm(val firstName: String, val lastName: String, val email: String)

class ProfileEditViewModel(private val repository: AccountRepository) : FormViewModel<ProfileForm>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<ProfileForm> =
        repository.user().map { ProfileForm(it.firstName, it.lastName, it.email) }

    fun save() = submit { repository.updateUser(it.firstName.trim(), it.lastName.trim(), it.email.trim()) }
}

@Composable
fun ProfileEditScreen(onBack: () -> Unit, viewModel: ProfileEditViewModel = koinViewModel()) {
    AppScaffold(
        title = stringResource(R.string.edit_profile),
        onBack = onBack,
        bottomBar = {
            BottomAction {
                SubmitButton(viewModel, stringResource(R.string.save), viewModel::save, Modifier.weight(1f))
            }
        },
    ) { padding ->
        FormContent(viewModel, onDone = onBack, padding) { form ->
            FormField(form.firstName, { viewModel.edit { copy(firstName = it) } }, stringResource(R.string.first_name))
            FormField(form.lastName, { viewModel.edit { copy(lastName = it) } }, stringResource(R.string.last_name))
            FormField(
                form.email,
                { viewModel.edit { copy(email = it) } },
                stringResource(R.string.email),
                keyboardType = KeyboardType.Email,
            )
            FormError(viewModel)
        }
    }
}
