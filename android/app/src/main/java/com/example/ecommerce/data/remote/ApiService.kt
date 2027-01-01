package com.example.ecommerce.data.remote

import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.model.AuthResponse
import com.example.ecommerce.data.model.Cart
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.data.model.CheckoutRequest
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.CommentRequest
import com.example.ecommerce.data.model.CountRequest
import com.example.ecommerce.data.model.Favorite
import com.example.ecommerce.data.model.LoginRequest
import com.example.ecommerce.data.model.Order
import com.example.ecommerce.data.model.PasswordRequest
import com.example.ecommerce.data.model.PricePoint
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.ProductDetail
import com.example.ecommerce.data.model.Property
import com.example.ecommerce.data.model.Rating
import com.example.ecommerce.data.model.RefreshRequest
import com.example.ecommerce.data.model.RefreshResponse
import com.example.ecommerce.data.model.RegisterRequest
import com.example.ecommerce.data.model.Slider
import com.example.ecommerce.data.model.User
import com.example.ecommerce.data.model.UserRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Catalog

    @GET("home/")
    suspend fun sliders(): List<Slider>

    @GET("home/category/")
    suspend fun categories(): List<Category>

    @GET("home/product/")
    suspend fun amazingProducts(): List<Product>

    @GET("home/cheaper/")
    suspend fun cheaperProducts(): List<Product>

    @GET("home/categorydetail/{id}/")
    suspend fun categoryProducts(@Path("id") categoryId: Int): List<Product>

    @GET("home/comparison/{id}/")
    suspend fun comparableProducts(@Path("id") categoryId: Int): List<Product>

    @GET("home/search/")
    suspend fun search(@Query("q") text: String): List<Product>

    @GET("home/product/{id}/")
    suspend fun product(@Path("id") id: Int): ProductDetail

    @GET("home/property/{id}/")
    suspend fun properties(@Path("id") productId: Int): List<Property>

    @GET("home/rating/{id}/")
    suspend fun ratings(@Path("id") productId: Int): List<Rating>

    @GET("home/price/")
    suspend fun prices(@Query("id") productId: Int): List<PricePoint>

    @GET("home/product/{id}/comments/")
    suspend fun comments(@Path("id") productId: Int): List<Comment>

    @POST("home/product/{id}/comments/")
    suspend fun addComment(@Path("id") productId: Int, @Body body: CommentRequest): Comment

    // Account

    @POST(LOGIN)
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST(REGISTER)
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST(REFRESH)
    suspend fun refresh(@Body body: RefreshRequest): RefreshResponse

    @POST("account/dj-rest-auth/logout/")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    @GET("account/dj-rest-auth/user/")
    suspend fun user(): User

    @PATCH("account/dj-rest-auth/user/")
    suspend fun updateUser(@Body body: UserRequest): User

    @POST("account/dj-rest-auth/password/change/")
    suspend fun changePassword(@Body body: PasswordRequest)

    @GET("account/listfavorite/")
    suspend fun favorites(): List<Favorite>

    @POST("account/addfavorite/{id}/")
    suspend fun addFavorite(@Path("id") productId: Int): Response<Unit>

    @DELETE("account/addfavorite/{id}/")
    suspend fun deleteFavorite(@Path("id") productId: Int): Response<Unit>

    @GET("account/comments/")
    suspend fun myComments(): List<Comment>

    @GET("account/addresses/")
    suspend fun addresses(): List<Address>

    @GET("account/addresses/{id}/")
    suspend fun address(@Path("id") id: Int): Address

    @POST("account/addresses/")
    suspend fun addAddress(@Body address: Address): Address

    @PUT("account/addresses/{id}/")
    suspend fun updateAddress(@Path("id") id: Int, @Body address: Address): Address

    @DELETE("account/addresses/{id}/")
    suspend fun deleteAddress(@Path("id") id: Int): Response<Unit>

    // Cart and orders

    @GET("cart/")
    suspend fun cart(): Cart

    @POST("cart/add/{id}/")
    suspend fun addToCart(@Path("id") productId: Int, @Body body: CountRequest): Cart

    @PATCH("cart/item/{id}/")
    suspend fun updateCartItem(@Path("id") itemId: Int, @Body body: CountRequest): Cart

    @DELETE("cart/item/{id}/")
    suspend fun deleteCartItem(@Path("id") itemId: Int): Cart

    @POST("cart/checkout/")
    suspend fun checkout(@Body body: CheckoutRequest): Order

    @GET("cart/orders/")
    suspend fun orders(): List<Order>

    @GET("cart/orders/{id}/")
    suspend fun order(@Path("id") id: Int): Order

    @POST("cart/orders/{id}/cancel/")
    suspend fun cancelOrder(@Path("id") id: Int): Order

    companion object {
        const val LOGIN = "account/dj-rest-auth/login/"
        const val REGISTER = "account/dj-rest-auth/registration/"
        const val REFRESH = "account/dj-rest-auth/token/refresh/"

        /** Requests that must not carry the access token. */
        val WITHOUT_TOKEN = listOf(LOGIN, REGISTER, REFRESH)
    }
}
