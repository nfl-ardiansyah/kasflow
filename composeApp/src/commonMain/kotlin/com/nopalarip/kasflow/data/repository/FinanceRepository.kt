package com.nopalarip.kasflow.data.repository

import com.nopalarip.kasflow.data.backup.BackupPayload
import com.nopalarip.kasflow.data.backup.BudgetBackupDto
import com.nopalarip.kasflow.data.backup.CategoryBackupDto
import com.nopalarip.kasflow.data.backup.ExpenseBackupDto
import com.nopalarip.kasflow.data.backup.ImportMode
import com.nopalarip.kasflow.data.backup.IncomeBackupDto
import com.nopalarip.kasflow.data.backup.JsonBackupManager
import com.nopalarip.kasflow.data.local.DefaultCategorySeeder
import com.nopalarip.kasflow.data.local.dao.BackupTransactionDao
import com.nopalarip.kasflow.data.local.dao.BudgetDao
import com.nopalarip.kasflow.data.local.dao.CategoryDao
import com.nopalarip.kasflow.data.local.dao.ExpenseDao
import com.nopalarip.kasflow.data.local.dao.IncomeDao
import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity
import com.nopalarip.kasflow.domain.model.Budget
import com.nopalarip.kasflow.domain.model.Category
import com.nopalarip.kasflow.domain.model.CategoryIcons
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.model.IncomeStatus
import com.nopalarip.kasflow.domain.util.ColorHexUtils
import com.nopalarip.kasflow.domain.util.DateUtils
import com.nopalarip.kasflow.domain.util.Validators
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class FinanceRepository(
    private val categoryDao: CategoryDao,
    private val incomeDao: IncomeDao,
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val backupTransactionDao: BackupTransactionDao,
    private val backupManager: JsonBackupManager,
) {
    suspend fun ensureSeeded() {
        DefaultCategorySeeder.ensureSeeded(categoryDao)
    }

    fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeActive().map { list -> list.map { it.toDomain() } }

    fun observeIncomes(monthKey: String): Flow<List<Income>> {
        Validators.validateMonthKey(monthKey)
        return incomeDao.observeByMonth(monthKey).map { list -> list.map { it.toDomain() } }
    }

    fun observeIncomesByYear(year: Int): Flow<List<Income>> =
        incomeDao.observeByYear("$year-").map { list -> list.map { it.toDomain() } }

    fun observeExpenses(monthKey: String): Flow<List<Expense>> {
        Validators.validateMonthKey(monthKey)
        return expenseDao.observeByMonth(monthKey).map { list -> list.map { it.toDomain() } }
    }

    fun observeExpensesByYear(year: Int): Flow<List<Expense>> =
        expenseDao.observeByYear("$year-").map { list -> list.map { it.toDomain() } }

    fun observeBudgets(monthKey: String): Flow<List<Budget>> {
        Validators.validateMonthKey(monthKey)
        return budgetDao.observeByMonth(monthKey).map { list -> list.map { it.toDomain() } }
    }

    suspend fun addCategory(
        name: String,
        colorHex: String = CategoryIcons.DEFAULT_COLOR_HEX,
        iconName: String = CategoryIcons.DEFAULT_ICON,
    ): Category {
        val validName = Validators.validateCategoryName(name)
        val safeIcon = if (CategoryIcons.isSupported(iconName)) iconName else CategoryIcons.DEFAULT_ICON
        val safeColor = ColorHexUtils.normalizeHexOrNull(colorHex) ?: CategoryIcons.DEFAULT_COLOR_HEX
        val now = DateUtils.currentEpochMs()
        val entity = CategoryEntity(
            id = newUuid(),
            name = validName,
            colorHex = safeColor,
            iconName = safeIcon,
            isDefault = false,
            updatedAtEpochMs = now,
            isDeleted = false,
        )
        categoryDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun updateCategory(
        id: String,
        name: String,
        colorHex: String,
        iconName: String,
    ) {
        val existing = categoryDao.getById(id) ?: error("Kategori tidak ditemukan.")
        val validName = Validators.validateCategoryName(name)
        val safeIcon = if (CategoryIcons.isSupported(iconName)) iconName else existing.iconName
        val safeColor = ColorHexUtils.normalizeHexOrNull(colorHex) ?: existing.colorHex
        categoryDao.upsert(
            existing.copy(
                name = validName,
                colorHex = safeColor,
                iconName = safeIcon,
                updatedAtEpochMs = DateUtils.currentEpochMs(),
            ),
        )
    }

    suspend fun deleteCategory(id: String) {
        val existing = categoryDao.getById(id) ?: return
        require(!existing.isDefault) { "Kategori bawaan tidak dapat dihapus." }
        categoryDao.softDelete(id = id, updatedAtEpochMs = DateUtils.currentEpochMs())
    }

    suspend fun addIncome(
        source: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: IncomeStatus = IncomeStatus.DONE,
        targetMonthKey: String? = null,
    ): Income {
        val validSource = Validators.validateSource(source)
        val validDesc = Validators.validateDescription(description)
        val validAmount = Validators.validateAmount(amount)
        val monthKey = DateUtils.resolveMonthKeyForEntry(
            dateEpochMs = dateEpochMs,
            activeMonthKey = targetMonthKey,
        )
        val now = DateUtils.currentEpochMs()
        val entity = IncomeEntity(
            id = newUuid(),
            source = validSource,
            description = validDesc,
            amount = validAmount,
            dateEpochMs = dateEpochMs,
            monthKey = monthKey,
            status = status.rawValue,
            updatedAtEpochMs = now,
            isDeleted = false,
        )
        incomeDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun updateIncome(
        id: String,
        source: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: IncomeStatus = IncomeStatus.DONE,
        targetMonthKey: String? = null,
    ) {
        val existing = incomeDao.getById(id) ?: error("Pemasukan tidak ditemukan.")
        val validSource = Validators.validateSource(source)
        val validDesc = Validators.validateDescription(description)
        val validAmount = Validators.validateAmount(amount)
        val resolvedMonthKey = if (dateEpochMs == existing.dateEpochMs) {
            existing.monthKey
        } else {
            DateUtils.resolveMonthKeyForEntry(
                dateEpochMs = dateEpochMs,
                activeMonthKey = targetMonthKey,
            )
        }
        incomeDao.upsert(
            existing.copy(
                source = validSource,
                description = validDesc,
                amount = validAmount,
                dateEpochMs = dateEpochMs,
                monthKey = resolvedMonthKey,
                status = status.rawValue,
                updatedAtEpochMs = DateUtils.currentEpochMs(),
            ),
        )
    }

    suspend fun toggleIncomeStatus(id: String) {
        val existing = incomeDao.getById(id) ?: return
        val next = if (IncomeStatus.fromRaw(existing.status) == IncomeStatus.DONE) {
            IncomeStatus.PLANNED
        } else {
            IncomeStatus.DONE
        }
        incomeDao.updateStatus(
            id = id,
            status = next.rawValue,
            updatedAtEpochMs = DateUtils.currentEpochMs(),
        )
    }

    suspend fun deleteIncome(id: String) {
        incomeDao.softDelete(id = id, updatedAtEpochMs = DateUtils.currentEpochMs())
    }

    suspend fun addExpense(
        categoryId: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: ExpenseStatus = ExpenseStatus.DONE,
        isRecurring: Boolean = false,
        targetMonthKey: String? = null,
    ): Expense {
        val category = categoryDao.getById(categoryId)
        require(category != null && !category.isDeleted) { "Kategori tidak ditemukan." }
        val validDesc = Validators.validateDescription(description)
        val validAmount = Validators.validateAmount(amount)
        val monthKey = DateUtils.resolveMonthKeyForEntry(
            dateEpochMs = dateEpochMs,
            activeMonthKey = targetMonthKey,
        )
        val now = DateUtils.currentEpochMs()
        val entity = ExpenseEntity(
            id = newUuid(),
            categoryId = categoryId,
            description = validDesc,
            amount = validAmount,
            dateEpochMs = dateEpochMs,
            monthKey = monthKey,
            status = status.rawValue,
            isRecurring = isRecurring,
            updatedAtEpochMs = now,
            isDeleted = false,
        )
        expenseDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun updateExpense(
        id: String,
        categoryId: String,
        description: String,
        amount: Long,
        dateEpochMs: Long,
        status: ExpenseStatus,
        isRecurring: Boolean = false,
        targetMonthKey: String? = null,
    ) {
        val existing = expenseDao.getById(id) ?: error("Pengeluaran tidak ditemukan.")
        val category = categoryDao.getById(categoryId)
        require(category != null && !category.isDeleted) { "Kategori tidak ditemukan." }
        val validDesc = Validators.validateDescription(description)
        val validAmount = Validators.validateAmount(amount)
        val resolvedMonthKey = if (dateEpochMs == existing.dateEpochMs) {
            existing.monthKey
        } else {
            DateUtils.resolveMonthKeyForEntry(
                dateEpochMs = dateEpochMs,
                activeMonthKey = targetMonthKey,
            )
        }
        expenseDao.upsert(
            existing.copy(
                categoryId = categoryId,
                description = validDesc,
                amount = validAmount,
                dateEpochMs = dateEpochMs,
                monthKey = resolvedMonthKey,
                status = status.rawValue,
                isRecurring = isRecurring,
                updatedAtEpochMs = DateUtils.currentEpochMs(),
            ),
        )
    }

    suspend fun toggleExpenseStatus(id: String) {
        val existing = expenseDao.getById(id) ?: return
        val next = if (ExpenseStatus.fromRaw(existing.status) == ExpenseStatus.DONE) {
            ExpenseStatus.PLANNED
        } else {
            ExpenseStatus.DONE
        }
        expenseDao.updateStatus(
            id = id,
            status = next.rawValue,
            updatedAtEpochMs = DateUtils.currentEpochMs(),
        )
    }

    suspend fun deleteExpense(id: String) {
        expenseDao.softDelete(id = id, updatedAtEpochMs = DateUtils.currentEpochMs())
    }

    suspend fun setBudget(
        categoryId: String,
        monthKey: String,
        limitAmount: Long,
    ) {
        Validators.validateMonthKey(monthKey)
        val validLimit = Validators.validateBudgetAmount(limitAmount)
        if (validLimit == 0L) {
            budgetDao.delete(categoryId = categoryId, monthKey = monthKey)
        } else {
            budgetDao.upsert(
                BudgetEntity(
                    categoryId = categoryId,
                    monthKey = monthKey,
                    limitAmount = validLimit,
                    updatedAtEpochMs = DateUtils.currentEpochMs(),
                ),
            )
        }
    }

    fun previewBackup(rawJson: String): BackupPayload = backupManager.decode(rawJson)

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = DateUtils.currentEpochMs(),
            categories = categoryDao.getAllRaw().map { CategoryBackupDto.fromEntity(it) },
            incomes = incomeDao.getAllRaw().map { IncomeBackupDto.fromEntity(it) },
            expenses = expenseDao.getAllRaw().map { ExpenseBackupDto.fromEntity(it) },
            budgets = budgetDao.getAllRaw().map { BudgetBackupDto.fromEntity(it) },
        )
        return backupManager.encode(payload)
    }

    suspend fun importBackupJson(rawJson: String, mode: ImportMode) {
        val payload = backupManager.decode(rawJson)
        when (mode) {
            ImportMode.REPLACE_ALL -> {
                backupTransactionDao.replaceAllData(
                    categories = payload.categories.map { it.toEntity() },
                    incomes = payload.incomes.map { it.toEntity() },
                    expenses = payload.expenses.map { it.toEntity() },
                    budgets = payload.budgets.map { it.toEntity() },
                )
            }

            ImportMode.MERGE_NEWEST_WINS -> {
                val merged = backupManager.mergeNewestWins(
                    localCategories = categoryDao.getAllRaw(),
                    localIncomes = incomeDao.getAllRaw(),
                    localExpenses = expenseDao.getAllRaw(),
                    localBudgets = budgetDao.getAllRaw(),
                    incoming = payload,
                )
                backupTransactionDao.upsertAllData(
                    categories = merged.categories,
                    incomes = merged.incomes,
                    expenses = merged.expenses,
                    budgets = merged.budgets,
                )
            }
        }
        DefaultCategorySeeder.ensureSeeded(categoryDao)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun newUuid(): String = Uuid.random().toString()
}
