package com.example.ecommerce.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Loads the cart after sign in and forgets it after sign out. */
class MainViewModel(accountRepository: AccountRepository, cartRepository: CartRepository) : ViewModel() {

    val cartCount: StateFlow<Int> = cartRepository.cart.map { it?.count ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch {
            accountRepository.isLoggedIn.collectLatest { loggedIn ->
                if (loggedIn) cartRepository.refresh() else cartRepository.clear()
            }
        }
    }
}
