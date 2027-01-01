package com.example.ecommerce.ui.cart

import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.ui.common.BaseViewModel
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.UiText
import com.example.ecommerce.ui.common.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CartPage {
    data object SignedOut : CartPage
    data class SignedIn(val cart: UiState<Cart>) : CartPage
}

class CartViewModel(
    private val accountRepository: AccountRepository,
    private val cartRepository: CartRepository,
) : BaseViewModel() {

    private val error = MutableStateFlow<UiText?>(null)

    val page: StateFlow<CartPage> =
        combine(accountRepository.isLoggedIn, cartRepository.cart, error) { loggedIn, cart, error ->
            when {
                !loggedIn -> CartPage.SignedOut
                cart != null -> CartPage.SignedIn(UiState.Success(cart))
                error != null -> CartPage.SignedIn(UiState.Error(error))
                else -> CartPage.SignedIn(UiState.Loading)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartPage.SignedIn(UiState.Loading))

    /** Prices and stock may be different since the last visit. */
    fun refresh() {
        viewModelScope.launch {
            if (!accountRepository.isLoggedIn.first()) return@launch
            error.value = null
            cartRepository.refresh().onFailure { error.value = it.toUiText() }
        }
    }

    fun setCount(item: CartItem, count: Int) = action {
        cartRepository.setCount(item.id, count).onFailure { show(it) }
    }
}
