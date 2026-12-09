package com.xiaobu.app.ui.home

import android.widget.Toast
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.PlusGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import kotlinx.coroutines.launch

/**
 * 模板中心：模板列表，点按进预览。
 * 模板来自内置种子模板（会议纪要 / 读书笔记 / 旅行计划 / 学习计划 / 项目管理 / 周报）。
 */
@Composable
fun TemplateCenterScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo
    val templates by repo.templates().collectAsState(initial = emptyList())
    var showCreateTemplate by remember { mutableStateOf(false) }
    // 官方模板中心的“最近使用”与排序：0=全部 1=最近使用；排序 0=最近使用 1=创建时间 2=名称
    var tab by remember { mutableStateOf(0) }
    var sortMode by remember { mutableStateOf(0) }
    var showSortMenu by remember { mutableStateOf(false) }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    // 上传模板：从文件导入（Markdown / OPML / XMind / FreeMind / Word / HTML / 文本）并存为模板。
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val msg = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val name = com.xiaobu.app.util.Attachments.displayName(context, uri).ifBlank { "导入模板.txt" }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@withContext "读取文件失败"
                    val result = com.xiaobu.app.util.ImportUtil.parse(name, bytes)
                    if (result.rows.isEmpty()) return@withContext "没有解析到大纲内容"
                    App.repo.createDocFromOutline(result.title, result.rows, isTemplate = true)
                    "已导入为模板"
                }.getOrElse { "导入失败：${it.message ?: "文件格式无法识别"}" }
            }
            toast(msg)
        }
    }
    val shown = remember(templates, tab, sortMode) {
        var list = if (tab == 1) templates.filter { it.tplUsedAt > 0 }.sortedByDescending { it.tplUsedAt } else templates
        when (sortMode) {
            1 -> list = list.sortedByDescending { it.createdAt }
            2 -> list = list.sortedBy { it.title }
            else -> if (tab == 0) list = list.sortedByDescending { it.tplUsedAt }
        }
        list
    }

    // 尺寸、颜色对照官方 list_templates_center_activity / list_item_template：
    // 标题栏 46dp、标题 18sp 粗体 #16181A；页签条 40dp，选中 #5856D5，底部 #E2E2E2 细线；
    // 卡片 163:216 缩略图 + 白色说明区（标题 16sp、副标题 12sp #92929C），圆角 8dp。
    val tabSelected = if (palette.isDark) Color(0xFF8F8DFF) else Color(0xFF5856D5)
    val titleInk = if (palette.isDark) palette.text else Color(0xFF16181A)
    val descInk = if (palette.isDark) palette.hint else Color(0xFF92929C)
    val lineColor = if (palette.isDark) palette.divider else Color(0xFFE2E2E2)
    val pageBg = if (palette.isDark) palette.bg else Color.White
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            IconButton(onClick = { nav.back() }, modifier = Modifier.align(Alignment.CenterStart)) {
                ArrowBackGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
            Text(
                text = "模板中心",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = titleInk,
                modifier = Modifier.align(Alignment.Center)
            )
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 上传模板：从文件导入
                IconButton(onClick = {
                    importPicker.launch(arrayOf("text/*", "application/xml", "text/xml", "application/json", "application/zip", "application/octet-stream", "application/x-opml"))
                }) {
                    Icon(Icons.Outlined.CloudUpload, contentDescription = "上传模板", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                // 排序方式：最近使用 / 创建时间 / 名称
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Outlined.Sort, contentDescription = "排序方式", tint = palette.icon, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        listOf("最近使用", "创建时间", "名称").forEachIndexed { i, name ->
                            DropdownMenuItem(
                                text = { Text(name, color = if (sortMode == i) tabSelected else palette.text) },
                                onClick = { sortMode = i; showSortMenu = false }
                            )
                        }
                    }
                }
                IconButton(onClick = { showCreateTemplate = true }) {
                    PlusGlyph(tint = palette.icon, glyphSize = 20.dp)
                }
            }
        }
        // 页签条：全部模板 / 最近使用
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 8.dp)
        ) {
            for ((i, name) in listOf("全部模板", "最近使用").withIndex()) {
                Box(
                    modifier = Modifier
                        .clickable { tab = i }
                        .padding(horizontal = 12.dp)
                        .height(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name, fontSize = 15.sp,
                        fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == i) tabSelected else titleInk
                    )
                    if (tab == i) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .width(24.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(tabSelected)
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(0.67.dp).background(lineColor))

        if (shown.isEmpty()) {
            EmptyState(text = if (tab == 1) "暂无最近使用的模板" else "暂无模板", icon = Icons.Outlined.Description)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown.chunked(2), key = { row -> row.first().id }) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (tpl in pair) {
                            TemplateCard(
                                tpl = tpl,
                                descInk = descInk,
                                modifier = Modifier.weight(1f),
                                onClick = { nav.openTemplatePreview(tpl.id) }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    // 新建模板命名弹窗（对照 G20）
    if (showCreateTemplate) {
        InputDialog(
            title = "新建模板",
            placeholder = "模板名称",
            onConfirm = { name ->
                showCreateTemplate = false
                if (name.isEmpty()) {
                    toast("名称不能为空")
                } else {
                    scope.launch {
                        repo.createDoc(name, isTemplate = true)
                        toast("模板已创建")
                    }
                }
            },
            onDismiss = { showCreateTemplate = false }
        )
    }
}

/**
 * 模板预览：只读展示模板节点大纲 + “使用此模板”按钮，
 * 点击后 repo.createFromTemplate 创建文档并打开编辑器。
 */
@Composable
fun TemplatePreviewScreen(nav: NavActions, templateId: String) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo
    val templates by repo.templates().collectAsState(initial = emptyList())
    val template = templates.firstOrNull { it.id == templateId }
    val nodes by repo.nodesOf(templateId).collectAsState(initial = emptyList())

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    // 对照官方 list_template_preview_activity：顶部白条右侧关闭 ✕（内边距 18dp）；
    // 底部白底操作条（上下 24dp、左右 28dp）：左“探索其他模板”灰底、右“就用这个了”紫底，各 42dp 高、6dp 圆角。
    val pageBg = if (palette.isDark) palette.bg else Color.White
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .statusBarsPadding()
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable { nav.back() }
                    .padding(18.dp)
            ) {
                androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
                    val w = 1.6.dp.toPx()
                    val c = if (palette.isDark) palette.icon else Color(0xFF16181A)
                    drawLine(c, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, size.height), w, androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(c, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(0f, size.height), w, androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            Spacer(Modifier.height(50.dp))
        }

        if (template == null) {
            EmptyState(text = "模板不存在或已被删除", icon = Icons.Outlined.Description)
        } else {
            // 只读大纲：按 parentId 缩进展示
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
            ) {
                item {
                    Text(
                        text = template.title.ifBlank { "无标题" },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                }
                if (nodes.isEmpty()) {
                    item {
                        Text(
                            text = "该模板暂无内容",
                            fontSize = 14.sp,
                            color = palette.hint,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                items(nodes, key = { it.id }) { node ->
                    val depth = nodeDepth(nodes, node)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (depth * 20).dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "• ",
                            fontSize = 14.sp,
                            color = palette.hint
                        )
                        Text(
                            text = if (node.text.isBlank()) "无标题" else node.text,
                            fontSize = 14.sp,
                            color = palette.text
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(pageBg)
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (palette.isDark) palette.capsuleBg else Color(0xFFEBECEC))
                        .clickable { nav.back() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArrowBackGlyph(tint = palette.icon, glyphSize = 16.dp)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "探索其他模板", fontSize = 14.sp,
                            color = if (palette.isDark) palette.text else Color(0xFF26282A)
                        )
                    }
                }
                Spacer(Modifier.width(11.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF5856D5))
                        .clickable {
                            scope.launch {
                                val doc = repo.createFromTemplate(template)
                                toast("已创建文档")
                                nav.openEditor(doc.id)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "就用这个了", fontSize = 14.sp, color = Color.White)
                }
            }
        }
    }
}

/** 模板中心的卡片：缩略图（163:216）+ 说明区；圆角 8dp，细边框。 */
@Composable
private fun TemplateCard(
    tpl: com.xiaobu.app.data.Doc,
    descInk: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .border(0.67.dp, if (palette.isDark) palette.divider else Color(0xFFEBECEC), shape)
            .background(if (palette.isDark) palette.surface else Color.White)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(163f / 150f)
                .background(if (palette.isDark) palette.capsuleBg else Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            DocCover(tpl)
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = if (tpl.title.isBlank()) "无标题" else tpl.title,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Medium,
                color = if (palette.isDark) palette.text else Color(0xFF16181A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = (if (tpl.nodeCount > 0) "${tpl.nodeCount} 个主题" else "模板") +
                    (if (tpl.tplUsedAt > 0) " · ${com.xiaobu.app.util.formatEditTime(tpl.tplUsedAt)}使用" else ""),
                fontSize = 12.sp,
                letterSpacing = 0.sp,
                color = descInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 计算节点在模板树中的层级（顶级=0），防止异常 parentId 造成死循环。 */
private fun nodeDepth(all: List<Node>, node: Node): Int {
    var depth = 0
    var current = node.parentId
    var guard = 0
    while (current != null && guard < 50) {
        val parent = all.firstOrNull { it.id == current } ?: break
        depth++
        current = parent.parentId
        guard++
    }
    return depth
}
