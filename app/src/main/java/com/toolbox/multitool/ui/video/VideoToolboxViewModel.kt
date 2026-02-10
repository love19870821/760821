package com.toolbox.multitool.ui.video

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.ClippingConfiguration
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.Transformer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class VideoToolboxViewModel @Inject constructor() : ViewModel() {
    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status

    @UnstableApi
    fun trimVideo(context: Context, uri: Uri, startMs: Long, endMs: Long) {
        viewModelScope.launch {
            try {
                val tempFile = File(context.cacheDir, "trim_${System.currentTimeMillis()}.mp4")
                val editedMediaItem = EditedMediaItem.Builder(MediaItem.fromUri(uri))
                    .setClippingConfiguration(
                        ClippingConfiguration.Builder()
                            .setStartPositionMs(startMs)
                            .setEndPositionMs(endMs)
                            .build()
                    )
                    .build()
                val transformer = Transformer.Builder(context)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: androidx.media3.transformer.Composition, result: Transformer.ExportResult) {
                            saveToGallery(context.contentResolver, tempFile)
                            _status.value = "裁剪完成並已儲存"
                        }

                        override fun onError(composition: androidx.media3.transformer.Composition, result: Transformer.ExportResult, exportException: ExportException) {
                            _status.value = "裁剪失敗：${exportException.message}"
                        }
                    })
                    .build()
                transformer.start(editedMediaItem, tempFile.absolutePath)
                _status.value = "裁剪中..."
            } catch (ex: Exception) {
                _status.value = "裁剪失敗：${ex.message}"
            }
        }
    }

    private fun saveToGallery(resolver: ContentResolver, file: File) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/多功能工具箱")
        }
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
        uri?.let {
            resolver.openOutputStream(it)?.use { output ->
                file.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
        }
    }
}
