package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LabelRow
import com.example.ecommerce.ui.common.LinePadding
import com.example.ecommerce.ui.common.LinesCard
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.navigation.PropertiesRoute
import kotlinx.coroutines.flow.map
import org.koin.androidx.compose.koinViewModel

class PropertiesViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<List<PropertyGroup>>() {

    private val productId = savedStateHandle.toRoute<PropertiesRoute>().productId

    init {
        load()
    }

    override suspend fun fetch(): Result<List<PropertyGroup>> = repository.properties(productId).map { it.toGroups() }
}

@Composable
fun PropertiesScreen(onBack: () -> Unit, viewModel: PropertiesViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.properties), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { groups ->
            if (groups.isEmpty()) {
                MessageBox(stringResource(R.string.properties_empty), R.drawable.ic_info)
            } else {
                PageList {
                    items(groups, key = { it.title }) { group ->
                        if (group.title.isNotEmpty()) SectionTitle(group.title)
                        LinesCard(group.properties) { LabelRow(it.title, it.value, Modifier.padding(LinePadding)) }
                    }
                }
            }
        }
    }
}
