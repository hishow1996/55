package com.xiaobu.app.ui.settings

import android.content.Context
import com.xiaobu.app.data.Repo
import com.xiaobu.app.util.Attachments
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 本地备份（对照官方 BackupListActivity 的备份列表）：
 * 1) 自动备份：每天首次打开应用时在本机留一份 JSON 备份，最多保留最近 7 份；
 * 2) 完整备份：文档数据 + 文档里的图片与附件打成一个 zip，恢复时文件和数据一起还原。
 * 全部只在本机，不联网。
 */
object LocalBackups {
    private const val KEY_LAST_DAY = "last_auto_backup_day"
    private const val KEEP = 7

    fun dir(context: Context): File = File(context.filesDir, "backups").apply { mkdirs() }

    /** 每天首次打开应用时自动备份一次；空库不备份。返回是否新建了备份。 */
    suspend fun autoBackupIfDue(repo: Repo): Boolean = withContext(Dispatchers.IO) {
        val day = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val sp = repo.appContext.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
        if (sp.getString(KEY_LAST_DAY, "") == day) return@withContext false
        val json = buildBackupJson(repo)
        if (json.length < 60) return@withContext false
        File(dir(repo.appContext), "自动备份_$day.json").writeText(json, Charsets.UTF_8)
        sp.edit().putString(KEY_LAST_DAY, day).apply()
        trim(repo.appContext)
        true
    }

    fun list(context: Context): List<File> =
        dir(context).listFiles { f -> f.isFile && f.extension == "json" }?.sortedByDescending { it.name } ?: emptyList()

    /** 只保留最近 KEEP 份自动备份。 */
    fun trim(context: Context) {
        list(context).filter { it.name.startsWith("自动备份_") }.drop(KEEP).forEach { it.delete() }
    }

    /** 完整备份：backup.json + 文档引用到的图片与附件，打成一个 zip（放在缓存目录，供分享/另存）。 */
    suspend fun buildFullZip(context: Context, repo: Repo): File = withContext(Dispatchers.IO) {
        val json = buildBackupJson(repo)
        val relPaths = linkedSetOf<String>()
        for (d in collectAllDocs(repo)) {
            for (n in repo.nodesOfNow(d.id)) {
                n.imagePath?.let { relPaths += it }
                for (a in Attachments.decode(n.attachments)) relPaths += a.path
            }
        }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val out = File(context.cacheDir, "小布完整备份_$stamp.zip")
        ZipOutputStream(BufferedOutputStream(FileOutputStream(out))).use { zip ->
            zip.putNextEntry(ZipEntry("backup.json"))
            zip.write(json.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for (rel in relPaths) {
                val src = File(context.filesDir, rel)
                if (!src.exists()) continue
                zip.putNextEntry(ZipEntry("files/$rel"))
                src.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        out
    }

    /** 从 zip 恢复：先还原图片/附件文件，再按 backup.json 合并数据。返回 [文档数, 节点数, 打卡数, 文件数]。 */
    suspend fun restoreZip(context: Context, repo: Repo, input: InputStream): IntArray = withContext(Dispatchers.IO) {
        var files = 0
        var json: String? = null
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    when {
                        entry.name == "backup.json" -> json = zip.readBytes().toString(Charsets.UTF_8)
                        entry.name.startsWith("files/") -> {
                            val rel = entry.name.removePrefix("files/")
                            // 防目录穿越：只接受应用私有目录下的相对路径
                            if (rel.isNotBlank() && !rel.contains("..")) {
                                val dst = File(context.filesDir, rel)
                                dst.parentFile?.mkdirs()
                                dst.outputStream().use { zip.copyTo(it) }
                                files++
                            }
                        }
                    }
                }
                entry = zip.nextEntry
            }
        }
        val j = json ?: error("压缩包里没有 backup.json")
        val c = restoreBackupJson(repo, j)
        intArrayOf(c.first, c.second, c.third, files)
    }
}
