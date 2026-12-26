package com.nopalarip.kasflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nopalarip.kasflow.data.local.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes WHERE monthKey = :monthKey AND isDeleted = 0 ORDER BY dateEpochMs DESC, updatedAtEpochMs DESC")
    fun observeByMonth(monthKey: String): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE isDeleted = 0 AND monthKey LIKE :yearPrefix || '%' ORDER BY dateEpochMs DESC")
    fun observeByYear(yearPrefix: String): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes")
    suspend fun getAllRaw(): List<IncomeEntity>

    @Query("SELECT * FROM incomes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): IncomeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(income: IncomeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(incomes: List<IncomeEntity>)

    @Query("UPDATE incomes SET status = :status, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id AND isDeleted = 0")
    suspend fun updateStatus(id: String, status: String, updatedAtEpochMs: Long)

    @Query("UPDATE incomes SET isDeleted = 1, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id")
    suspend fun softDelete(id: String, updatedAtEpochMs: Long)

    @Query("DELETE FROM incomes")
    suspend fun deleteAll()
}
