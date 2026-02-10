package com.toolbox.multitool.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

object ImageComposition {
    fun createCollage(bitmaps: List<Bitmap>, columns: Int, rows: Int, cellSize: Int): Bitmap {
        val width = columns * cellSize
        val height = rows * cellSize
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        bitmaps.take(columns * rows).forEachIndexed { index, bitmap ->
            val col = index % columns
            val row = index / columns
            val left = col * cellSize
            val top = row * cellSize
            val dest = Rect(left, top, left + cellSize, top + cellSize)
            canvas.drawBitmap(bitmap, null, dest, paint)
        }
        return output
    }

    fun createGoodMorningImage(
        width: Int,
        height: Int,
        backgroundColors: List<Color>,
        message: String,
        textSize: Float,
        textColor: Color
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        if (backgroundColors.size >= 2) {
            val shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                backgroundColors.first().toArgb(),
                backgroundColors.last().toArgb(),
                Shader.TileMode.CLAMP
            )
            paint.shader = shader
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.shader = null
        } else {
            canvas.drawColor(backgroundColors.firstOrNull()?.toArgb() ?: Color(0xFFB0E0E6).toArgb())
        }

        paint.color = textColor.toArgb()
        paint.textSize = textSize
        paint.textAlign = Paint.Align.CENTER
        val x = width / 2f
        val y = height / 2f - (paint.descent() + paint.ascent()) / 2
        canvas.drawText(message, x, y, paint)
        return bitmap
    }
}
