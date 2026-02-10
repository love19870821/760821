package com.toolbox.multitool.domain.usecase

import javax.inject.Inject

class CurrencyConversionUseCase @Inject constructor() {
    fun convert(rates: Map<String, Double>, from: String, to: String, amount: Double): Double {
        val fromRate = rates[from] ?: return 0.0
        val toRate = rates[to] ?: return 0.0
        return amount / fromRate * toRate
    }
}
