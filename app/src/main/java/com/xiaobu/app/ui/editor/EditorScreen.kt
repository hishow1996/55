package com.xiaobu.app.ui.editor

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.ReminderUtil
import com.xiaobu.app.util.copyImageToPrivate
import com.xiaobu.app.util.formatDate
import com.xiaobu.app.util.formatEditTime
import com.xiaobu.app.util.privateImageFile
import com.xiaobu.app.util.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * 大纲编辑器（核心屏，按幕布 4.3.3 编辑器样式）。
 *
 * - 顶栏只有菜单 / 返回 / 导图切换 / 更多；文档标题是内容区第一行大字。
 * - 节点为小实心圆点（待办为方形复选框）；点圆点折叠/展开子节点；
 *   拖拽手柄默认隐藏，长按圆点拖动时才出现。
 * - 底部为幕布式工具条：Aa / 层级 / 图片 / 待办 / 表格 / 代码 | 撤销 / 重做。
 * - 回车新建同级节点；空节点按退格删除并回到上一节点。
 * - 撤销/重做为节点快照栈：结构变化（增删/缩进/移动/复制/替换/恢复）前快照。
 * - 文本变化防抖 500ms 写库；离开时保存一个历史版本。
 * - 图片/表格/挖空/待办/提醒/样式/标签/链接/图标/描述均按 Node 字段实现。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(nav: NavActions, docId: String) {
    val repo = App.repo
    val prefs = repo.prefs
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allNodes by repo.nodesOf(docId).collectAsState(initial = emptyList())
    val fontSizePref by prefs.fontSize.collectAsState()
    val lineSpacingPref by prefs.lineSpacing.collectAsState()
    val markdownEnabled by prefs.markdownEnabled.collectAsState()
    val imageSizePref by prefs.imageSize.collectAsState()
    val descStylePref by prefs.descStyle.collectAsState()
    val enterTopicMode by prefs.enterTopicMode.collectAsState()
    val rememberPositionPref by prefs.rememberPosition.collectAsState()
    val toolbarOrderPref by prefs.toolbarOrder.collectAsState()
    val toolbarHiddenPref by prefs.toolbarHidden.collectAsState()

    var doc by remember { mutableStateOf<Doc?>(null) }
    var titleText by remember { mutableStateOf("") }
    var titleLoaded by remember { mutableStateOf(false) }
    var focusRootId by remember { mutableStateOf<String?>(null) }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var focusedNodeId by remember { mutableStateOf<String?>(null) }
    var readOnly by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showLevelMenu by remember { mutableStateOf(false) }
    var showStylePanel by remember { mutableStateOf(false) }
    var fontExpanded by remember { mutableStateOf(false) }
    var showColorRow by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<Node?>(null) }
    var tableNode by remember { mutableStateOf<Node?>(null) }
    var inputTarget by remember { mutableStateOf<Pair<String, Node>?>(null) } // kind to node
    var deleteImageNode by remember { mutableStateOf<Node?>(null) }
    var revealedCloze by remember { mutableStateOf(setOf<String>()) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val listState = rememberLazyListState()
    val undoStack = remember { ArrayDeque<List<Node>>() }
    val redoStack = remember { ArrayDeque<List<Node>>() }

    val bodySp = bodyFontSizeSp(fontSizePref)
    val lineMult = lineHeightMultiplier(lineSpacingPref)
    val visible = remember(allNodes, focusRootId) { flattenNodes(allNodes, focusRootId) }
    val selectedNode = allNodes.firstOrNull { it.id == selectedNodeId }
    val breadcrumb = if (focusRootId != null) breadcrumbOf(allNodes, focusRootId!!) else emptyList()

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    // ---------- 文档加载 / 空文档补一个空节点 / 记住位置 ----------
    LaunchedEffect(docId) {
        doc = repo.getDoc(docId)
        delay(400)
        if (repo.nodesOfNow(docId).isEmpty()) {
            repo.addNode(docId, null, 0, "")
        }
    }
    LaunchedEffect(doc) {
        val d = doc ?: return@LaunchedEffect
        if (!titleLoaded) {
            titleText = d.title
            titleLoaded = true
        }
        if (rememberPositionPref && d.lastNodeId != null && focusedNodeId == null) {
            focusedNodeId = d.lastNodeId
            selectedNodeId = d.lastNodeId
        }
    }
    // 标题防抖保存
    LaunchedEffect(titleText) {
        if (!titleLoaded) return@LaunchedEffect
        delay(500)
        val d = doc ?: return@LaunchedEffect
        if (titleText != d.title) {
            repo.updateDoc(d.copy(title = titleText))
            doc = d.copy(title = titleText)
        }
    }
    // 记住浏览位置（只写 lastNodeId，不刷新 updatedAt）
    LaunchedEffect(focusedNodeId) {
        val fid = focusedNodeId ?: return@LaunchedEffect
        if (!rememberPositionPref) return@LaunchedEffect
        val d = repo.getDoc(docId) ?: return@LaunchedEffect
        if (d.lastNodeId != fid) repo.docs.update(d.copy(lastNodeId = fid))
    }

    // ---------- 快照 / 撤销重做 ----------
    fun pushSnapshot() {
        undoStack.addLast(allNodes.map { it.copy() })
        if (undoStack.size > 50) undoStack.removeFirst()
        redoStack.clear()
    }

    suspend fun applySnapshot(snapshot: List<Node>) {
        repo.nodes.deleteByDoc(docId)
        repo.nodes.insertAll(snapshot.map { it.copy(docId = docId) })
        repo.refreshDocStats(docId)
    }

    fun undo() {
        val snap = undoStack.removeLastOrNull() ?: run { toast("没有可撤销的操作"); return }
        redoStack.addLast(allNodes.map { it.copy() })
        scope.launch { applySnapshot(snap) }
    }

    fun redo() {
        val snap = redoStack.removeLastOrNull() ?: run { toast("没有可重做的操作"); return }
        undoStack.addLast(allNodes.map { it.copy() })
        scope.launch { applySnapshot(snap) }
    }

    // ---------- 结构操作 ----------
    suspend fun renumber(parentId: String?) {
        val kids = childrenOf(allNodes, parentId)
        kids.forEachIndexed { i, n ->
            if (n.order != i) repo.updateNode(n.copy(order = i))
        }
    }

    /** 在 node 之后新建同级节点，并聚焦到新节点。 */
    fun addSiblingAfter(node: Node, text: String = "") {
        scope.launch {
            pushSnapshot()
            val siblings = childrenOf(allNodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
            siblings.drop(idx + 1).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            val created = repo.addNode(docId, node.parentId, idx + 1, text)
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            focusedNodeId = created.id
        }
    }

    fun addChild(node: Node) {
        scope.launch {
            pushSnapshot()
            val created = repo.addNode(docId, node.id, childrenOf(allNodes, node.id).size, "")
            if (node.collapsed) repo.updateNode(node.copy(collapsed = false))
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            focusedNodeId = created.id
        }
    }

    fun addRootNode() {
        scope.launch {
            val created = repo.addNode(docId, null, childrenOf(allNodes, null).size, "")
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            focusedNodeId = created.id
        }
    }

    fun deleteNode(node: Node) {
        scope.launch {
            pushSnapshot()
            repo.deleteNode(node)
            if (selectedNodeId == node.id) selectedNodeId = null
            if (focusedNodeId == node.id) focusedNodeId = null
            repo.refreshDocStats(docId)
            renumber(node.parentId)
        }
    }

    fun indentNode(node: Node) {
        scope.launch {
            val siblings = childrenOf(allNodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }
            if (idx <= 0) {
                toast("已经是同级第一个，无法缩进")
                return@launch
            }
            pushSnapshot()
            val prev = siblings[idx - 1]
            val oldParent = node.parentId
            repo.updateNode(node.copy(parentId = prev.id, order = childrenOf(allNodes, prev.id).size))
            if (prev.collapsed) repo.updateNode(prev.copy(collapsed = false))
            renumber(oldParent)
        }
    }

    fun outdentNode(node: Node) {
        scope.launch {
            val parentId = node.parentId ?: run {
                toast("已经是顶级主题，无法提升")
                return@launch
            }
            val parent = allNodes.firstOrNull { it.id == parentId } ?: return@launch
            pushSnapshot()
            val grandSiblings = childrenOf(allNodes, parent.parentId)
            val parentIdx = grandSiblings.indexOfFirst { it.id == parent.id }
            grandSiblings.drop(parentIdx + 1).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            repo.updateNode(node.copy(parentId = parent.parentId, order = parentIdx + 1))
            renumber(parentId)
        }
    }

    fun moveNode(node: Node, up: Boolean) {
        scope.launch {
            val siblings = childrenOf(allNodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }
            val otherIdx = if (up) idx - 1 else idx + 1
            if (idx < 0 || otherIdx !in siblings.indices) return@launch
            pushSnapshot()
            val other = siblings[otherIdx]
            repo.updateNode(node.copy(order = other.order))
            repo.updateNode(other.copy(order = node.order))
        }
    }

    fun duplicateNode(node: Node) {
        scope.launch {
            pushSnapshot()
            val siblings = childrenOf(allNodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }
            siblings.drop(idx + 1).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            repo.duplicateNode(docId, node, node.parentId, idx + 1)
            repo.refreshDocStats(docId)
            renumber(node.parentId)
        }
    }

    /** 空节点按退格删除，并回到上一可见节点。 */
    fun backspaceEmpty(node: Node) {
        val idx = visible.indexOfFirst { it.node.id == node.id }
        val prev = if (idx > 0) visible[idx - 1].node else null
        scope.launch {
            pushSnapshot()
            repo.deleteNode(node)
            repo.refreshDocStats(docId)
            if (prev != null) {
                selectedNodeId = prev.id
                focusedNodeId = prev.id
            }
        }
    }

    fun exitEditor() {
        scope.launch {
            // 等一等，让节点/标题的 500ms 防抖保存先落盘，再存历史版本。
            delay(600)
            val d = repo.getDoc(docId)
            if (d != null) {
                if (titleText != d.title) repo.updateDoc(d.copy(title = titleText))
                repo.refreshDocStats(docId)
                repo.saveVersion(repo.getDoc(docId) ?: d)
            }
            nav.back()
        }
    }

    BackHandler { exitEditor() }

    // ---------- 提醒 ----------
    fun pickRemind(node: Node) {
        val cal = Calendar.getInstance()
        if (node.remindAt != null) cal.timeInMillis = node.remindAt!!
        DatePickerDialog(
            context,
            { _, y, m, d ->
                TimePickerDialog(
                    context,
                    { _, hh, mm ->
                        val c2 = Calendar.getInstance().apply {
                            set(y, m, d, hh, mm, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        val at = c2.timeInMillis
                        scope.launch {
                            val updated = node.copy(remindAt = at)
                            repo.updateNode(updated)
                            ReminderUtil.schedule(context, updated)
                            toast("已设置提醒 ${formatDate(at)}")
                        }
                    },
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
                ).show()
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // ---------- 图片选择 ----------
    var pendingImageNodeId by remember { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val nid = pendingImageNodeId ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val path = copyImageToPrivate(context, uri)
            if (path != null) {
                val n = repo.nodesOfNow(docId).firstOrNull { it.id == nid }
                if (n != null) repo.updateNode(n.copy(imagePath = path))
            } else {
                withContext(Dispatchers.Main) { toast("图片保存失败") }
            }
        }
    }

    // ---------- 导出 ----------
    fun doExport(kind: String) {
        val d = doc ?: return
        scope.launch {
            val (file, mime, title) = withContext(Dispatchers.IO) {
                when (kind) {
                    "pdf" -> Triple(ExportUtil.exportPdf(context, d, allNodes), "application/pdf", "导出 PDF")
                    "word" -> Triple(ExportUtil.exportWord(context, d, allNodes), "application/msword", "导出 Word")
                    "longimage" -> Triple(ExportUtil.exportLongImage(context, d, allNodes), "image/png", "导出长图")
                    "mindmap" -> Triple(
                        ExportUtil.exportMindMapImage(
                            context, allNodes, MindMapThemes[0], true,
                            bodyFontSizeSp(fontSizePref), d.title
                        ),
                        "image/png", "导出思维导图图片"
                    )
                    else -> Triple(ExportUtil.exportMarkdown(context, d, allNodes), "text/markdown", "导出 Markdown")
                }
            }
            shareFile(context, file, mime, title)
        }
    }

    // ---------- 工具栏菜单 ----------
    val defaultOrder = listOf(
        "font", "desc", "image", "todo", "remind", "table", "code", "cloze", "quote",
        "tag", "link", "icon", "delete", "copy", "undo", "redo"
    )
    val toolbarKeys = remember(toolbarOrderPref, toolbarHiddenPref) {
        val hidden = toolbarHiddenPref.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val ordered = toolbarOrderPref.split(",").map { it.trim() }
            .filter { it.isNotEmpty() && it in defaultOrder }
        (ordered + defaultOrder.filter { it !in ordered }).filter { it !in hidden }
    }
    val toolbarLabels = mapOf(
        "font" to "字体样式", "desc" to "描述", "image" to "图片", "todo" to "待办",
        "remind" to "日期提醒", "table" to "表格", "code" to "代码", "cloze" to "挖空", "quote" to "引用",
        "tag" to "标签", "link" to "链接", "icon" to "主题图标", "delete" to "删除",
        "copy" to "复制", "undo" to "撤销", "redo" to "重做"
    )

    fun requireSelected(): Node? {
        val n = selectedNode
        if (n == null) toast("先点选一个节点")
        return n
    }

    fun onToolbarKey(key: String) {
        when (key) {
            "font" -> fontExpanded = !fontExpanded
            "desc" -> {
                val n = requireSelected() ?: return
                inputTarget = "desc" to n
            }
            "image" -> {
                val n = requireSelected() ?: return
                pendingImageNodeId = n.id
                imagePicker.launch("image/*")
            }
            "todo" -> {
                val n = requireSelected() ?: return
                scope.launch { repo.updateNode(n.copy(isTodo = !n.isTodo, todoDone = false)) }
            }
            "remind" -> {
                val n = requireSelected() ?: return
                pickRemind(n)
            }
            "table" -> {
                val n = requireSelected() ?: return
                if (n.tableJson.isNullOrBlank()) {
                    scope.launch {
                        repo.updateNode(n.copy(tableJson = tableToJson(TableData.EMPTY)))
                        tableNode = repo.nodesOfNow(docId).firstOrNull { it.id == n.id } ?: n
                    }
                } else tableNode = n
            }
            // 代码块：Node 没有代码字段，沿用“引用”的做法，用 Markdown围栏标记；
            // 导出 Markdown 时渲染为代码块。
            "code" -> {
                val n = requireSelected() ?: return
                val t = if (n.text.startsWith("```")) {
                    n.text.removePrefix("```").removePrefix("\n")
                } else {
                    "```\n" + n.text
                }
                scope.launch { repo.updateNode(n.copy(text = t)) }
                toast(if (n.text.startsWith("```")) "已取消代码块" else "已设为代码块")
            }
            "cloze" -> {
                val n = requireSelected() ?: return
                scope.launch { repo.updateNode(n.copy(clozeHidden = !n.clozeHidden)) }
                toast(if (n.clozeHidden) "已取消挖空" else "已设为挖空，点按可查看")
            }
            "quote" -> {
                val n = requireSelected() ?: return
                val t = if (n.text.startsWith("> ")) n.text.removePrefix("> ") else "> " + n.text
                scope.launch { repo.updateNode(n.copy(text = t)) }
            }
            "tag" -> {
                val n = requireSelected() ?: return
                inputTarget = "tag" to n
            }
            "link" -> {
                val n = requireSelected() ?: return
                inputTarget = "link" to n
            }
            "icon" -> {
                val n = requireSelected() ?: return
                inputTarget = "icon" to n
            }
            "delete" -> {
                val n = requireSelected() ?: return
                deleteNode(n)
            }
            "copy" -> {
                val n = requireSelected() ?: return
                duplicateNode(n)
            }
            "undo" -> undo()
            "redo" -> redo()
        }
    }

    fun onStyleKey(key: String) {
        val n = requireSelected() ?: return
        scope.launch {
            when (key) {
                "bold" -> repo.updateNode(n.copy(bold = !n.bold))
                "italic" -> repo.updateNode(n.copy(italic = !n.italic))
                "underline" -> repo.updateNode(n.copy(underline = !n.underline))
                "strike" -> repo.updateNode(n.copy(strike = !n.strike))
                "highlight" -> repo.updateNode(n.copy(highlight = !n.highlight))
                "title" -> repo.updateNode(n.copy(isTitle = !n.isTitle))
                "color" -> showColorRow = !showColorRow
            }
        }
    }

    // ---------- 主界面 ----------
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TreeDrawer(
                currentDocId = docId,
                onOpenDoc = { id ->
                    scope.launch { drawerState.close() }
                    if (id != docId) nav.openEditor(id)
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        // 幕布样式：顶栏不显示标题；左侧为菜单 + 返回，右侧为导图切换 + 更多。
                        title = {},
                        navigationIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "菜单", tint = palette.text)
                                }
                                IconButton(onClick = { exitEditor() }) {
                                    Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = palette.text)
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { nav.openMindMap(docId) }) {
                                Icon(Icons.Outlined.AccountTree, contentDescription = "思维导图", tint = palette.text)
                            }
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "更多", tint = palette.text)
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(text = { Text("查找") }, onClick = { showMenu = false; showSearch = true })
                                DropdownMenuItem(
                                    text = { Text(if (readOnly) "切换为可编辑" else "切换为只读") },
                                    onClick = {
                                        showMenu = false
                                        readOnly = !readOnly
                                        toast(if (readOnly) "已切换为只读" else "已切换为可编辑")
                                    }
                                )
                                Divider()
                                DropdownMenuItem(text = { Text("复制节点") }, onClick = {
                                    showMenu = false
                                    requireSelected()?.let { duplicateNode(it) }
                                })
                                DropdownMenuItem(text = { Text("删除节点") }, onClick = {
                                    showMenu = false
                                    requireSelected()?.let { deleteNode(it) }
                                })
                                DropdownMenuItem(text = { Text("升级") }, onClick = {
                                    showMenu = false
                                    requireSelected()?.let { outdentNode(it) }
                                })
                                DropdownMenuItem(text = { Text("降级") }, onClick = {
                                    showMenu = false
                                    requireSelected()?.let { indentNode(it) }
                                })
                                Divider()
                                DropdownMenuItem(text = { Text("导出为 Markdown") }, onClick = { showMenu = false; doExport("md") })
                                DropdownMenuItem(text = { Text("导出 PDF") }, onClick = { showMenu = false; doExport("pdf") })
                                DropdownMenuItem(text = { Text("导出 Word") }, onClick = { showMenu = false; doExport("word") })
                                DropdownMenuItem(text = { Text("导出长图") }, onClick = { showMenu = false; doExport("longimage") })
                                DropdownMenuItem(text = { Text("导出思维导图图片") }, onClick = { showMenu = false; doExport("mindmap") })
                                Divider()
                                DropdownMenuItem(text = { Text("保存为模板") }, onClick = { showMenu = false; showTemplateDialog = true })
                                DropdownMenuItem(text = { Text("显示设置") }, onClick = { showMenu = false; showSettings = true })
                                DropdownMenuItem(text = { Text("文档统计") }, onClick = { showMenu = false; showStats = true })
                                DropdownMenuItem(text = { Text("历史版本") }, onClick = { showMenu = false; nav.openHistory(docId) })
                                DropdownMenuItem(text = { Text("展开全部") }, onClick = {
                                    showMenu = false
                                    scope.launch { allNodes.filter { it.collapsed }.forEach { repo.updateNode(it.copy(collapsed = false)) } }
                                })
                                DropdownMenuItem(text = { Text("折叠全部") }, onClick = {
                                    showMenu = false
                                    scope.launch { allNodes.filter { !it.collapsed }.forEach { repo.updateNode(it.copy(collapsed = true)) } }
                                })
                                Divider()
                                DropdownMenuItem(
                                    text = { Text("删除文档", color = XiaobuColors.Danger) },
                                    onClick = { showMenu = false; showDeleteConfirm = true }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.surface)
                    )
                    // 面包屑（聚焦主题时显示）
                    if (focusRootId != null) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(palette.capsuleBg)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "首页", color = XiaobuColors.Primary, fontSize = 14.sp,
                                modifier = Modifier.clickable { focusRootId = null }
                            )
                            for (crumb in breadcrumb) {
                                Text(" / ", color = palette.hint, fontSize = 14.sp)
                                val isLast = crumb.id == focusRootId
                                Text(
                                    crumb.text.ifBlank { "无标题" },
                                    color = if (isLast) palette.text else XiaobuColors.Primary,
                                    fontSize = 14.sp,
                                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.clickable { focusRootId = crumb.id }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { focusRootId = null }) {
                                Text("退出聚焦", color = palette.hint, fontSize = 13.sp)
                            }
                        }
                    }
                    // 文内查找条
                    if (showSearch) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(palette.surface)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.text, fontSize = 15.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(palette.capsuleBg, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    decorationBox = { inner ->
                                        if (searchQuery.isEmpty()) Text("查找…", color = palette.hint, fontSize = 15.sp)
                                        inner()
                                    }
                                )
                                IconButton(onClick = { showSearch = false; searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "关闭查找", tint = palette.hint)
                                }
                            }
                            if (searchQuery.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val hits = allNodes.count { it.text.contains(searchQuery) || it.desc.contains(searchQuery) }
                                    Text("共 $hits 处匹配", color = palette.hint, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    BasicTextField(
                                        value = replaceText,
                                        onValueChange = { replaceText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
                                        modifier = Modifier
                                            .width(120.dp)
                                            .background(palette.capsuleBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        decorationBox = { inner ->
                                            if (replaceText.isEmpty()) Text("替换为…", color = palette.hint, fontSize = 14.sp)
                                            inner()
                                        }
                                    )
                                    TextButton(onClick = {
                                        scope.launch {
                                            pushSnapshot()
                                            var count = 0
                                            for (n in allNodes) {
                                                if (n.text.contains(searchQuery) || n.desc.contains(searchQuery)) {
                                                    repo.updateNode(
                                                        n.copy(
                                                            text = n.text.replace(searchQuery, replaceText),
                                                            desc = n.desc.replace(searchQuery, replaceText)
                                                        )
                                                    )
                                                    count++
                                                }
                                            }
                                            repo.refreshDocStats(docId)
                                            toast("已替换 $count 个节点")
                                        }
                                    }) { Text("替换全部", color = XiaobuColors.Primary) }
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Column(Modifier.background(palette.surface)) {
                    // 样式面板（Aa）
                    if (showStylePanel) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                for (key in toolbarKeys) {
                                    val label = toolbarLabels[key] ?: key
                                    val active = (key == "font" && fontExpanded) ||
                                        (key == "todo" && selectedNode?.isTodo == true) ||
                                        (key == "cloze" && selectedNode?.clozeHidden == true)
                                    TextButton(onClick = { onToolbarKey(key) }) {
                                        Text(
                                            label,
                                            color = if (active) XiaobuColors.Primary else palette.text,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                            if (fontExpanded) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    val second = listOf(
                                        "bold" to "粗体", "italic" to "斜体", "underline" to "下划线",
                                        "strike" to "删除线", "highlight" to "荧光笔", "color" to "文字颜色",
                                        "title" to "标题"
                                    )
                                    for ((key, label) in second) {
                                        val active = when (key) {
                                            "bold" -> selectedNode?.bold == true
                                            "italic" -> selectedNode?.italic == true
                                            "underline" -> selectedNode?.underline == true
                                            "strike" -> selectedNode?.strike == true
                                            "highlight" -> selectedNode?.highlight == true
                                            "title" -> selectedNode?.isTitle == true
                                            else -> showColorRow
                                        }
                                        TextButton(onClick = { onStyleKey(key) }) {
                                            Text(
                                                label,
                                                color = if (active) XiaobuColors.Primary else palette.textSecond,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                                if (showColorRow) {
                                    Row(Modifier.padding(start = 8.dp, bottom = 4.dp)) {
                                        val colors = listOf(
                                            0 to "默认", 0xFFEF042A.toInt() to "红",
                                            0xFF3686FF.toInt() to "蓝", 0xFF4EB434.toInt() to "绿",
                                            0xFF5856D5.toInt() to "紫", 0xFFE67E22.toInt() to "橙"
                                        )
                                        for ((c, name) in colors) {
                                            val sel = selectedNode?.textColor == c
                                            Box(
                                                Modifier
                                                    .padding(end = 10.dp)
                                                    .size(28.dp)
                                                    .background(
                                                        if (c == 0) palette.capsuleBg else Color(c),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable {
                                                        val n = requireSelected() ?: return@clickable
                                                        scope.launch { repo.updateNode(n.copy(textColor = c)) }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    if (sel) "✓" else name,
                                                    color = if (c == 0) palette.text else Color.White,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Divider(color = palette.divider)
                    }
                    // 幕布式底部工具条（键盘上方白色横条，可横向滚动）：
                    // Aa / 层级 / 图片 / 待办 / 表格 / 代码 | 撤销 / 重做。
                    if (!readOnly) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(onClick = { showStylePanel = !showStylePanel }) {
                                Text(
                                    "Aa",
                                    color = if (showStylePanel) XiaobuColors.Primary else palette.text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            // 层级：降级 / 升级 / 插入下级 / 上移 / 下移
                            Box {
                                IconButton(onClick = { showLevelMenu = true }) {
                                    Icon(
                                        Icons.Filled.List, contentDescription = "层级",
                                        tint = palette.text, modifier = Modifier.size(24.dp)
                                    )
                                }
                                DropdownMenu(expanded = showLevelMenu, onDismissRequest = { showLevelMenu = false }) {
                                    DropdownMenuItem(text = { Text("降级") }, onClick = {
                                        showLevelMenu = false
                                        requireSelected()?.let { indentNode(it) }
                                    })
                                    DropdownMenuItem(text = { Text("升级") }, onClick = {
                                        showLevelMenu = false
                                        requireSelected()?.let { outdentNode(it) }
                                    })
                                    DropdownMenuItem(text = { Text("插入下级") }, onClick = {
                                        showLevelMenu = false
                                        requireSelected()?.let { addChild(it) }
                                    })
                                    DropdownMenuItem(text = { Text("上移") }, onClick = {
                                        showLevelMenu = false
                                        requireSelected()?.let { moveNode(it, true) }
                                    })
                                    DropdownMenuItem(text = { Text("下移") }, onClick = {
                                        showLevelMenu = false
                                        requireSelected()?.let { moveNode(it, false) }
                                    })
                                }
                            }
                            IconButton(onClick = { onToolbarKey("image") }) {
                                Icon(
                                    Icons.Outlined.Image, contentDescription = "图片",
                                    tint = palette.text, modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = { onToolbarKey("todo") }) {
                                Icon(
                                    Icons.Outlined.CheckBox, contentDescription = "待办",
                                    tint = if (selectedNode?.isTodo == true) XiaobuColors.Primary else palette.text,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = { onToolbarKey("table") }) {
                                Icon(
                                    Icons.Outlined.GridOn, contentDescription = "表格",
                                    tint = palette.text, modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = { onToolbarKey("code") }) {
                                Icon(
                                    Icons.Outlined.Code, contentDescription = "代码",
                                    tint = palette.text, modifier = Modifier.size(24.dp)
                                )
                            }
                            // 竖线分隔
                            Box(
                                Modifier
                                    .padding(horizontal = 8.dp)
                                    .width(1.dp)
                                    .height(24.dp)
                                    .background(palette.divider)
                            )
                            IconButton(onClick = { undo() }) {
                                Icon(
                                    Icons.Outlined.Undo, contentDescription = "撤销",
                                    tint = if (undoStack.isEmpty()) palette.hint else palette.text,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = { redo() }) {
                                Icon(
                                    Icons.Outlined.Redo, contentDescription = "重做",
                                    tint = if (redoStack.isEmpty()) palette.hint else palette.text,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Divider(color = palette.divider)
                    }
                }
            },
            containerColor = palette.bg
        ) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                // 文档标题：内容区第一行（幕布样式），空时显示浅灰“无标题”。
                item {
                    BasicTextField(
                        value = titleText,
                        onValueChange = { if (!readOnly) titleText = it },
                        singleLine = true,
                        readOnly = readOnly,
                        textStyle = TextStyle(
                            color = palette.text,
                            fontSize = titleFontSizeSp(fontSizePref).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 10.dp),
                        decorationBox = { inner ->
                            if (titleText.isEmpty()) {
                                Text(
                                    "无标题",
                                    color = Color(0xFF9AA0A6),
                                    fontSize = titleFontSizeSp(fontSizePref).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            inner()
                        }
                    )
                }
                if (visible.isEmpty()) {
                    item {
                        Text(
                            "点击新增主题",
                            color = palette.hint, fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { addRootNode() }
                                .padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(visible, key = { it.node.id }) { flat ->
                        NodeRow(
                            flat = flat,
                            bodySp = bodySp,
                            lineMult = lineMult,
                            descStylePref = descStylePref,
                            imageSizePref = imageSizePref,
                            markdownEnabled = markdownEnabled,
                            enterTopicMode = enterTopicMode,
                            readOnly = readOnly,
                            isSelected = flat.node.id == selectedNodeId,
                            isFocused = flat.node.id == focusedNodeId,
                            searchQuery = searchQuery,
                            clozeRevealed = revealedCloze.contains(flat.node.id),
                            onTextDebounced = { node, text ->
                                scope.launch {
                                    repo.updateNode(node.copy(text = text))
                                    repo.refreshDocStats(docId)
                                }
                            },
                            onEnter = { node, text ->
                                scope.launch { repo.updateNode(node.copy(text = text)) }
                                addSiblingAfter(node)
                            },
                            onBackspaceEmpty = { backspaceEmpty(it) },
                            onFocus = { node ->
                                selectedNodeId = node.id
                                focusedNodeId = node.id
                            },
                            onBulletClick = { node ->
                                // 点圆点折叠/展开子节点（幕布样式）。
                                if (allNodes.any { it.parentId == node.id }) {
                                    scope.launch { repo.updateNode(node.copy(collapsed = !node.collapsed)) }
                                }
                            },
                            onTextClickEnterTopic = { node ->
                                // enterTopicMode=1：点未选中的有子节点文字进入该主题；
                                // 已选中的节点再次点按则进入编辑（由焦点处理）。
                                if (node.id != selectedNodeId) focusRootId = node.id
                            },
                            onTodoToggle = { node ->
                                scope.launch { repo.updateNode(node.copy(todoDone = !node.todoDone)) }
                            },
                            onImageClick = { fullscreenImage = it },
                            onImageLongPress = { deleteImageNode = it },
                            onMove = { node, up -> moveNode(node, up) },
                            onLinkClick = { url ->
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    )
                                } catch (e: Exception) {
                                    toast("无法打开链接")
                                }
                            },
                            onClozeToggle = { node ->
                                revealedCloze = if (revealedCloze.contains(node.id)) {
                                    revealedCloze - node.id
                                } else {
                                    revealedCloze + node.id
                                }
                            },
                            onTableClick = { tableNode = it },
                            onDescEdit = { inputTarget = "desc" to it }
                        )
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }

    // ---------- 弹窗 ----------
    if (showSettings) {
        val appearance by prefs.appearance.collectAsState()
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("显示设置", color = palette.text, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    SettingRow("字体大小") {
                        Row {
                            listOf("小" to 0, "默认" to 1, "大" to 2).forEach { (label, v) ->
                                TextButton(onClick = { prefs.setFontSize(v) }) {
                                    Text(label, color = if (fontSizePref == v) XiaobuColors.Primary else palette.text, fontWeight = if (fontSizePref == v) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                    SettingRow("Markdown") {
                        Switch(checked = markdownEnabled, onCheckedChange = { prefs.setMarkdown(it) })
                    }
                    SettingRow("图片大小") {
                        Row {
                            listOf("小图" to 0, "大图" to 1).forEach { (label, v) ->
                                TextButton(onClick = { prefs.setImageSize(v) }) {
                                    Text(label, color = if (imageSizePref == v) XiaobuColors.Primary else palette.text, fontWeight = if (imageSizePref == v) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                    SettingRow("行间距") {
                        Row {
                            listOf("紧凑" to 0, "默认" to 1, "宽松" to 2).forEach { (label, v) ->
                                TextButton(onClick = { prefs.setLineSpacing(v) }) {
                                    Text(label, color = if (lineSpacingPref == v) XiaobuColors.Primary else palette.text, fontWeight = if (lineSpacingPref == v) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                    SettingRow("描述样式") {
                        Row {
                            listOf("第一行" to 0, "全部" to 1).forEach { (label, v) ->
                                TextButton(onClick = { prefs.setDescStyle(v) }) {
                                    Text(label, color = if (descStylePref == v) XiaobuColors.Primary else palette.text, fontWeight = if (descStylePref == v) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                    SettingRow("外观") {
                        Row {
                            listOf("跟随系统" to 0, "浅色" to 1, "深色" to 2).forEach { (label, v) ->
                                TextButton(onClick = { prefs.setAppearance(v) }) {
                                    Text(label, color = if (appearance == v) XiaobuColors.Primary else palette.text, fontWeight = if (appearance == v) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) { Text("完成", color = XiaobuColors.Primary, fontWeight = FontWeight.Bold) }
            },
            containerColor = palette.surface
        )
    }

    if (showStats) {
        val d = doc
        AlertDialog(
            onDismissRequest = { showStats = false },
            title = { Text("文档统计", color = palette.text, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("主题数：${d?.nodeCount ?: allNodes.size}", color = palette.textSecond, fontSize = 15.sp)
                    Text("字数：${d?.wordCount ?: allNodes.sumOf { it.text.length + it.desc.length }}", color = palette.textSecond, fontSize = 15.sp)
                    if (d != null) {
                        Text("创建时间：${formatEditTime(d.createdAt)}", color = palette.textSecond, fontSize = 15.sp)
                        Text("最后编辑：${formatEditTime(d.updatedAt)}", color = palette.textSecond, fontSize = 15.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStats = false }) { Text("关闭", color = XiaobuColors.Primary) }
            },
            containerColor = palette.surface
        )
    }

    if (showTemplateDialog) {
        TextInputDialog(
            title = "保存为模板",
            initial = doc?.title ?: "",
            placeholder = "输入模板名",
            onConfirm = { name ->
                showTemplateDialog = false
                if (name.isBlank()) {
                    toast("模板名不能为空")
                } else {
                    val d = doc
                    if (d != null) {
                        scope.launch {
                            repo.saveAsTemplate(d, name)
                            toast("已保存为模板")
                        }
                    }
                }
            },
            onDismiss = { showTemplateDialog = false }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "删除文档",
            message = "删除后将移入回收站，7 天内可恢复。确定删除「${doc?.title ?: ""}」吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                showDeleteConfirm = false
                val d = doc
                if (d != null) {
                    scope.launch {
                        repo.trashDoc(d)
                        nav.home()
                    }
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    fullscreenImage?.let { node ->
        AlertDialog(
            onDismissRequest = { fullscreenImage = null },
            title = { Text("图片", color = palette.text, fontWeight = FontWeight.Bold) },
            text = {
                if (node.imagePath != null) {
                    AsyncImage(
                        model = privateImageFile(context, node.imagePath!!),
                        contentDescription = "图片",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("图片不存在", color = palette.hint)
                }
            },
            confirmButton = {
                TextButton(onClick = { fullscreenImage = null }) { Text("关闭", color = XiaobuColors.Primary) }
            },
            containerColor = palette.surface
        )
    }

    deleteImageNode?.let { node ->
        ConfirmDialog(
            title = "删除图片",
            message = "确定删除该节点的图片吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                scope.launch { repo.updateNode(node.copy(imagePath = null)) }
                deleteImageNode = null
            },
            onDismiss = { deleteImageNode = null }
        )
    }

    tableNode?.let { node ->
        var tableData by remember(node.id) { mutableStateOf(parseTable(node.tableJson)) }
        AlertDialog(
            onDismissRequest = { tableNode = null },
            title = { Text("表格", color = palette.text, fontWeight = FontWeight.Bold) },
            text = {
                TableEditor(initial = tableData, onChange = { tableData = it })
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repo.updateNode(node.copy(tableJson = tableToJson(tableData))) }
                    tableNode = null
                }) { Text("保存", color = XiaobuColors.Primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        scope.launch { repo.updateNode(node.copy(tableJson = null)) }
                        tableNode = null
                    }) { Text("删除表格", color = XiaobuColors.Danger) }
                    TextButton(onClick = { tableNode = null }) { Text("取消", color = palette.hint) }
                }
            },
            containerColor = palette.surface
        )
    }

    inputTarget?.let { (kind, node) ->
        when (kind) {
            "tag" -> TextInputDialog(
                title = "标签", initial = node.tag ?: "", placeholder = "输入标签，如 工作",
                onConfirm = { v ->
                    scope.launch { repo.updateNode(node.copy(tag = v.ifBlank { null })) }
                    inputTarget = null
                },
                onDismiss = { inputTarget = null }
            )
            "link" -> TextInputDialog(
                title = "链接", initial = node.linkUrl ?: "", placeholder = "输入网址，如 https://…",
                onConfirm = { v ->
                    scope.launch { repo.updateNode(node.copy(linkUrl = v.ifBlank { null })) }
                    inputTarget = null
                },
                onDismiss = { inputTarget = null }
            )
            "icon" -> TextInputDialog(
                title = "主题图标", initial = node.icon ?: "", placeholder = "输入一个 emoji，如 📌",
                onConfirm = { v ->
                    scope.launch { repo.updateNode(node.copy(icon = v.ifBlank { null })) }
                    inputTarget = null
                },
                onDismiss = { inputTarget = null }
            )
            "desc" -> TextInputDialog(
                title = "描述", initial = node.desc, placeholder = "输入描述（可多行）", singleLine = false,
                onConfirm = { v ->
                    scope.launch { repo.updateNode(node.copy(desc = v)) }
                    inputTarget = null
                },
                onDismiss = { inputTarget = null }
            )
        }
    }
}

@Composable
private fun SettingRow(label: String, content: @Composable () -> Unit) {
    val palette = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        content()
    }
}

// ---------- 节点行 ----------

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun NodeRow(
    flat: FlatNode,
    bodySp: Float,
    lineMult: Float,
    descStylePref: Int,
    imageSizePref: Int,
    markdownEnabled: Boolean,
    enterTopicMode: Int,
    readOnly: Boolean,
    isSelected: Boolean,
    isFocused: Boolean,
    searchQuery: String,
    clozeRevealed: Boolean,
    onTextDebounced: (Node, String) -> Unit,
    onEnter: (Node, String) -> Unit,
    onBackspaceEmpty: (Node) -> Unit,
    onFocus: (Node) -> Unit,
    onBulletClick: (Node) -> Unit,
    onTextClickEnterTopic: (Node) -> Unit,
    onTodoToggle: (Node) -> Unit,
    onImageClick: (Node) -> Unit,
    onImageLongPress: (Node) -> Unit,
    onMove: (Node, Boolean) -> Unit,
    onLinkClick: (String) -> Unit,
    onClozeToggle: (Node) -> Unit,
    onTableClick: (Node) -> Unit,
    onDescEdit: (Node) -> Unit
) {
    val node = flat.node
    val palette = LocalPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val isTitleStyle = node.isTitle || (markdownEnabled && node.text.startsWith("# "))
    val fontSize = if (isTitleStyle) bodySp + 4f else bodySp
    var text by remember(node.id, node.text) { mutableStateOf(node.text) }
    val focusRequester = remember { FocusRequester() }

    // 文本防抖 500ms 写库。
    LaunchedEffect(text) {
        delay(500)
        if (text != node.text) onTextDebounced(node, text)
    }
    LaunchedEffect(isFocused) {
        if (isFocused) runCatching { focusRequester.requestFocus() }
    }

    val decorations = buildList {
        if (node.underline) add(TextDecoration.Underline)
        if (node.strike || node.todoDone) add(TextDecoration.LineThrough)
    }
    val textStyle = TextStyle(
        color = if (node.textColor != 0) Color(node.textColor)
            else if (node.todoDone) palette.hint else palette.text,
        fontSize = fontSize.sp,
        fontWeight = if (node.bold || isTitleStyle) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (decorations.isEmpty()) TextDecoration.None else TextDecoration.combine(decorations),
        background = if (node.highlight) Color(0xFFFFEB3B).copy(alpha = 0.45f) else Color.Transparent,
        lineHeight = (fontSize * lineMult).sp
    )
    val rowHighlight = searchQuery.isNotBlank() &&
        (node.text.contains(searchQuery) || node.desc.contains(searchQuery))

    Column(
        Modifier
            .fillMaxWidth()
            .background(if (rowHighlight) Color(0xFFFFEB3B).copy(alpha = 0.25f) else Color.Transparent)
            .padding(start = (flat.depth * 30).dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // 拖拽手柄默认不显示：长按圆点后出现，上下拖动换位（幕布样式）。
            var accumulated by remember { mutableStateOf(0f) }
            var dragActive by remember { mutableStateOf(false) }
            if (dragActive) {
                Icon(
                    Icons.Filled.DragHandle,
                    contentDescription = "拖拽排序",
                    tint = palette.hint,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(18.dp)
                )
                Spacer(Modifier.width(2.dp))
            }
            // 待办复选框（方形）/ 小实心圆点
            if (node.isTodo) {
                TodoCheckbox(
                    checked = node.todoDone,
                    onClick = { onTodoToggle(node) },
                    modifier = Modifier.padding(top = 1.dp)
                )
            } else {
                Box(
                    Modifier
                        .size(24.dp)
                        .pointerInput(node.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    accumulated = 0f
                                    dragActive = true
                                },
                                onDragEnd = { dragActive = false },
                                onDragCancel = { dragActive = false },
                                onDrag = { _, dragAmount ->
                                    accumulated += dragAmount.y
                                    val threshold = 48f * density.density
                                    if (accumulated > threshold) {
                                        onMove(node, false)
                                        accumulated = 0f
                                    } else if (accumulated < -threshold) {
                                        onMove(node, true)
                                        accumulated = 0f
                                    }
                                }
                            )
                        }
                        .clickable { onBulletClick(node) },
                    contentAlignment = Alignment.Center
                ) {
                    NodeBullet(filled = flat.hasChildren, color = palette.text)
                }
            }
            Spacer(Modifier.width(10.dp))
            // 图标 emoji
            if (!node.icon.isNullOrBlank()) {
                Text(node.icon!!, fontSize = fontSize.sp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
            }
            // 正文：挖空未揭示时显示遮罩文字，点按揭示；否则为可编辑文本框。
            val masked = node.clozeHidden && !clozeRevealed
            Column(Modifier.weight(1f)) {
                if (masked) {
                    Text(
                        text = "•".repeat(text.length.coerceAtLeast(3)),
                        style = textStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onClozeToggle(node) }
                            .padding(vertical = 4.dp)
                    )
                    Text(
                        "挖空内容已隐藏，点按查看",
                        color = palette.hint, fontSize = 12.sp
                    )
                } else {
                    BasicTextField(
                        value = text,
                        onValueChange = { if (!readOnly) text = it },
                        readOnly = readOnly,
                        textStyle = textStyle,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { onEnter(node, text) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { if (it.isFocused) onFocus(node) }
                            .onKeyEvent { event ->
                                // 回车由 keyboardActions.onNext 统一处理（软键盘与硬件键盘都走 IME），
                                // 这里只处理空节点退格，避免一次回车新建两个节点。
                                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                if (event.key == Key.Backspace && text.isEmpty()) {
                                    onBackspaceEmpty(node)
                                    true
                                } else false
                            }
                            .clickable(enabled = enterTopicMode == 1 && flat.hasChildren && !isSelected) {
                                onTextClickEnterTopic(node)
                            }
                    )
                }
                // 描述
                if (node.desc.isNotBlank()) {
                    val descText = if (descStylePref == 0) node.desc.lineSequence().first() else node.desc
                    Text(
                        descText,
                        color = palette.hint,
                        fontSize = (bodySp - 2f).sp,
                        lineHeight = ((bodySp - 2f) * lineMult).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDescEdit(node) }
                            .padding(top = 2.dp)
                    )
                }
                // 标签 / 链接 / 提醒
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!node.tag.isNullOrBlank()) {
                        Text(
                            "#${node.tag}", color = XiaobuColors.Primary,
                            fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp, top = 2.dp)
                        )
                    }
                    if (!node.linkUrl.isNullOrBlank()) {
                        Text(
                            "🔗 链接", color = XiaobuColors.LinkBlue,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .padding(end = 8.dp, top = 2.dp)
                                .clickable { onLinkClick(node.linkUrl!!) }
                        )
                    }
                    if (node.remindAt != null) {
                        Text(
                            "⏰ ${formatDate(node.remindAt!!)}",
                            color = palette.hint, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    if (node.clozeHidden) {
                        Text(
                            if (clozeRevealed) "挖空·已显示" else "挖空",
                            color = palette.hint, fontSize = 12.sp,
                            modifier = Modifier
                                .padding(start = 8.dp, top = 2.dp)
                                .clickable { onClozeToggle(node) }
                        )
                    }
                }
                // 表格预览
                if (!node.tableJson.isNullOrBlank()) {
                    val table = parseTable(node.tableJson)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .background(palette.capsuleBg, RoundedCornerShape(6.dp))
                            .clickable { onTableClick(node) }
                            .padding(8.dp)
                    ) {
                        Text(
                            table.rows.joinToString("\n") { it.joinToString(" | ") },
                            color = palette.textSecond, fontSize = 13.sp
                        )
                    }
                }
                // 图片节点
                if (node.imagePath != null) {
                    AsyncImage(
                        model = privateImageFile(context, node.imagePath!!),
                        contentDescription = "节点图片",
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .then(
                                if (imageSizePref == 1) {
                                    Modifier.fillMaxWidth().height(320.dp)
                                } else {
                                    Modifier.fillMaxWidth().height(120.dp)
                                }
                            )
                            .combinedClickable(
                                onClick = { onImageClick(node) },
                                onLongClick = { onImageLongPress(node) }
                            )
                    )
                }
            }
        }
    }
}

// ---------- 树视图侧边栏 ----------

@Composable
private fun TreeDrawer(currentDocId: String, onOpenDoc: (String) -> Unit) {
    val repo = App.repo
    val palette = LocalPalette.current
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.surface)
            .padding(vertical = 16.dp)
    ) {
        Text(
            "全部文档", color = palette.text, fontSize = 17.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        DocTreeLevel(parentId = null, depth = 0, currentDocId = currentDocId, onOpenDoc = onOpenDoc)
    }
}

@Composable
private fun DocTreeLevel(
    parentId: String?,
    depth: Int,
    currentDocId: String,
    onOpenDoc: (String) -> Unit
) {
    val repo = App.repo
    val palette = LocalPalette.current
    val docs by repo.docsIn(parentId).collectAsState(initial = emptyList())
    var expanded by remember { mutableStateOf(setOf<String>()) }
    for (d in docs) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    if (d.isFolder) {
                        expanded = if (expanded.contains(d.id)) expanded - d.id else expanded + d.id
                    } else {
                        onOpenDoc(d.id)
                    }
                }
                .background(if (d.id == currentDocId) palette.capsuleBg else Color.Transparent)
                .padding(start = (16 + depth * 16).dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (d.isFolder) "📁" else "📄",
                fontSize = 14.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                d.title.ifBlank { "无标题" },
                color = if (d.id == currentDocId) XiaobuColors.Primary else palette.text,
                fontSize = 15.sp,
                fontWeight = if (d.id == currentDocId) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
        if (d.isFolder && expanded.contains(d.id)) {
            DocTreeLevel(parentId = d.id, depth = depth + 1, currentDocId = currentDocId, onOpenDoc = onOpenDoc)
        }
    }
}
