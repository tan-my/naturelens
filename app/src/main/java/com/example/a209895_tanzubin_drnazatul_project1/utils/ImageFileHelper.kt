package com.example.a209895_tanzubin_drnazatul_lab05.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.Locale
import android.util.Base64

/**
 * IMAGE FILE HELPER
 * Handles saving CameraX-captured photos to the app's internal storage
 * and converting them to base64 for sending to the Gemini API.
 */
object ImageFileHelper {

    /**
     * Converts a CameraX [ImageProxy] (captured frame) into a [Bitmap],
     * correcting for sensor rotation.
     */
    fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalStateException("Failed to decode captured image bytes into a Bitmap.")

        val rotationDegrees = image.imageInfo.rotationDegrees
        return if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else {
            bitmap
        }
    }

    /**
     * Saves a [Bitmap] as a JPEG file inside the app's private "scans" directory.
     * Returns the absolute file path, which can be stored in PlantEntity.imagePath
     * and loaded later via a content/file URI.
     */
    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
        val scansDir = File(context.filesDir, "scans").apply { if (!exists()) mkdirs() }
        val fileName = "plant_${
            java.text.SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        }.jpg"
        val file = File(scansDir, fileName)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file.absolutePath
    }

    /**
     * Loads a saved photo from [imagePath] and returns it as a base64-encoded
     * JPEG string, ready to send to Gemini's "inlineData" field.
     *
     * The image is downscaled first to keep the request payload small/fast.
     */
    fun fileToBase64(imagePath: String, maxDimension: Int = 768): String {
        val original = BitmapFactory.decodeFile(imagePath)
            ?: throw IllegalStateException("Failed to decode image file at: $imagePath")
        val scaled = scaleDown(original, maxDimension)

        val outputStream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val bytes = outputStream.toByteArray()

        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largerSide = maxOf(width, height)
        if (largerSide <= maxDimension) return bitmap

        val scaleFactor = maxDimension.toFloat() / largerSide
        val newWidth = (width * scaleFactor).toInt()
        val newHeight = (height * scaleFactor).toInt()
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
