package com.nopalarip.kasflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity

/**
 * DAO transaksi atomik untuk operasi Replace All / Merge saat restore JSON backup.
 */
@Dao
interface BackupTransactionDao {
    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM incomes")
    suspend fun clearIncomes()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Upsert
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncomes(incomes: List<IncomeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(budgets: List<BudgetEntity>)

    @Transaction
    suspend fun replaceAllData(
        categories: List<CategoryEntity>,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        budgets: List<BudgetEntity>,
    ) {
        // Hapus child tables terlebih dahulu karena FK expenses.categoryId -> categories.id
        clearExpenses()
        clearBudgets()
        clearIncomes()
        clearCategories()

        upsertAllData(categories, incomes, expenses, budgets)
    }

    @Transaction
    suspend fun upsertAllData(
        categories: List<CategoryEntity>,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        budgets: List<BudgetEntity>,
    ) {
        if (categories.isNotEmpty()) insertCategories(categories)
        if (incomes.isNotEmpty()) insertIncomes(incomes)
        if (expenses.isNotEmpty()) insertExpenses(expenses)
        if (budgets.isNotEmpty()) insertBudgets(budgets)
    }
}
