package com.nopalarip.kasflow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nopalarip.kasflow.domain.model.Income

@Entity(
    tableName = "incomes",
    indices = [
        Index(value = ["monthKey"]),
    ],
)
data class IncomeEntity(
    @PrimaryKey val id: String,
    val source: String,
    val description: String,
    val amount: Long,
    val dateEpochMs: Long,
    val monthKey: String,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): Income = Income(
        id = id,
        source = source,
        description = description,
        amount = amount,
        dateEpochMs = dateEpochMs,
        monthKey = monthKey,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromDomain(model: Income): IncomeEntity = IncomeEntity(
            id = model.id,
            source = model.source,
            description = model.description,
            amount = model.amount,
            dateEpochMs = model.dateEpochMs,
            monthKey = model.monthKey,
            updatedAtEpochMs = model.updatedAtEpochMs,
            isDeleted = model.isDeleted,
        )
    }
}
