package com.nopalarip.kasflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nopalarip.kasflow.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE monthKey = :monthKey AND isDeleted = 0 ORDER BY dateEpochMs DESC, updatedAtEpochMs DESC")
    fun observeByMonth(monthKey: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE isDeleted = 0 AND monthKey LIKE :yearPrefix || '%' ORDER BY dateEpochMs DESC")
    fun observeByYear(yearPrefix: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllRaw(): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(expenses: List<ExpenseEntity>)

    @Query("UPDATE expenses SET status = :status, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id AND isDeleted = 0")
    suspend fun updateStatus(id: String, status: String, updatedAtEpochMs: Long)

    @Query("UPDATE expenses SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id")
    suspend fun softDelete(id: String, updatedAtEpochMs: Long)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}
