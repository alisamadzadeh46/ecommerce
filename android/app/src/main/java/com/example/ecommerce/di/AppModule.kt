package com.example.ecommerce.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.ecommerce.BuildConfig
import com.example.ecommerce.data.local.SessionStore
import com.example.ecommerce.data.remote.createApiService
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.data.repository.CartRepository
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.account.AddressEditViewModel
import com.example.ecommerce.ui.account.AddressesViewModel
import com.example.ecommerce.ui.account.FavoritesViewModel
import com.example.ecommerce.ui.account.LoginViewModel
import com.example.ecommerce.ui.account.MyCommentsViewModel
import com.example.ecommerce.ui.account.ProfileEditViewModel
import com.example.ecommerce.ui.account.ProfileViewModel
import com.example.ecommerce.ui.account.RegisterViewModel
import com.example.ecommerce.ui.cart.CartViewModel
import com.example.ecommerce.ui.cart.CheckoutViewModel
import com.example.ecommerce.ui.category.CategoriesViewModel
import com.example.ecommerce.ui.category.CategoryProductsViewModel
import com.example.ecommerce.ui.home.HomeViewModel
import com.example.ecommerce.ui.navigation.MainViewModel
import com.example.ecommerce.ui.order.OrderViewModel
import com.example.ecommerce.ui.order.OrdersViewModel
import com.example.ecommerce.ui.product.CommentViewModel
import com.example.ecommerce.ui.product.ComparePickerViewModel
import com.example.ecommerce.ui.product.CompareViewModel
import com.example.ecommerce.ui.product.PriceChartViewModel
import com.example.ecommerce.ui.product.ProductViewModel
import com.example.ecommerce.ui.product.PropertiesViewModel
import com.example.ecommerce.ui.search.SearchViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val BASE_URL = named("baseUrl")

val appModule = module {
    single(BASE_URL) { BuildConfig.BASE_URL }
    single {
        val context = androidContext()
        SessionStore(PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("session") })
    }
    single { createApiService(get(BASE_URL), get()) }

    singleOf(::CatalogRepository)
    singleOf(::AccountRepository)
    singleOf(::CartRepository)

    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::CategoriesViewModel)
    viewModelOf(::CategoryProductsViewModel)
    viewModelOf(::ProductViewModel)
    viewModelOf(::PropertiesViewModel)
    viewModelOf(::CommentViewModel)
    viewModelOf(::PriceChartViewModel)
    viewModelOf(::ComparePickerViewModel)
    viewModelOf(::CompareViewModel)
    viewModelOf(::CartViewModel)
    viewModelOf(::CheckoutViewModel)
    viewModelOf(::OrdersViewModel)
    viewModelOf(::OrderViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::ProfileEditViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::MyCommentsViewModel)
    viewModelOf(::AddressesViewModel)
    viewModelOf(::AddressEditViewModel)
}
