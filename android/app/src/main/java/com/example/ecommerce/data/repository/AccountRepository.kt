package com.example.ecommerce.data.repository

import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.data.local.Tokens
import com.example.ecommerce.data.model.Address
import com.example.ecommerce.data.model.AuthResponse
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.model.LoginRequest
import com.example.ecommerce.data.model.PasswordRequest
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.RefreshRequest
import com.example.ecommerce.data.model.RegisterRequest
import com.example.ecommerce.data.model.User
import com.example.ecommerce.data.model.UserRequest
import com.example.ecommerce.data.remote.ApiService
import com.example.ecommerce.data.remote.apiCall
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import retrofit2.Response

class AccountRepository(private val api: ApiService, private val session: SessionStore) {

    val isLoggedIn: Flow<Boolean> = session.isLoggedIn

    suspend fun login(username: String, password: String): Result<Unit> =
        apiCall { api.login(LoginRequest(username, password)).keep() }

    suspend fun register(username: String, password: String): Result<Unit> =
        apiCall { api.register(RegisterRequest(username, password, password)).keep() }

    /** Signs out on this phone even when the server can not be reached. */
    suspend fun logout() {
        session.current()?.let { tokens -> apiCall { api.logout(RefreshRequest(tokens.refresh)) } }
        session.clear()
    }

    suspend fun user(): Result<User> = apiCall { api.user() }

    suspend fun updateUser(firstName: String, lastName: String, email: String): Result<User> =
        apiCall { api.updateUser(UserRequest(email, firstName, lastName)) }

    suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit> =
        apiCall { api.changePassword(PasswordRequest(oldPassword, newPassword, newPassword)) }

    suspend fun favorites(): Result<List<Product>> = apiCall { api.favorites().map { it.product } }

    suspend fun setFavorite(productId: Int, favorite: Boolean): Result<Unit> = apiCall {
        val response = if (favorite) api.addFavorite(productId) else api.deleteFavorite(productId)
        response.check()
    }

    suspend fun comments(): Result<List<Comment>> = apiCall { api.myComments() }

    suspend fun addresses(): Result<List<Address>> = apiCall { api.addresses() }

    suspend fun address(id: Int): Result<Address> = apiCall { api.address(id) }

    suspend fun saveAddress(address: Address): Result<Address> =
        apiCall { if (address.id == 0) api.addAddress(address) else api.updateAddress(address.id, address) }

    suspend fun deleteAddress(id: Int): Result<Unit> = apiCall { api.deleteAddress(id).check() }

    private suspend fun AuthResponse.keep() = session.save(Tokens(access, refresh))

    private fun Response<Unit>.check() {
        if (!isSuccessful) throw HttpException(this)
    }
}
