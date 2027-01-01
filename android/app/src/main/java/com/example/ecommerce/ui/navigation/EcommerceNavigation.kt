package com.example.ecommerce.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ecommerce.R
import com.example.ecommerce.ui.account.AddressEditScreen
import com.example.ecommerce.ui.account.AddressesScreen
import com.example.ecommerce.ui.account.FavoritesScreen
import com.example.ecommerce.ui.account.LoginScreen
import com.example.ecommerce.ui.account.MyCommentsScreen
import com.example.ecommerce.ui.account.ProfileEditScreen
import com.example.ecommerce.ui.account.ProfileScreen
import com.example.ecommerce.ui.account.RegisterScreen
import com.example.ecommerce.ui.cart.CartScreen
import com.example.ecommerce.ui.cart.CheckoutScreen
import com.example.ecommerce.ui.category.CategoriesScreen
import com.example.ecommerce.ui.category.CategoryProductsScreen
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
import org.koin.androidx.compose.koinViewModel

private enum class Tab(val route: Any, @param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    HOME(HomeRoute, R.string.home, R.drawable.ic_home),
    CATEGORIES(CategoriesRoute, R.string.categories, R.drawable.ic_category),
    CART(CartRoute, R.string.cart, R.drawable.ic_cart),
    PROFILE(ProfileRoute, R.string.profile, R.drawable.ic_person),
}

@Composable
fun EcommerceNavigation(viewModel: MainViewModel = koinViewModel()) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.find { entry?.destination?.hasRoute(it.route::class) == true }
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (currentTab != null) AppNavigationBar(currentTab, cartCount, navController::openTab)
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        AppNavHost(
            navController,
            Modifier.padding(padding).then(
                if (currentTab != null) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier,
            ),
        )
    }
}

@Composable
private fun AppNavigationBar(current: Tab, cartCount: Int, onTab: (Tab) -> Unit) {
    Column {
        HorizontalDivider()
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == current,
                    onClick = { onTab(tab) },
                    icon = {
                        BadgedBox(badge = { if (tab == Tab.CART && cartCount > 0) CartBadge(cartCount) }) {
                            Icon(painterResource(tab.icon), contentDescription = null)
                        }
                    },
                    label = { Text(stringResource(tab.title), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}

@Composable
private fun CartBadge(count: Int) = Badge { Text(stringResource(R.string.number, count)) }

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
    val openLogin: () -> Unit = { navController.navigate(LoginRoute) { launchSingleTop = true } }
    val openHome: () -> Unit = { navController.openTab(Tab.HOME) }

    NavHost(navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> {
            HomeScreen(
                onSearch = { navController.navigate(SearchRoute) },
                onCategory = { navController.navigate(CategoryProductsRoute(it.id, it.title)) },
                onProduct = openProduct,
            )
        }
        composable<SearchRoute> { SearchScreen(back, openProduct) }
        composable<CategoriesRoute> {
            CategoriesScreen(onCategory = { navController.navigate(CategoryProductsRoute(it.id, it.title)) })
        }
        composable<CategoryProductsRoute> { CategoryProductsScreen(back, openProduct) }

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
            ComparePickerScreen(back, onPicked = { first, second -> navController.navigate(CompareRoute(first, second)) })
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
                onOrders = { navController.navigate(OrdersRoute) },
                onFavorites = { navController.navigate(FavoritesRoute) },
                onComments = { navController.navigate(MyCommentsRoute) },
                onAddresses = { navController.navigate(AddressesRoute) },
            )
        }
        composable<ProfileEditRoute> { ProfileEditScreen(back) }
        composable<FavoritesRoute> { FavoritesScreen(back, openProduct) }
        composable<MyCommentsRoute> { MyCommentsScreen(back, openProduct) }
        composable<AddressesRoute> {
            AddressesScreen(back, onAddress = { navController.navigate(AddressEditRoute(it)) })
        }
        composable<AddressEditRoute> { AddressEditScreen(back) }
    }
}
