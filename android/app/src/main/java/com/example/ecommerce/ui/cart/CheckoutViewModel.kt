package com.example.ecommerce.ui.cart

import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.dataOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CheckoutViewModel(
    private val accountRepository: AccountRepository,
    private val cartRepository: CartRepository,
) : LoadViewModel<List<Address>>() {

    val cart: StateFlow<Cart?> = cartRepository.cart

    private val _selectedId = MutableStateFlow<Int?>(null)
    val selectedId: StateFlow<Int?> = _selectedId.asStateFlow()

    private val _orderId = MutableStateFlow<Int?>(null)

    /** The id of the new order when it is made. */
    val orderId: StateFlow<Int?> = _orderId.asStateFlow()

    override suspend fun fetch(): Result<List<Address>> = accountRepository.addresses().onSuccess { addresses ->
        val known = state.value.dataOrNull.orEmpty().map { it.id }
        val added = addresses.find { it.id !in known }
        _selectedId.value = when {
            // The user has just added this address, so it is the one for this order
            known.isNotEmpty() && added != null -> added.id
            addresses.any { it.id == _selectedId.value } -> _selectedId.value
            else -> addresses.firstOrNull()?.id
        }
    }

    fun select(address: Address) {
        _selectedId.value = address.id
    }

    fun order() = action {
        val addressId = _selectedId.value ?: return@action
        cartRepository.checkout(addressId).onSuccess { _orderId.value = it.id }.onFailure { show(it) }
    }
}
