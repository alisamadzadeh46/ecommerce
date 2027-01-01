package com.example.ecommerce

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ecommerce.data.local.AppearanceStore
import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.di.BASE_URL
import com.example.ecommerce.di.appModule
import org.junit.rules.ExternalResource
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** Opens the real app with a fake server. Nothing is saved on the disk. */
class AppRule : ExternalResource() {

    val server = FakeServer()
    val appearanceStore = AppearanceStore(MemoryDataStore())
    private lateinit var activity: ActivityScenario<MainActivity>

    override fun before() {
        server.start()
        startKoin {
            androidContext(ApplicationProvider.getApplicationContext())
            allowOverride(true)
            modules(
                appModule,
                module {
                    single(BASE_URL) { server.url }
                    single { SessionStore(MemoryDataStore()) }
                    single { appearanceStore }
                },
            )
        }
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    override fun after() {
        activity.close()
        stopKoin()
        server.stop()
    }
}

fun button(text: String): SemanticsMatcher = hasText(text) and hasClickAction()

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.tap(text: String) {
    waitUntilAtLeastOneExists(button(text), 10_000)
    onAllNodes(button(text)).onFirst().performClick()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.waitFor(text: String) = waitUntilAtLeastOneExists(hasText(text), 10_000)
