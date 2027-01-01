package com.example.ecommerce

import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest

/** A small shop with one user, one product and one cart. */
class FakeServer : Dispatcher() {

    private val server = MockWebServer()
    val url: String get() = server.url("/").toString()

    var validToken = "access-1"
    var refreshIsValid = true
    var stock = 3
    private var count = 0
    private var ordered = false
    val requests = mutableListOf<String>()

    fun start() {
        server.dispatcher = this
        server.start()
    }

    fun stop() = server.close()

    override fun dispatch(request: RecordedRequest): MockResponse {
        val path = request.url.encodedPath.removePrefix("/")
        val token = request.headers["Authorization"]
        synchronized(requests) { requests += "${request.method} $path ${token ?: "-"}" }
        if (token != null && token != "Bearer $validToken") return json("""{"detail": "Token is expired"}""", 401)
        val body = request.body?.utf8().orEmpty()
        return when {
            path == "home/" -> json("[]")
            path == "home/category/" -> json("""[{"id": 1, "title": "Phones", "image": "", "parent": null}]""")
            path == "home/product/" -> json("[$product]")
            path == "home/cheaper/" -> json("[]")
            path == "home/price/" -> json(prices)
            path == "home/product/1/" -> json("""{"Product": [$product], "Images": []}""")
            path == "home/rating/1/" || path == "home/product/1/comments/" -> json("[]")
            path == "account/dj-rest-auth/login/" ->
                if ("secret" in body) json(session) else json("""{"non_field_errors": ["Wrong password."]}""", 400)
            path == "account/dj-rest-auth/token/refresh/" ->
                if (refreshIsValid) json("""{"access": "$validToken"}""") else json("""{"detail": "Expired"}""", 401)
            token == null -> json("""{"detail": "Login is required"}""", 401)
            path == "account/dj-rest-auth/user/" -> json("""{"username": "ali"}""")
            path == "account/addresses/" -> json("[$address]")
            path == "cart/" -> json(cart)
            path == "cart/add/1/" -> changeCount(count + 1)
            path == "cart/item/1/" ->
                changeCount(if (request.method == "DELETE") 0 else body.filter(Char::isDigit).toInt())
            path == "cart/checkout/" -> json(order).also {
                count = 0
                ordered = true
            }
            path == "cart/orders/1/" && ordered -> json(order)
            else -> json("""{"detail": "Not found."}""", 404)
        }
    }

    private fun changeCount(value: Int): MockResponse {
        if (value > stock) return json("""{"detail": "Only $stock left."}""", 400)
        count = value
        return json(cart)
    }

    private fun json(body: String, code: Int = 200) =
        MockResponse.Builder().code(code).setHeader("Content-Type", "application/json").body(body).build()

    private val session get() = """{"access": "$validToken", "refresh": "refresh", "user": {"username": "ali"}}"""

    private val product
        get() = """{"id": 1, "category": 1, "title": "Galaxy A71", "description": "", "detail": "", "image": "",
            "price": 500, "final_price": 450, "discount": 10, "amount": $stock, "color": "Silver", "score": 4.5,
            "club": "", "warranty": "18 months", "highest_price": 500, "is_lowest_price": true,
            "is_favorite": false}"""

    private val prices = """[{"id": 1, "price": 500, "create_at": "2026-10-01"},
        {"id": 2, "price": 450, "create_at": "2026-12-01"}]"""

    private val cart
        get() = if (count == 0) {
            """{"items": [], "count": 0, "price": 0, "discount": 0, "total_price": 0}"""
        } else {
            """{"items": [{"id": 1, "product": $product, "count": $count, "total_price": ${450 * count}}],
                "count": $count, "price": ${500 * count}, "discount": ${50 * count}, "total_price": ${450 * count}}"""
        }

    private val address = """{"id": 1, "full_name": "Ali", "phone": "09120000000", "city": "Tehran",
        "street": "Azadi 1", "postal_code": "1234567890"}"""

    private val order = """{"id": 1, "status": "pending", "full_name": "Ali", "phone": "09120000000", "city": "Tehran",
        "street": "Azadi 1", "postal_code": "1234567890", "total_price": 900, "create_at": "2027-01-01T10:00:00Z",
        "items": [{"id": 1, "product": 1, "title": "Galaxy A71", "image": null, "price": 450, "count": 2,
        "total_price": 900}]}"""
}
