package com.xiaobu.app.ui.editor

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import coil.compose.AsyncImage
import com.xiaobu.app.App
import com.xiaobu.app.MainActivity
import com.xiaobu.app.R
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.CloseGlyph
import com.xiaobu.app.ui.home.ConfirmDialog
import com.xiaobu.app.ui.home.InputDialog
import com.xiaobu.app.ui.home.PasswordDialog
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.formatDate
import com.xiaobu.app.util.privateImageFile
import com.xiaobu.app.util.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 思维导图（对照 G11～G17、G31～G33）：大纲视图 / 画布视图、聚焦面包屑、
 * 底部悬浮胶囊（新增 / 加密 / 展开折叠 / 搜索）、导出为、显示/功能设置、⋯ 菜单。
 * 与编辑器同源（同一份 Room 节点），改大纲即改导图。
 * 画布绘制与布局算法见 EditorComponents.layoutMindMap，导出图片复用同一算法。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapScreen(nav: NavActions, docId: String) {
    val repo = App.repo
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val prefs = repo.prefs
    val nodes by repo.nodesOf(docId).collectAsState(initial = emptyList())
    var doc by remember { mutableStateOf<Doc?>(null) }
    var docTitle by remember { mutableStateOf("") }

    // 显示设置（接 Prefs，对照 G16/G17）
    val imageSize by prefs.imageSize.collectAsState()
    val fontSizePref by prefs.fontSize.collectAsState()
    val lineSpacingPref by prefs.lineSpacing.collectAsState()
    val descStyle by prefs.descStyle.collectAsState()
    val markdownOn by prefs.markdownEnabled.collectAsState()
    val hideWatermark by prefs.hideWatermark.collectAsState()
    val nodeFontSize = 14f + (fontSizePref - 1) * 2f
    val outlineFontSize = (15 + (fontSizePref - 1) * 2).sp
    val rowPadding = when (lineSpacingPref) {
        0 -> 4.dp
        2 -> 12.dp
        else -> 8.dp
    }

    // 画布状态（放前面：下面的 setView 会引用 scale/offset）
    var horizontal by remember { mutableStateOf(true) }
    var themeIndex by remember { mutableStateOf(0) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.3f, 3f)
        offset += panChange
    }
    val theme = MindMapThemes[themeIndex]
    // ---- 演示模式：presentIndex >= 0 时只画“第 presentIndex 个一级分支”及其子孙 ----
    var presentIndex by remember { mutableStateOf(-1) }
    val topIds = remember(nodes) { childrenOf(nodes, null).map { it.id } }
    val shownNodes = remember(nodes, presentIndex) {
        val i = presentIndex
        if (i < 0 || i >= topIds.size) nodes
        else {
            val keep = (listOf(topIds[i]) + descendantsOf(nodes, topIds[i]).map { it.id }).toSet()
            nodes.filter { it.id in keep }
        }
    }
    val boxes = remember(shownNodes, horizontal, nodeFontSize, docTitle) {
        layoutMindMap(docTitle, shownNodes, horizontal, nodeFontSize)
    }
    val textMeasurer = rememberTextMeasurer()

    // 视图：0=大纲 1=画布。官方导图页只有导图视图（图二），没有第三个页面；
    // 未选过时默认进画布（旧版有节点默认进大纲，会导致点导图图标落到大纲）。演示模式强制画布。
    val viewPrefs = remember {
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
    }
    var viewMode by remember { mutableStateOf(viewPrefs.getInt("mindmap_view_$docId", -1)) }
    val effectiveView = if (presentIndex >= 0) 1 else if (viewMode < 0) 1 else viewMode
    fun setView(mode: Int) {
        viewMode = mode
        viewPrefs.edit().putInt("mindmap_view_$docId", mode).apply()
        scale = 1f
        offset = Offset.Zero
    }

    var focusId by remember { mutableStateOf<String?>(null) }
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showExpandMenu by remember { mutableStateOf(false) }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var addParentId by remember { mutableStateOf<String?>(null) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showDisplaySheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddNode by remember { mutableStateOf(false) }
    var lockMode by remember { mutableStateOf(0) } // 0=无 1=设置密码 2=取消加密
    var lockError by remember { mutableStateOf<String?>(null) }
    var showSaveTemplate by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parentsWithChildren = remember(nodes) {
        nodes.mapNotNull { it.parentId }.toSet()
    }
    val visibleOutline = remember(nodes, focusId, searchQuery, searchActive) {
        buildOutlineList(nodes, focusId, if (searchActive) searchQuery else null)
    }
    val focusChain = remember(nodes, focusId) {
        if (focusId == null) emptyList()
        else {
            val chain = mutableListOf<Node>()
            var cur = nodes.firstOrNull { it.id == focusId }
            var guard = 0
            while (cur != null && guard < 50) {
                chain.add(0, cur)
                val pid = cur.parentId
                cur = nodes.firstOrNull { it.id == pid }
                guard++
            }
            chain
        }
    }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    LaunchedEffect(docId) {
        val d = repo.getDoc(docId)
        doc = d
        docTitle = d?.title ?: ""
    }

    /** 添加到桌面（与首页同款实现）：API 26+ 请求固定快捷方式。 */
    fun addToDesktop() {
        val d = doc ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            toast("当前系统版本不支持添加到桌面")
            return
        }
        val sm = context.getSystemService(ShortcutManager::class.java)
        if (sm == null || !sm.isRequestPinShortcutSupported) {
            toast("当前设备不支持添加到桌面")
            return
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            // MainActivity 读取的键是 xiaobu_open_doc（此前误写 docId，固定到桌面后打不开对应文档）。
            putExtra("xiaobu_open_doc", d.id)
        }
        val info = ShortcutInfo.Builder(context, "doc_${d.id}")
            .setShortLabel(if (d.title.isBlank()) "无标题" else d.title.take(10))
            .setIntent(intent)
            .setIcon(Icon.createWithResource(context, R.mipmap.ic_launcher))
            .build()
        sm.requestPinShortcut(info, null)
    }

    /** 展开全部主题。 */
    fun expandAll() {
        scope.launch {
            nodes.filter { it.collapsed }.forEach { repo.updateNode(it.copy(collapsed = false)) }
            toast("已展开全部主题")
        }
    }

    /** 收缩第 level 级的所有主题（level 1=顶级主题，2=二级，3=三级）。 */
    fun collapseLevel(level: Int) {
        scope.launch {
            val affected = nodes.filter {
                nodeDepth(nodes, it) == level - 1 && it.id in parentsWithChildren
            }
            affected.forEach { repo.updateNode(it.copy(collapsed = true)) }
            toast("『收缩』第 $level 级的所有主题")
        }
    }

    /** 在节点后新建同级节点（画布工具条 ⌐⊕）。 */
    fun addSiblingAfter(node: Node) {
        scope.launch {
            val siblings = childrenOf(nodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
            siblings.drop(idx + 1).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            val created = repo.addNode(docId, node.parentId, idx + 1, "")
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
        }
    }

    /** 在节点上方插入一个父节点（画布工具条 •—⊕）：新节点占原位置，原节点变为其子节点。 */
    fun insertParent(node: Node) {
        scope.launch {
            val created = repo.addNode(docId, node.parentId, node.order, "")
            repo.updateNode(node.copy(parentId = created.id, order = 0))
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
        }
    }

    fun exportPdf() {
        val d = doc ?: return
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ExportUtil.exportPdf(context, d, nodes)
                }
                shareFile(context, file, "application/pdf", "导出 PDF")
            } catch (e: Exception) {
                toast("导出失败：${e.message ?: "未知错误"}")
            }
        }
    }

    fun exportImage() {
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ExportUtil.exportMindMapImage(
                        context, nodes, theme, horizontal, nodeFontSize, docTitle
                    )
                }
                shareFile(context, file, "image/png", "分享思维导图")
            } catch (e: Exception) {
                toast("导出失败：${e.message ?: "未知错误"}")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ---- 顶栏：≡ 目录 / ← 返回 … 大纲-导图切换 / ⋯（对照 G11/G14） ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (effectiveView == 0 && focusId != null) {
                    // 聚焦时顶栏内为 ← + 面包屑（对照 G32）：首页（下划线）/ 祖先 / 当前。
                    IconButton(onClick = { focusId = null }) {
                        ArrowBackGlyph(tint = palette.icon, glyphSize = 24.dp)
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "首页", color = palette.text, fontSize = 15.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { focusId = null }
                        )
                        focusChain.forEach { node ->
                            Text(" / ", color = palette.hint, fontSize = 16.sp)
                            Text(
                                text = if (node.text.isBlank()) "无标题" else node.text,
                                fontSize = 15.sp,
                                color = if (node.id == focusId) palette.text else palette.textSecond,
                                fontWeight = if (node.id == focusId) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                modifier = Modifier.clickable { focusId = node.id }
                            )
                        }
                    }
                } else {
                    // 汉堡（目录）：官方只有编辑器与导图两个页面，没有第三个页面；
                    // 旧版点开导图页内部的大纲视图，现改成回编辑器（在编辑器里点汉堡开目录抽屉）。
                    IconButton(onClick = { nav.backToEditor(docId) }) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "目录",
                            tint = palette.icon
                        )
                    }
                    IconButton(onClick = { nav.back() }) {
                        ArrowBackGlyph(tint = palette.icon, glyphSize = 24.dp)
                    }
                    Spacer(Modifier.weight(1f))
                }
                // 右二切换（对照官方图一/图二）：只在编辑器与导图之间来回切，没有其他页面。
                // 导图视图时点列表图标回编辑器（弹掉导图页，不叠栈）；大纲视图时点导图图标进导图。
                IconButton(onClick = {
                    if (effectiveView == 1) nav.backToEditor(docId) else setView(1)
                }) {
                    Icon(
                        imageVector = if (effectiveView == 0) Icons.Outlined.AccountTree else Icons.Outlined.List,
                        contentDescription = if (effectiveView == 0) "切换到导图" else "切换到大纲",
                        tint = palette.icon
                    )
                }
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreHoriz,
                            contentDescription = "更多",
                            tint = palette.icon
                        )
                    }
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("导出", color = palette.text) },
                            onClick = { showMoreMenu = false; showExportSheet = true }
                        )
                        DropdownMenuItem(
                            text = { Text("显示/功能设置", color = palette.text) },
                            onClick = { showMoreMenu = false; showDisplaySheet = true }
                        )
                        DropdownMenuItem(
                            text = { Text("目录", color = palette.text) },
                            onClick = { showMoreMenu = false; nav.backToEditor(docId) }
                        )
                        DropdownMenuItem(
                            text = { Text("保存为模板", color = palette.text) },
                            onClick = { showMoreMenu = false; showSaveTemplate = true }
                        )
                        DropdownMenuItem(
                            text = { Text("添加到桌面", color = palette.text) },
                            onClick = { showMoreMenu = false; addToDesktop() }
                        )
                        DropdownMenuItem(
                            text = { Text("文档统计", color = palette.text) },
                            onClick = { showMoreMenu = false; showStats = true }
                        )
                        // 演示模式（官方导图“逐分支演示”）：一次只显示一个一级分支，底部切换上一支 / 下一支。
                        DropdownMenuItem(
                            text = { Text("演示模式", color = palette.text) },
                            onClick = {
                                showMoreMenu = false
                                presentIndex = 0
                                scale = 1f
                                offset = Offset.Zero
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("删除", color = XiaobuColors.Danger) },
                            onClick = { showMoreMenu = false; showDeleteConfirm = true }
                        )
                    }
                }
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.divider)
            )

            // ---- 文档内搜索框（胶囊 🔍 打开） ----
            if (searchActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("在文档内搜索", color = palette.hint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { searchActive = false; searchQuery = "" }) {
                        CloseGlyph(tint = palette.hint, glyphSize = 24.dp)
                    }
                }
            }

            if (effectiveView == 0) {
                // ---- 大纲视图（对照 G11/G12/G32） ----
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 110.dp)
                ) {
                    item {
                        Text(
                            text = if (focusId != null) {
                                focusChain.lastOrNull()?.text?.ifBlank { "无标题" } ?: "无标题"
                            } else {
                                docTitle.ifBlank { "无标题" }
                            },
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                    // 聚焦节点的图片展示在标题下方
                    if (focusId != null) {
                        val focusNode = focusChain.lastOrNull()
                        if (focusNode?.imagePath != null) {
                            item {
                                NodeImage(
                                    imagePath = focusNode.imagePath!!,
                                    imageSize = imageSize,
                                    modifier = Modifier.padding(
                                        start = 16.dp, end = 16.dp, bottom = 8.dp
                                    )
                                )
                            }
                        }
                    }
                    if (visibleOutline.isEmpty()) {
                        item {
                            Text(
                                text = if (searchActive && searchQuery.isNotBlank()) {
                                    "没有找到相关内容"
                                } else {
                                    "点击下方 + 新增主题"
                                },
                                fontSize = 15.sp,
                                color = palette.hint,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }
                    }
                    items(visibleOutline, key = { it.first.id }) { (node, depth) ->
                        MindMapOutlineRow(
                            node = node,
                            depth = depth,
                            hasChildren = node.id in parentsWithChildren,
                            rowPadding = rowPadding,
                            fontSize = outlineFontSize,
                            imageSize = imageSize,
                            descStyle = descStyle,
                            onBulletClick = {
                                if (node.id in parentsWithChildren) {
                                    scope.launch {
                                        repo.updateNode(node.copy(collapsed = !node.collapsed))
                                    }
                                }
                            },
                            onTextClick = {
                                if (node.id in parentsWithChildren) focusId = node.id
                            }
                        )
                    }
                }
            } else {
                // ---- 画布视图（对照 G13/G14） ----
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(palette.bg)
                ) {
                    if (nodes.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (docTitle.isBlank()) "无标题" else docTitle,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.text
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "点击下方 + 新增主题",
                                    fontSize = 15.sp,
                                    color = palette.hint
                                )
                            }
                        }
                    } else {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale, scaleY = scale,
                                    translationX = offset.x, translationY = offset.y
                                )
                                .transformable(transformState)
                                .pointerInput(boxes, scale, offset, selectedNodeId) {
                                    detectTapGestures { tap ->
                                        // 把屏幕坐标换算回布局坐标（dp），做命中检测。
                                        val lx = (tap.x / density.density - offset.x / density.density) / scale
                                        val ly = (tap.y / density.density - offset.y / density.density) / scale
                                        // 先判断是否点中已选节点的 ⊕ 徽章（右侧小圆）：新增子级。
                                        val selectedBox = selectedNodeId?.let { id ->
                                            boxes.firstOrNull { it.id == id }
                                        }
                                        if (selectedBox != null) {
                                            val badgeCx = selectedBox.x + selectedBox.w + 14f
                                            val badgeCy = selectedBox.y + selectedBox.h / 2f
                                            val dx = lx - badgeCx
                                            val dy = ly - badgeCy
                                            if (dx * dx + dy * dy <= 16f * 16f) {
                                                addParentId = selectedBox.node?.id
                                                showAddNode = true
                                                return@detectTapGestures
                                            }
                                        }
                                        val hit = boxes.firstOrNull {
                                            !it.isRoot && lx in it.x..(it.x + it.w) && ly in it.y..(it.y + it.h)
                                        }
                                        val node: Node? = hit?.node
                                        if (node != null) {
                                            if (selectedNodeId == node.id && hit.hasChildren) {
                                                // 已选中的节点再点一次：折叠/展开。
                                                scope.launch {
                                                    repo.updateNode(node.copy(collapsed = !node.collapsed))
                                                }
                                            } else {
                                                selectedNodeId = node.id
                                            }
                                        } else {
                                            selectedNodeId = null
                                        }
                                    }
                                }
                        ) {
                            val boxById = boxes.associateBy { it.id }
                            // 贝塞尔连线
                            for (box in boxes) {
                                val parent = box.parentId?.let { boxById[it] } ?: continue
                                val path = Path()
                                if (horizontal) {
                                    val x1 = (parent.x + parent.w).dp.toPx()
                                    val y1 = (parent.y + parent.h / 2f).dp.toPx()
                                    val x2 = box.x.dp.toPx()
                                    val y2 = (box.y + box.h / 2f).dp.toPx()
                                    val mx = (x1 + x2) / 2f
                                    path.moveTo(x1, y1)
                                    path.cubicTo(mx, y1, mx, y2, x2, y2)
                                } else {
                                    val x1 = (parent.x + parent.w / 2f).dp.toPx()
                                    val y1 = (parent.y + parent.h).dp.toPx()
                                    val x2 = (box.x + box.w / 2f).dp.toPx()
                                    val y2 = box.y.dp.toPx()
                                    val my = (y1 + y2) / 2f
                                    path.moveTo(x1, y1)
                                    path.cubicTo(x1, my, x2, my, x2, y2)
                                }
                                drawPath(path, color = theme.line, style = Stroke(width = 2.dp.toPx()))
                            }
                            // 节点框 + 文字
                            for (box in boxes) {
                                val topLeft = Offset(box.x.dp.toPx(), box.y.dp.toPx())
                                val sizePx = androidx.compose.ui.geometry.Size(
                                    box.w.dp.toPx(), box.h.dp.toPx()
                                )
                                drawRoundRect(
                                    color = if (box.isRoot) theme.rootBg else theme.nodeBg,
                                    topLeft = topLeft, size = sizePx,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
                                )
                                if (box.id == selectedNodeId) {
                                    // 选中节点：紫色边框 + 右侧 ⊕ 徽章（对照 G11/083211）。
                                    drawRoundRect(
                                        color = XiaobuColors.Primary,
                                        topLeft = topLeft, size = sizePx,
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                    val badgeCenter = Offset(
                                        topLeft.x + sizePx.width + 14.dp.toPx(),
                                        topLeft.y + sizePx.height / 2f
                                    )
                                    drawCircle(color = Color.White, radius = 12.dp.toPx(), center = badgeCenter)
                                    drawCircle(
                                        color = XiaobuColors.Primary, radius = 12.dp.toPx(),
                                        center = badgeCenter, style = Stroke(width = 1.5.dp.toPx())
                                    )
                                    drawLine(
                                        color = XiaobuColors.Primary,
                                        start = Offset(badgeCenter.x - 6.dp.toPx(), badgeCenter.y),
                                        end = Offset(badgeCenter.x + 6.dp.toPx(), badgeCenter.y),
                                        strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = XiaobuColors.Primary,
                                        start = Offset(badgeCenter.x, badgeCenter.y - 6.dp.toPx()),
                                        end = Offset(badgeCenter.x, badgeCenter.y + 6.dp.toPx()),
                                        strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
                                    )
                                }
                                if (box.hasChildren) {
                                    // 折叠指示：右下角小圆点（收起时为空心）
                                    val collapsed = box.node?.collapsed == true
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.85f),
                                        radius = 4.dp.toPx(),
                                        center = Offset(
                                            topLeft.x + sizePx.width - 10.dp.toPx(),
                                            topLeft.y + sizePx.height - 10.dp.toPx()
                                        )
                                    )
                                    if (collapsed) {
                                        drawCircle(
                                            color = theme.nodeBg, radius = 2.dp.toPx(),
                                            center = Offset(
                                                topLeft.x + sizePx.width - 10.dp.toPx(),
                                                topLeft.y + sizePx.height - 10.dp.toPx()
                                            )
                                        )
                                    }
                                }
                                val label = box.title.ifBlank { "输入文字" }
                                val style = TextStyle(
                                    color = theme.text,
                                    fontSize = (if (box.isRoot) nodeFontSize + 2f else nodeFontSize).sp,
                                    fontWeight = if (box.isRoot) FontWeight.Bold else FontWeight.Normal
                                )
                                val measured = textMeasurer.measure(
                                    text = label, style = style,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    constraints = androidx.compose.ui.unit.Constraints(
                                        maxWidth = (box.w.dp.toPx() - 16.dp.toPx()).toInt().coerceAtLeast(10)
                                    )
                                )
                                val textTopLeft = Offset(
                                    topLeft.x + (sizePx.width - measured.size.width) / 2f,
                                    topLeft.y + (sizePx.height - measured.size.height) / 2f
                                )
                                drawText(measured, topLeft = textTopLeft)
                                if (box.isImage) {
                                    drawText(
                                        textMeasurer,
                                        text = "图片",
                                        topLeft = Offset(
                                            topLeft.x + sizePx.width - 34.dp.toPx(),
                                            topLeft.y + 4.dp.toPx()
                                        ),
                                        style = TextStyle(color = Color.White, fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- 底部悬浮胶囊 / 工具条 ----
        // 大纲视图：新增 / 加密 / 展开折叠 / 搜索（4 图标胶囊）；
        // 画布未选中：主题 / 展开折叠 / 加密（3 图标胶囊，对照 G14）；
        // 画布选中节点：加子级 / 加同级 / 插入上级 | 布局 / 主题（5 图标工具条，对照 G11）。
        val capsuleModifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 10.dp)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(palette.capsuleBg)
            .padding(horizontal = 16.dp, vertical = 4.dp)
        val lockAction = {
            lockError = null
            lockMode = if (doc?.isEncrypted == true) 2 else 1
        }
        if (effectiveView == 0) {
            Row(
                modifier = capsuleModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                IconButton(onClick = { addParentId = null; showAddNode = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.AddCircle, contentDescription = "新增主题", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = lockAction, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Lock, contentDescription = "加密", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { showExpandMenu = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.UnfoldMore, contentDescription = "展开/折叠", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { setView(0); searchActive = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.ManageSearch, contentDescription = "搜索", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
            }
        } else if (selectedNodeId != null) {
            val selectedNode = nodes.firstOrNull { it.id == selectedNodeId }
            Row(
                modifier = capsuleModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { addParentId = selectedNodeId; showAddNode = true }, modifier = Modifier.size(36.dp)) {
                    MindMapAddGlyph(kind = 0, tint = palette.icon)
                }
                IconButton(onClick = { selectedNode?.let { addSiblingAfter(it) } }, modifier = Modifier.size(36.dp)) {
                    MindMapAddGlyph(kind = 1, tint = palette.icon)
                }
                IconButton(onClick = { selectedNode?.let { insertParent(it) } }, modifier = Modifier.size(36.dp)) {
                    MindMapAddGlyph(kind = 2, tint = palette.icon)
                }
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(palette.divider)
                )
                IconButton(onClick = { horizontal = !horizontal }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = "切换布局方向", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { themeIndex = (themeIndex + 1) % MindMapThemes.size }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Palette, contentDescription = "主题", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
            }
        } else {
            Row(
                modifier = capsuleModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                IconButton(onClick = { themeIndex = (themeIndex + 1) % MindMapThemes.size }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Palette, contentDescription = "主题", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { showExpandMenu = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.UnfoldMore, contentDescription = "展开/折叠", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = lockAction, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Lock, contentDescription = "加密", tint = palette.icon, modifier = Modifier.size(20.dp))
                }
            }
        }
    }

    // ================= 弹层与弹窗 =================

    // 展开 / 折叠菜单（对照 G31）：居中悬浮白卡。
    if (showExpandMenu) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = { showExpandMenu = false }
        ) {
            Column(
                Modifier
                    .width(220.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(palette.surface, RoundedCornerShape(16.dp))
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    "展开 / 折叠", color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 20.dp))
                val levels = listOf(
                    "全部主题" to { showExpandMenu = false; expandAll() },
                    "1 级主题" to { showExpandMenu = false; collapseLevel(1) },
                    "2 级主题" to { showExpandMenu = false; collapseLevel(2) },
                    "3 级主题" to { showExpandMenu = false; collapseLevel(3) }
                )
                levels.forEachIndexed { idx, (label, action) ->
                    Text(
                        label, color = palette.text, fontSize = 18.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { action() }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                    if (idx < levels.size - 1) {
                        Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
            }
        }
    }

    // 导出为（对照 G15）
    if (showExportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
        ) {
            MindMapSheetHeader(title = "导出为", onDismiss = { showExportSheet = false })
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "隐藏水印", fontSize = 15.sp, color = palette.text)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "导出 PDF、图片时不显示幕布 Logo 和用户名",
                        fontSize = 13.sp,
                        color = palette.hint
                    )
                }
                Switch(
                    checked = hideWatermark,
                    onCheckedChange = { prefs.setHideWatermark(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = XiaobuColors.Primary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFE5E5E5)
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            MindMapMenuRow(
                text = "PDF",
                icon = Icons.Outlined.PictureAsPdf,
                onClick = { showExportSheet = false; exportPdf() }
            )
            MindMapMenuRow(
                text = "思维导图图片",
                icon = Icons.Outlined.Image,
                onClick = { showExportSheet = false; exportImage() }
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    // 显示/功能设置（对照 G16/G17）
    if (showDisplaySheet) {
        ModalBottomSheet(
            onDismissRequest = { showDisplaySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
        ) {
            MindMapSheetHeader(title = "显示/功能设置", onDismiss = { showDisplaySheet = false })
            MindMapSettingRow(
                title = "图片显示",
                value = if (imageSize == 1) "大图" else "小图",
                onClick = { prefs.setImageSize(if (imageSize == 1) 0 else 1) }
            )
            MindMapSettingRow(
                title = "字体大小",
                value = when (fontSizePref) {
                    0 -> "小"
                    2 -> "大"
                    else -> "默认"
                },
                onClick = {
                    prefs.setFontSize(
                        when (fontSizePref) {
                            0 -> 1
                            1 -> 2
                            else -> 0
                        }
                    )
                }
            )
            MindMapSettingRow(title = "字体样式", value = "跟随系统", onClick = {})
            MindMapSettingRow(
                title = "行间距",
                value = when (lineSpacingPref) {
                    0 -> "紧凑"
                    2 -> "宽松"
                    else -> "默认"
                },
                onClick = {
                    prefs.setLineSpacing(
                        when (lineSpacingPref) {
                            0 -> 1
                            1 -> 2
                            else -> 0
                        }
                    )
                }
            )
            MindMapSettingRow(
                title = "描述显示样式",
                value = if (descStyle == 0) "第一行" else "全部",
                onClick = { prefs.setDescStyle(1 - descStyle) }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Markdown",
                    fontSize = 15.sp,
                    color = palette.text,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = markdownOn,
                    onCheckedChange = { prefs.setMarkdown(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = XiaobuColors.Primary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFE5E5E5)
                    )
                )
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 16.dp)
                    .background(palette.divider)
            )
            // 导图结构与颜色主题（原样式弹层内容，挪入此处下半部分）
            Text(
                text = "结构",
                fontSize = 14.sp,
                color = palette.textSecond,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedButton(
                    onClick = { horizontal = true },
                    modifier = Modifier.weight(1f)
                ) { Text("横向", color = if (horizontal) XiaobuColors.Primary else palette.text) }
                Spacer(Modifier.width(12.dp))
                OutlinedButton(
                    onClick = { horizontal = false },
                    modifier = Modifier.weight(1f)
                ) { Text("纵向", color = if (!horizontal) XiaobuColors.Primary else palette.text) }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "颜色主题",
                fontSize = 14.sp,
                color = palette.textSecond,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                MindMapThemes.forEachIndexed { idx, t ->
                    val selected = idx == themeIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .height(44.dp)
                            .background(t.nodeBg, RoundedCornerShape(8.dp))
                            .border(
                                2.dp,
                                if (selected) XiaobuColors.Primary else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { themeIndex = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = t.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    // 新增主题
    if (showAddNode) {
        InputDialog(
            title = "新增主题",
            placeholder = "主题内容",
            onConfirm = { text ->
                showAddNode = false
                if (text.isEmpty()) {
                    toast("内容不能为空")
                } else {
                    scope.launch {
                        val parent = addParentId ?: focusId
                        val order = (nodes.filter { it.parentId == parent }
                            .maxOfOrNull { it.order } ?: -1) + 1
                        repo.addNode(docId, parent, order, text)
                        repo.refreshDocStats(docId)
                        addParentId = null
                    }
                }
            },
            onDismiss = { showAddNode = false }
        )
    }

    // 保存为模板（对照 G20）
    if (showSaveTemplate) {
        InputDialog(
            title = "新建模板",
            initialText = docTitle,
            placeholder = "模板名称",
            onConfirm = { name ->
                showSaveTemplate = false
                if (name.isEmpty()) {
                    toast("名称不能为空")
                } else {
                    scope.launch {
                        doc?.let {
                            repo.saveAsTemplate(it, name)
                            toast("已保存为模板")
                        }
                    }
                }
            },
            onDismiss = { showSaveTemplate = false }
        )
    }

    // 加密：设置密码
    if (lockMode == 1) {
        PasswordDialog(
            title = "设置加密密码",
            isNew = true,
            onConfirm = { pw ->
                lockMode = 0
                scope.launch {
                    doc?.let {
                        repo.setDocPassword(it, pw)
                        doc = it.copy(isEncrypted = true)
                        toast("已加密")
                    }
                }
            },
            onDismiss = { lockMode = 0 }
        )
    }

    // 加密：取消加密（先验证密码）
    if (lockMode == 2) {
        PasswordDialog(
            title = "输入密码",
            errorText = lockError,
            onConfirm = { pw ->
                val d = doc
                if (d != null && repo.checkDocPassword(d, pw)) {
                    lockMode = 0
                    lockError = null
                    scope.launch {
                        repo.setDocPassword(d, null)
                        doc = d.copy(isEncrypted = false)
                        toast("已取消加密")
                    }
                } else {
                    lockError = "密码错误，请重试"
                }
            },
            onDismiss = { lockMode = 0; lockError = null }
        )
    }

    // 文档统计（对照 G18 底部）
    if (showStats) {
        val d = doc
        AlertDialog(
            onDismissRequest = { showStats = false },
            title = { Text("文档统计", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "文档统计：${d?.nodeCount ?: 0} 条主题，${d?.wordCount ?: 0} 字\n" +
                        "创建时间：${d?.let { formatDate(it.createdAt) } ?: ""}\n" +
                        "最后编辑：${d?.let { formatDate(it.updatedAt) } ?: ""}",
                    color = palette.textSecond,
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showStats = false }) {
                    Text("知道了", color = XiaobuColors.Primary)
                }
            },
            containerColor = palette.surface
        )
    }

    // 删除文档
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "删除文档",
            message = "将把「${docTitle.ifBlank { "无标题" }}」移入回收站，可在回收站中恢复。",
            confirmText = "移入回收站",
            danger = true,
            onConfirm = {
                showDeleteConfirm = false
                scope.launch {
                    doc?.let { repo.trashDoc(it) }
                    nav.back()
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    // ---- 演示模式控制条（底部悬浮深色胶囊）：上一支 / 第几支 / 下一支 / 退出 ----
    if (presentIndex >= 0) {
        androidx.activity.compose.BackHandler { presentIndex = -1 }
        val branchTitle = nodes.firstOrNull { it.id == topIds.getOrNull(presentIndex) }
            ?.text?.ifBlank { "无标题" } ?: ""
        Popup(
            alignment = Alignment.BottomCenter,
            offset = IntOffset(0, -with(density) { 100.dp.roundToPx() }),
            onDismissRequest = {}
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xE61D1D1F))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { if (presentIndex > 0) { presentIndex--; offset = Offset.Zero; scale = 1f } }) {
                    Text("上一支", color = Color.White, fontSize = 14.sp)
                }
                Text(
                    "${presentIndex + 1} / ${topIds.size}  $branchTitle",
                    color = Color.White, fontSize = 13.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 150.dp)
                )
                TextButton(onClick = { if (presentIndex < topIds.size - 1) { presentIndex++; offset = Offset.Zero; scale = 1f } }) {
                    Text("下一支", color = Color.White, fontSize = 14.sp)
                }
                IconButton(onClick = { presentIndex = -1 }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "退出演示", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// ---------- 大纲视图 ----------

/** 大纲行：圆点（点按折叠/展开）+ 文字（点按聚焦）+ 右侧折叠箭头 + 描述/图片（对照 G11/G12）。 */
@Composable
private fun MindMapOutlineRow(
    node: Node,
    depth: Int,
    hasChildren: Boolean,
    rowPadding: Dp,
    fontSize: TextUnit,
    imageSize: Int,
    descStyle: Int,
    onBulletClick: () -> Unit,
    onTextClick: () -> Unit
) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                // 缩进引导线（对照 G12/G13）：与编辑器大纲行同款。
                val lineW = 1.dp.toPx()
                val bulletY = rowPadding.toPx() + 12.dp.toPx()
                if (depth > 0) {
                    val parentX = (16 + (depth - 1) * 28 + 8).dp.toPx()
                    drawLine(palette.divider, Offset(parentX, 0f), Offset(parentX, bulletY), strokeWidth = lineW)
                }
                if (hasChildren && !node.collapsed) {
                    val selfX = (16 + depth * 28 + 8).dp.toPx()
                    drawLine(palette.divider, Offset(selfX, bulletY), Offset(selfX, size.height), strokeWidth = lineW)
                }
            }
            .padding(
                start = (16 + depth * 28).dp, end = 16.dp,
                top = rowPadding, bottom = rowPadding
            )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(16.dp),
                contentAlignment = Alignment.Center
            ) {
                NodeBullet(filled = hasChildren, collapsed = node.collapsed, color = palette.text)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (node.text.isBlank()) "无标题" else node.text,
                fontSize = fontSize,
                fontWeight = if (depth == 0) FontWeight.Bold else FontWeight.Normal,
                color = palette.text,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTextClick() }
            )
            if (hasChildren) {
                IconButton(onClick = onBulletClick, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (node.collapsed) {
                            Icons.Outlined.KeyboardArrowLeft
                        } else {
                            Icons.Outlined.KeyboardArrowDown
                        },
                        contentDescription = if (node.collapsed) "展开" else "折叠",
                        tint = palette.hint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (node.desc.isNotBlank()) {
            Text(
                text = if (descStyle == 0) node.desc.lineSequence().first() else node.desc,
                fontSize = 13.sp,
                color = palette.hint,
                modifier = Modifier.padding(start = 20.dp, top = 2.dp)
            )
        }
        if (node.imagePath != null) {
            Spacer(Modifier.height(8.dp))
            NodeImage(
                imagePath = node.imagePath!!,
                imageSize = imageSize,
                modifier = Modifier.padding(start = 20.dp)
            )
        }
    }
}

/** 节点图片缩略图（Coil 加载应用私有目录图片；大图 180dp，小图 120dp）。 */
@Composable
private fun NodeImage(imagePath: String, imageSize: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AsyncImage(
        model = privateImageFile(context, imagePath),
        contentDescription = "图片",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(if (imageSize == 1) 180.dp else 120.dp)
            .clip(RoundedCornerShape(8.dp))
    )
}

/**
 * 大纲可见列表：按 parentId 深度遍历，折叠节点剪掉子树；focusId 非空时只显示该子树；
 * query 非空时返回全部命中节点（忽略折叠与聚焦）。
 */
private fun buildOutlineList(
    nodes: List<Node>,
    focusId: String?,
    query: String?
): List<Pair<Node, Int>> {
    if (!query.isNullOrBlank()) {
        return nodes
            .filter { it.text.contains(query, ignoreCase = true) || it.desc.contains(query, ignoreCase = true) }
            .map { it to nodeDepth(nodes, it) }
    }
    val byParent = nodes.groupBy { it.parentId }
    val out = mutableListOf<Pair<Node, Int>>()
    fun walk(parentId: String?, depth: Int) {
        val children = (byParent[parentId] ?: emptyList()).sortedBy { it.order }
        for (child in children) {
            out.add(child to depth)
            if (!child.collapsed) walk(child.id, depth + 1)
        }
    }
    if (focusId != null && nodes.any { it.id == focusId }) {
        walk(focusId, 0)
    } else {
        walk(null, 0)
    }
    return out
}

/** 节点在树中的层级（顶级=0），防止异常 parentId 造成死循环。 */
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

// ---------- 弹层共用小组件 ----------

/** 底部弹层标题行：标题 + 右侧 ×。 */
@Composable
private fun MindMapSheetHeader(title: String, onDismiss: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss) {
            CloseGlyph(tint = palette.hint, glyphSize = 24.dp)
        }
    }
}

/** 弹层里的菜单行：图标（可选）+ 文字整行可点。 */
@Composable
private fun MindMapMenuRow(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.icon,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
        }
        Text(text = text, fontSize = 15.sp, color = palette.text)
    }
}

/** 显示/功能设置行：标题 + 当前值 + ›，点按切换到下一档。 */
@Composable
private fun MindMapSettingRow(title: String, value: String, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        Text(text = value, fontSize = 14.sp, color = palette.hint)
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.hint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** 画布选中态工具条的三个新增字形（对照 G11）：
 * 0=加子级 ⊕—•，1=加同级 ⌐⊕，2=插入上级 •—⊕。 */
@Composable
private fun MindMapAddGlyph(kind: Int, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        val stroke = 1.8.dp.toPx()
        when (kind) {
            0 -> {
                // ⊕—•
                drawCircle(tint, radius = 5.5.dp.toPx(), center = Offset(7.dp.toPx(), 12.dp.toPx()), style = Stroke(width = stroke))
                drawLine(tint, Offset(4.dp.toPx(), 12.dp.toPx()), Offset(10.dp.toPx(), 12.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(7.dp.toPx(), 9.dp.toPx()), Offset(7.dp.toPx(), 15.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(12.5.dp.toPx(), 12.dp.toPx()), Offset(16.dp.toPx(), 12.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(19.dp.toPx(), 12.dp.toPx()))
            }
            1 -> {
                // ⌐⊕
                drawLine(tint, Offset(5.dp.toPx(), 7.dp.toPx()), Offset(5.dp.toPx(), 16.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(5.dp.toPx(), 7.dp.toPx()), Offset(13.dp.toPx(), 7.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(tint, radius = 5.dp.toPx(), center = Offset(17.dp.toPx(), 17.dp.toPx()), style = Stroke(width = stroke))
                drawLine(tint, Offset(14.5.dp.toPx(), 17.dp.toPx()), Offset(19.5.dp.toPx(), 17.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(17.dp.toPx(), 14.5.dp.toPx()), Offset(17.dp.toPx(), 19.5.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            else -> {
                // •—⊕
                drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(5.dp.toPx(), 12.dp.toPx()))
                drawLine(tint, Offset(7.5.dp.toPx(), 12.dp.toPx()), Offset(11.dp.toPx(), 12.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(tint, radius = 5.5.dp.toPx(), center = Offset(16.5.dp.toPx(), 12.dp.toPx()), style = Stroke(width = stroke))
                drawLine(tint, Offset(13.5.dp.toPx(), 12.dp.toPx()), Offset(19.5.dp.toPx(), 12.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(16.5.dp.toPx(), 9.dp.toPx()), Offset(16.5.dp.toPx(), 15.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}
