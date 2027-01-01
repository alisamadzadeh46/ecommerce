package com.example.ecommerce

import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.data.local.Tokens
import com.example.ecommerce.data.remote.ApiException
import com.example.ecommerce.data.remote.ApiService
import com.example.ecommerce.data.remote.createApiService
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionTest {

    private val server = FakeServer()
    private val session = SessionStore(MemoryDataStore())
    private lateinit var api: ApiService

    @Before
    fun setUp() {
        server.start()
        api = createApiService(server.url, session)
    }

    @After
    fun tearDown() = server.stop()

    @Test
    fun `login keeps the tokens and sends them`() = runBlocking {
        AccountRepository(api, session).login("ali", "secret").getOrThrow()
        assertEquals(Tokens("access-1", "refresh"), session.current())
        CartRepository(api).refresh().getOrThrow()
        assertEquals("GET cart/ Bearer access-1", server.requests.last())
    }

    @Test
    fun `a wrong password shows the message of the server`() = runBlocking {
        val error = AccountRepository(api, session).login("ali", "wrong").exceptionOrNull()
        assertTrue(error is ApiException)
        assertEquals("Wrong password.", error?.message)
        assertNull(session.current())
    }

    @Test
    fun `an expired token is refreshed once and the requests are repeated`() = runBlocking {
        session.save(Tokens("old", "refresh"))
        List(4) { async(Dispatchers.IO) { api.cart() } }.awaitAll()
        assertEquals("access-1", session.current()?.access)
        assertEquals(1, server.requests.count { "token/refresh" in it })
    }

    @Test
    fun `the user is signed out when the refresh token is expired`() = runBlocking {
        server.refreshIsValid = false
        session.save(Tokens("old", "refresh"))
        assertTrue(CartRepository(api).refresh().isFailure)
        assertNull(session.current())
    }

    @Test
    fun `public pages still open when the session is expired`() = runBlocking {
        server.refreshIsValid = false
        session.save(Tokens("old", "refresh"))
        assertEquals(1, api.amazingProducts().size)
        assertEquals("GET home/product/ -", server.requests.last())
    }

    @Test
    fun `the user stays signed in when the server can not be reached`() = runBlocking {
        session.save(Tokens("access-1", "refresh"))
        server.stop()
        assertTrue(CartRepository(api).refresh().isFailure)
        assertEquals("access-1", session.current()?.access)
    }

    @Test
    fun `the cart can not have more than the stock`() = runBlocking {
        session.save(Tokens("access-1", "refresh"))
        server.stock = 1
        val cart = CartRepository(api)
        cart.add(1).getOrThrow()
        assertEquals("Only 1 left.", cart.add(1).exceptionOrNull()?.message)
        assertEquals(1, cart.cart.value?.count)
    }
}
