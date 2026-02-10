package com.toolbox.multitool.ui.video

import android.app.DownloadManager
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.util.UnstableApi

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoToolboxScreen(onBack: () -> Unit, viewModel: VideoToolboxViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val status by viewModel.status.collectAsState()
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var durationMs by remember { mutableStateOf(0L) }
    var startMs by remember { mutableStateOf(0f) }
    var endMs by remember { mutableStateOf(0f) }
    var downloadUrl by remember { mutableStateOf("") }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedVideoUri = uri
        if (uri != null) {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            retriever.release()
            startMs = 0f
            endMs = durationMs.toFloat()
        }
    }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = "影片工具箱", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onBack) { Text(text = "返回") }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "本機影片裁剪")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { videoPicker.launch("video/*") }) { Text(text = "選擇影片") }
                    Button(onClick = {
                        val uri = selectedVideoUri
                        if (uri != null && durationMs > 0) {
                            viewModel.trimVideo(context, uri, startMs.toLong(), endMs.toLong())
                        }
                    }) { Text(text = "開始裁剪") }
                }
                if (durationMs > 0) {
                    Text(text = "起始 ${startMs.toLong() / 1000}s / 結束 ${endMs.toLong() / 1000}s")
                    Slider(
                        value = startMs,
                        onValueChange = { startMs = it.coerceIn(0f, endMs) },
                        valueRange = 0f..durationMs.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = endMs,
                        onValueChange = { endMs = it.coerceIn(startMs, durationMs.toFloat()) },
                        valueRange = 0f..durationMs.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(text = status)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "直連 URL 下載器")
                OutlinedTextField(
                    value = downloadUrl,
                    onValueChange = { downloadUrl = it },
                    label = { Text(text = "HTTP/HTTPS 直連 URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { startDownload(context, downloadUrl) }) { Text(text = "加入下載") }
            }
        }
    }
}

private fun startDownload(context: Context, url: String) {
    if (!url.startsWith("http")) return
    val request = DownloadManager.Request(Uri.parse(url))
        .setTitle("下載檔案")
        .setDescription("多功能工具箱下載中")
        .setAllowedOverMetered(true)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, url.substringAfterLast("/"))
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    manager.enqueue(request)
}
