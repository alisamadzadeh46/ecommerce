package com.example.ecommerce.ui.product

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Property
import com.example.ecommerce.data.remote.apiCall
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.navigation.ComparePickerRoute
import com.example.ecommerce.ui.navigation.CompareRoute
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class ComparePickerViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<List<Product>>() {

    val productId: Int = savedStateHandle.toRoute<ComparePickerRoute>().productId

    init {
        load()
    }

    override suspend fun fetch(): Result<List<Product>> = apiCall {
        val product = repository.product(productId).getOrThrow().products.first()
        repository.comparableProducts(product).getOrThrow()
    }
}

/** One line of the comparison. A null value means the product does not have the property. */
data class ComparedProperty(val title: String, val first: String?, val second: String?)

data class Comparison(val first: Product, val second: Product, val properties: List<ComparedProperty>)

/** Puts the properties with the same title next to each other. Headings are left out. */
fun compareProperties(first: List<Property>, second: List<Property>): List<ComparedProperty> {
    fun List<Property>.values() = filter { it.value.isNotBlank() }
        .groupBy({ it.title.trim() }, { it.value })
        .mapValues { (_, values) -> values.joinToString("\n") }

    val firstValues = first.values()
    val secondValues = second.values()
    return (firstValues.keys + secondValues.keys).map { ComparedProperty(it, firstValues[it], secondValues[it]) }
}

class CompareViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : LoadViewModel<Comparison>() {

    private val route = savedStateHandle.toRoute<CompareRoute>()

    init {
        load()
    }

    override suspend fun fetch(): Result<Comparison> = apiCall {
        coroutineScope {
            val ids = listOf(route.firstId, route.secondId)
            val products = ids.map { async { repository.product(it).getOrThrow().products.first() } }
            val properties = ids.map { async { repository.properties(it).getOrThrow() } }
            val (first, second) = products.awaitAll()
            val (firstProperties, secondProperties) = properties.awaitAll()
            Comparison(first, second, compareProperties(firstProperties, secondProperties))
        }
    }
}
