package com.toolbox.multitool.ui.image

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.toolbox.multitool.util.BitmapUtils
import androidx.compose.ui.graphics.Color

@Composable
fun ImageToolboxScreen(onBack: () -> Unit, viewModel: ImageToolboxViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val ocrText by viewModel.ocrText.collectAsState()
    val watermarkBitmap by viewModel.watermarkBitmap.collectAsState()
    val enhancedBitmap by viewModel.enhancedBitmap.collectAsState()
    val collageBitmap by viewModel.collageBitmap.collectAsState()
    val goodMorningBitmap by viewModel.goodMorningBitmap.collectAsState()

    var baseImage by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var watermarkImage by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var collageImages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.runOcr(context.contentResolver, it) }
    }

    val cameraUri = remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            cameraUri.value?.let { viewModel.runOcr(context.contentResolver, it) }
        }
    }

    val baseImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { baseImage = BitmapUtils.loadBitmap(context.contentResolver, it) }
    }

    val watermarkImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { watermarkImage = BitmapUtils.loadBitmap(context.contentResolver, it) }
    }

    val enhanceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { baseImage = BitmapUtils.loadBitmap(context.contentResolver, it) }
    }

    val collageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        collageImages = uris.map { BitmapUtils.loadBitmap(context.contentResolver, it) }
    }

    LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(text = "圖片工具箱", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onBack) { Text(text = "返回") }
        }

        item {
            FeatureCard(title = "圖片中文字擷取 (OCR)") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { galleryLauncher.launch("image/*") }) { Text(text = "從相簿選圖") }
                    Button(onClick = {
                        cameraUri.value = createImageUri(context)
                        cameraLauncher.launch(cameraUri.value)
                    }) { Text(text = "拍照辨識") }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = ocrText.ifBlank { "尚未辨識" })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { copyToClipboard(clipboardManager, ocrText) }) { Text(text = "複製結果") }
                    Button(onClick = { BitmapUtils.saveTextToDownloads(context, ocrText, "ocr_result.txt") }) { Text(text = "匯出 txt") }
                }
            }
        }

        item {
            var watermarkText by remember { mutableStateOf("© 多功能工具箱") }
            FeatureCard(title = "圖片加浮水印") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { baseImageLauncher.launch("image/*") }) { Text(text = "選擇底圖") }
                    Button(onClick = { watermarkImageLauncher.launch("image/*") }) { Text(text = "選擇 Logo") }
                }
                OutlinedTextField(value = watermarkText, onValueChange = { watermarkText = it }, label = { Text("文字浮水印") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        baseImage?.let { viewModel.applyTextWatermark(it, watermarkText) }
                    }) { Text(text = "套用文字浮水印") }
                    Button(onClick = {
                        val base = baseImage
                        val mark = watermarkImage
                        if (base != null && mark != null) {
                            viewModel.applyImageWatermark(base, mark)
                        }
                    }) { Text(text = "套用圖片浮水印") }
                }
                watermarkBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "水印結果", modifier = Modifier.fillMaxWidth().height(200.dp))
                    Button(onClick = {
                        BitmapUtils.saveBitmapToGallery(context, it, "watermark_${System.currentTimeMillis()}", android.graphics.Bitmap.CompressFormat.PNG)
                    }) { Text(text = "存到相簿") }
                }
            }
        }

        item {
            FeatureCard(title = "模糊圖片變清晰") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { enhanceLauncher.launch("image/*") }) { Text(text = "選擇圖片") }
                    Button(onClick = { baseImage?.let { viewModel.enhanceImage(it, 1) } }) { Text(text = "低強度") }
                    Button(onClick = { baseImage?.let { viewModel.enhanceImage(it, 2) } }) { Text(text = "中強度") }
                    Button(onClick = { baseImage?.let { viewModel.enhanceImage(it, 3) } }) { Text(text = "高強度") }
                }
                enhancedBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "清晰化", modifier = Modifier.fillMaxWidth().height(200.dp))
                }
            }
        }

        item {
            FeatureCard(title = "多圖片拼貼") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { collageLauncher.launch("image/*") }) { Text(text = "選擇多張圖片") }
                    Button(onClick = { if (collageImages.isNotEmpty()) viewModel.createCollage(collageImages, 2, 2) }) { Text(text = "2x2") }
                    Button(onClick = { if (collageImages.isNotEmpty()) viewModel.createCollage(collageImages, 3, 3) }) { Text(text = "3x3") }
                }
                collageBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "拼貼結果", modifier = Modifier.fillMaxWidth().height(200.dp))
                    Button(onClick = {
                        BitmapUtils.saveBitmapToGallery(context, it, "collage_${System.currentTimeMillis()}", android.graphics.Bitmap.CompressFormat.PNG)
                    }) { Text(text = "輸出圖片") }
                }
            }
        }

        item {
            val templates = listOf(
                listOf(Color(0xFFB0E0E6), Color(0xFF87CEFA)),
                listOf(Color(0xFFFFC0CB), Color(0xFFFFE4E1)),
                listOf(Color(0xFFB6E3C6), Color(0xFF4CAF50)),
                listOf(Color(0xFFFFF3E0), Color(0xFFFFCC80)),
                listOf(Color(0xFFE1BEE7), Color(0xFF8E24AA)),
                listOf(Color(0xFFFFF59D), Color(0xFFFFA000)),
                listOf(Color(0xFFB3E5FC), Color(0xFF0288D1)),
                listOf(Color(0xFFC8E6C9), Color(0xFF2E7D32)),
                listOf(Color(0xFFFFE0B2), Color(0xFFF57C00)),
                listOf(Color(0xFFD7CCC8), Color(0xFF5D4037)),
                listOf(Color(0xFFF8BBD0), Color(0xFFAD1457)),
                listOf(Color(0xFFBBDEFB), Color(0xFF1976D2))
            )
            val messages = listOf(
                "早安！願你今天心情明亮",
                "晨光灑滿窗，祝你順心",
                "新的一天，微笑出發",
                "早安，今天也要元氣滿滿",
                "願你今日步步順利",
                "早起的你最棒，保持好心情",
                "天氣再忙，也別忘了微笑",
                "新的日子，新的希望",
                "起床啦，迎接好運",
                "早安，願一切美好如期而至",
                "願你今天充滿能量",
                "陽光照進心裡，早安",
                "祝福你，今天也很順",
                "早安，願你平安喜樂",
                "一天的好心情從早安開始",
                "今天也要溫柔對待自己",
                "早安！願你事事如意",
                "新的一天，加油！",
                "祝你今天充滿笑容",
                "早安，願你收穫滿滿",
                "一杯咖啡，一句早安",
                "用微笑開啟今天",
                "早安，願你身心舒暢",
                "願你今天順順利利",
                "早安，今天也要好好生活",
                "希望你今天一切都好",
                "早安，保持熱愛",
                "祝你今天工作順心",
                "早安，和幸福同行",
                "願你今天靈感滿滿",
                "早安，心想事成",
                "新的開始，新的成長",
                "早安，充滿勇氣與力量",
                "今天也要元氣滿滿",
                "早安，願你平安健康",
                "願你今天好事連連",
                "早安，祝你順利完成目標",
                "今天也要努力發光",
                "早安，迎接美好",
                "願你今天心情清朗",
                "早安，天天好運氣",
                "開心的一天從早安開始",
                "早安，願你被溫柔以待",
                "今天也要記得微笑",
                "早安，享受生活的美好",
                "願你今日自在從容",
                "早安，擁抱每個可能",
                "讓好心情陪你一整天",
                "早安，祝你平安順遂",
                "早安，今天也要閃閃發亮"
            )
            var message by remember { mutableStateOf(messages.first()) }
            FeatureCard(title = "繁中早安圖生成") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { message = messages.random() }) { Text(text = "隨機文案") }
                    Button(onClick = { viewModel.createGoodMorning(templates.random(), message) }) { Text(text = "產生早安圖") }
                }
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("文案內容") })
                goodMorningBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "早安圖", modifier = Modifier.fillMaxWidth().height(200.dp))
                    Button(onClick = {
                        BitmapUtils.saveBitmapToGallery(context, it, "morning_${System.currentTimeMillis()}", android.graphics.Bitmap.CompressFormat.PNG)
                    }) { Text(text = "輸出到相簿") }
                }
            }
        }

        item {
            Divider()
        }
    }
}

@Composable
private fun FeatureCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

private fun copyToClipboard(clipboardManager: ClipboardManager, text: String) {
    clipboardManager.setText(AnnotatedString(text))
}

private fun createImageUri(context: Context): Uri? {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "ocr_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
    }
    return context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
}
