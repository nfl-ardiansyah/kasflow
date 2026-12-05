package com.nopalarip.kasflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nopalarip.kasflow.domain.model.Category

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val isDefault: Boolean,
    val updatedAtEpochMs: Long,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): Category = Category(
        id = id,
        name = name,
        colorHex = colorHex,
        iconName = iconName,
        isDefault = isDefault,
        updatedAtEpochMs = updatedAtEpochMs,
        isDeleted = isDeleted,
    )

    companion object {
        fun fromDomain(model: Category): CategoryEntity = CategoryEntity(
            id = model.id,
            name = model.name,
            colorHex = model.colorHex,
            iconName = model.iconName,
            isDefault = model.isDefault,
            updatedAtEpochMs = model.updatedAtEpochMs,
            isDeleted = model.isDeleted,
        )
    }
}
