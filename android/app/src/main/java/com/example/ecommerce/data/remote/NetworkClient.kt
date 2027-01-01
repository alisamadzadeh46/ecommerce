package com.example.ecommerce.data.remote

import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.data.model.RefreshRequest
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val AppJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

private const val AUTHORIZATION = "Authorization"

private fun Request.withToken(token: String?): Request = newBuilder().apply {
    if (token == null) removeHeader(AUTHORIZATION) else header(AUTHORIZATION, "Bearer $token")
}.build()

/** Asks the server for messages in the language of the app. */
class LanguageInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(
        chain.request().newBuilder().header("Accept-Language", Locale.getDefault().toLanguageTag()).build(),
    )
}

/** Adds the access token of the signed in user to every request. */
class AuthInterceptor(private val session: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (ApiService.WITHOUT_TOKEN.any { request.url.encodedPath.endsWith(it) }) return chain.proceed(request)
        val token = runBlocking { session.current() }?.access
        return chain.proceed(request.withToken(token))
    }
}

/**
 * Gets a new access token when the old one has expired and repeats the request.
 * When the refresh token is not valid either, the user is signed out.
 */
class TokenAuthenticator(
    private val session: SessionStore,
    private val refreshApi: () -> ApiService,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val sentToken = response.request.header(AUTHORIZATION)?.removePrefix("Bearer ") ?: return null
        if (response.priorResponse != null) return null
        val token = synchronized(this) { runBlocking { validToken(sentToken) } }
        return token.fold(
            onSuccess = { response.request.withToken(it) },
            onFailure = { null },
        )
    }

    private suspend fun validToken(rejected: String): Result<String?> {
        val tokens = session.current() ?: return Result.success(null)
        // Another request has already refreshed the token
        if (tokens.access != rejected) return Result.success(tokens.access)
        return try {
            val access = refreshApi().refresh(RefreshRequest(tokens.refresh)).access
            session.save(tokens.copy(access = access))
            Result.success(access)
        } catch (e: HttpException) {
            if (e.code() != 401) return Result.failure(e)
            session.clear()
            Result.success(null)
        } catch (e: IOException) {
            Result.failure(e)
        }
    }
}

fun createApiService(baseUrl: String, session: SessionStore): ApiService {
    val plainClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(LanguageInterceptor())
        .build()

    fun service(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(AppJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    val refreshApi by lazy { service(plainClient) }
    return service(
        plainClient.newBuilder()
            .addInterceptor(AuthInterceptor(session))
            .authenticator(TokenAuthenticator(session) { refreshApi })
            .build(),
    )
}
