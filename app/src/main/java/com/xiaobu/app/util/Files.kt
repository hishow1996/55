package com.xiaobu.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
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

/** 读相片的旋转角度（EXIF / MediaStore），拍照图常带 90°/270° 标记，不转正就会横着显示。 */
private fun readRotationDegrees(context: Context, uri: Uri): Int {
    try {
        if (Build.VERSION.SDK_INT >= 24) {
            context.contentResolver.openInputStream(uri)?.use { s ->
                val o = ExifInterface(s).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
                return when (o) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            }
        }
    } catch (_: Exception) {
    }
    try {
        context.contentResolver.query(
            uri, arrayOf(MediaStore.Images.Media.ORIENTATION), null, null, null
        )?.use { c ->
            if (c.moveToFirst()) return ((c.getInt(0) % 360) + 360) % 360
        }
    } catch (_: Exception) {
    }
    return 0
}

/** 把相册图片复制到应用私有目录（按拍摄方向转正，宽度最多 1600），返回相对路径 images/xxx.jpg。 */
fun copyImageToPrivate(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val name = "img_${System.currentTimeMillis()}_${(0..9999).random()}.jpg"
        val out = File(dir, name)
        // 先只读尺寸，超大图（长截图等）按 2 的幂降采样再解码，避免内存爆掉。
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        if (bounds.outWidth > 0) {
            while (bounds.outWidth / (sample * 2) >= 1600) sample *= 2
        }
        val rotation = readRotationDegrees(context, uri)
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bmp = BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = sample })
                ?: return null
            var cur = bmp
            if (cur.width > 1600) {
                val scaled = Bitmap.createScaledBitmap(cur, 1600, (cur.height * 1600f / cur.width).toInt().coerceAtLeast(1), true)
                if (scaled !== cur) cur.recycle()
                cur = scaled
            }
            if (rotation != 0) {
                val m = Matrix().apply { postRotate(rotation.toFloat()) }
                val rotated = Bitmap.createBitmap(cur, 0, 0, cur.width, cur.height, m, true)
                if (rotated !== cur) cur.recycle()
                cur = rotated
            }
            FileOutputStream(out).use { fos ->
                cur.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            cur.recycle()
        } ?: return null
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

/** 分享多个文件（一个时等同 shareFile）。 */
fun shareFiles(context: Context, files: List<File>, mime: String, title: String) {
    if (files.size == 1) {
        shareFile(context, files[0], mime, title)
        return
    }
    val uris = ArrayList<Uri>(
        files.map { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it) }
    )
    val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = mime
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

/** 把 PNG 图片存进系统相册（Pictures/小布），返回成功张数。Android 10+ 走 MediaStore，无需存储权限。 */
fun saveImagesToAlbum(context: Context, files: List<File>): Int {
    var ok = 0
    for (file in files) {
        try {
            val resolver = context.contentResolver
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "xiaobu_${System.currentTimeMillis()}_${ok}.png")
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/小布")
                    put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: continue
            var written = false
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { it.copyTo(out) }
                written = true
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val done = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, done, null, null)
            }
            if (written) ok++
        } catch (e: Exception) {
            // 单张失败不影响其他张
        }
    }
    return ok
}
