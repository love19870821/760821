package com.toolbox.multitool.util

import android.graphics.Bitmap
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import org.opencv.photo.Photo

object ImageProcessing {
    init {
        OpenCVLoader.initDebug()
    }

    fun enhance(bitmap: Bitmap, strength: Int): Bitmap {
        val src = Mat()
        Utils.bitmapToMat(bitmap, src)
        val denoised = Mat()
        Photo.fastNlMeansDenoisingColored(src, denoised, 10f * strength, 10f * strength, 7, 21)

        val sharpened = Mat()
        Imgproc.GaussianBlur(denoised, sharpened, org.opencv.core.Size(0.0, 0.0), 2.0)
        Imgproc.addWeighted(denoised, 1.5, sharpened, -0.5, 0.0, sharpened)

        val contrasted = Mat(denoised.rows(), denoised.cols(), denoised.type())
        denoised.convertTo(contrasted, -1, 1.0 + strength * 0.2, 0.0)

        val output = Mat()
        Imgproc.addWeighted(sharpened, 0.5, contrasted, 0.5, 0.0, output)

        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(output, result)
        src.release()
        denoised.release()
        sharpened.release()
        contrasted.release()
        output.release()
        return result
    }

    fun addTextWatermark(
        bitmap: Bitmap,
        text: String,
        color: Int,
        alpha: Int,
        size: Float,
        rotation: Float,
        positionX: Float,
        positionY: Float
    ): Bitmap {
        val result = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(result)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = size
            this.alpha = alpha
        }
        canvas.save()
        canvas.rotate(rotation, positionX, positionY)
        canvas.drawText(text, positionX, positionY, paint)
        canvas.restore()
        return result
    }

    fun addImageWatermark(
        bitmap: Bitmap,
        watermark: Bitmap,
        alpha: Int,
        scale: Float,
        positionX: Float,
        positionY: Float
    ): Bitmap {
        val result = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(result)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.alpha = alpha
        }
        val scaled = Bitmap.createScaledBitmap(
            watermark,
            (watermark.width * scale).toInt(),
            (watermark.height * scale).toInt(),
            true
        )
        canvas.drawBitmap(scaled, positionX, positionY, paint)
        return result
    }
}
