package com.example.ecommerce.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.FieldBox
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.PagePadding
import com.example.ecommerce.ui.common.ProductRow
import com.example.ecommerce.ui.common.StateContent
import com.example.ecommerce.ui.common.barInsets
import com.example.ecommerce.ui.common.cardLineShape
import com.example.ecommerce.ui.common.pageInsets
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

@Composable
fun SearchScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: SearchViewModel = koinViewModel()) {
    val text by viewModel.text.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            SearchField(
                text,
                viewModel::onTextChange,
                onBack,
                Modifier.windowInsetsPadding(barInsets).padding(horizontal = PagePadding, vertical = 12.dp),
            )
        },
        contentWindowInsets = pageInsets,
    ) { padding ->
        val page = Modifier.padding(padding)
        val current = results
        if (current == null) {
            MessageBox(stringResource(R.string.search_start), R.drawable.ic_search, page)
        } else {
            StateContent(current, viewModel::retry, page) { products ->
                if (products.isEmpty()) {
                    MessageBox(stringResource(R.string.search_empty), R.drawable.ic_search, page)
                } else {
                    Results(products, onProduct, page)
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    text: String,
    onTextChange: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val hint = stringResource(R.string.search_hint)
    val colors = MaterialTheme.colorScheme
    // Coming back from a product shows the results, not the keyboard
    LaunchedEffect(Unit) { if (text.isEmpty()) focusRequester.requestFocus() }

    FieldBox(focused = true, modifier) {
        AppIconButton(R.drawable.ic_back, stringResource(R.string.back), onBack)
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .semantics { contentDescription = hint },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { field ->
                if (text.isEmpty()) {
                    Text(
                        hint,
                        Modifier.clearAndSetSemantics { },
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                field()
            },
        )
        if (text.isNotEmpty()) {
            AppIconButton(
                R.drawable.ic_close,
                stringResource(R.string.clear),
                onClick = {
                    onTextChange("")
                    focusRequester.requestFocus()
                },
            )
        }
    }
}

@Composable
private fun Results(products: List<Product>, onProduct: (Int) -> Unit, modifier: Modifier = Modifier) {
    PageList(modifier, spacing = 0.dp) {
        item {
            Text(
                pluralStringResource(R.plurals.result_count, products.size, products.size),
                Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        itemsIndexed(products, key = { _, product -> product.id }) { index, product ->
            Surface({ onProduct(product.id) }, shape = cardLineShape(index, products.size)) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    if (index > 0) HorizontalDivider()
                    ProductRow(product, Modifier.padding(vertical = 12.dp), faded = !product.inStock)
                }
            }
        }
    }
}
