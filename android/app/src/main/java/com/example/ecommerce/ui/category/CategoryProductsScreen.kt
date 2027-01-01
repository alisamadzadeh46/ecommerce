package com.example.ecommerce.ui.category

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PagePadding
import com.example.ecommerce.ui.common.ProductGrid
import com.example.ecommerce.ui.common.RadioMark
import com.example.ecommerce.ui.common.TextLink
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

@Composable
fun CategoryProductsScreen(
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onProduct: (Int) -> Unit,
    viewModel: CategoryProductsViewModel = koinViewModel(),
) {
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    var sorting by remember { mutableStateOf(false) }
    AppScaffold(
        title = viewModel.title,
        onBack = onBack,
        viewModel = viewModel,
        actions = { AppIconButton(R.drawable.ic_search, stringResource(R.string.search), onSearch) },
    ) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { content ->
            val products = remember(content, filter) { content.products.filtered(filter) }
            Column {
                if (content.subcategories.isNotEmpty()) {
                    CategoryChips(content.subcategories, filter.categoryId, viewModel::setCategory)
                }
                if (products.isEmpty()) {
                    MessageBox(stringResource(R.string.category_empty), R.drawable.ic_category)
                } else {
                    ProductGrid(products, onProduct) {
                        CountAndSort(products.size, filter.sort, onSort = { sorting = true })
                    }
                }
            }
        }
    }
    if (sorting) SortSheet(filter.sort, viewModel::setSort, onDismiss = { sorting = false })
}

@Composable
private fun CategoryChips(categories: List<Category>, selected: Int?, onSelect: (Int?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = PagePadding),
        Arrangement.spacedBy(8.dp),
    ) {
        Chip(stringResource(R.string.all), selected == null, onClick = { onSelect(null) })
        categories.forEach { category ->
            Chip(category.title, selected == category.id, onClick = { onSelect(category.id) })
        }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun CountAndSort(count: Int, sort: SortOrder, onSort: () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(
            pluralStringResource(R.plurals.product_count, count, count),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TextLink(stringResource(sort.title), onSort, icon = R.drawable.ic_chevron_down)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortSheet(selected: SortOrder, onSort: (SortOrder) -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(onDismiss, sheetState = sheetState, tonalElevation = 0.dp) {
        Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup().padding(bottom = 16.dp)) {
            Text(
                stringResource(R.string.sort),
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
            )
            SortOrder.entries.forEach { order ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(order == selected, role = Role.RadioButton) {
                            onSort(order)
                            scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                        }
                        .padding(horizontal = 20.dp, vertical = 15.dp),
                    Arrangement.spacedBy(14.dp),
                    Alignment.CenterVertically,
                ) {
                    RadioMark(order == selected)
                    Text(stringResource(order.title), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
