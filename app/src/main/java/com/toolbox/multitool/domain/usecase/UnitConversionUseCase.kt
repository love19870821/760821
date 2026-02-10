package com.toolbox.multitool.domain.usecase

import javax.inject.Inject
import kotlin.math.roundToLong

class UnitConversionUseCase @Inject constructor() {
    fun convert(category: UnitCategory, from: UnitItem, to: UnitItem, value: Double): Double {
        return when (category) {
            UnitCategory.Temperature -> convertTemperature(from, to, value)
            else -> value * from.toBaseFactor / to.toBaseFactor
        }
    }

    private fun convertTemperature(from: UnitItem, to: UnitItem, value: Double): Double {
        val celsius = when (from.id) {
            "C" -> value
            "F" -> (value - 32) * 5 / 9
            "K" -> value - 273.15
            else -> value
        }
        return when (to.id) {
            "C" -> celsius
            "F" -> celsius * 9 / 5 + 32
            "K" -> celsius + 273.15
            else -> celsius
        }
    }

    fun format(value: Double): String {
        val rounded = (value * 1000).roundToLong() / 1000.0
        return rounded.toString()
    }
}

enum class UnitCategory(val label: String) {
    Length("長度"),
    Weight("重量"),
    Area("面積"),
    Volume("體積"),
    Speed("速度"),
    Temperature("溫度")
}

data class UnitItem(val id: String, val label: String, val toBaseFactor: Double)
