package com.example.ecommerce

import android.app.Application
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import com.example.ecommerce.data.model.Appearance
import com.example.ecommerce.data.model.ColorTheme
import com.example.ecommerce.data.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AppearanceTest {

    @get:Rule(order = 0)
    val compose = createEmptyComposeRule()

    @get:Rule(order = 1)
    val app = AppRule()

    @Test
    fun changesTheColorsWithoutAnAccount() {
        compose.tap("Account")
        compose.tap("Appearance")
        compose.waitFor("Navy and yellow")
        compose.onNode(button("Navy and yellow")).assertIsSelected()

        compose.tap("Plum and pink")
        compose.tap("Dark")
        compose.waitForIdle()

        compose.onNode(button("Plum and pink")).assertIsSelected()
        compose.onNode(button("Dark")).assertIsSelected()
        val saved = runBlocking { app.appearanceStore.appearance.first() }
        assertEquals(Appearance(ColorTheme.PLUM, ThemeMode.DARK), saved)
    }
}
