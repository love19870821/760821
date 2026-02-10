package com.toolbox.multitool.ui.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.toolbox.multitool.util.ImageComposition
import com.toolbox.multitool.util.ImageProcessing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageToolboxViewModel @Inject constructor() : ViewModel() {
    private val _ocrText = MutableStateFlow("")
    val ocrText: StateFlow<String> = _ocrText

    private val _watermarkBitmap = MutableStateFlow<Bitmap?>(null)
    val watermarkBitmap: StateFlow<Bitmap?> = _watermarkBitmap

    private val _enhancedBitmap = MutableStateFlow<Bitmap?>(null)
    val enhancedBitmap: StateFlow<Bitmap?> = _enhancedBitmap

    private val _collageBitmap = MutableStateFlow<Bitmap?>(null)
    val collageBitmap: StateFlow<Bitmap?> = _collageBitmap

    private val _goodMorningBitmap = MutableStateFlow<Bitmap?>(null)
    val goodMorningBitmap: StateFlow<Bitmap?> = _goodMorningBitmap

    fun runOcr(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            try {
                val image = InputImage.fromFilePath(contentResolver, uri)
                val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                val result = recognizer.process(image).awaitText()
                _ocrText.value = result
            } catch (ex: Exception) {
                _ocrText.value = "辨識失敗：${ex.message ?: "未知錯誤"}"
            }
        }
    }

    fun applyTextWatermark(source: Bitmap, text: String) {
        _watermarkBitmap.value = ImageProcessing.addTextWatermark(
            bitmap = source,
            text = text,
            color = android.graphics.Color.WHITE,
            alpha = 180,
            size = 48f,
            rotation = -20f,
            positionX = source.width * 0.1f,
            positionY = source.height * 0.9f
        )
    }

    fun applyImageWatermark(source: Bitmap, watermark: Bitmap) {
        _watermarkBitmap.value = ImageProcessing.addImageWatermark(
            bitmap = source,
            watermark = watermark,
            alpha = 180,
            scale = 0.2f,
            positionX = source.width * 0.7f,
            positionY = source.height * 0.7f
        )
    }

    fun enhanceImage(source: Bitmap, strength: Int) {
        _enhancedBitmap.value = ImageProcessing.enhance(source, strength)
    }

    fun createCollage(bitmaps: List<Bitmap>, columns: Int, rows: Int) {
        _collageBitmap.value = ImageComposition.createCollage(bitmaps, columns, rows, 400)
    }

    fun createGoodMorning(templateColors: List<androidx.compose.ui.graphics.Color>, message: String) {
        _goodMorningBitmap.value = ImageComposition.createGoodMorningImage(
            width = 1080,
            height = 1350,
            backgroundColors = templateColors,
            message = message,
            textSize = 64f,
            textColor = androidx.compose.ui.graphics.Color.White
        )
    }
}

private suspend fun com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>.awaitText(): String {
    return kotlinx.coroutines.tasks.await(this).text
}
