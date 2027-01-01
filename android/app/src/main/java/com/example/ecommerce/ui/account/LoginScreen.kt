package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.PasswordField
import com.example.ecommerce.ui.common.formWidth
import org.koin.androidx.compose.koinViewModel

data class LoginForm(val username: String = "", val password: String = "") {
    val isComplete: Boolean get() = username.isNotBlank() && password.isNotEmpty()
}

class LoginViewModel(private val repository: AccountRepository) : FormViewModel<LoginForm>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<LoginForm> = Result.success(LoginForm())

    fun login() = submit { repository.login(it.username.trim(), it.password) }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onDone: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    AppScaffold(stringResource(R.string.login), onBack = onBack) { padding ->
        FormContent(viewModel, onDone, Modifier.padding(padding)) { form, busy ->
            FormField(
                value = form.username,
                onValueChange = { viewModel.edit { copy(username = it) } },
                label = stringResource(R.string.username),
                modifier = Modifier.semantics { contentType = ContentType.Username },
            )
            PasswordField(
                value = form.password,
                onValueChange = { viewModel.edit { copy(password = it) } },
                label = stringResource(R.string.password),
                modifier = Modifier.semantics { contentType = ContentType.Password },
            )
            FormError(viewModel)
            BusyButton(stringResource(R.string.login), busy, viewModel::login, Modifier.formWidth(), form.isComplete)
            TextButton(onRegister) { Text(stringResource(R.string.no_account)) }
        }
    }
}
