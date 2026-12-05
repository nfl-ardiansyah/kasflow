package com.nopalarip.kasflow.di

import com.nopalarip.kasflow.data.local.DatabaseFactory
import com.nopalarip.kasflow.data.prefs.AndroidThemePrefsStorage
import com.nopalarip.kasflow.data.prefs.ThemePrefsStorage
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidPlatformModule = module {
    single { DatabaseFactory(androidContext()) }
    single<ThemePrefsStorage> { AndroidThemePrefsStorage(androidContext()) }
}
