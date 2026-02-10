package com.toolbox.multitool.domain.usecase

import net.objecthunter.exp4j.ExpressionBuilder
import javax.inject.Inject

class CalculateExpressionUseCase @Inject constructor() {
    fun calculate(expression: String): Result<Double> {
        return try {
            val sanitized = expression.replace("%", "/100")
            val result = ExpressionBuilder(sanitized).build().evaluate()
            Result.success(result)
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }
}
