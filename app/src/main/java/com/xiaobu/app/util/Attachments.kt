package com.xiaobu.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/** 一个附件：显示名 + 应用私有目录相对路径（attachments/xxx）+ 字节数。 */
data class AttachmentItem(val name: String, val path: String, val size: Long)

/** 附件列表 <-> JSON（无三方依赖，与 Json.kt 同风格）。 */
object Attachments {
    private fun esc(s: String): String = s
        .replace("\\", "\\\\").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")

    private fun unesc(s: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    else -> sb.append(s[i + 1])
                }
                i += 2
            } else {
                sb.append(c); i++
            }
        }
        return sb.toString()
    }

    fun encode(list: List<AttachmentItem>): String {
        val sb = StringBuilder("[")
        list.forEachIndexed { idx, a ->
            if (idx > 0) sb.append(",")
            sb.append("{\"name\":\"").append(esc(a.name)).append("\",")
            sb.append("\"path\":\"").append(esc(a.path)).append("\",")
            sb.append("\"size\":").append(a.size).append("}")
        }
        sb.append("]")
        return sb.toString()
    }

    fun decode(json: String?): List<AttachmentItem> {
        if (json.isNullOrBlank()) return emptyList()
        val out = mutableListOf<AttachmentItem>()
        var depth = 0
        var start = -1
        var inStr = false
        var escFlag = false
        for (i in json.indices) {
            val c = json[i]
            if (inStr) {
                if (escFlag) escFlag = false
                else if (c == '\\') escFlag = true
                else if (c == '"') inStr = false
            } else {
                when (c) {
                    '"' -> inStr = true
                    '{' -> { if (depth == 0) start = i; depth++ }
                    '}' -> {
                        depth--
                        if (depth == 0 && start >= 0) {
                            val o = json.substring(start, i + 1)
                            val name = Regex("\"name\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(o)?.groupValues?.get(1)?.let { unesc(it) }
                            val path = Regex("\"path\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(o)?.groupValues?.get(1)?.let { unesc(it) }
                            val size = Regex("\"size\"\\s*:\\s*(\\d+)").find(o)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
                            if (name != null && path != null) out += AttachmentItem(name, path, size)
                            start = -1
                        }
                    }
                }
            }
        }
        return out
    }

    fun ext(name: String): String = name.substringAfterLast('.', "").lowercase()

    /** 附件类型（决定行内图标的文字缩写）。 */
    fun kind(name: String): String = when (val e = ext(name)) {
        "pdf" -> "PDF"
        "doc", "docx" -> "DOC"
        "xls", "xlsx", "csv" -> "XLS"
        "ppt", "pptx" -> "PPT"
        "zip", "rar", "7z" -> "ZIP"
        "mp3", "wav", "m4a", "flac", "aac", "ogg" -> "MP3"
        "mp4", "mov", "avi", "mkv", "3gp" -> "MP4"
        "jpg", "jpeg", "png", "gif", "webp", "bmp" -> "IMG"
        "txt", "md", "json", "xml", "opml", "log" -> "TXT"
        else -> if (e.isBlank()) "FILE" else e.take(4).uppercase()
    }

    fun mimeOf(name: String): String {
        val e = ext(name)
        return when (e) {
            "md", "opml", "mm" -> "text/plain"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(e) ?: "application/octet-stream"
        }
    }

    fun humanSize(bytes: Long): String = when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> String.format(java.util.Locale.US, "%.1fKB", bytes / 1024.0)
        else -> String.format(java.util.Locale.US, "%.1fMB", bytes / 1024.0 / 1024.0)
    }

    fun file(context: Context, item: AttachmentItem): File = File(context.filesDir, item.path)

    /** 读取系统选择器返回的显示名（取不到时用 uri 末段）。 */
    fun displayName(context: Context, uri: Uri): String {
        var name: String? = null
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = c.getString(idx)
                }
            }
        } catch (_: Exception) {
        }
        if (name.isNullOrBlank()) name = uri.lastPathSegment?.substringAfterLast('/')
        return name?.take(120) ?: "文件"
    }

    /** 把用户选中的文件复制进私有目录 attachments/，返回附件项；失败返回 null。 */
    fun copyToPrivate(context: Context, uri: Uri, displayName: String): AttachmentItem? {
        return try {
            val dir = File(context.filesDir, "attachments").apply { mkdirs() }
            val safe = displayName.replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_").ifBlank { "file" }
            val file = File(dir, "${System.currentTimeMillis()}_$safe")
            var total = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        total += n
                    }
                }
            } ?: return null
            if (total == 0L) {
                file.delete()
                return null
            }
            AttachmentItem(displayName, "attachments/${file.name}", total)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** 用系统应用打开附件（经 FileProvider 授权）。返回是否成功调起。 */
    fun openExternal(context: Context, item: AttachmentItem): Boolean {
        val f = file(context, item)
        if (!f.exists()) return false
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeOf(item.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            // 没有能打开此类型的应用：退回到让系统弹选择器
            try {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                val intent = Intent.createChooser(
                    Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "*/*")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }, "打开 ${item.name}"
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } catch (e2: Exception) {
                false
            }
        }
    }

    /** 文本类附件的预览内容（最多 20000 字符）；非文本返回 null。 */
    fun previewText(context: Context, item: AttachmentItem, limit: Int = 20000): String? {
        val kind = kind(item.name)
        if (kind != "TXT" && kind != "FILE") return null
        val f = file(context, item)
        if (!f.exists()) return null
        if (f.length() > 5 * 1024 * 1024) return null
        return try {
            f.readText(Charsets.UTF_8).take(limit)
        } catch (e: Exception) {
            null
        }
    }

    /** 保存一份到手机的“下载”目录（Android 10+ 走 MediaStore，无需权限）。返回是否成功。 */
    fun saveToDownloads(context: Context, item: AttachmentItem): Boolean {
        val src = file(context, item)
        if (!src.exists()) return false
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Downloads.DISPLAY_NAME, item.name)
                    put(android.provider.MediaStore.Downloads.MIME_TYPE, mimeOf(item.name))
                    put(android.provider.MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    src.inputStream().use { input -> input.copyTo(out) }
                } ?: return false
                resolver.update(
                    uri,
                    android.content.ContentValues().apply { put(android.provider.MediaStore.Downloads.IS_PENDING, 0) },
                    null, null
                )
                true
            } else {
                val dir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                dir.mkdirs()
                src.copyTo(java.io.File(dir, item.name), overwrite = true)
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
