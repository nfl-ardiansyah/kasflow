package com.nopalarip.kasflow.data.local

import androidx.room.RoomDatabase

expect class DatabaseFactory {
    fun createBuilder(): RoomDatabase.Builder<FinanceDatabase>
}

fun buildFinanceDatabase(factory: DatabaseFactory): FinanceDatabase {
    return factory.createBuilder()
        .build()
}
