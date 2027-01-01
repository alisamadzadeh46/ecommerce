package com.example.ecommerce.ui.category

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.home.CategoryIcon
import org.koin.androidx.compose.koinViewModel

class CategoriesViewModel(private val repository: CatalogRepository) : LoadViewModel<List<Category>>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<List<Category>> = repository.categories()
}

@Composable
fun CategoriesScreen(onCategory: (Category) -> Unit, viewModel: CategoriesViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.categories), viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { categories ->
            LazyColumn(Modifier.fillMaxSize()) {
                items(categories.filter { it.parent == null }, key = { it.id }) { category ->
                    val children = categories.filter { it.parent == category.id }
                    ListItem(
                        headlineContent = { Text(category.title) },
                        modifier = Modifier.clickable { onCategory(category) },
                        supportingContent = if (children.isEmpty()) {
                            null
                        } else {
                            { Text(children.joinToString { it.title }) }
                        },
                        leadingContent = { CategoryIcon(category) },
                        trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), null) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
