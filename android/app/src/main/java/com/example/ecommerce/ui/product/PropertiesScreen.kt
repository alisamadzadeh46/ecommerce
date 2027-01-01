package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Property
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.navigation.PropertiesRoute
import org.koin.androidx.compose.koinViewModel

class PropertiesViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<List<Property>>() {

    private val productId = savedStateHandle.toRoute<PropertiesRoute>().productId

    init {
        load()
    }

    override suspend fun fetch(): Result<List<Property>> = repository.properties(productId)
}

@Composable
fun PropertiesScreen(onBack: () -> Unit, viewModel: PropertiesViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.properties), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { properties ->
            if (properties.isEmpty()) {
                MessageBox(stringResource(R.string.properties_empty), R.drawable.ic_info)
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(properties, key = { it.id }) { PropertyRow(it) }
                }
            }
        }
    }
}

@Composable
private fun PropertyRow(property: Property) {
    if (property.value.isBlank()) {
        SectionTitle(property.title, Modifier.padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp))
    } else {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(property.title, Modifier.weight(2f), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(property.value, Modifier.weight(3f))
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
    }
}
