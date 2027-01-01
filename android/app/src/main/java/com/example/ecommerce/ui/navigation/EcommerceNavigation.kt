package com.example.ecommerce.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ecommerce.data.model.Category
import com.example.ecommerce.ui.account.AddressEditScreen
import com.example.ecommerce.ui.account.AddressesScreen
import com.example.ecommerce.ui.account.AppearanceScreen
import com.example.ecommerce.ui.account.FavoritesScreen
import com.example.ecommerce.ui.account.LoginScreen
import com.example.ecommerce.ui.account.MyCommentsScreen
import com.example.ecommerce.ui.account.PasswordScreen
import com.example.ecommerce.ui.account.ProfileEditScreen
import com.example.ecommerce.ui.account.ProfileScreen
import com.example.ecommerce.ui.account.RegisterScreen
import com.example.ecommerce.ui.cart.CartScreen
import com.example.ecommerce.ui.cart.CheckoutScreen
import com.example.ecommerce.ui.category.CategoriesScreen
import com.example.ecommerce.ui.category.CategoryProductsScreen
import com.example.ecommerce.ui.common.isWideWindow
import com.example.ecommerce.ui.home.HomeScreen
import com.example.ecommerce.ui.order.OrderScreen
import com.example.ecommerce.ui.order.OrdersScreen
import com.example.ecommerce.ui.product.CommentScreen
import com.example.ecommerce.ui.product.ComparePickerScreen
import com.example.ecommerce.ui.product.CompareScreen
import com.example.ecommerce.ui.product.PriceChartScreen
import com.example.ecommerce.ui.product.ProductScreen
import com.example.ecommerce.ui.product.PropertiesScreen
import com.example.ecommerce.ui.search.SearchScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

@Composable
fun EcommerceNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.find { entry?.destination?.hasRoute(it.route::class) == true }
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()
    val isWide = isWideWindow()

    Surface(color = MaterialTheme.colorScheme.background) {
        Row {
            if (currentTab != null && isWide) SideTabs(currentTab, cartCount, navController::openTab)
            Column(Modifier.weight(1f)) {
                val usedInsets = when {
                    currentTab == null -> WindowInsets(0)
                    isWide -> WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                    else -> WindowInsets.navigationBars
                }
                AppNavHost(navController, Modifier.weight(1f).consumeWindowInsets(usedInsets))
                if (currentTab != null && !isWide) BottomTabs(currentTab, cartCount, navController::openTab)
            }
        }
    }
}

/** Every tab keeps its own state. */
private fun NavHostController.openTab(tab: Tab) = navigate(tab.route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val back: () -> Unit = { navController.navigateUp() }
    val openProduct: (Int) -> Unit = { navController.navigate(ProductRoute(it)) }
    val openCategory: (Category) -> Unit = { navController.navigate(CategoryProductsRoute(it.id, it.title)) }
    val openSearch: () -> Unit = { navController.navigate(SearchRoute) { launchSingleTop = true } }
    val openLogin: () -> Unit = { navController.navigate(LoginRoute) { launchSingleTop = true } }
    val openHome: () -> Unit = { navController.openTab(Tab.HOME) }

    NavHost(navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> {
            HomeScreen(
                onSearch = openSearch,
                onCategory = openCategory,
                onProduct = openProduct,
            )
        }
        composable<SearchRoute> { SearchScreen(back, openProduct) }
        composable<CategoriesRoute> { CategoriesScreen(openCategory) }
        composable<CategoryProductsRoute> { CategoryProductsScreen(back, openSearch, openProduct) }

        composable<ProductRoute> {
            ProductScreen(
                onBack = back,
                onLogin = openLogin,
                onCart = { navController.openTab(Tab.CART) },
                onProperties = { navController.navigate(PropertiesRoute(it)) },
                onPriceChart = { navController.navigate(PriceChartRoute(it)) },
                onCompare = { navController.navigate(ComparePickerRoute(it)) },
                onWriteComment = { navController.navigate(CommentRoute(it)) },
            )
        }
        composable<PropertiesRoute> { PropertiesScreen(back) }
        composable<CommentRoute> { CommentScreen(back) }
        composable<PriceChartRoute> { PriceChartScreen(back) }
        composable<ComparePickerRoute> {
            ComparePickerScreen(
                back,
                onPicked = { first, second -> navController.navigate(CompareRoute(first, second)) },
            )
        }
        composable<CompareRoute> { CompareScreen(back, openProduct) }

        composable<CartRoute> {
            CartScreen(
                onProduct = openProduct,
                onLogin = openLogin,
                onShop = openHome,
                onCheckout = { navController.navigate(CheckoutRoute) },
            )
        }
        composable<CheckoutRoute> {
            CheckoutScreen(
                onBack = back,
                onAddAddress = { navController.navigate(AddressEditRoute()) },
                onOrdered = { id ->
                    navController.navigate(OrderRoute(id)) { popUpTo<CheckoutRoute> { inclusive = true } }
                },
            )
        }
        composable<OrdersRoute> { OrdersScreen(back, onOrder = { navController.navigate(OrderRoute(it)) }) }
        composable<OrderRoute> { OrderScreen(back, openProduct) }

        composable<LoginRoute> {
            LoginScreen(back, onRegister = { navController.navigate(RegisterRoute) }, onDone = back)
        }
        composable<RegisterRoute> {
            RegisterScreen(back, onDone = { navController.popBackStack<LoginRoute>(inclusive = true) })
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onLogin = openLogin,
                onEdit = { navController.navigate(ProfileEditRoute) },
                onPassword = { navController.navigate(PasswordRoute) },
                onAppearance = { navController.navigate(AppearanceRoute) },
                onOrders = { navController.navigate(OrdersRoute) },
                onFavorites = { navController.navigate(FavoritesRoute) },
                onComments = { navController.navigate(MyCommentsRoute) },
                onAddresses = { navController.navigate(AddressesRoute) },
            )
        }
        composable<ProfileEditRoute> { ProfileEditScreen(back) }
        composable<PasswordRoute> { PasswordScreen(back) }
        composable<AppearanceRoute> { AppearanceScreen(back) }
        composable<FavoritesRoute> { FavoritesScreen(back, openProduct) }
        composable<MyCommentsRoute> { MyCommentsScreen(back, openProduct) }
        composable<AddressesRoute> {
            AddressesScreen(back, onAddress = { navController.navigate(AddressEditRoute(it)) })
        }
        composable<AddressEditRoute> { AddressEditScreen(back) }
    }
}
