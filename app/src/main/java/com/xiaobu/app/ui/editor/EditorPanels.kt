@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.xiaobu.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material.icons.outlined.DatasetLinked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import com.xiaobu.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.withContext

/** 导出面板里的一个格式项。 */
data class ExportKind(val key: String, val label: String, val icon: ImageVector)

/** 官方导出面板的 7 项（editor_export_select_menu）：Word / PDF / Markdown / 长图片 / 多图片 / 导图 PDF / 思维导图图片。 */
val OfficialExportKinds: List<ExportKind> = listOf(
    ExportKind("docx", "Word", Icons.Outlined.Description),
    ExportKind("pdf", "PDF", Icons.Outlined.PictureAsPdf),
    ExportKind("md", "Markdown", Icons.Outlined.Code),
    ExportKind("longimage", "长图片", Icons.Outlined.Image),
    ExportKind("multiimage", "多图片", Icons.Outlined.ViewModule),
    ExportKind("mindpdf", "PDF", Icons.Outlined.PictureAsPdf),
    ExportKind("mindimage", "思维导图图片", Icons.Outlined.AccountTree)
)

/** 补充格式（官方 4.3.3 未列出，收在“更多格式”里，不改变默认面板外观）。 */
val ExtraExportKinds: List<ExportKind> = listOf(
    ExportKind("xmind", "XMind", Icons.Outlined.AccountTree),
    ExportKind("opml", "OPML", Icons.Outlined.DataObject),
    ExportKind("freemind", "FreeMind", Icons.Outlined.DatasetLinked),
    ExportKind("html", "HTML", Icons.Outlined.Code),
    ExportKind("svg", "导图 SVG", Icons.Outlined.Draw)
)

/** 官方导出面板里的一行：key、文字、右侧图标。 */
private class ExportRowItem(val key: String, val label: String, val icon: Int)

private val ExportRowItems = listOf(
    ExportRowItem("docx", "Word", R.drawable.ex_word),
    ExportRowItem("pdf", "PDF", R.drawable.ex_pdf),
    ExportRowItem("md", "Markdown", R.drawable.ex_md),
    ExportRowItem("longimage", "长图片", R.drawable.ex_long_image),
    ExportRowItem("multiimage", "多图片", R.drawable.ex_multi),
    ExportRowItem("mindimage", "思维导图图片", R.drawable.ex_mindmap)
)

/**
 * 官方导出面板（editor_export_select_menu，新版为列表样式）：
 * 标题 +「隐藏水印」卡（不再有会员钻石，开关直接可用）+「隐藏全部挖空内容」卡（仅文档里有挖空时出现）
 * + 一张白卡，Word / PDF / Markdown / 长图片 / 多图片 / 思维导图图片 每行文字在左、图标在右。
 */
@Composable
internal fun ExportSheet(
    hideWatermark: Boolean,
    onHideWatermarkChange: (Boolean) -> Unit,
    hideCloze: Boolean,
    onHideClozeChange: (Boolean) -> Unit,
    hasCloze: Boolean,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    val lineColor = if (palette.isDark) Color(0xFF3E3D3C) else Color(0xFFF0EFEE)
    OfficialSheet(onDismiss, dragHandle = false) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("导出为", fontSize = 16.sp, color = ink, maxLines = 1, modifier = Modifier.weight(1f))
                OfficialCloseButton(onDismiss)
            }
            Spacer(Modifier.height(18.dp))
            ExportSwitchCard(
                title = "隐藏水印",
                desc = "导出 PDF、图片时不显示幕布 Logo 和用户名",
                checked = hideWatermark, onCheckedChange = onHideWatermarkChange
            )
            if (hasCloze) {
                Spacer(Modifier.height(18.dp))
                ExportSwitchCard(
                    title = "隐藏全部挖空内容",
                    desc = "仅支持 PDF 和图片导出时隐藏",
                    checked = hideCloze, onCheckedChange = onHideClozeChange
                )
            }
            Spacer(Modifier.height(18.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
            ) {
                ExportRowItems.forEachIndexed { i, item ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(0.5.dp).background(lineColor))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable { onPick(item.key) }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.label, fontSize = 16.sp, color = ink, modifier = Modifier.weight(1f))
                        Icon(
                            painterResource(item.icon), contentDescription = item.label,
                            tint = if (palette.isDark) palette.text else Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportSwitchCard(title: String, desc: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, color = ink)
            Spacer(Modifier.height(6.dp))
            Text(desc, fontSize = 12.sp, color = OfficialColors.Hint)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = XiaobuColors.Primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE5E5E5)
            )
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ExportGrid(kinds: List<ExportKind>, onPick: (String) -> Unit) {
    val palette = LocalPalette.current
    androidx.compose.foundation.layout.FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp)
    ) {
        for (k in kinds) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onPick(k.key) }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
                Icon(
                    k.icon, contentDescription = k.label,
                    tint = if (palette.isDark) palette.icon else OfficialColors.Text3,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    k.label, fontSize = 12.sp,
                    color = if (palette.isDark) palette.text else OfficialColors.Text3,
                    maxLines = 1
                )
            }
        }
    }
}

/** 分享与协作（本地版）：导出为常见格式分享 / 复制文本 / 文档密码。 */
@Composable
internal fun ShareSheet(
    encrypted: Boolean,
    onPassword: () -> Unit,
    onDismiss: () -> Unit,
    onExport: (String) -> Unit
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text3
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().padding(bottom = 30.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("分享与协作", fontSize = 16.sp, color = ink, maxLines = 1, modifier = Modifier.weight(1f))
                OfficialCloseButton(onDismiss)
            }
            Text(
                "小布是本地应用，文档不上传云端。你可以把文档导出为文件或文本后，用微信、QQ 等分享给他人。",
                fontSize = 12.sp, color = OfficialColors.Hint,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
            ) {
                ShareRow("分享为文本", "复制大纲文本，直接粘贴发送", divider = true) { onExport("text") }
                ShareRow("导出为 Word / PDF / 图片", "生成文件后分享", divider = true) { onExport("pick") }
                ShareRow(
                    "文档密码",
                    if (encrypted) "已设置 · 修改或取消" else "未设置 · 分享前加一道锁",
                    divider = false
                ) { onPassword() }
            }
        }
    }
}

@Composable
private fun ShareRow(title: String, desc: String, divider: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(title, fontSize = 15.sp, color = palette.text)
        Spacer(Modifier.height(4.dp))
        Text(desc, fontSize = 12.sp, color = OfficialColors.Hint)
        if (divider) {
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(if (palette.isDark) palette.divider else OfficialColors.Divider2))
        }
    }
}

// ---------- 今日速记：设置模板（editor_dialog_daily_note_template）----------

/** 今日速记默认模板的存取（SharedPreferences，不改 Prefs.kt）。 */
internal object DailyNotePrefs {
    const val Key = "daily_note_template_id"

    fun templateId(): String? =
        App.repo.appContext.getSharedPreferences("xiaobu_prefs", android.content.Context.MODE_PRIVATE)
            .getString(Key, null)?.takeIf { it.isNotBlank() }

    fun setTemplateId(id: String?) {
        App.repo.appContext.getSharedPreferences("xiaobu_prefs", android.content.Context.MODE_PRIVATE)
            .edit().putString(Key, id ?: "").apply()
    }

    /** 新手引导是否已看过。 */
    fun guideDone(): Boolean =
        App.repo.appContext.getSharedPreferences("xiaobu_prefs", android.content.Context.MODE_PRIVATE)
            .getBoolean("editor_guide_done", false)

    fun setGuideDone() {
        App.repo.appContext.getSharedPreferences("xiaobu_prefs", android.content.Context.MODE_PRIVATE)
            .edit().putBoolean("editor_guide_done", true).apply()
    }
}

@Composable
internal fun DailyNoteTemplateSheet(templates: List<Doc>, onDismiss: () -> Unit, onUse: (Doc?) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else OfficialColors.Text
    OfficialSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("设置模板", fontSize = 16.sp, color = ink)
                    Spacer(Modifier.height(8.dp))
                    Text("为「今日速记」设置一个默认模板，可随时修改", fontSize = 12.sp, color = OfficialColors.Hint)
                    Spacer(Modifier.height(4.dp))
                    Text("如何创建一个新模板？", fontSize = 12.sp, color = Color(0xFF8A89E2))
                }
                OfficialCloseButton(onDismiss)
            }
            Spacer(Modifier.height(13.dp))
            var previews by remember { mutableStateOf<Map<String, List<String>>>(emptyMap()) }
            androidx.compose.runtime.LaunchedEffect(templates) {
                val map = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    templates.associate { t ->
                        val ns = App.repo.nodesOfNow(t.id)
                        t.id to childrenOf(ns, null).take(4).map { it.text.ifBlank { "无标题" } }
                    }
                }
                previews = map
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 13.dp)
            ) {
                TemplateCard("不使用模板", "每天从一篇空白速记开始", emptyList(), false) { onUse(null) }
                for (t in templates) {
                    TemplateCard(t.title.ifBlank { "无标题模板" }, "", previews[t.id] ?: emptyList(), true) { onUse(t) }
                }
            }
        }
    }
}

/** 模板卡片（list_bg_item_template_note：白底、0.5dp 描边；底部 48dp 半透明条：标题 + 使用按钮）。 */
@Composable
private fun TemplateCard(
    title: String,
    subtitle: String,
    preview: List<String>,
    mine: Boolean,
    onUse: () -> Unit
) {
    val palette = LocalPalette.current
    val stroke = if (palette.isDark) palette.divider else Color(0xFFE6E6E6)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surface)
            .border(0.5.dp, stroke, RoundedCornerShape(8.dp))
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(start = 14.dp, top = 14.dp, bottom = 14.dp)) {
                for ((i, line) in preview.take(4).withIndex()) {
                    Text(
                        line, fontSize = 13.sp,
                        color = if (palette.isDark) palette.text else OfficialColors.Text2,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = (i * 12).dp, bottom = 6.dp)
                    )
                }
                if (preview.isEmpty()) {
                    Text(subtitle, fontSize = 13.sp, color = OfficialColors.Hint, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            if (mine) {
                Text(
                    "我创建的", fontSize = 12.sp, color = OfficialColors.Hint,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp))
                        .background(if (palette.isDark) palette.capsuleBg else Color(0x0D000000))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(if (palette.isDark) palette.capsuleBg else Color(0x08000000))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 16.sp, color = palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .size(width = 48.dp, height = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(XiaobuColors.Primary)
                    .clickable { onUse() },
                contentAlignment = Alignment.Center
            ) {
                Text("使用", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}

// ---------- 新手引导（editor_guide_layout）----------

@Composable
internal fun EditorGuideDialog(onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(horizontal = 29.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surface)
                    .padding(horizontal = 29.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "欢迎使用小布", fontSize = 16.sp, color = XiaobuColors.Primary,
                    modifier = Modifier.padding(top = 18.dp)
                )
                Spacer(Modifier.height(14.dp))
                // 引导插画：文档 + 三行层级线（替代官方位图）
                Canvas(Modifier.size(width = 200.dp, height = 110.dp)) {
                    val line = if (palette.isDark) Color(0xFF555558) else Color(0xFFD8D8DC)
                    val dot = XiaobuColors.Primary
                    val rowY = listOf(22f, 52f, 82f)
                    val indents = listOf(28f, 62f, 62f)
                    for (i in 0 until 3) {
                        drawCircle(dot, 5.dp.toPx(), Offset(indents[i].dp.toPx(), rowY[i].dp.toPx()))
                        drawRoundRect(
                            line,
                            topLeft = Offset((indents[i] + 16).dp.toPx(), (rowY[i] - 3).dp.toPx()),
                            size = Size((if (i == 0) 120f else 86f).dp.toPx(), 6.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx())
                        )
                    }
                    drawLine(line, Offset(28.dp.toPx(), 22.dp.toPx()), Offset(28.dp.toPx(), 52.dp.toPx()), 1.5.dp.toPx())
                }
                Text(
                    "点击文字即可编辑主题\n回车新建同级主题，Tab 降级、Shift+Tab 升级\n长按圆点拖动排序，点圆点折叠分支\n右上角一键切换思维导图",
                    fontSize = 14.sp, color = if (palette.isDark) palette.text else OfficialColors.Text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 14.dp)
                )
                Box(
                    Modifier
                        .padding(top = 18.dp, bottom = 20.dp)
                        .height(37.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(if (palette.isDark) palette.capsuleBg else OfficialColors.Text2)
                        .clickable { onDismiss() }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("知道了", fontSize = 15.sp, color = if (palette.isDark) palette.text else Color.White)
                }
            }
        }
    }
}

// ---------- 恢复归档 ----------

@Composable
internal fun RecoveryDialog(
    title: String,
    updatedAt: Long,
    nodeCount: Int,
    onDiscard: () -> Unit,
    onRestore: () -> Unit
) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDiscard,
        title = { Text("恢复未保存的编辑", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text) },
        text = {
            Text(
                "检测到上次离开「${title.ifBlank { "无标题" }}」时有未保存的修改" +
                    "（${SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(updatedAt))}，共 $nodeCount 条主题）。\n\n是否恢复？",
                fontSize = 15.sp, color = palette.textSecond
            )
        },
        dismissButton = {
            TextButton(onClick = onDiscard) { Text("放弃", color = palette.hint, fontSize = 15.sp) }
        },
        confirmButton = {
            TextButton(onClick = onRestore) { Text("恢复", color = XiaobuColors.Primary, fontSize = 15.sp) }
        }
    )
}

/** 导出前按“隐藏全部挖空内容”处理节点：挖空未揭示的文字替换为等长方块。 */
internal fun applyHideCloze(nodes: List<Node>): List<Node> =
    nodes.map { n -> if (n.clozeHidden) n.copy(text = "▯".repeat(n.text.length.coerceIn(1, 12))) else n }
