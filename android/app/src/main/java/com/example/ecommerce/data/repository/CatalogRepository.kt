package com.example.ecommerce.data.repository

import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.CommentRequest
import com.example.ecommerce.data.model.PricePoint
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.ProductDetail
import com.example.ecommerce.data.model.Property
import com.example.ecommerce.data.model.Rating
import com.example.ecommerce.data.model.Slider
import com.example.ecommerce.data.remote.ApiService
import com.example.ecommerce.data.remote.apiCall

class CatalogRepository(private val api: ApiService) {

    suspend fun sliders(): Result<List<Slider>> = apiCall { api.sliders() }

    suspend fun categories(): Result<List<Category>> = apiCall { api.categories() }

    suspend fun amazingProducts(): Result<List<Product>> = apiCall { api.amazingProducts() }

    suspend fun cheaperProducts(): Result<List<Product>> = apiCall { api.cheaperProducts() }

    suspend fun categoryProducts(categoryId: Int): Result<List<Product>> = apiCall { api.categoryProducts(categoryId) }

    suspend fun comparableProducts(product: Product): Result<List<Product>> =
        apiCall { api.comparableProducts(product.category).filter { it.id != product.id } }

    suspend fun search(text: String): Result<List<Product>> = apiCall { api.search(text) }

    suspend fun product(id: Int): Result<ProductDetail> = apiCall { api.product(id) }

    suspend fun properties(productId: Int): Result<List<Property>> = apiCall { api.properties(productId) }

    suspend fun ratings(productId: Int): Result<List<Rating>> = apiCall { api.ratings(productId) }

    suspend fun prices(productId: Int): Result<List<PricePoint>> = apiCall { api.prices(productId) }

    suspend fun comments(productId: Int): Result<List<Comment>> = apiCall { api.comments(productId) }

    suspend fun addComment(productId: Int, text: String, score: Int): Result<Comment> =
        apiCall { api.addComment(productId, CommentRequest(text, score)) }
}
