package com.nopalarip.kasflow.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nopalarip.kasflow.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE isDeleted = 0 ORDER BY isDefault DESC, name ASC")
    fun observeActive(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAllRaw(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CategoryEntity?

    @Upsert
    suspend fun upsert(category: CategoryEntity)

    @Upsert
    suspend fun upsertAll(categories: List<CategoryEntity>)

    @Query("UPDATE categories SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id AND isDefault = 0")
    suspend fun softDelete(id: String, updatedAtEpochMs: Long): Int

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}
