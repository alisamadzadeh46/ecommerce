package com.example.ecommerce.ui.category

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductGrid
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoryProductsScreen(
    onBack: () -> Unit,
    onProduct: (Int) -> Unit,
    viewModel: CategoryProductsViewModel = koinViewModel(),
) {
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    AppScaffold(
        title = viewModel.title,
        onBack = onBack,
        viewModel = viewModel,
        actions = { SortMenu(filter.sort, viewModel::setSort) },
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
                    ProductGrid(products, onProduct)
                }
            }
        }
    }
}

@Composable
private fun CategoryChips(categories: List<Category>, selected: Int?, onSelect: (Int?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected == null, onClick = { onSelect(null) }, label = { Text(stringResource(R.string.all)) })
        categories.forEach { category ->
            FilterChip(selected == category.id, onClick = { onSelect(category.id) }, label = { Text(category.title) })
        }
    }
}

@Composable
private fun SortMenu(sort: SortOrder, onSort: (SortOrder) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text(stringResource(sort.title)) }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(stringResource(order.title)) },
                    onClick = {
                        expanded = false
                        onSort(order)
                    },
                )
            }
        }
    }
}
