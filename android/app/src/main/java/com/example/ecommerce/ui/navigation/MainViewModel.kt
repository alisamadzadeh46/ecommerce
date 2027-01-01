package com.example.ecommerce.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.local.AppearanceStore
import com.example.ecommerce.data.model.Appearance
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    accountRepository: AccountRepository,
    cartRepository: CartRepository,
    appearanceStore: AppearanceStore,
) : ViewModel() {

    /** Null until the saved look is read. */
    val appearance: StateFlow<Appearance?> =
        appearanceStore.appearance.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val cartCount: StateFlow<Int> = cartRepository.cart.map { it?.count ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        // Loads the cart after sign in and forgets it after sign out
        viewModelScope.launch {
            accountRepository.isLoggedIn.collectLatest { loggedIn ->
                if (loggedIn) cartRepository.refresh() else cartRepository.clear()
            }
        }
    }
}
