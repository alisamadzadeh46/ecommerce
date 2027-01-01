package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R

/** Loads the page again when the user comes back to it, because another page may have changed it. */
@Composable
fun LoadOnResume(viewModel: LoadViewModel<*>) {
    LifecycleResumeEffect(viewModel) {
        viewModel.load()
        onPauseOrDispose { }
    }
}

/** Shows the form of the page and leaves the page when it is saved. */
@Composable
fun <T> FormContent(
    viewModel: FormViewModel<T>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(form: T, busy: Boolean) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val done by viewModel.done.collectAsStateWithLifecycle()
    LaunchedEffect(done) { if (done) onDone() }

    StateContent(state, onRetry = { viewModel.load() }, modifier) { form ->
        Column(
            modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterHorizontally,
        ) {
            content(form, busy)
        }
    }
}

@Composable
fun FormError(viewModel: FormViewModel<*>) {
    val error by viewModel.error.collectAsStateWithLifecycle()
    error?.let { Text(it.asString(), Modifier.formWidth(), color = MaterialTheme.colorScheme.error) }
}

/** The fields do not become too wide on a tablet. */
fun Modifier.formWidth(): Modifier = widthIn(max = 480.dp).fillMaxWidth()

/** The red of the brand would look like an error around a field. */
@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
)

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.formWidth(),
        label = { Text(label) },
        colors = fieldColors(),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
        ),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
    )
}

@Composable
fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.formWidth(),
        label = { Text(label) },
        colors = fieldColors(),
        trailingIcon = {
            AppIconButton(
                icon = if (visible) R.drawable.ic_lock else R.drawable.ic_visibility,
                description = stringResource(if (visible) R.string.hide_password else R.string.show_password),
                onClick = { visible = !visible },
            )
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        singleLine = true,
    )
}
