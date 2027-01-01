package com.example.ecommerce.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ecommerce.R
import com.example.ecommerce.data.remote.ApiException
import java.io.IOException

/** Text for the user: one of the strings of the app or a message of the server. */
sealed interface UiText {
    data class Resource(@param:StringRes val id: Int) : UiText
    data class Raw(val text: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Resource -> stringResource(id)
    is UiText.Raw -> text
}

fun Throwable.toUiText(): UiText = when (this) {
    is ApiException -> UiText.Raw(message.orEmpty().withLocalDigits())
    is IOException -> UiText.Resource(R.string.error_connection)
    else -> UiText.Resource(R.string.error_server)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val message: UiText) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

fun <T> Result<T>.toUiState(): UiState<T> =
    fold(onSuccess = { UiState.Success(it) }, onFailure = { UiState.Error(it.toUiText()) })

val <T> UiState<T>.dataOrNull: T? get() = (this as? UiState.Success)?.data
