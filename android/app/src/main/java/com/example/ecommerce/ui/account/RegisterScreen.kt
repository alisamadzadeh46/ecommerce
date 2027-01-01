package com.example.ecommerce.ui.account

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.datastore.preferences.core.edit
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.PasswordField
import com.example.ecommerce.ui.common.SubmitButton
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.common.formWidth
import org.koin.androidx.compose.koinViewModel

data class RegisterForm(val username: String = "", val password: String = "", val repeated: String = "") {
    val isComplete: Boolean get() = username.isNotBlank() && password.isNotEmpty() && repeated.isNotEmpty()
}

class RegisterViewModel(private val repository: AccountRepository) : FormViewModel<RegisterForm>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<RegisterForm> = Result.success(RegisterForm())

    fun register() {
        val form = state.value.dataOrNull ?: return
        if (form.password != form.repeated) return fail(R.string.passwords_differ)
        submit { repository.register(it.username.trim(), it.password) }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onDone: () -> Unit, viewModel: RegisterViewModel = koinViewModel()) {
    AppScaffold(title = "", onBack = onBack) { padding ->
        FormContent(viewModel, onDone, padding) { form ->
            FormHeader(stringResource(R.string.register), stringResource(R.string.register_note))
            FormField(
                value = form.username,
                onValueChange = { viewModel.edit { copy(username = it) } },
                label = stringResource(R.string.username),
                modifier = Modifier.semantics { contentType = ContentType.NewUsername },
            )
            PasswordField(
                value = form.password,
                onValueChange = { viewModel.edit { copy(password = it) } },
                label = stringResource(R.string.password),
                modifier = Modifier.semantics { contentType = ContentType.NewPassword },
            )
            PasswordField(
                value = form.repeated,
                onValueChange = { viewModel.edit { copy(repeated = it) } },
                label = stringResource(R.string.repeat_password),
                modifier = Modifier.semantics { contentType = ContentType.NewPassword },
            )
            PasswordRule()
            FormError(viewModel)
            SubmitButton(viewModel, stringResource(R.string.register), viewModel::register, Modifier.formWidth()) {
                it.isComplete
            }
        }
    }
}

@Composable
internal fun PasswordRule() {
    Text(
        stringResource(R.string.password_rule),
        Modifier.formWidth(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
}
