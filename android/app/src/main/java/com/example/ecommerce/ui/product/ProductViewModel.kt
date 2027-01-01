package com.example.ecommerce.ui.product

import androidx.compose.foundation.lazy.items
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.CartItem
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.ProductImage
import com.example.ecommerce.data.model.Rating
import com.example.ecommerce.data.remote.apiCall
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.dataOrNull
import com.example.ecommerce.ui.navigation.ProductRoute
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductContent(
    val product: Product,
    val images: List<ProductImage>,
    val ratings: List<Rating>,
    val comments: List<Comment>,
    val prices: PriceHistory,
) {
    /** The main photo and the photos of the gallery. */
    val photos: List<String> = listOf(product.image) + images.map { it.image }
}

class ProductViewModel(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val accountRepository: AccountRepository,
    private val cartRepository: CartRepository,
) : LoadViewModel<ProductContent>() {

    private val productId = savedStateHandle.toRoute<ProductRoute>().id

    val isLoggedIn: StateFlow<Boolean> =
        accountRepository.isLoggedIn.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Null when the product is not in the cart. */
    val cartItem: StateFlow<CartItem?> = cartRepository.cart
        .map { cart -> cart?.items?.find { it.product.id == productId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var favoriteJob: Job? = null

    init {
        // Loads again after sign in, to know if the product is a favorite
        viewModelScope.launch { accountRepository.isLoggedIn.collect { load() } }
    }

    override suspend fun fetch(): Result<ProductContent> = apiCall {
        coroutineScope {
            val detail = async { catalogRepository.product(productId) }
            val ratings = async { catalogRepository.ratings(productId) }
            val comments = async { catalogRepository.comments(productId) }
            val prices = async { catalogRepository.prices(productId) }
            val (products, images) = detail.await().getOrThrow()
            ProductContent(
                product = products.first(),
                images = images,
                ratings = ratings.await().getOrThrow(),
                comments = comments.await().getOrThrow(),
                prices = PriceHistory(prices.await().getOrThrow()),
            )
        }
    }

    /** The heart changes at once and goes back when the server refuses. */
    fun toggleFavorite() {
        if (favoriteJob?.isActive == true) return
        val favorite = !(state.value.dataOrNull ?: return).product.isFavorite
        showFavorite(favorite)
        // Not an action(), so the cart button does not have to wait
        favoriteJob = viewModelScope.launch {
            accountRepository.setFavorite(productId, favorite).onFailure {
                showFavorite(!favorite)
                show(it)
            }
        }
    }

    private fun showFavorite(favorite: Boolean) {
        val content = state.value.dataOrNull ?: return
        mutableState.value = UiState.Success(content.copy(product = content.product.copy(isFavorite = favorite)))
    }

    fun addToCart() = action {
        cartRepository.add(productId).onSuccess { show(R.string.added_to_cart) }.onFailure { show(it) }
    }

    fun setCount(count: Int) = action {
        val item = cartItem.value ?: return@action
        cartRepository.setCount(item.id, count).onFailure { show(it) }
    }
}
