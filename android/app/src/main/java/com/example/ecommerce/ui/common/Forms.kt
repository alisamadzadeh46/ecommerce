package com.example.ecommerce.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Shows the form of the page and leaves the page when it is saved. */
@Composable
fun <T> FormContent(
    viewModel: FormViewModel<T>,
    onDone: () -> Unit,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(form: T) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val done by viewModel.done.collectAsStateWithLifecycle()
    LaunchedEffect(done) { if (done) onDone() }

    val page = modifier.padding(padding).consumeWindowInsets(padding)
    StateContent(state, onRetry = { viewModel.load() }, page) { form ->
        Column(
            page.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(PagePadding),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterHorizontally,
        ) {
            content(form)
        }
    }
}

@Composable
fun FormError(viewModel: FormViewModel<*>) {
    val error by viewModel.error.collectAsStateWithLifecycle()
    error?.let {
        Text(
            it.asString(),
            Modifier.formWidth(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Sends the form. It waits for the server and for a complete form. */
@Composable
fun <T> SubmitButton(
    viewModel: FormViewModel<T>,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isComplete: (T) -> Boolean = { true },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val form = state.dataOrNull
    AppButton(text, onClick, modifier, enabled = form != null && isComplete(form), busy = busy)
}

/** The fields do not become too wide on a tablet. */
fun Modifier.formWidth(): Modifier = widthIn(max = 480.dp).fillMaxWidth()

/** A text field with its label above it. */
@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
    error: String? = null,
    visualTransformation: VisualTransformation =
        if (keyboardType in DigitKeyboards) LocalDigits else VisualTransformation.None,
    trailing: @Composable () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val singleLine = minLines == 1

    Column(Modifier.formWidth(), Arrangement.spacedBy(6.dp)) {
        Text(
            label,
            // The field itself says its name to a screen reader
            Modifier.clearAndSetSemantics { },
            color = if (error != null) colors.error else if (focused) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth().semantics {
                contentDescription = label
                if (error != null) error(error)
            },
            textStyle = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
            ),
            singleLine = singleLine,
            minLines = minLines,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { field ->
                FieldBox(focused, isError = error != null) {
                    Box(Modifier.weight(1f).padding(start = 16.dp, top = 13.dp, end = 16.dp, bottom = 13.dp)) {
                        field()
                    }
                    trailing()
                }
            },
        )
        if (error != null) Text(error, color = colors.error, style = MaterialTheme.typography.labelMedium)
    }
}

/** The background and border of a text field. */
@Composable
fun FieldBox(
    focused: Boolean,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val border = when {
        isError -> BorderStroke(2.dp, colors.error)
        focused -> BorderStroke(2.dp, colors.primary)
        else -> BorderStroke(1.dp, colors.outlineVariant)
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = 51.dp).background(colors.surface, shape).border(border, shape),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    FormField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        keyboardType = KeyboardType.Password,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            AppIconButton(
                icon = if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                description = stringResource(if (visible) R.string.hide_password else R.string.show_password),
                onClick = { visible = !visible },
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

private val DigitKeyboards = listOf(KeyboardType.Phone, KeyboardType.Number)

/** Shows a phone number with the digits of the language of the app. */
private val LocalDigits = VisualTransformation { text ->
    TransformedText(AnnotatedString(text.text.withLocalDigits()), OffsetMapping.Identity)
}
