package com.example.ecommerce.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.CategoryIcon
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.PageList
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
            PageList {
                items(categories.filter { it.parent == null }, key = { it.id }) { category ->
                    CategoryCard(
                        category = category,
                        children = categories.filter { it.parent == category.id },
                        onClick = { onCategory(category) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(category: Category, children: List<Category>, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AppCard(onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium),
                Alignment.Center,
            ) {
                CategoryIcon(category, colors.onPrimaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(category.title, style = MaterialTheme.typography.titleSmall)
                if (children.isNotEmpty()) {
                    Text(
                        children.joinToString(stringResource(R.string.comma)) { it.title },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
    }
}
