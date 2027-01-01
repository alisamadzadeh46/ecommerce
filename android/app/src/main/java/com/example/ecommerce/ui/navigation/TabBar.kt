package com.example.ecommerce.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecommerce.R
import com.example.ecommerce.ui.common.grouped
import com.example.ecommerce.ui.theme.appColors
import com.example.ecommerce.ui.theme.colors

/** The main pages of the app. */
internal enum class Tab(val route: Any, @param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    HOME(HomeRoute, R.string.home, R.drawable.ic_home),
    CATEGORIES(CategoriesRoute, R.string.categories, R.drawable.ic_category),
    CART(CartRoute, R.string.cart, R.drawable.ic_cart),
    PROFILE(ProfileRoute, R.string.profile, R.drawable.ic_person),
}

/** At the bottom of a phone. */
@Composable
internal fun BottomTabs(current: Tab, cartCount: Int, onTab: (Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        HorizontalDivider()
        NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == current,
                    onClick = { onTab(tab) },
                    icon = { TabIcon(tab, cartCount) },
                    label = { TabLabel(tab) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onPrimaryContainer,
                        selectedTextColor = colors.onSurface,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

/** At the side of a tablet. */
@Composable
internal fun SideTabs(current: Tab, cartCount: Int, onTab: (Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    NavigationRail(containerColor = colors.surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp), Arrangement.spacedBy(16.dp)) {
            Tab.entries.forEach { tab ->
                NavigationRailItem(
                    selected = tab == current,
                    onClick = { onTab(tab) },
                    icon = { TabIcon(tab, cartCount) },
                    label = { TabLabel(tab) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.onPrimaryContainer,
                        selectedTextColor = colors.onSurface,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TabIcon(tab: Tab, cartCount: Int) {
    BadgedBox(
        badge = {
            if (tab == Tab.CART && cartCount > 0) {
                Badge(containerColor = MaterialTheme.appColors.deal, contentColor = MaterialTheme.appColors.onDeal) {
                    Text(cartCount.grouped())
                }
            }
        },
    ) {
        Icon(painterResource(tab.icon), contentDescription = null)
    }
}

@Composable
private fun TabLabel(tab: Tab) {
    Text(
        stringResource(tab.title),
        // Becomes smaller when the user has chosen big letters, so the name is always complete
        autoSize = TextAutoSize.StepBased(
            minFontSize = 8.sp,
            maxFontSize = MaterialTheme.typography.labelMedium.fontSize,
        ),
        maxLines = 1,
        style = MaterialTheme.typography.labelMedium,
    )
}
