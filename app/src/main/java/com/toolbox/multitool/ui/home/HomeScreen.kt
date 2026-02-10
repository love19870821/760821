package com.toolbox.multitool.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onImage: () -> Unit,
    onVideo: () -> Unit,
    onUtilities: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "多功能工具箱", style = MaterialTheme.typography.headlineMedium)

        HomeCard(title = "圖片工具箱", description = "OCR、浮水印、清晰化、拼貼、早安圖", onClick = onImage)
        HomeCard(title = "影片工具箱", description = "裁剪與直連下載", onClick = onVideo)
        HomeCard(title = "小工具", description = "計算機、幣值/單位換算", onClick = onUtilities)

        Button(onClick = onSettings, contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)) {
            Text(text = "設定")
        }
    }
}

@Composable
private fun HomeCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
