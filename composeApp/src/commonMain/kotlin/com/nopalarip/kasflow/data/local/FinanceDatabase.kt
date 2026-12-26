package com.nopalarip.kasflow.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.nopalarip.kasflow.data.local.dao.BackupTransactionDao
import com.nopalarip.kasflow.data.local.dao.BudgetDao
import com.nopalarip.kasflow.data.local.dao.CategoryDao
import com.nopalarip.kasflow.data.local.dao.ExpenseDao
import com.nopalarip.kasflow.data.local.dao.IncomeDao
import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity

@Database(
    entities = [
        CategoryEntity::class,
        IncomeEntity::class,
        ExpenseEntity::class,
        BudgetEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@ConstructedBy(FinanceDatabaseConstructor::class)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun backupTransactionDao(): BackupTransactionDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE incomes ADD COLUMN status TEXT NOT NULL DEFAULT 'DONE'",
                )
            }
        }
    }
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object FinanceDatabaseConstructor : RoomDatabaseConstructor<FinanceDatabase> {
    override fun initialize(): FinanceDatabase
}
