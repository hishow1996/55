package com.xiaobu.app.ui.home

import android.widget.Toast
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.xiaobu.app.ui.theme.XiaobuColors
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { nav.back() }) {
                ArrowBackGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
            Text(
                text = "模板中心",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            // 上传模板（官方“上传模板”）：从文件导入
            IconButton(onClick = {
                importPicker.launch(arrayOf("text/*", "application/xml", "text/xml", "application/json", "application/zip", "application/octet-stream", "application/x-opml"))
            }) {
                Icon(Icons.Outlined.CloudUpload, contentDescription = "上传模板", tint = palette.icon, modifier = Modifier.size(20.dp))
            }
            // 排序：最近使用 / 创建时间 / 名称
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Outlined.Sort, contentDescription = "排序", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    listOf("最近使用", "创建时间", "名称").forEachIndexed { i, name ->
                        DropdownMenuItem(
                            text = { Text(name, color = if (sortMode == i) XiaobuColors.Primary else palette.text) },
                            onClick = { sortMode = i; showSortMenu = false }
                        )
                    }
                }
            }
            // 新建模板（对照 G20 命名弹窗）
            IconButton(onClick = { showCreateTemplate = true }) {
                PlusGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
        }
        // 页签：全部模板 / 最近使用
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            for ((i, name) in listOf("全部模板", "最近使用").withIndex()) {
                Text(
                    name, fontSize = 15.sp,
                    fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal,
                    color = if (tab == i) XiaobuColors.Primary else palette.hint,
                    modifier = Modifier
                        .clickable { tab = i }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        if (shown.isEmpty()) {
            EmptyState(text = if (tab == 1) "还没有使用过模板" else "暂无模板", icon = Icons.Outlined.Description)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(shown, key = { it.id }) { tpl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { nav.openTemplatePreview(tpl.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DocCover(tpl)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (tpl.title.isBlank()) "无标题" else tpl.title,
                                fontSize = 15.sp,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = (if (tpl.nodeCount > 0) "${tpl.nodeCount} 个主题" else "模板") +
                                    (if (tpl.tplUsedAt > 0) " · ${com.xiaobu.app.util.formatEditTime(tpl.tplUsedAt)} 使用过" else ""),
                                fontSize = 13.sp,
                                color = palette.hint,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "查看",
                            tint = palette.hint
                        )
                    }
                    RowDivider()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { nav.back() }) {
                ArrowBackGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
            Text(
                text = template?.title?.ifBlank { "模板预览" } ?: "模板预览",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        if (template == null) {
            EmptyState(text = "模板不存在或已被删除", icon = Icons.Outlined.Description)
        } else {
            // 只读大纲：按 parentId 缩进展示
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
            ) {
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

            // 使用此模板
            Button(
                onClick = {
                    scope.launch {
                        val doc = repo.createFromTemplate(template)
                        toast("已创建文档")
                        nav.openEditor(doc.id)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(44.dp)
            ) {
                Text(text = "使用此模板", fontSize = 15.sp, color = Color.White)
            }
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
