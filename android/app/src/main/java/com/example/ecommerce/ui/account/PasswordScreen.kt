package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PasswordField
import com.example.ecommerce.ui.common.SubmitButton
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

data class PasswordForm(val old: String = "", val new: String = "") {
    val isComplete: Boolean get() = old.isNotEmpty() && new.isNotEmpty()
}

class PasswordViewModel(private val repository: AccountRepository) : FormViewModel<PasswordForm>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<PasswordForm> = Result.success(PasswordForm())

    fun save() = submit { repository.changePassword(it.old, it.new) }
}

@Composable
fun PasswordScreen(onBack: () -> Unit, viewModel: PasswordViewModel = koinViewModel()) {
    val done by viewModel.done.collectAsStateWithLifecycle()
    AppScaffold(
        title = stringResource(R.string.change_password),
        onBack = onBack,
        bottomBar = {
            if (!done) {
                BottomAction {
                    SubmitButton(
                        viewModel,
                        stringResource(R.string.save),
                        viewModel::save,
                        Modifier.weight(1f),
                    ) { it.isComplete }
                }
            }
        },
    ) { padding ->
        if (done) {
            MessageBox(
                title = stringResource(R.string.password_changed),
                icon = R.drawable.ic_lock,
                modifier = Modifier.padding(padding),
                button = stringResource(R.string.back),
                onClick = onBack,
            )
        } else {
            FormContent(viewModel, onDone = {}, padding) { form ->
                PasswordField(
                    form.old,
                    { viewModel.edit { copy(old = it) } },
                    stringResource(R.string.old_password),
                    Modifier.semantics { contentType = ContentType.Password },
                )
                PasswordField(
                    form.new,
                    { viewModel.edit { copy(new = it) } },
                    stringResource(R.string.new_password),
                    Modifier.semantics { contentType = ContentType.NewPassword },
                )
                PasswordRule()
                FormError(viewModel)
            }
        }
    }
}
