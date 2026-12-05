package com.nopalarip.kasflow.data.local

import com.nopalarip.kasflow.data.local.dao.CategoryDao
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import com.nopalarip.kasflow.domain.util.DateUtils

/**
 * Menyediakan 4 kategori default yang parity dengan `remaster/src/context/FinanceContext.jsx`.
 */
object DefaultCategorySeeder {
    fun defaultCategories(epochMs: Long = DateUtils.currentEpochMs()): List<CategoryEntity> = listOf(
        CategoryEntity(
            id = "kebutuhan-dapur",
            name = "Kebutuhan Dapur",
            colorHex = "#FF647C",
            iconName = "ShoppingBag",
            isDefault = true,
            updatedAtEpochMs = epochMs,
            isDeleted = false,
        ),
        CategoryEntity(
            id = "kebutuhan-rumah",
            name = "Kebutuhan Rumah",
            colorHex = "#4BC0C0",
            iconName = "Home",
            isDefault = true,
            updatedAtEpochMs = epochMs,
            isDeleted = false,
        ),
        CategoryEntity(
            id = "transportasi",
            name = "Transportasi",
            colorHex = "#94A3B8",
            iconName = "Car",
            isDefault = true,
            updatedAtEpochMs = epochMs,
            isDeleted = false,
        ),
        CategoryEntity(
            id = "lainnya",
            name = "Lainnya",
            colorHex = "#94A3B8",
            iconName = "Coffee",
            isDefault = true,
            updatedAtEpochMs = epochMs,
            isDeleted = false,
        ),
    )

    suspend fun ensureSeeded(categoryDao: CategoryDao) {
        val existing = categoryDao.getAllRaw()
        if (existing.isEmpty()) {
            categoryDao.upsertAll(defaultCategories())
        }
    }
}
