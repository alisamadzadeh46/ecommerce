package com.example.ecommerce.data.repository

import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.model.CheckoutRequest
import com.example.ecommerce.data.model.CountRequest
import com.example.ecommerce.data.model.Order
import com.example.ecommerce.data.remote.ApiService
import com.example.ecommerce.data.remote.apiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The cart is shared by the cart page, the checkout page and the badge of the bottom bar. */
class CartRepository(private val api: ApiService) {

    private val _cart = MutableStateFlow<Cart?>(null)
    val cart: StateFlow<Cart?> = _cart.asStateFlow()

    suspend fun refresh(): Result<Unit> = update { api.cart() }

    suspend fun add(productId: Int): Result<Unit> = update { api.addToCart(productId, CountRequest(1)) }

    suspend fun setCount(itemId: Int, count: Int): Result<Unit> = update {
        if (count > 0) api.updateCartItem(itemId, CountRequest(count)) else api.deleteCartItem(itemId)
    }

    suspend fun checkout(addressId: Int): Result<Order> {
        val order = apiCall { api.checkout(CheckoutRequest(addressId)) }
        // The server has emptied the cart, or its prices and stock are different now
        refresh()
        return order
    }

    fun clear() {
        _cart.value = null
    }

    suspend fun orders(): Result<List<Order>> = apiCall { api.orders() }

    suspend fun order(id: Int): Result<Order> = apiCall { api.order(id) }

    suspend fun cancelOrder(id: Int): Result<Order> = apiCall { api.cancelOrder(id) }

    private suspend fun update(request: suspend () -> Cart): Result<Unit> =
        apiCall(request).map { _cart.value = it }
}
