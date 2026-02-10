package com.toolbox.multitool.ui.utilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.toolbox.multitool.domain.usecase.UnitCategory
import com.toolbox.multitool.domain.usecase.UnitItem

@Composable
fun UtilitiesScreen(onBack: () -> Unit, viewModel: UtilitiesViewModel = hiltViewModel()) {
    val display by viewModel.display.collectAsState()
    val history by viewModel.history.collectAsState()
    val currencyRates by viewModel.currencyRates.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
        viewModel.fetchCurrency()
    }

    LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(text = "小工具", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onBack) { Text(text = "返回") }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "計算機")
                    Text(text = "顯示：$display")
                    CalculatorButtons(
                        onInput = viewModel::appendValue,
                        onClear = viewModel::clear,
                        onEquals = viewModel::calculate,
                        onMemoryPlus = viewModel::memoryPlus,
                        onMemoryMinus = viewModel::memoryMinus,
                        onMemoryRecall = viewModel::memoryRecall,
                        onMemoryClear = viewModel::memoryClear
                    )
                    Button(onClick = viewModel::clearHistory) { Text(text = "清除歷史") }
                    history.take(5).forEach { Text(text = it) }
                }
            }
        }

        item {
            var amount by remember { mutableStateOf("100") }
            var from by remember { mutableStateOf("USD") }
            var to by remember { mutableStateOf("TWD") }
            val result = if (currencyRates.isNotEmpty()) {
                viewModel.convertCurrency(from, to, amount.toDoubleOrNull() ?: 0.0)
            } else {
                "尚未取得匯率"
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "幣值換算")
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("金額") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = from, onValueChange = { from = it }, label = { Text("來源幣別") })
                        OutlinedTextField(value = to, onValueChange = { to = it }, label = { Text("目標幣別") })
                    }
                    Text(text = "結果：$result")
                    Button(onClick = { viewModel.fetchCurrency(forceRefresh = true) }) { Text(text = "更新匯率") }
                }
            }
        }

        item {
            val categories = UnitCategory.values().toList()
            var selectedCategory by remember { mutableStateOf(categories.first()) }
            var fromValue by remember { mutableStateOf("1") }
            var fromUnit by remember { mutableStateOf(unitItems(selectedCategory).first()) }
            var toUnit by remember { mutableStateOf(unitItems(selectedCategory).last()) }
            val conversionResult = viewModel.convertUnit(selectedCategory, fromUnit, toUnit, fromValue.toDoubleOrNull() ?: 0.0)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "單位換算")
                    Text(text = "類別：${selectedCategory.label}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            selectedCategory = categories[(categories.indexOf(selectedCategory) + 1) % categories.size]
                            fromUnit = unitItems(selectedCategory).first()
                            toUnit = unitItems(selectedCategory).last()
                        }) { Text(text = "切換類別") }
                    }
                    OutlinedTextField(value = fromValue, onValueChange = { fromValue = it }, label = { Text("輸入值") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fromUnit.label, onValueChange = { }, label = { Text("來源單位") }, readOnly = true)
                        OutlinedTextField(value = toUnit.label, onValueChange = { }, label = { Text("目標單位") }, readOnly = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { fromUnit = nextUnit(selectedCategory, fromUnit) }) { Text(text = "切換來源") }
                        Button(onClick = { toUnit = nextUnit(selectedCategory, toUnit) }) { Text(text = "切換目標") }
                    }
                    Text(text = "結果：$conversionResult")
                }
            }
        }
    }
}

@Composable
private fun CalculatorButtons(
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onMemoryPlus: () -> Unit,
    onMemoryMinus: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = onMemoryPlus) { Text(text = "M+") }
            Button(onClick = onMemoryMinus) { Text(text = "M-") }
            Button(onClick = onMemoryRecall) { Text(text = "MR") }
            Button(onClick = onMemoryClear) { Text(text = "MC") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("sin(") }) { Text(text = "sin") }
            Button(onClick = { onInput("cos(") }) { Text(text = "cos") }
            Button(onClick = { onInput("tan(") }) { Text(text = "tan") }
            Button(onClick = { onInput("log(") }) { Text(text = "log") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("ln(") }) { Text(text = "ln") }
            Button(onClick = { onInput("sqrt(") }) { Text(text = "√") }
            Button(onClick = { onInput("^2") }) { Text(text = "x²") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("7") }) { Text(text = "7") }
            Button(onClick = { onInput("8") }) { Text(text = "8") }
            Button(onClick = { onInput("9") }) { Text(text = "9") }
            Button(onClick = { onInput("/") }) { Text(text = "÷") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("4") }) { Text(text = "4") }
            Button(onClick = { onInput("5") }) { Text(text = "5") }
            Button(onClick = { onInput("6") }) { Text(text = "6") }
            Button(onClick = { onInput("*") }) { Text(text = "×") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("1") }) { Text(text = "1") }
            Button(onClick = { onInput("2") }) { Text(text = "2") }
            Button(onClick = { onInput("3") }) { Text(text = "3") }
            Button(onClick = { onInput("-") }) { Text(text = "-") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onInput("0") }) { Text(text = "0") }
            Button(onClick = { onInput(".") }) { Text(text = ".") }
            Button(onClick = { onInput("%") }) { Text(text = "%") }
            Button(onClick = { onInput("+") }) { Text(text = "+") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = onClear) { Text(text = "C") }
            Button(onClick = onEquals) { Text(text = "=") }
        }
    }
}

private fun unitItems(category: UnitCategory): List<UnitItem> {
    return when (category) {
        UnitCategory.Length -> listOf(
            UnitItem("m", "公尺", 1.0),
            UnitItem("km", "公里", 1000.0),
            UnitItem("cm", "公分", 0.01)
        )
        UnitCategory.Weight -> listOf(
            UnitItem("kg", "公斤", 1.0),
            UnitItem("g", "公克", 0.001),
            UnitItem("lb", "磅", 0.453592)
        )
        UnitCategory.Area -> listOf(
            UnitItem("m2", "平方公尺", 1.0),
            UnitItem("ha", "公頃", 10000.0),
            UnitItem("ft2", "平方英尺", 0.092903)
        )
        UnitCategory.Volume -> listOf(
            UnitItem("l", "公升", 1.0),
            UnitItem("ml", "毫升", 0.001),
            UnitItem("m3", "立方公尺", 1000.0)
        )
        UnitCategory.Speed -> listOf(
            UnitItem("mps", "公尺/秒", 1.0),
            UnitItem("kph", "公里/小時", 0.277778),
            UnitItem("mph", "英里/小時", 0.44704)
        )
        UnitCategory.Temperature -> listOf(
            UnitItem("C", "攝氏", 1.0),
            UnitItem("F", "華氏", 1.0),
            UnitItem("K", "開氏", 1.0)
        )
    }
}

private fun nextUnit(category: UnitCategory, current: UnitItem): UnitItem {
    val items = unitItems(category)
    val index = items.indexOfFirst { it.id == current.id }
    return items[(index + 1) % items.size]
}
