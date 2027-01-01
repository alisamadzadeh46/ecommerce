package com.example.ecommerce.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.HttpException

/** The server refused the request and explained why. */
class ApiException(message: String, cause: Throwable) : Exception(message, cause)

/** Like runCatching, but a cancelled coroutine stays cancelled and the answer of the server is read. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    val message = e.response()?.errorBody()?.string()?.let(::parseApiError)
    Result.failure(if (message == null) e else ApiException(message, e))
} catch (e: Exception) {
    Result.failure(e)
}

/** Finds the first message in the error of Django REST framework: {"detail": "..."} or {"field": ["..."]}. */
fun parseApiError(body: String): String? = try {
    AppJson.parseToJsonElement(body).firstMessage()
} catch (_: SerializationException) {
    null
}

private fun JsonElement.firstMessage(): String? = when (this) {
    is JsonPrimitive -> content.takeIf { isString && it.isNotBlank() }
    is JsonArray -> firstNotNullOfOrNull { it.firstMessage() }
    is JsonObject -> this["detail"]?.firstMessage() ?: values.firstNotNullOfOrNull { it.firstMessage() }
}
