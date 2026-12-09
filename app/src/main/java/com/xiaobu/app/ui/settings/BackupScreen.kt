package com.xiaobu.app.ui.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.TextButton
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Repo
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// 备份与恢复页：备份文件为一个 JSON（含全部文档、节点与打卡记录），
// 由用户通过系统文件选择器自选保存/读取位置；本应用不联网、不托管备份。
// 上次备份时间没有现成 Prefs key，直接存在同一个 "xiaobu_prefs"
// SharedPreferences 的 "last_backup_time" 字符串里，不改 Prefs.kt。
@Composable
fun BackupScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val repo = App.repo
    val scope = rememberCoroutineScope()
    var lastBackup by remember { mutableStateOf(readLastBackupTime(context)) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            try {
                val json = buildBackupJson(repo)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("无法打开保存位置")
                val now = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date())
                saveLastBackupTime(context, now)
                lastBackup = now
                message = "备份成功：已导出全部文档与打卡记录（$now）。"
            } catch (e: Exception) {
                message = "备份失败：${e.message ?: "未知错误"}"
            } finally {
                busy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("无法读取备份文件")
                val isZip = bytes.size > 3 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
                val text = if (isZip) {
                    val c = withContext(Dispatchers.IO) {
                        LocalBackups.restoreZip(context, repo, java.io.ByteArrayInputStream(bytes))
                    }
                    "恢复成功：已导入 ${c[0]} 篇文档、${c[1]} 个节点、${c[2]} 条打卡记录、${c[3]} 个图片/附件文件（按 id 覆盖合并）。"
                } else {
                    val counts = withContext(Dispatchers.IO) { restoreBackupJson(repo, bytes.toString(Charsets.UTF_8)) }
                    "恢复成功：已导入 ${counts.first} 篇文档、${counts.second} 个节点、${counts.third} 条打卡记录（按 id 覆盖合并）。"
                }
                message = text
            } catch (e: Exception) {
                message = "恢复失败：备份文件无效或已损坏（${e.message ?: "未知错误"}）。"
            } finally {
                busy = false
            }
        }
    }

    // 完整备份（含图片与附件）：打成 zip 另存到用户选择的位置
    val zipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            var zipFile: File? = null
            try {
                val zip = withContext(Dispatchers.IO) { LocalBackups.buildFullZip(context, repo) }.also { zipFile = it }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out -> zip.inputStream().use { it.copyTo(out) } }
                        ?: error("无法打开保存位置")
                }
                val now = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date())
                saveLastBackupTime(context, now)
                lastBackup = now
                message = "完整备份成功：文档、图片与附件已打包保存（$now）。"
            } catch (e: Exception) {
                message = "备份失败：${e.message ?: "未知错误"}"
            } finally {
                busy = false
                zipFile?.delete()
            }
        }
    }
    var localBackups by remember { mutableStateOf(LocalBackups.list(context)) }
    var busy2 by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "备份与恢复", onBack = { nav.back() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(text = "备份", fontSize = 16.sp, color = palette.text)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "把全部文档、节点与今日状态打卡导出为一个 JSON 备份文件，由你自己选择保存位置。小布不联网、不托管备份文件。",
                fontSize = 14.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingsInfoRow(title = "上次备份时间", value = lastBackup.ifEmpty { "尚未备份" })
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                    exportLauncher.launch("小布备份_$stamp.json")
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("备份到文件", fontSize = 15.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "恢复", fontSize = 16.sp, color = palette.text)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "从备份文件恢复：按文档 id 覆盖式合并，已有文档会被备份中的同 id 文档替换，不在备份中的文档不受影响。",
                fontSize = 14.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "application/zip", "text/*")) },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("从文件恢复", fontSize = 15.sp, color = XiaobuColors.Primary)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "完整备份（含图片与附件）", fontSize = 16.sp, color = palette.text)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "把全部文档连同文档里的图片、附件打成一个压缩包保存。换机时用“从文件恢复”选择这个压缩包即可整包还原。",
                fontSize = 14.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                    zipLauncher.launch("小布完整备份_$stamp.zip")
                },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("备份全部（含图片与附件）", fontSize = 15.sp, color = XiaobuColors.Primary)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "本地自动备份", fontSize = 16.sp, color = palette.text)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "每天打开小布时自动在本机留一份备份，最多保留最近 7 份。备份只存在本机，卸载应用会一并删除。",
                fontSize = 14.sp,
                color = palette.hint
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    busy2 = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            runCatching {
                                val day = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                File(LocalBackups.dir(context), "手动备份_$day.json")
                                    .writeText(buildBackupJson(repo), Charsets.UTF_8)
                                true
                            }.getOrDefault(false)
                        }
                        localBackups = LocalBackups.list(context)
                        busy2 = false
                        if (!ok) Toast.makeText(context, "备份失败", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = !busy2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(if (busy2) "正在备份…" else "立即备份到本机", fontSize = 15.sp, color = XiaobuColors.Primary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (localBackups.isEmpty()) {
                Text(text = "还没有本机备份", fontSize = 14.sp, color = palette.hint)
            } else {
                localBackups.forEach { f ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = f.name.removeSuffix(".json").replace('_', ' '),
                                fontSize = 15.sp, color = palette.text
                            )
                            Text(
                                text = "%.1f KB".format(f.length() / 1024f),
                                fontSize = 12.sp, color = palette.hint
                            )
                        }
                        androidx.compose.material3.TextButton(
                            enabled = !busy2,
                            onClick = {
                                busy2 = true
                                scope.launch {
                                    val counts = withContext(Dispatchers.IO) {
                                        runCatching { restoreBackupJson(repo, f.readText(Charsets.UTF_8)) }.getOrNull()
                                    }
                                    busy2 = false
                                    message = if (counts != null) {
                                        "已从「${f.name.removeSuffix(".json")}」恢复：${counts.first} 篇文档、${counts.second} 个节点（按 id 覆盖合并）。"
                                    } else "恢复失败：备份文件损坏"
                                }
                            }
                        ) { Text("恢复", fontSize = 14.sp, color = XiaobuColors.Primary) }
                        androidx.compose.material3.TextButton(
                            enabled = !busy2,
                            onClick = {
                                f.delete()
                                localBackups = LocalBackups.list(context)
                            }
                        ) { Text("删除", fontSize = 14.sp, color = palette.hint) }
                    }
                }
            }
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = message, fontSize = 14.sp, color = palette.text)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private fun readLastBackupTime(context: Context): String =
    context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
        .getString("last_backup_time", "") ?: ""

private fun saveLastBackupTime(context: Context, value: String) {
    context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
        .edit().putString("last_backup_time", value).apply()
}

// ---------- 备份 JSON 的生成与解析（极简手写 JSON，无三方依赖） ----------

private fun esc(s: String): String = s
    .replace("\\", "\\\\").replace("\"", "\\\"")
    .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")

internal suspend fun buildBackupJson(repo: Repo): String {
    val docs = collectAllDocs(repo)
    val sb = StringBuilder()
    sb.append("{\"version\":1,")
    sb.append("\"exportedAt\":").append(System.currentTimeMillis()).append(",")
    sb.append("\"docs\":[")
    docs.forEachIndexed { idx, doc ->
        if (idx > 0) sb.append(",")
        val nodes = repo.nodesOfNow(doc.id)
        sb.append("{")
        sb.append("\"id\":\"").append(esc(doc.id)).append("\",")
        sb.append("\"title\":\"").append(esc(doc.title)).append("\",")
        sb.append("\"parentId\":").append(doc.parentId?.let { "\"${esc(it)}\"" } ?: "null").append(",")
        sb.append("\"isFolder\":").append(doc.isFolder).append(",")
        sb.append("\"isTemplate\":").append(doc.isTemplate).append(",")
        sb.append("\"isTrash\":").append(doc.isTrash).append(",")
        sb.append("\"trashedAt\":").append(doc.trashedAt ?: "null").append(",")
        sb.append("\"coverColor\":").append(doc.coverColor).append(",")
        sb.append("\"isShortcut\":").append(doc.isShortcut).append(",")
        sb.append("\"isEncrypted\":").append(doc.isEncrypted).append(",")
        sb.append("\"passwordHash\":").append(doc.passwordHash?.let { "\"${esc(it)}\"" } ?: "null").append(",")
        sb.append("\"createdAt\":").append(doc.createdAt).append(",")
        sb.append("\"updatedAt\":").append(doc.updatedAt).append(",")
        sb.append("\"wordCount\":").append(doc.wordCount).append(",")
        sb.append("\"nodeCount\":").append(doc.nodeCount).append(",")
        sb.append("\"lastNodeId\":").append(doc.lastNodeId?.let { "\"${esc(it)}\"" } ?: "null").append(",")
        sb.append("\"isDailyNote\":").append(doc.isDailyNote).append(",")
        sb.append("\"coverPreset\":").append(doc.coverPreset).append(",")
        sb.append("\"coverImage\":").append(doc.coverImage?.let { "\"${esc(it)}\"" } ?: "null").append(",")
        sb.append("\"manualOrder\":").append(doc.manualOrder).append(",")
        sb.append("\"tplUsedAt\":").append(doc.tplUsedAt).append(",")
        sb.append("\"nodes\":").append(Json.nodesToJson(nodes))
        sb.append("}")
    }
    sb.append("],")
    // 日期前缀 "20" 匹配全部 yyyy-MM-dd 格式的打卡记录
    val statuses = repo.statusesOfMonth("20").first()
    sb.append("\"statuses\":[")
    statuses.forEachIndexed { idx, s ->
        if (idx > 0) sb.append(",")
        sb.append("{\"date\":\"").append(esc(s.date)).append("\",")
        sb.append("\"status\":\"").append(esc(s.status)).append("\",")
        sb.append("\"note\":\"").append(esc(s.note)).append("\"}")
    }
    sb.append("]}")
    return sb.toString()
}

/** 收集全部文档：根文档（含子文档递归）+ 模板 + 回收站，去重。 */
internal suspend fun collectAllDocs(repo: Repo): List<Doc> {
    val out = linkedMapOf<String, Doc>()
    suspend fun addTree(doc: Doc) {
        if (out.containsKey(doc.id)) return
        out[doc.id] = doc
        repo.docsIn(doc.id).first().forEach { addTree(it) }
    }
    repo.rootDocs().first().forEach { addTree(it) }
    repo.templates().first().forEach { addTree(it) }
    repo.trashDocs().first().forEach { addTree(it) }
    return out.values.toList()
}

/** 解析备份并按 id 覆盖式合并导入；返回（文档数，节点数，打卡数）。 */
internal suspend fun restoreBackupJson(repo: Repo, json: String): Triple<Int, Int, Int> {
    val docsJson = extractArray(json, "docs") ?: error("找不到 docs")
    val docObjs = splitTopObjects(docsJson)
    var nodeCount = 0
    for (obj in docObjs) {
        val doc = parseDoc(obj) ?: continue
        repo.docs.insert(doc) // REPLACE：同 id 覆盖
        val nodesJson = extractArray(obj, "nodes") ?: "[]"
        val nodes = Json.nodesFromJson(nodesJson, doc.id)
        repo.nodes.deleteByDoc(doc.id)
        if (nodes.isNotEmpty()) repo.nodes.insertAll(nodes)
        nodeCount += nodes.size
    }
    var statusCount = 0
    val statusesJson = extractArray(json, "statuses")
    if (statusesJson != null) {
        for (obj in splitTopObjects(statusesJson)) {
            val date = strField(obj, "date") ?: continue
            val status = strField(obj, "status") ?: ""
            val note = strField(obj, "note") ?: ""
            repo.dayStatus.upsert(com.xiaobu.app.data.DayStatus(date, status, note))
            statusCount++
        }
    }
    return Triple(docObjs.size, nodeCount, statusCount)
}

private fun parseDoc(obj: String): Doc? {
    val id = strField(obj, "id") ?: return null
    return Doc(
        id = id,
        title = strField(obj, "title") ?: "",
        parentId = strOrNullField(obj, "parentId"),
        isFolder = boolField(obj, "isFolder"),
        isTemplate = boolField(obj, "isTemplate"),
        isTrash = boolField(obj, "isTrash"),
        trashedAt = longOrNullField(obj, "trashedAt"),
        coverColor = intField(obj, "coverColor"),
        isShortcut = boolField(obj, "isShortcut"),
        isEncrypted = boolField(obj, "isEncrypted"),
        passwordHash = strOrNullField(obj, "passwordHash"),
        createdAt = longField(obj, "createdAt"),
        updatedAt = longField(obj, "updatedAt"),
        wordCount = intField(obj, "wordCount"),
        nodeCount = intField(obj, "nodeCount"),
        lastNodeId = strOrNullField(obj, "lastNodeId"),
        isDailyNote = boolField(obj, "isDailyNote"),
        coverPreset = intField(obj, "coverPreset"),
        coverImage = strOrNullField(obj, "coverImage"),
        manualOrder = intField(obj, "manualOrder"),
        tplUsedAt = longOrNullField(obj, "tplUsedAt") ?: 0L
    )
}

/** 取出 key 对应的 [...] 数组子串（含方括号），找不到返回 null。 */
private fun extractArray(json: String, key: String): String? {
    val start = json.indexOf("\"$key\"")
    if (start < 0) return null
    val bracket = json.indexOf('[', start)
    if (bracket < 0) return null
    var depth = 0
    var inStr = false
    var escFlag = false
    for (i in bracket until json.length) {
        val c = json[i]
        if (inStr) {
            if (escFlag) escFlag = false
            else if (c == '\\') escFlag = true
            else if (c == '"') inStr = false
        } else {
            when (c) {
                '"' -> inStr = true
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) return json.substring(bracket, i + 1)
                }
            }
        }
    }
    return null
}

/** 把 "[{...},{...}]" 切分为顶层对象子串列表。 */
private fun splitTopObjects(arrayJson: String): List<String> {
    val out = mutableListOf<String>()
    var depth = 0
    var start = -1
    var inStr = false
    var escFlag = false
    for (i in arrayJson.indices) {
        val c = arrayJson[i]
        if (inStr) {
            if (escFlag) escFlag = false
            else if (c == '\\') escFlag = true
            else if (c == '"') inStr = false
        } else {
            when (c) {
                '"' -> inStr = true
                '{' -> {
                    if (depth == 0) start = i
                    depth++
                }
                '}' -> {
                    depth--
                    if (depth == 0 && start >= 0) {
                        out += arrayJson.substring(start, i + 1)
                        start = -1
                    }
                }
            }
        }
    }
    return out
}

private fun strField(obj: String, key: String): String? {
    val m = Regex("\"$key\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(obj) ?: return null
    return unesc(m.groupValues[1])
}

private fun strOrNullField(obj: String, key: String): String? {
    if (Regex("\"$key\"\\s*:\\s*null").containsMatchIn(obj)) return null
    return strField(obj, key)
}

private fun boolField(obj: String, key: String): Boolean =
    Regex("\"$key\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1) == "true"

private fun intField(obj: String, key: String): Int =
    Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: 0

private fun longField(obj: String, key: String): Long =
    Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull()
        ?: System.currentTimeMillis()

private fun longOrNullField(obj: String, key: String): Long? {
    if (Regex("\"$key\"\\s*:\\s*null").containsMatchIn(obj)) return null
    return Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull()
}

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
                '\\' -> sb.append('\\')
                '"' -> sb.append('"')
                else -> sb.append(s[i + 1])
            }
            i += 2
        } else {
            sb.append(c); i++
        }
    }
    return sb.toString()
}
