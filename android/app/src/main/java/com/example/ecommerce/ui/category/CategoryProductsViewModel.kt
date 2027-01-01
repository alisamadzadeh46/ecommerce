package com.example.ecommerce.ui.category

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.navigation.CategoryProductsRoute
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SortOrder(@param:StringRes val title: Int, val comparator: Comparator<Product>) {
    NEWEST(R.string.sort_newest, compareByDescending { it.id }),
    CHEAPEST(R.string.sort_cheapest, compareBy { it.finalPrice }),
    EXPENSIVE(R.string.sort_expensive, compareByDescending { it.finalPrice }),
    BEST(R.string.sort_best, compareByDescending { it.score }),
}

data class CategoryContent(val subcategories: List<Category>, val products: List<Product>)

/** The filters of the page. A null category means all of them. */
data class ProductFilter(val categoryId: Int? = null, val sort: SortOrder = SortOrder.NEWEST)

fun List<Product>.filtered(filter: ProductFilter): List<Product> =
    filter { filter.categoryId == null || it.category == filter.categoryId }.sortedWith(filter.sort.comparator)

class CategoryProductsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<CategoryContent>() {

    private val route = savedStateHandle.toRoute<CategoryProductsRoute>()
    val title: String = route.title

    private val _filter = MutableStateFlow(ProductFilter())
    val filter: StateFlow<ProductFilter> = _filter.asStateFlow()

    init {
        load()
    }

    override suspend fun fetch(): Result<CategoryContent> = coroutineScope {
        val categories = async { repository.categories() }
        repository.categoryProducts(route.id).map { products ->
            // Only the chips are missing when the categories could not be loaded
            val children = categories.await().getOrDefault(emptyList()).filter { it.parent == route.id }
            CategoryContent(children, products)
        }
    }

    fun setCategory(id: Int?) {
        _filter.value = _filter.value.copy(categoryId = id)
    }

    fun setSort(sort: SortOrder) {
        _filter.value = _filter.value.copy(sort = sort)
    }
}
