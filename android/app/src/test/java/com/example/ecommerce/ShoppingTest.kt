package com.example.ecommerce

import android.app.Application
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.di.BASE_URL
import com.example.ecommerce.di.appModule
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Opens the real app with a fake server and buys something. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ShoppingTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val server = FakeServer()
    private lateinit var activity: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        server.start()
        startKoin {
            androidContext(ApplicationProvider.getApplicationContext())
            allowOverride(true)
            modules(
                appModule,
                module {
                    single(BASE_URL) { server.url }
                    single { SessionStore(MemoryDataStore()) }
                },
            )
        }
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        activity.close()
        stopKoin()
        server.stop()
    }

    private fun button(text: String) = hasText(text) and hasClickAction()

    private fun tap(text: String) {
        compose.waitUntilAtLeastOneExists(button(text), 10_000)
        compose.onAllNodes(button(text))[0].performClick()
    }

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), 10_000)

    @Test
    fun buyProduct() {
        tap("Galaxy A71")
        // Asks for an account first
        tap("Add to cart")
        waitFor("Username")
        compose.onNode(hasSetTextAction() and hasText("Username")).performTextInput("ali")
        compose.onNode(hasSetTextAction() and hasText("Password")).performTextInput("wrong")
        compose.onAllNodes(button("Log in"))[0].performClick()
        waitFor("Wrong password.")
        compose.onNode(hasSetTextAction() and hasText("Password")).performTextInput("secret")
        tap("Log in")

        tap("Add to cart")
        waitFor("View cart")
        compose.onNodeWithContentDescription("One more").performClick()
        tap("View cart")
        waitFor("Price (2)")
        compose.onNodeWithText("-$100", substring = true).assertIsDisplayed()

        tap("Checkout")
        waitFor("Tehran, Azadi 1")
        tap("Place order")
        waitFor("Order 1")
        waitFor("Pending")
        compose.onNodeWithContentDescription("Back").performClick()
        waitFor("Your cart is empty")
    }

    @Test
    fun emptyStock() {
        server.stock = 0
        tap("Galaxy A71")
        compose.waitUntilAtLeastOneExists(button("Out of stock"), 10_000)
        compose.onNode(button("Out of stock")).assertIsNotEnabled()
    }

    @Test
    fun retryWithoutConnection() {
        waitFor("Galaxy A71")
        server.stop()
        tap("Galaxy A71")
        waitFor("Could not connect to the server. Check your internet connection.")
        compose.onNodeWithText("Try again").performScrollTo().assertIsDisplayed()
    }
}
