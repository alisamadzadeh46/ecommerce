package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.PasswordField
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.formWidth
import org.koin.androidx.compose.koinViewModel

data class ProfileForm(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val oldPassword: String = "",
    val newPassword: String = "",
) {
    val hasPasswords: Boolean get() = oldPassword.isNotEmpty() && newPassword.isNotEmpty()
}

class ProfileEditViewModel(private val repository: AccountRepository) : FormViewModel<ProfileForm>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<ProfileForm> =
        repository.user().map { ProfileForm(it.firstName, it.lastName, it.email) }

    fun save() = submit { repository.updateUser(it.firstName.trim(), it.lastName.trim(), it.email.trim()) }

    fun changePassword() = submit { repository.changePassword(it.oldPassword, it.newPassword) }
}

@Composable
fun ProfileEditScreen(onBack: () -> Unit, viewModel: ProfileEditViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.edit_profile), onBack = onBack) { padding ->
        FormContent(viewModel, onDone = onBack, Modifier.padding(padding)) { form, busy ->
            FormError(viewModel)
            FormField(form.firstName, { viewModel.edit { copy(firstName = it) } }, stringResource(R.string.first_name))
            FormField(form.lastName, { viewModel.edit { copy(lastName = it) } }, stringResource(R.string.last_name))
            FormField(
                form.email,
                { viewModel.edit { copy(email = it) } },
                stringResource(R.string.email),
                keyboardType = KeyboardType.Email,
            )
            BusyButton(stringResource(R.string.save), busy, viewModel::save, Modifier.formWidth())

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle(stringResource(R.string.change_password), Modifier.formWidth())
            PasswordField(
                form.oldPassword,
                { viewModel.edit { copy(oldPassword = it) } },
                stringResource(R.string.old_password),
            )
            PasswordField(
                form.newPassword,
                { viewModel.edit { copy(newPassword = it) } },
                stringResource(R.string.new_password),
            )
            BusyButton(
                stringResource(R.string.change_password),
                busy,
                viewModel::changePassword,
                Modifier.formWidth(),
                form.hasPasswords,
            )
        }
    }
}
