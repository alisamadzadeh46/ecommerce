package com.example.ecommerce.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class RegisterRequest(val username: String, val password1: String, val password2: String)

@Serializable
data class AuthResponse(val access: String, val refresh: String, val user: User)

@Serializable
data class RefreshRequest(val refresh: String)

@Serializable
data class RefreshResponse(val access: String)

@Serializable
data class User(
    val username: String,
    val email: String = "",
    @SerialName("first_name") val firstName: String = "",
    @SerialName("last_name") val lastName: String = "",
) {
    val displayName: String get() = "$firstName $lastName".trim().ifEmpty { username }
}

@Serializable
data class UserRequest(
    val email: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
)

@Serializable
data class PasswordRequest(
    @SerialName("old_password") val oldPassword: String,
    @SerialName("new_password1") val newPassword1: String,
    @SerialName("new_password2") val newPassword2: String,
)

@Serializable
data class Favorite(val id: Int, val product: Product)

private const val POSTAL_CODE_LENGTH = 10

@Serializable
data class Address(
    val id: Int = 0,
    @SerialName("full_name") val fullName: String = "",
    val phone: String = "",
    val city: String = "",
    val street: String = "",
    @SerialName("postal_code") val postalCode: String = "",
) {
    val isComplete: Boolean
        get() = listOf(fullName, phone, city, street, postalCode).all { it.isNotBlank() }
    val hasValidPostalCode: Boolean get() = postalCode.length == POSTAL_CODE_LENGTH
}
