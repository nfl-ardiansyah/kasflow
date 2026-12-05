package com.nopalarip.kasflow.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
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
    version = 1,
    exportSchema = true,
)
@ConstructedBy(FinanceDatabaseConstructor::class)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun backupTransactionDao(): BackupTransactionDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object FinanceDatabaseConstructor : RoomDatabaseConstructor<FinanceDatabase> {
    override fun initialize(): FinanceDatabase
}
