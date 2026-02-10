package com.toolbox.multitool

import com.toolbox.multitool.domain.usecase.CalculateExpressionUseCase
import com.toolbox.multitool.domain.usecase.UnitCategory
import com.toolbox.multitool.domain.usecase.UnitConversionUseCase
import com.toolbox.multitool.domain.usecase.UnitItem
import org.junit.Assert.assertEquals
import org.junit.Test

class UtilitiesUseCaseTest {
    @Test
    fun calculateExpressionSupportsPercent() {
        val useCase = CalculateExpressionUseCase()
        val result = useCase.calculate("200*10%")
        assertEquals(20.0, result.getOrNull() ?: 0.0, 0.001)
    }

    @Test
    fun convertLengthMetersToKilometers() {
        val useCase = UnitConversionUseCase()
        val meters = UnitItem("m", "公尺", 1.0)
        val km = UnitItem("km", "公里", 1000.0)
        val result = useCase.convert(UnitCategory.Length, meters, km, 1500.0)
        assertEquals(1.5, result, 0.001)
    }

    @Test
    fun convertTemperatureCToF() {
        val useCase = UnitConversionUseCase()
        val c = UnitItem("C", "攝氏", 1.0)
        val f = UnitItem("F", "華氏", 1.0)
        val result = useCase.convert(UnitCategory.Temperature, c, f, 0.0)
        assertEquals(32.0, result, 0.001)
    }
}
