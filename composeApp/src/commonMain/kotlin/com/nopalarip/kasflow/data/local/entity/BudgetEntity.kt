package com.nopalarip.kasflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import com.nopalarip.kasflow.domain.model.Budget

@Entity(
    tableName = "budgets",
    primaryKeys = ["categoryId", "monthKey"],
    indices = [
        Index(value = ["monthKey"]),
    ],
)
data class BudgetEntity(
    val categoryId: String,
    val monthKey: String,
    val limitAmount: Long,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): Budget = Budget(
        categoryId = categoryId,
        monthKey = monthKey,
        limitAmount = limitAmount,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(model: Budget): BudgetEntity = BudgetEntity(
            categoryId = model.categoryId,
            monthKey = model.monthKey,
            limitAmount = model.limitAmount,
            updatedAtEpochMs = model.updatedAtEpochMs,
        )
    }
}
