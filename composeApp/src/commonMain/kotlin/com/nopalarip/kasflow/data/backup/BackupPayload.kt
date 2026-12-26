package com.nopalarip.kasflow.data.backup

import com.nopalarip.kasflow.data.local.entity.BudgetEntity
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import com.nopalarip.kasflow.data.local.entity.IncomeEntity
import com.nopalarip.kasflow.domain.model.IncomeStatus
import kotlinx.serialization.Serializable

enum class ImportMode {
    REPLACE_ALL,
    MERGE_NEWEST_WINS,
}

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val categories: List<CategoryBackupDto> = emptyList(),
    val incomes: List<IncomeBackupDto> = emptyList(),
    val expenses: List<ExpenseBackupDto> = emptyList(),
    val budgets: List<BudgetBackupDto> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class CategoryBackupDto(
    val id: String,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val isDefault: Boolean = false,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toEntity(): CategoryEntity = CategoryEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        iconName = iconName,
        isDefault = isDefault,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromEntity(entity: CategoryEntity): CategoryBackupDto = CategoryBackupDto(
            id = entity.id,
            name = entity.name,
            colorHex = entity.colorHex,
            iconName = entity.iconName,
            isDefault = entity.isDefault,
            updatedAtEpochMs = entity.updatedAtEpochMs,
            isDeleted = entity.isDeleted,
        )
    }
}

@Serializable
data class IncomeBackupDto(
    val id: String,
    val source: String,
    val description: String = "",
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val status: String = IncomeStatus.DONE.rawValue,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toEntity(): IncomeEntity = IncomeEntity(
        id = id,
        source = source,
        description = description,
        amount = amount,
        dateEpochMs = dateEpochMs,
        monthKey = monthKey,
        status = IncomeStatus.fromRaw(status).rawValue,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromEntity(entity: IncomeEntity): IncomeBackupDto = IncomeBackupDto(
            id = entity.id,
            source = entity.source,
            description = entity.description,
            amount = entity.amount,
            dateEpochMs = entity.dateEpochMs,
            monthKey = entity.monthKey,
            status = IncomeStatus.fromRaw(entity.status).rawValue,
            updatedAtEpochMs = entity.updatedAtEpochMs,
            isDeleted = entity.isDeleted,
        )
    }
}

@Serializable
data class ExpenseBackupDto(
    val id: String,
    val categoryId: String,
    val description: String = "",
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val status: String,
    val isRecurring: Boolean = false,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toEntity(): ExpenseEntity = ExpenseEntity(
        id = id,
        categoryId = categoryId,
        description = description,
        amount = amount,
        dateEpochMs = dateEpochMs,
        monthKey = monthKey,
        status = status,
        isRecurring = isRecurring,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromEntity(entity: ExpenseEntity): ExpenseBackupDto = ExpenseBackupDto(
            id = entity.id,
            categoryId = entity.categoryId,
            description = entity.description,
            amount = entity.amount,
            dateEpochMs = entity.dateEpochMs,
            monthKey = entity.monthKey,
            status = entity.status,
            isRecurring = entity.isRecurring,
            updatedAtEpochMs = entity.updatedAtEpochMs,
            isDeleted = entity.isDeleted,
        )
    }
}

@Serializable
data class BudgetBackupDto(
    val categoryId: String,
    val monthKey: String,
    val limitAmount: Long,
    val updatedAtEpochMs: Long,
) {
    fun toEntity(): BudgetEntity = BudgetEntity(
        categoryId = categoryId,
        monthKey = monthKey,
        limitAmount = limitAmount,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromEntity(entity: BudgetEntity): BudgetBackupDto = BudgetBackupDto(
            categoryId = entity.categoryId,
            monthKey = entity.monthKey,
            limitAmount = entity.limitAmount,
            updatedAtEpochMs = entity.updatedAtEpochMs,
        )
    }
}
