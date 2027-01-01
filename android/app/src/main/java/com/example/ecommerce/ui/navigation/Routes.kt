package com.example.ecommerce.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object CategoriesRoute
@Serializable data object CartRoute
@Serializable data object ProfileRoute

@Serializable data object SearchRoute
@Serializable data class CategoryProductsRoute(val id: Int, val title: String)

@Serializable data class ProductRoute(val id: Int)
@Serializable data class PropertiesRoute(val productId: Int)
@Serializable data class CommentRoute(val productId: Int)
@Serializable data class PriceChartRoute(val productId: Int)
@Serializable data class ComparePickerRoute(val productId: Int)
@Serializable data class CompareRoute(val firstId: Int, val secondId: Int)

@Serializable data object CheckoutRoute
@Serializable data object OrdersRoute
@Serializable data class OrderRoute(val id: Int)

@Serializable data object LoginRoute
@Serializable data object RegisterRoute
@Serializable data object ProfileEditRoute
@Serializable data object PasswordRoute
@Serializable data object AppearanceRoute
@Serializable data object FavoritesRoute
@Serializable data object MyCommentsRoute
@Serializable data object AddressesRoute

/** The id of a new address is 0. */
@Serializable data class AddressEditRoute(val id: Int = 0)
