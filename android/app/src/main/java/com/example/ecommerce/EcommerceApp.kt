package com.example.ecommerce

import android.app.Application
import com.example.ecommerce.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class EcommerceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@EcommerceApp)
            modules(appModule)
        }
    }
}
