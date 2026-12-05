package com.nopalarip.kasflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nopalarip.kasflow.domain.model.Expense
import com.nopalarip.kasflow.domain.model.ExpenseStatus

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["monthKey"]),
        Index(value = ["categoryId"]),
    ],
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val description: String,
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val status: String,
    val isRecurring: Boolean = false,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): Expense = Expense(
        id = id,
        categoryId = categoryId,
        description = description,
        amount = amount,
        dateEpochMs = dateEpochMs,
        monthKey = monthKey,
        status = ExpenseStatus.fromRaw(status),
        isRecurring = isRecurring,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromDomain(model: Expense): ExpenseEntity = ExpenseEntity(
            id = model.id,
            categoryId = model.categoryId,
            description = model.description,
            amount = model.amount,
            dateEpochMs = model.dateEpochMs,
            monthKey = model.monthKey,
            status = model.status.rawValue,
            isRecurring = model.isRecurring,
            updatedAtEpochMs = model.updatedAtEpochMs,
            isDeleted = model.isDeleted,
        )
    }
}
