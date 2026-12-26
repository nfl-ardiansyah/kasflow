package com.nopalarip.kasflow.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

actual class DatabaseFactory(private val context: Context) {
    actual fun createBuilder(): RoomDatabase.Builder<FinanceDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("finance_dashboard.db")
        return Room.databaseBuilder<FinanceDatabase>(
            context = appContext,
            name = dbFile.absolutePath,
        )
            .addMigrations(FinanceDatabase.MIGRATION_1_2)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
    }
}
