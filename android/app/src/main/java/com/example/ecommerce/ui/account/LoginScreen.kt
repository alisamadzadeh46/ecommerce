package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.IconTile
import com.example.ecommerce.ui.common.PasswordField
import com.example.ecommerce.ui.common.SubmitButton
import com.example.ecommerce.ui.common.TextLink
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
    AppScaffold(title = "", onBack = onBack) { padding ->
        FormContent(viewModel, onDone, padding) { form ->
            FormHeader(stringResource(R.string.welcome), stringResource(R.string.login_note))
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
            SubmitButton(
                viewModel,
                stringResource(R.string.login),
                viewModel::login,
                Modifier.formWidth(),
            ) { it.isComplete }
            TextLink(stringResource(R.string.no_account), onRegister)
        }
    }
}

/** The mark of the shop with a title, above the forms for an account. */
@Composable
internal fun FormHeader(title: String, text: String) {
    Column(Modifier.formWidth().padding(bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
        IconTile(
            R.drawable.ic_cart,
            Modifier.padding(bottom = 16.dp),
            size = 64.dp,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        )
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}
