package com.nopalarip.kasflow.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nopalarip.kasflow.domain.model.Income
import com.nopalarip.kasflow.domain.model.IncomeStatus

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
    @ColumnInfo(defaultValue = "'DONE'")
    val status: String = IncomeStatus.DONE.rawValue,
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
        status = IncomeStatus.fromRaw(status),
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
            status = model.status.rawValue,
            updatedAtEpochMs = model.updatedAtEpochMs,
            isDeleted = model.isDeleted,
        )
    }
}
