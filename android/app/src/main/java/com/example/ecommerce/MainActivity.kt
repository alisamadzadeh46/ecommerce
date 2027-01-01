package com.example.ecommerce

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.ui.navigation.EcommerceNavigation
import com.example.ecommerce.ui.navigation.MainViewModel
import com.example.ecommerce.ui.theme.EcommerceTheme
import com.example.ecommerce.ui.theme.isDark
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val appearance by viewModel.appearance.collectAsStateWithLifecycle()
            // Nothing is drawn until the saved look is read, so the app never starts in the wrong colors
            appearance?.let {
                SystemBars(dark = it.mode.isDark())
                EcommerceTheme(it) { EcommerceNavigation(viewModel) }
            }
        }
    }

    /** The icons of the system bars follow the theme of the app, not the theme of the phone. */
    @Composable
    private fun SystemBars(dark: Boolean) {
        LaunchedEffect(dark) {
            val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
            enableEdgeToEdge(style, style)
        }
    }
}
