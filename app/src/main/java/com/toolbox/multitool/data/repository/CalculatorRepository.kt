package com.toolbox.multitool.data.repository

import com.toolbox.multitool.data.db.CalculatorHistoryDao
import com.toolbox.multitool.data.db.CalculatorHistoryEntity
import javax.inject.Inject

class CalculatorRepository @Inject constructor(
    private val dao: CalculatorHistoryDao
) {
    suspend fun getHistory(): List<CalculatorHistoryEntity> = dao.getAll()

    suspend fun insertHistory(expression: String, result: String) {
        dao.insert(
            CalculatorHistoryEntity(
                expression = expression,
                result = result,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearHistory() = dao.clear()
}
