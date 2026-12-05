package com.nopalarip.kasflow

import android.app.Application
import com.nopalarip.kasflow.di.androidPlatformModule
import com.nopalarip.kasflow.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FinanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FinanceApplication)
            modules(androidPlatformModule, appModule)
        }
    }
}
