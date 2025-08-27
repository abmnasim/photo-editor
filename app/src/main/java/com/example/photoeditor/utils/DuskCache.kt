package com.example.photoeditor.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class DiskCache(context: Context) {
    private val cacheDir = File(context.cacheDir, "images").apply { mkdirs() }

    fun getFile(uri: Uri): File {
        val fileName = uri.toString().hashCode().toString() + ".png"
        return File(cacheDir, fileName)
    }

    fun saveBitmap(uri: Uri, bitmap: Bitmap) {
        val file = getFile(uri)
        if (!file.exists()) {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
            }
        }
    }

    fun loadBitmap(uri: Uri): Bitmap? {
        val file = getFile(uri)
        return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }
}
