package com.example.ecommerce.ui.home

import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Slider
import com.example.ecommerce.data.remote.apiCall
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.LoadViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class HomeContent(
    val sliders: List<Slider>,
    val categories: List<Category>,
    val cheaper: List<Product>,
    val products: List<Product>,
)

class HomeViewModel(private val repository: CatalogRepository) : LoadViewModel<HomeContent>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<HomeContent> = apiCall {
        coroutineScope {
            val sliders = async { repository.sliders() }
            val categories = async { repository.categories() }
            val cheaper = async { repository.cheaperProducts() }
            val products = async { repository.amazingProducts() }
            HomeContent(
                sliders = sliders.await().getOrThrow(),
                categories = categories.await().getOrThrow().filter { it.parent == null },
                cheaper = cheaper.await().getOrThrow(),
                products = products.await().getOrThrow(),
            )
        }
    }
}
