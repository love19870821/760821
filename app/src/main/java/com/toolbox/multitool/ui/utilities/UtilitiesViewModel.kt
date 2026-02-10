package com.toolbox.multitool.ui.utilities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toolbox.multitool.data.repository.CalculatorRepository
import com.toolbox.multitool.data.repository.CurrencyRepository
import com.toolbox.multitool.domain.usecase.CalculateExpressionUseCase
import com.toolbox.multitool.domain.usecase.CurrencyConversionUseCase
import com.toolbox.multitool.domain.usecase.UnitCategory
import com.toolbox.multitool.domain.usecase.UnitConversionUseCase
import com.toolbox.multitool.domain.usecase.UnitItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UtilitiesViewModel @Inject constructor(
    private val calculatorRepository: CalculatorRepository,
    private val calculateExpressionUseCase: CalculateExpressionUseCase,
    private val unitConversionUseCase: UnitConversionUseCase,
    private val currencyRepository: CurrencyRepository,
    private val currencyConversionUseCase: CurrencyConversionUseCase
) : ViewModel() {
    private val _display = MutableStateFlow("0")
    val display: StateFlow<String> = _display

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history: StateFlow<List<String>> = _history

    private val _currencyRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val currencyRates: StateFlow<Map<String, Double>> = _currencyRates

    private var memoryValue: Double = 0.0

    fun appendValue(value: String) {
        _display.value = if (_display.value == "0") value else _display.value + value
    }

    fun clear() {
        _display.value = "0"
    }

    fun calculate() {
        val expression = _display.value
        val result = calculateExpressionUseCase.calculate(expression)
        result.onSuccess {
            _display.value = it.toString()
            viewModelScope.launch {
                calculatorRepository.insertHistory(expression, it.toString())
                loadHistory()
            }
        }.onFailure {
            _display.value = "錯誤"
        }
    }

    fun memoryPlus() {
        memoryValue += _display.value.toDoubleOrNull() ?: 0.0
    }

    fun memoryMinus() {
        memoryValue -= _display.value.toDoubleOrNull() ?: 0.0
    }

    fun memoryRecall() {
        _display.value = memoryValue.toString()
    }

    fun memoryClear() {
        memoryValue = 0.0
    }

    fun loadHistory() {
        viewModelScope.launch {
            val entries = calculatorRepository.getHistory()
            _history.value = entries.map { "${it.expression} = ${it.result}" }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            calculatorRepository.clearHistory()
            _history.value = emptyList()
        }
    }

    fun convertUnit(category: UnitCategory, from: UnitItem, to: UnitItem, value: Double): String {
        val result = unitConversionUseCase.convert(category, from, to, value)
        return unitConversionUseCase.format(result)
    }

    fun fetchCurrency(base: String = "USD", forceRefresh: Boolean = false) {
        viewModelScope.launch {
            val entity = currencyRepository.fetchRates(base, forceRefresh)
            _currencyRates.value = currencyRepository.parseRates(entity)
        }
    }

    fun convertCurrency(from: String, to: String, amount: Double): String {
        val result = currencyConversionUseCase.convert(_currencyRates.value, from, to, amount)
        return unitConversionUseCase.format(result)
    }
}
