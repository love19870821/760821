package com.toolbox.multitool.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.toolbox.multitool.data.db.SettingsEntity

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()
    var outputFormat by remember { mutableStateOf(settings.outputFormat) }
    var folder by remember { mutableStateOf(settings.defaultExportFolder) }
    var morningSize by remember { mutableStateOf(settings.morningTextSize.toString()) }
    var morningColor by remember { mutableStateOf(settings.morningTextColor) }

    LaunchedEffect(Unit) { viewModel.load() }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "設定", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onBack) { Text(text = "返回") }

        OutlinedTextField(value = outputFormat, onValueChange = { outputFormat = it }, label = { Text("輸出格式 PNG/JPG") })
        OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text("預設匯出資料夾") })
        OutlinedTextField(value = morningSize, onValueChange = { morningSize = it }, label = { Text("早安圖文字大小") })
        OutlinedTextField(value = morningColor, onValueChange = { morningColor = it }, label = { Text("早安圖文字顏色") })

        Button(onClick = {
            viewModel.save(
                SettingsEntity(
                    outputFormat = outputFormat,
                    defaultExportFolder = folder,
                    morningTextSize = morningSize.toFloatOrNull() ?: settings.morningTextSize,
                    morningTextColor = morningColor
                )
            )
        }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "保存設定")
        }
    }
}
