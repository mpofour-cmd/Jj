package com.example.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageStorageHelper {
    fun persistPickedImage(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val file = File(dir, "img_${System.currentTimeMillis()}_${(100..999).random()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
