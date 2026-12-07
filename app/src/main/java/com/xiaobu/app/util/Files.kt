package com.xiaobu.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatEditTime(ts: Long): String =
    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(ts))

fun formatDate(ts: Long): String =
    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(ts))

fun formatDateShort(ts: Long): String =
    SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(ts))

/** 把相册图片复制到应用私有目录，返回相对路径 images/xxx.jpg。 */
fun copyImageToPrivate(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val name = "img_${System.currentTimeMillis()}_${(0..9999).random()}.jpg"
        val out = File(dir, name)
        context.contentResolver.openInputStream(uri)?.use { input ->
            // 先解码再压缩，避免原图过大
            val bmp = BitmapFactory.decodeStream(input)
                ?: return null
            FileOutputStream(out).use { fos ->
                val w = bmp.width
                val h = bmp.height
                val scaled = if (w > 1600) {
                    Bitmap.createScaledBitmap(bmp, 1600, (h * 1600f / w).toInt(), true)
                } else bmp
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, fos)
                if (scaled !== bmp) scaled.recycle()
            }
        }
        "images/$name"
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun privateImageFile(context: Context, relPath: String): File =
    File(context.filesDir, relPath)

fun shareFile(context: Context, file: File, mime: String, title: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun shareText(context: Context, text: String, title: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
