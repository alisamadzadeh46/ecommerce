package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadOnResume
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductGrid
import org.koin.androidx.compose.koinViewModel

class FavoritesViewModel(private val repository: AccountRepository) : LoadViewModel<List<Product>>() {
    override suspend fun fetch(): Result<List<Product>> = repository.favorites()
}

@Composable
fun FavoritesScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: FavoritesViewModel = koinViewModel()) {
    LoadOnResume(viewModel)
    AppScaffold(stringResource(R.string.favorites), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { products ->
            if (products.isEmpty()) {
                MessageBox(stringResource(R.string.favorites_empty), R.drawable.ic_favorite_border)
            } else {
                ProductGrid(products, onProduct)
            }
        }
    }
}
