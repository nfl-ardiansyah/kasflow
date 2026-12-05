package com.nopalarip.kasflow.data.backup

import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity
import com.nopalarip.kasflow.domain.util.Validators
import kotlinx.serialization.json.Json

data class MergedBackupData(
    val categories: List<CategoryEntity>,
    val incomes: List<IncomeEntity>,
    val expenses: List<ExpenseEntity>,
    val budgets: List<BudgetEntity>,
)

class JsonBackupManager {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(payload: BackupPayload): String {
        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    fun decode(rawJson: String): BackupPayload {
        require(rawJson.isNotBlank()) { "File backup JSON kosong." }
        val payload = json.decodeFromString(BackupPayload.serializer(), rawJson)
        require(payload.schemaVersion == BackupPayload.CURRENT_SCHEMA_VERSION) {
            "Versi skema backup (${payload.schemaVersion}) tidak didukung."
        }
        validatePayload(payload)
        return payload
    }

    fun mergeNewestWins(
        localCategories: List<CategoryEntity>,
        localIncomes: List<IncomeEntity>,
        localExpenses: List<ExpenseEntity>,
        localBudgets: List<BudgetEntity>,
        incoming: BackupPayload,
    ): MergedBackupData {
        val mergedCategories = mergeByKey(
            local = localCategories,
            incoming = incoming.categories.map { it.toEntity() },
            keySelector = { it.id },
            timestampSelector = { it.updatedAtEpochMs },
        )
        val mergedIncomes = mergeByKey(
            local = localIncomes,
            incoming = incoming.incomes.map { it.toEntity() },
            keySelector = { it.id },
            timestampSelector = { it.updatedAtEpochMs },
        )
        val mergedExpenses = mergeByKey(
            local = localExpenses,
            incoming = incoming.expenses.map { it.toEntity() },
            keySelector = { it.id },
            timestampSelector = { it.updatedAtEpochMs },
        )
        val mergedBudgets = mergeByKey(
            local = localBudgets,
            incoming = incoming.budgets.map { it.toEntity() },
            keySelector = { it.categoryId to it.monthKey },
            timestampSelector = { it.updatedAtEpochMs },
        )
        return MergedBackupData(
            categories = mergedCategories,
            incomes = mergedIncomes,
            expenses = mergedExpenses,
            budgets = mergedBudgets,
        )
    }

    private fun validatePayload(payload: BackupPayload) {
        payload.categories.forEach { cat ->
            require(cat.id.isNotBlank()) { "ID kategori tidak boleh kosong." }
            if (!cat.isDeleted) {
                Validators.validateCategoryName(cat.name)
            }
        }
        payload.incomes.forEach { inc ->
            require(inc.id.isNotBlank()) { "ID pemasukan tidak boleh kosong." }
            Validators.validateMonthKey(inc.monthKey)
            if (!inc.isDeleted) {
                Validators.validateSource(inc.source)
                Validators.validateDescription(inc.description)
                Validators.validateAmount(inc.amount)
            }
        }
        payload.expenses.forEach { exp ->
            require(exp.id.isNotBlank()) { "ID pengeluaran tidak boleh kosong." }
            require(exp.categoryId.isNotBlank()) { "categoryId pengeluaran tidak boleh kosong." }
            Validators.validateMonthKey(exp.monthKey)
            if (!exp.isDeleted) {
                Validators.validateDescription(exp.description)
                Validators.validateAmount(exp.amount)
            }
        }
        payload.budgets.forEach { budget ->
            require(budget.categoryId.isNotBlank()) { "categoryId budget tidak boleh kosong." }
            Validators.validateMonthKey(budget.monthKey)
            Validators.validateBudgetAmount(budget.limitAmount)
        }
    }

    private fun <T, K> mergeByKey(
        local: List<T>,
        incoming: List<T>,
        keySelector: (T) -> K,
        timestampSelector: (T) -> Long,
    ): List<T> {
        val result = linkedMapOf<K, T>()
        local.forEach { item -> result[keySelector(item)] = item }
        incoming.forEach { item ->
            val key = keySelector(item)
            val existing = result[key]
            if (existing == null || timestampSelector(item) >= timestampSelector(existing)) {
                result[key] = item
            }
        }
        return result.values.toList()
    }
}
