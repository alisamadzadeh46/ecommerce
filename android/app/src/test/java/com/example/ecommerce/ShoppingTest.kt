package com.example.ecommerce

import android.app.Application
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Opens the real app with a fake server and buys something. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ShoppingTest {

    @get:Rule(order = 0)
    val compose = createEmptyComposeRule()

    @get:Rule(order = 1)
    val app = AppRule()

    private val server get() = app.server

    private fun field(label: String) = compose.onNode(hasSetTextAction() and hasContentDescription(label))

    @Test
    fun buyProduct() {
        compose.tap("Galaxy A71")
        // Asks for an account first
        compose.tap("Add to cart")
        compose.waitFor("Welcome")
        field("Username").performTextInput("ali")
        field("Password").performTextInput("wrong")
        compose.tap("Log in")
        compose.waitFor("Wrong password.")
        field("Password").performTextInput("secret")
        compose.tap("Log in")

        compose.tap("Add to cart")
        compose.waitFor("View cart")
        compose.onNodeWithContentDescription("One more").performClick()
        compose.tap("View cart")
        compose.waitFor("Price (2 items)")
        compose.waitFor("You save $100")

        compose.tap("Checkout")
        compose.waitFor("Tehran, Azadi 1")
        compose.tap("Place order")
        compose.waitFor("Order 1")
        compose.waitFor("We have received your order and are preparing it.")
        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitFor("Your cart is empty")
    }

    @Test
    fun emptyStock() {
        server.stock = 0
        compose.tap("Galaxy A71")
        compose.waitUntilAtLeastOneExists(button("Out of stock"), 10_000)
        compose.onNode(button("Out of stock")).assertIsNotEnabled()
    }

    @Test
    fun priceHistory() {
        compose.tap("Galaxy A71")
        compose.waitFor("$50 less than in October")
        compose.tap("Lowest price in 6 months")
        compose.waitFor("Price changes")
        compose.waitFor("$50 less")
        // The average of 500 and 450
        compose.waitFor("$475")
    }

    @Test
    fun retryWithoutConnection() {
        compose.waitFor("Galaxy A71")
        server.stop()
        compose.tap("Galaxy A71")
        compose.waitFor("Could not connect to the server. Check your internet connection.")
        compose.onNodeWithText("Try again").assertIsDisplayed()
    }
}
