package com.example.practice.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore


fun converttobitmap(context: Context, uri: Uri): Bitmap {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, source ->
            decoder.isMutableRequired = true
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        if (bitmap.isMutable) {
            bitmap
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        }
    }
}


fun bitmapToGrayscale(bitmap: Bitmap): Array<IntArray> {
    val width = bitmap.width
    val height = bitmap.height

    val grayPixels = Array(height) { IntArray(width) }

    for (y in 0 until height) {
        for (x in 0 until width) {
            val pixel = bitmap.getPixel(x, y)

            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)


            val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            grayPixels[y][x] = gray
        }
    }
    return grayPixels
}

fun resizeGray(
    gray: Array<IntArray>,
    newWidth: Int
): Array<IntArray> {

    val oldHeight = gray.size
    val oldWidth = gray[0].size

    val aspectRatio = oldHeight.toFloat() / oldWidth
    val newHeight = (newWidth * aspectRatio * 0.5f).toInt()

    val resized = Array(newHeight) { IntArray(newWidth) }

    for (y in 0 until newHeight) {
        for (x in 0 until newWidth) {
            val srcX = (x * oldWidth) / newWidth
            val srcY = (y * oldHeight) / newHeight
            resized[y][x] = gray[srcY][srcX]
        }
    }
    return resized
}
fun grayToAscii(
    gray: Array<IntArray>,
    asciiChars: String
): String {

    val sb = StringBuilder()
    val charCount = asciiChars.length

    for (row in gray) {
        for (value in row) {
            val index = (value * (charCount - 1)) / 255
            sb.append(asciiChars[index])
        }
        sb.append('\n')
    }
    return sb.toString()
}

