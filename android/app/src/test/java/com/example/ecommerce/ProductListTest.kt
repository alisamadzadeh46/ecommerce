package com.example.ecommerce

import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.Property
import com.example.ecommerce.ui.category.ProductFilter
import com.example.ecommerce.ui.category.SortOrder
import com.example.ecommerce.ui.category.filtered
import com.example.ecommerce.ui.product.ComparedGroup
import com.example.ecommerce.ui.product.ComparedProperty
import com.example.ecommerce.ui.product.compareProperties
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductListTest {

    private val products = listOf(
        product(id = 1, category = 1, price = 300, score = 4f),
        product(id = 2, category = 2, price = 100, score = 5f),
        product(id = 3, category = 1, price = 200, score = 3f),
    )

    private fun ids(filter: ProductFilter) = products.filtered(filter).map { it.id }

    @Test
    fun `sorts the products`() {
        assertEquals(listOf(3, 2, 1), ids(ProductFilter()))
        assertEquals(listOf(2, 3, 1), ids(ProductFilter(sort = SortOrder.CHEAPEST)))
        assertEquals(listOf(1, 3, 2), ids(ProductFilter(sort = SortOrder.EXPENSIVE)))
        assertEquals(listOf(2, 1, 3), ids(ProductFilter(sort = SortOrder.BEST)))
    }

    @Test
    fun `shows the products of one category`() {
        assertEquals(listOf(3, 1), ids(ProductFilter(categoryId = 1)))
    }

    @Test
    fun `puts the same properties next to each other`() {
        val first = properties("Display" to "", "Size" to "6.7 in", "Storage" to "", "Memory" to "128 GB")
        val second = properties("Display" to "", "Size" to "6.5 in", "Glass" to "Yes")
        assertEquals(
            listOf(
                ComparedGroup(
                    "Display",
                    listOf(ComparedProperty("Size", "6.7 in", "6.5 in"), ComparedProperty("Glass", null, "Yes")),
                ),
                ComparedGroup("Storage", listOf(ComparedProperty("Memory", "128 GB", null))),
            ),
            compareProperties(first, second),
        )
    }

    private fun properties(vararg pairs: Pair<String, String>) =
        pairs.mapIndexed { index, (title, value) -> Property(index, title, value) }

    private fun product(id: Int, category: Int, price: Int, score: Float) = Product(
        id = id, category = category, title = "", description = "", detail = "", image = "", price = price,
        finalPrice = price, discount = 0, amount = 1, color = "", score = score, club = "", warranty = "",
    )
}
