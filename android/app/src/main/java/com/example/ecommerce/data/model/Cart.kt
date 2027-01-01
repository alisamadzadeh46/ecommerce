package com.example.ecommerce.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cart(
    val items: List<CartItem>,
    val count: Int,
    val price: Int,
    val discount: Int,
    @SerialName("total_price") val totalPrice: Int,
)

@Serializable
data class CartItem(
    val id: Int,
    val product: Product,
    val count: Int,
    @SerialName("total_price") val totalPrice: Int,
)

@Serializable
data class CountRequest(val count: Int)

@Serializable
data class CheckoutRequest(val address: Int)

@Serializable
enum class OrderStatus {
    @SerialName("pending") PENDING,
    @SerialName("sent") SENT,
    @SerialName("delivered") DELIVERED,
    @SerialName("canceled") CANCELED,
}

@Serializable
data class Order(
    val id: Int,
    val status: OrderStatus,
    @SerialName("full_name") val fullName: String,
    val phone: String,
    val city: String,
    val street: String,
    @SerialName("postal_code") val postalCode: String,
    @SerialName("total_price") val totalPrice: Int,
    @SerialName("create_at") val date: String,
    val items: List<OrderItem>,
)

@Serializable
data class OrderItem(
    val id: Int,
    val product: Int?,
    val title: String,
    val image: String?,
    val price: Int,
    val count: Int,
    @SerialName("total_price") val totalPrice: Int,
)
