package com.toolbox.multitool.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CalculatorHistoryDao {
    @Query("SELECT * FROM calculator_history ORDER BY createdAt DESC")
    suspend fun getAll(): List<CalculatorHistoryEntity>

    @Insert
    suspend fun insert(entity: CalculatorHistoryEntity)

    @Query("DELETE FROM calculator_history")
    suspend fun clear()
}
