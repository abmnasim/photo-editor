package com.example.photoeditor.utils

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import androidx.collection.LruCache

class ImageLoader(context: Context) {
    private val cacheSize = (Runtime.getRuntime().maxMemory() / 8).toInt()
    private val memoryCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount
        }
    }

    private val diskCache = DiskCache(context)

    fun loadImage(context: Context, uri: Uri, imageView: ImageView, reqWidth: Int, reqHeight: Int) {
        val key = uri.toString()

        // If cached -> load instantly
        val cached = memoryCache[key]
        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }

        diskCache.loadBitmap(uri)?.let {
            memoryCache.put(key, it)
            imageView.setImageBitmap(it)
            return
        }

        // Otherwise decode in background
        Thread {
            val bitmap = decodeSampledBitmapFromUri(context, uri, reqWidth, reqHeight)

            if (bitmap != null) {
                memoryCache.put(key, bitmap)
                diskCache.saveBitmap(uri, bitmap)
                (context as Activity).runOnUiThread {
                    // Check if view is still bound
                    if ((imageView.tag as? String) == key) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
            }
        }.start()
    }

    fun decodeSampledBitmapFromUri(context: Context, uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap? {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, options)
        }

        // Calculate sample size
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream, null, options)
        }
    }

    fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}