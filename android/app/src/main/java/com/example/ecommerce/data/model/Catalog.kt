package com.example.ecommerce.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(val id: Int, val title: String, val image: String, val parent: Int? = null)

@Serializable
data class Product(
    val id: Int,
    val category: Int,
    val title: String,
    val description: String,
    val detail: String,
    val image: String,
    val price: Int,
    @SerialName("final_price") val finalPrice: Int,
    val discount: Int,
    val amount: Int,
    val color: String,
    val score: Float,
    val club: String,
    val warranty: String,
    /** The highest price of the last six months. */
    @SerialName("highest_price") val highestPrice: Int = finalPrice,
    /** True when the product was never cheaper in the last six months. */
    @SerialName("is_lowest_price") val isLowestPrice: Boolean = false,
    @SerialName("is_favorite") val isFavorite: Boolean = false,
) {
    val inStock: Boolean get() = amount > 0
    val priceDrop: Int get() = highestPrice - finalPrice
}

/** A banner of the first page. It may belong to a product. */
@Serializable
data class Slider(
    val id: Int,
    val name: String,
    val description: String = "",
    val image: String,
    val product: Product? = null,
)

@Serializable
data class ProductImage(val id: Int, val title: String, val image: String)

@Serializable
data class ProductDetail(
    @SerialName("Product") val products: List<Product>,
    @SerialName("Images") val images: List<ProductImage>,
)

/** A property without a value is the heading of the properties after it. */
@Serializable
data class Property(val id: Int, val title: String, val value: String)

@Serializable
data class Rating(val id: Int, val title: String, val value: Float)

@Serializable
data class PricePoint(val id: Int, val price: Int, @SerialName("create_at") val date: String)

@Serializable
data class Comment(
    val id: Int,
    val product: Int,
    @SerialName("product_title") val productTitle: String,
    val username: String,
    val text: String,
    val score: Int,
    val approved: Boolean,
    @SerialName("update_at") val date: String,
)

@Serializable
data class CommentRequest(val text: String, val score: Int)
