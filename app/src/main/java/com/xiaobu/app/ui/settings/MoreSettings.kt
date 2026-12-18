package com.xiaobu.app.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.OutlineRow
import com.xiaobu.app.ui.home.PasswordDialog
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ImportUtil
import com.xiaobu.app.util.formatEditTime
import com.xiaobu.app.ui.editor.formatRemindTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 设置补全（对照官方 4.3.3 的设置域）：文档密码 / 消息通知 / 外观设置 / 实验室 / 帮助中心 / 导入文档。
 * 都是 SettingsScreen 的子页面（page 3..9），没有独立路由。
 */

/** 单选弹窗：标题 + 选项列表（官方设置的选项弹窗样式：白底圆角、逐行单选）。 */
@Composable
fun SettingChoiceDialog(title: String, options: List<Pair<Int, String>>, selected: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.text,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                for ((value, label) in options) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(value); onDismiss() }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = value == selected, onClick = { onPick(value); onDismiss() })
                        Spacer(Modifier.width(6.dp))
                        Text(label, fontSize = 15.sp, color = palette.text)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = palette.hint, fontSize = 15.sp) }
        }
    )
}

// ---------- 文档密码（官方 SetDocPwd：对单篇文档设置打开密码）----------

@Composable
fun DocPasswordScreen(onBack: () -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var list by remember { mutableStateOf<List<Doc>>(emptyList()) }
    var target by remember { mutableStateOf<Doc?>(null) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { list = repo.docsForPicker("") }
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "文档密码", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            Text(
                "为单篇文档设置密码。设置后，打开该文档前需要输入密码。",
                fontSize = 13.sp, color = palette.hint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("搜索文档", fontSize = 14.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = palette.text)
            )
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                val shown = list.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
                if (shown.isEmpty()) {
                    Text(
                        "没有找到文档", fontSize = 14.sp, color = palette.hint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                }
                shown.forEachIndexed { idx, d ->
                    SettingsNavRow(
                        title = d.title.ifBlank { "无标题" },
                        value = if (d.isEncrypted) "已加密" else "未加密",
                        divider = idx != shown.lastIndex
                    ) { target = d }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    target?.let { d ->
        if (d.isEncrypted) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { target = null },
                containerColor = palette.surface,
                title = { Text("取消文档密码", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
                text = { Text("取消后打开「${d.title.ifBlank { "无标题" }}」将不再需要密码。", fontSize = 15.sp, color = palette.textSecond) },
                confirmButton = {
                    TextButton(onClick = {
                        target = null
                        scope.launch {
                            repo.setDocPassword(d, null)
                            list = repo.docsForPicker("")
                            Toast.makeText(context, "已取消加密", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("取消加密", color = XiaobuColors.Danger, fontSize = 15.sp) }
                },
                dismissButton = {
                    TextButton(onClick = { target = null }) { Text("返回", color = palette.hint, fontSize = 15.sp) }
                }
            )
        } else {
            PasswordDialog(
                title = "设置文档密码",
                isNew = true,
                onConfirm = { pw ->
                    target = null
                    scope.launch {
                        repo.setDocPassword(d, pw)
                        list = repo.docsForPicker("")
                        Toast.makeText(context, "已加密，打开时需输入密码", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { target = null }
            )
        }
    }
}

// ---------- 消息通知（官方 Nofitication：推送 + 待办提醒 + 即将到来的提醒）----------

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    val prefs = repo.prefs
    val push by prefs.pushEnabled.collectAsState()
    val todoSound by prefs.todoSound.collectAsState()
    val vibrate by prefs.vibrate.collectAsState()
    val upcoming by repo.nodes.upcomingReminders(System.currentTimeMillis()).collectAsState(initial = emptyList())
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "消息通知", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            SettingsSectionLabel("提醒方式")
            SettingsCard {
                SettingsSwitchRow("待办提醒", push) { prefs.setPush(it) }
                SettingsSwitchRow("待办提醒音效和动画", todoSound) { prefs.setTodoSound(it) }
                SettingsSwitchRow("点击震动", vibrate, divider = false) { prefs.setVibrate(it) }
            }
            SettingsSectionLabel("即将到来的提醒")
            SettingsCard {
                if (upcoming.isEmpty()) {
                    Text(
                        "暂无提醒。在主题上点工具栏的“日期提醒”可添加。",
                        fontSize = 14.sp, color = palette.hint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                } else {
                    var lastDocId: String? = null
                    upcoming.take(100).forEachIndexed { idx, n ->
                        if (n.docId != lastDocId) {
                            lastDocId = n.docId
                            val title = runBlockingTitle(n.docId)
                            Text(
                                title, fontSize = 12.sp, color = palette.hint,
                                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 2.dp)
                            )
                        }
                        Text(
                            "${formatRemindTime(n.remindAt ?: 0)}  ${n.text.ifBlank { "无标题" }}",
                            fontSize = 15.sp, color = palette.text, maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                        if (idx != upcoming.take(100).lastIndex) SettingsCardDivider()
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun runBlockingTitle(docId: String): String {
    var title by remember(docId) { mutableStateOf("") }
    LaunchedEffect(docId) {
        title = App.repo.getDoc(docId)?.title?.ifBlank { "无标题" } ?: "已删除的文档"
    }
    return title
}

// ---------- 外观设置（官方 AppearanceSetting）----------

@Composable
fun AppearanceScreen(onBack: () -> Unit) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    val appearance by prefs.appearance.collectAsState()
    val fontSize by prefs.fontSize.collectAsState()
    val lineSpacing by prefs.lineSpacing.collectAsState()
    val imageSize by prefs.imageSize.collectAsState()
    val descStyle by prefs.descStyle.collectAsState()
    val fontFamily by prefs.fontFamily.collectAsState()
    val markdown by prefs.markdownEnabled.collectAsState()
    var dialog by remember { mutableStateOf(0) } // 1=外观 2=字号 3=行距 4=图片 5=描述 6=字体样式
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "外观设置", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            SettingsCard {
                SettingsNavRow(
                    title = "外观选择",
                    value = when (appearance) { 1 -> "浅色模式"; 2 -> "深色模式"; else -> "跟随系统" }
                ) { dialog = 1 }
                SettingsNavRow(
                    title = "字体大小",
                    value = when (fontSize) { 1 -> "中号"; 2 -> "大号"; else -> "默认" }
                ) { dialog = 2 }
                SettingsNavRow(
                    title = "字体样式",
                    value = when (fontFamily) { 1 -> "衬线体"; 2 -> "等宽体"; 3 -> "手写体"; else -> "跟随系统" }
                ) { dialog = 6 }
                SettingsNavRow(
                    title = "行间距",
                    value = if (lineSpacing == 1) "宽松" else "默认"
                ) { dialog = 3 }
                SettingsNavRow(title = "图片显示", value = if (imageSize == 1) "大图" else "缩略图") { dialog = 4 }
                SettingsNavRow(title = "描述显示样式", value = when (descStyle) { 1 -> "全显示"; 2 -> "全隐藏"; else -> "第一行" }) { dialog = 5 }
                SettingsSwitchRow("Markdown 语法", markdown, divider = false) { prefs.setMarkdown(it) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (dialog == 1) SettingChoiceDialog(
        "外观选择", listOf(0 to "跟随系统", 1 to "浅色模式", 2 to "深色模式"), appearance, { prefs.setAppearance(it) }
    ) { dialog = 0 }
    if (dialog == 2) SettingChoiceDialog(
        "字体大小", listOf(0 to "默认", 1 to "中号", 2 to "大号"), fontSize, { prefs.setFontSize(it) }
    ) { dialog = 0 }
    if (dialog == 6) SettingChoiceDialog(
        "字体样式", listOf(0 to "跟随系统", 1 to "衬线体", 2 to "等宽体", 3 to "手写体"), fontFamily, { prefs.setFontFamily(it) }
    ) { dialog = 0 }
    if (dialog == 3) SettingChoiceDialog(
        "行间距", listOf(0 to "默认", 1 to "宽松"), lineSpacing, { prefs.setLineSpacing(it) }
    ) { dialog = 0 }
    if (dialog == 4) SettingChoiceDialog(
        "图片显示", listOf(0 to "缩略图", 1 to "大图"), imageSize, { prefs.setImageSize(it) }
    ) { dialog = 0 }
    if (dialog == 5) SettingChoiceDialog(
        "描述显示样式", listOf(0 to "第一行", 1 to "全显示", 2 to "全隐藏"), descStyle, { prefs.setDescStyle(it) }
    ) { dialog = 0 }
}

// ---------- 实验室（官方 Lab：实验性功能开关）----------

@Composable
fun LabScreen(onBack: () -> Unit) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    val markdown by prefs.markdownEnabled.collectAsState()
    val imageSize by prefs.imageSize.collectAsState()
    val rememberPosition by prefs.rememberPosition.collectAsState()
    val hideWatermark by prefs.hideWatermark.collectAsState()
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "实验室", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            Text(
                "实验室里的功能还在打磨中，可能不稳定，可随时关闭。",
                fontSize = 13.sp, color = palette.hint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            SettingsCard {
                SettingsSwitchRow("Markdown 语法", markdown) { prefs.setMarkdown(it) }
                SettingsSwitchRow("高清原图", imageSize == 1) { prefs.setImageSize(if (it) 1 else 0) }
                SettingsSwitchRow("记住上次浏览位置", rememberPosition) { prefs.setRememberPosition(it) }
                SettingsSwitchRow("导出隐藏水印", hideWatermark, divider = false) { prefs.setHideWatermark(it) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- 帮助中心（官方 HelpManual + ContactUs）----------

@Composable
fun HelpCenterScreen(nav: NavActions, onBack: () -> Unit) {
    val palette = LocalPalette.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showFeedback by remember { mutableStateOf(false) }
    var showFormats by remember { mutableStateOf(false) }
    var showShortcuts by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "帮助中心", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            SettingsCard {
                SettingsNavRow(title = "使用指南") {
                    scope.launch {
                        val doc = getOrCreateTutorialDoc(App.repo)
                        nav.openEditor(doc.id)
                    }
                }
                SettingsNavRow(title = "快捷键列表") { showShortcuts = true }
                SettingsNavRow(title = "导入与导出格式") { showFormats = true }
                SettingsNavRow(title = "帮助与反馈", divider = false) { showFeedback = true }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showFormats) SettingsTextDialog(
        title = "导入与导出格式",
        text = "可导入的格式：\n· Markdown（.md）\n· OPML（.opml）\n· XMind（.xmind）\n· FreeMind（.mm）\n· Word（.docx）\n· HTML（.html）\n· 纯文本大纲（.txt，用 Tab 或空格缩进表示层级）\n\n" +
            "可导出的格式：\n· 文档：Word、PDF、Markdown、HTML、OPML、FreeMind\n· 导图：XMind、SVG、思维导图图片\n· 图片：长图、多图",
        onDismiss = { showFormats = false }
    )
    if (showShortcuts) ShortcutListPage(onDismiss = { showShortcuts = false })
    if (showFeedback) FeedbackDialog(onDismiss = { showFeedback = false })
}

/** 快捷键列表（对照官方 editor_shortcut_popup_window：分组标题 + 行“名称 … 按键”）。 */
@Composable
private fun ShortcutListPage(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text("快捷键列表", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for ((group, rows) in ShortcutHelpGroups) {
                    Text(
                        group, fontSize = 13.sp, color = palette.hint,
                        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                    )
                    for ((name, keys) in rows) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, fontSize = 13.sp, color = palette.text, modifier = Modifier.weight(1f))
                            Text(keys, fontSize = 13.sp, color = palette.textSecond)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("知道了", color = XiaobuColors.Primary, fontSize = 15.sp) }
        }
    )
}

// ---------- 导入文档（官方导入：Word / OPML / XMind / FreeMind / Markdown / 文本）----------

@Composable
fun ImportScreen(nav: NavActions, onBack: () -> Unit) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            val outcome: Pair<String, String?> = withContext(Dispatchers.IO) {
                runCatching {
                    val name = com.xiaobu.app.util.Attachments.displayName(context, uri).ifBlank { "导入文档.txt" }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes == null) return@withContext Pair<String, String?>("读取文件失败", null)
                    val result = ImportUtil.parse(name, bytes)
                    if (result.rows.isEmpty()) return@withContext Pair<String, String?>("没有解析到大纲内容", null)
                    val doc = App.repo.createDocFromOutline(result.title, result.rows)
                    Pair<String, String?>("已导入 ${result.rows.size} 条主题", doc.id)
                }.getOrElse { Pair<String, String?>("导入失败：${it.message ?: "文件格式无法识别"}", null) }
            }
            busy = false
            Toast.makeText(context, outcome.first, Toast.LENGTH_SHORT).show()
            val docId = outcome.second
            if (docId != null) nav.openEditor(docId)
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "导入文档", onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            Text(
                "支持导入 Word（.docx）、OPML、XMind、FreeMind、Markdown、HTML 和纯文本大纲。" +
                    "导入后会生成一篇新文档，原文件不会被修改。",
                fontSize = 14.sp, color = palette.textSecond,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    picker.launch(
                        arrayOf(
                            "text/*", "application/xml", "text/xml", "application/json", "application/zip",
                            "application/octet-stream", "application/x-opml", "text/x-opml",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                    )
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(46.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(23.dp)
            ) {
                Icon(Icons.Outlined.InsertDriveFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (busy) "正在导入…" else "选择文件", color = Color.White, fontSize = 15.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- 帮助与反馈 ----------

@Composable
fun FeedbackDialog(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text("帮助与反馈", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Column {
                Text(
                    "小布是纯本地应用、不联网，反馈内容不会自动发送。请写下问题或建议，复制后通过你常用的方式发给我们。",
                    fontSize = 13.sp, color = palette.hint
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    placeholder = { Text("例如：导图页切换主题时闪退", fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = palette.text)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("小布反馈", "小布反馈（版本 1.0.0）：\n$text"))
                    Toast.makeText(context, "已复制反馈内容", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            ) { Text("复制反馈内容", color = XiaobuColors.Primary, fontSize = 15.sp) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = palette.hint, fontSize = 15.sp) }
        }
    )
}

// ---------- 使用指南文档 ----------

private val TutorialOutline: List<OutlineRow> = listOf(
    OutlineRow(0, "认识小布"),
    OutlineRow(1, "小布是一款大纲笔记 + 思维导图应用，所有数据只保存在本机"),
    OutlineRow(1, "一篇文档由一条条「主题」组成，主题可以无限层级缩进"),
    OutlineRow(0, "编辑大纲"),
    OutlineRow(1, "点主题文字即可编辑；回车在下方新建同级主题"),
    OutlineRow(1, "按 Tab 降级（成为上一条主题的子主题），Shift + Tab 升级"),
    OutlineRow(1, "长按主题拖动可以调整顺序或移动到别的父主题下", desc = "拖动时右侧出现蓝色指示线"),
    OutlineRow(1, "点主题前的小圆点可进入该主题（聚焦），顶部面包屑可返回上级"),
    OutlineRow(1, "主题右侧的三角可折叠 / 展开子主题"),
    OutlineRow(0, "文字样式", desc = "点主题后，底部会出现工具栏和样式面板"),
    OutlineRow(1, "粗体、斜体、下划线、删除线、荧光笔"),
    OutlineRow(1, "长按荧光笔可选 7 种高亮颜色"),
    OutlineRow(1, "字号：正文 / H1 / H2 / H3"),
    OutlineRow(1, "列表标记：数字、中文数字、罗马数字、英文字母"),
    OutlineRow(0, "插入内容"),
    OutlineRow(1, "图片：相册选图，长按图片可调大小"),
    OutlineRow(1, "文件：给主题添加任意附件，点附件可预览或用其他应用打开"),
    OutlineRow(1, "表格：表格里逐格输入"),
    OutlineRow(1, "链接：给主题添加一个网址"),
    OutlineRow(1, "标签：用 #标签 给主题分类，搜索页可按标签筛选"),
    OutlineRow(1, "引用文档：用 @ 引用另一篇文档，点击可跳转", isTodo = false),
    OutlineRow(1, "添加图标：给主题加上 emoji 图标"),
    OutlineRow(0, "待办与提醒"),
    OutlineRow(1, "勾选框：把主题标记为待办", isTodo = true),
    OutlineRow(1, "日期提醒：到期后手机通知"),
    OutlineRow(0, "思维导图"),
    OutlineRow(1, "点右上角的导图图标，大纲一键变成思维导图"),
    OutlineRow(1, "可切换横向 / 纵向结构和多种配色"),
    OutlineRow(1, "演示模式：一次只显示一个一级分支，逐支讲解"),
    OutlineRow(0, "今日速记", desc = "设置里可为速记指定默认模板"),
    OutlineRow(1, "桌面小组件和快捷方式可一键进入今天的速记"),
    OutlineRow(0, "导入与导出"),
    OutlineRow(1, "导入：Word、OPML、XMind、FreeMind、Markdown、HTML、纯文本"),
    OutlineRow(1, "导出：Word、PDF、Markdown、HTML、OPML、FreeMind、XMind、SVG、长图、多图"),
    OutlineRow(0, "数据安全"),
    OutlineRow(1, "回收站：删除的文档保留 30 天，可随时恢复"),
    OutlineRow(1, "历史版本：每篇文档自动保存最近 20 个版本"),
    OutlineRow(1, "备份与恢复：导出备份文件，换机时导入即可"),
    OutlineRow(1, "应用锁与文档密码：给应用或单篇文档上锁")
)

/** 找到内置的《小布使用指南》，没有就按 TutorialOutline 创建一篇。 */
suspend fun getOrCreateTutorialDoc(repo: com.xiaobu.app.data.Repo): Doc {
    val existing = repo.docsForPicker("小布使用指南").firstOrNull { it.title == "小布使用指南" }
    if (existing != null) return existing
    return repo.createDocFromOutline("小布使用指南", TutorialOutline)
}

/** 快捷键分组（名称 → 按键），与编辑器实际行为一致。 */
val ShortcutHelpGroups: List<Pair<String, List<Pair<String, String>>>> = listOf(
    "编辑" to listOf(
        "创建新主题" to "Enter", "创建子主题" to "Tab", "提升主题" to "Shift + Tab",
        "缩进文字" to "Tab", "删除主题" to "Backspace", "撤销" to "Ctrl + Z", "重做" to "Ctrl + Y"
    ),
    "样式" to listOf(
        "粗体" to "Ctrl + B", "斜体" to "Ctrl + I", "下划线" to "Ctrl + U"
    ),
    "浏览" to listOf(
        "在文档内搜索" to "Ctrl + F", "折叠 / 展开主题" to "Ctrl + ← / →"
    )
)

// ---------- 今日速记默认模板（官方 editor_dialog_daily_note_template）----------

/** 已选速记模板的名称；未选返回空串。 */
@Composable
fun dailyNoteTemplateName(): String {
    val id = com.xiaobu.app.ui.editor.DailyNotePrefs.templateId() ?: return ""
    var name by remember(id) { mutableStateOf("模板") }
    LaunchedEffect(id) {
        name = App.repo.getDoc(id)?.title?.ifBlank { "无标题模板" } ?: ""
    }
    return name
}

/** 进入即弹出“设置模板”面板；选好后应用到今天的速记并打开，关闭面板返回设置页。 */
@Composable
fun DailyNoteSettingScreen(nav: NavActions, onBack: () -> Unit) {
    val repo = App.repo
    val scope = rememberCoroutineScope()
    val templates by repo.templates().collectAsState(initial = emptyList())
    com.xiaobu.app.ui.editor.DailyNoteTemplateSheet(
        templates = templates,
        onDismiss = onBack,
        onUse = { tpl ->
            scope.launch {
                com.xiaobu.app.ui.editor.DailyNotePrefs.setTemplateId(tpl?.id)
                val today = com.xiaobu.app.util.getOrCreateTodayNote(repo)
                // 今天还没写过内容时，立即按新模板重建；已写过的不动。
                if (today.wordCount == 0 && today.nodeCount <= 1) {
                    com.xiaobu.app.util.applyDailyNoteTemplate(repo, today, tpl)
                }
                onBack()
                nav.openEditor(today.id)
            }
        }
    )
}
