package com.example.ecommerce.ui.search

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.BackButton
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductGrid
import com.example.ecommerce.ui.common.StateContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: SearchViewModel = koinViewModel()) {
    val text by viewModel.text.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    Scaffold(topBar = { SearchField(text, viewModel::onTextChange, onBack) }) { padding ->
        val current = results
        if (current == null) {
            MessageBox(stringResource(R.string.search_start), R.drawable.ic_search, Modifier.padding(padding))
        } else {
            StateContent(current, viewModel::retry, Modifier.padding(padding)) { products ->
                if (products.isEmpty()) {
                    MessageBox(stringResource(R.string.search_empty), R.drawable.ic_search, Modifier.padding(padding))
                } else {
                    ProductGrid(products, onProduct, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun SearchField(text: String, onTextChange: (String) -> Unit, onBack: () -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    // Coming back from a product shows the results, not the keyboard
    LaunchedEffect(Unit) { if (text.isEmpty()) focusRequester.requestFocus() }
    Row(Modifier.statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        BackButton(onBack)
        TextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    AppIconButton(R.drawable.ic_close, stringResource(R.string.clear), onClick = { onTextChange("") })
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = MaterialTheme.shapes.medium,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
    }
}
