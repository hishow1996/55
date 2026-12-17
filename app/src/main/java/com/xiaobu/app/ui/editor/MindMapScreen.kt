package com.xiaobu.app.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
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
import com.xiaobu.app.ui.MenuGlyph
import com.xiaobu.app.ui.OutlineGlyph
import com.xiaobu.app.ui.ExpandCollapseGlyph
import com.xiaobu.app.ui.LockClosedGlyph
import com.xiaobu.app.ui.LockOpenGlyph
import com.xiaobu.app.ui.home.softCapsuleShadow
import com.xiaobu.app.ui.CloseGlyph
import com.xiaobu.app.ui.home.ConfirmDialog
import com.xiaobu.app.ui.home.InputDialog
import com.xiaobu.app.ui.home.OfficialMoreMenuPopup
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
fun MindMapScreen(
    nav: NavActions,
    docId: String,
    // 官方：进入的主题（drilledNodeId）在大纲和导图里是同一个，由 DocHost 共用。
    drillState: androidx.compose.runtime.MutableState<String?> =
        androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
) {
    val repo = App.repo
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 官方：导图页点 ≡ 也是在左侧滑出“文档树”面板（与编辑器同一个面板）。
    val drawerState = rememberDrawerState(DrawerValue.Closed)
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
    var horizontal by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var themeIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }
    var scale by androidx.compose.runtime.saveable.rememberSaveable { mutableFloatStateOf(1f) }
    var offset by androidx.compose.runtime.saveable.rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.listSaver<Offset, Float>(
            save = { listOf(it.x, it.y) }, restore = { Offset(it[0], it[1]) }
        )
    ) { mutableStateOf(Offset.Zero) }
    val theme = MindMapThemes[themeIndex]
    // ---- 演示模式：presentIndex >= 0 时只画“第 presentIndex 个一级分支”及其子孙 ----
    var presentIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(-1) }
    // 进入某个主题后，导图只画这个主题的子树，它自己当中心主题（官方图二：面包屑 首页 / 你好 / 真好）。
    var focusId by drillState
    // 键盘是否弹出（adjustResize 下监听窗口可见区域，和编辑器同一做法）：键盘上方才显示官方工具栏。
    val imeView = androidx.compose.ui.platform.LocalView.current
    var imeVisible by remember { mutableStateOf(false) }
    DisposableEffect(imeView) {
        val rect = android.graphics.Rect()
        val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
            imeView.getWindowVisibleDisplayFrame(rect)
            val h = imeView.rootView.height
            imeVisible = h - rect.bottom > h * 0.15f
        }
        imeView.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose { imeView.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    val drillNode = remember(nodes, focusId) { focusId?.let { fid -> nodes.firstOrNull { it.id == fid } } }
    LaunchedEffect(nodes, focusId) {
        // 进入的主题被删掉了：回到首页
        if (focusId != null && nodes.isNotEmpty() && drillNode == null) focusId = null
    }
    // 画布用的节点：进入主题时只留子孙，并把它的直接子主题当作一级主题（parentId 置空）。
    // 注意：这些是“视图副本”，写库一律按 id 回到 nodes 里取原节点。
    val scopedNodes = remember(nodes, drillNode) {
        val dn = drillNode
        if (dn == null) nodes
        else {
            val keep = descendantsOf(nodes, dn.id).map { it.id }.toSet()
            nodes.filter { it.id in keep }.map { if (it.parentId == dn.id) it.copy(parentId = null) else it }
        }
    }
    val topIds = remember(scopedNodes) { childrenOf(scopedNodes, null).map { it.id } }
    val shownNodes = remember(scopedNodes, presentIndex) {
        val i = presentIndex
        if (i < 0 || i >= topIds.size) scopedNodes
        else {
            val keep = (listOf(topIds[i]) + descendantsOf(scopedNodes, topIds[i]).map { it.id }).toSet()
            scopedNodes.filter { it.id in keep }
        }
    }
    // 官方导图样式（结构 / 配色）与概要、连接线，按文档保存
    var mindStyle by remember(docId) { mutableStateOf(MindStyle.load(context, docId)) }
    var extras by remember(docId) { mutableStateOf(MindExtras.load(context, docId)) }
    // 与编辑器共用的锁：锁上=阅读模式，打开=编辑模式
    var readOnly by remember(docId) { DocReadOnly.state(docId) }
    var showStylePanel by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var linkFrom by remember { mutableStateOf<String?>(null) }
    var moreNodeId by remember { mutableStateOf<String?>(null) }
    // 键盘栏左排（字体 / 描述 / 图片 / 待办 / 表格 / 标签 / 链接 / 图标）用到的状态
    var showFontBar by remember { mutableStateOf(false) }
    var showHlBar by remember { mutableStateOf(false) }
    var showColorBar by remember { mutableStateOf(false) }
    var showSizeBar by remember { mutableStateOf(false) }
    // 描述 / 表格在主题里直接改（官方行为）
    var descEditId by remember { mutableStateOf<String?>(null) }
    var tableEditId by remember { mutableStateOf<String?>(null) }
    var tableVersion by remember { mutableStateOf(0) }
    var tableOp by remember { mutableStateOf<Triple<String, Boolean, Int>?>(null) }
    var linkNodeId by remember { mutableStateOf<String?>(null) }
    var tagNodeId by remember { mutableStateOf<String?>(null) }
    var iconNodeId by remember { mutableStateOf<String?>(null) }
    var pendingImageNodeId by remember { mutableStateOf<String?>(null) }
    var showImagePicker by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // id, 是否连同下级
    var rootH by remember { mutableStateOf(0) }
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

    var searchActive by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var showExpandMenu by remember { mutableStateOf(false) }
    var selectedNodeId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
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

    fun saveExtras(e: MindExtras) {
        extras = e
        MindExtras.save(context, docId, e)
    }

    fun setStyle(st: MindStyle) {
        mindStyle = st
        MindStyle.save(context, docId, st)
    }

    /** 新建一个空主题并进入行内编辑。pid=null 表示挂在中心主题下。 */
    fun addChildNode(parentKey: String) {
        scope.launch {
            // 进入了某个主题时，它就是画布的中心主题：新子主题挂在它下面。
            val pid = if (parentKey == MIND_ROOT_ID) focusId else parentKey
            val order = (nodes.filter { it.parentId == pid }.maxOfOrNull { it.order } ?: -1) + 1
            val parent = nodes.firstOrNull { it.id == pid }
            if (parent != null && parent.collapsed) repo.updateNode(parent.copy(collapsed = false))
            val created = repo.addNode(docId, pid, order, "")
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            editingId = created.id
        }
    }

    /** 在节点后新建同级主题（工具条「后插同级主题」）。 */
    fun addSiblingAfter(node: Node) {
        scope.launch {
            val siblings = childrenOf(nodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
            siblings.drop(idx + 1).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            val created = repo.addNode(docId, node.parentId, idx + 1, "")
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            editingId = created.id
        }
    }

    /** 在节点前新建同级主题（工具条「前插同级主题」）。 */
    fun addSiblingBefore(node: Node) {
        scope.launch {
            val siblings = childrenOf(nodes, node.parentId)
            val idx = siblings.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
            siblings.drop(idx).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
            val created = repo.addNode(docId, node.parentId, idx, "")
            repo.refreshDocStats(docId)
            selectedNodeId = created.id
            editingId = created.id
        }
    }

    /** 改一个主题的字段：每次从库里取最新的再改，避免拿到旧快照把刚改的样式 / 文字盖回去。 */
    fun editNode(id: String, change: (Node) -> Node) {
        scope.launch {
            repo.nodesOfNow(docId).firstOrNull { it.id == id }?.let { repo.updateNode(change(it)) }
        }
    }

    /** 行内编辑提交：中心主题改文档标题，概要改概要文字，其余改主题文字。 */
    fun commitText(id: String, text: String) {
        scope.launch {
            when {
                id == MIND_ROOT_ID && focusId != null -> drillNode?.let {
                    repo.updateNode(it.copy(text = text))
                    repo.refreshDocStats(docId)
                }
                id == MIND_ROOT_ID -> doc?.let { d ->
                    val nd = d.copy(title = text)
                    repo.updateDoc(nd)
                    doc = nd
                    docTitle = text
                }
                id.startsWith("s:") -> saveExtras(
                    extras.copy(summaries = extras.summaries.map {
                        if ("s:" + it.id == id) it.copy(text = text) else it
                    })
                )
                else -> repo.nodesOfNow(docId).firstOrNull { it.id == id }?.let {
                    repo.updateNode(it.copy(text = text))
                    repo.refreshDocStats(docId)
                }
            }
        }
    }

    fun addSummary(nodeId: String) {
        val exist = extras.summaries.firstOrNull { it.nodeId == nodeId }
        if (exist != null) {
            selectedNodeId = "s:" + exist.id
            editingId = "s:" + exist.id
            return
        }
        val sid = java.util.UUID.randomUUID().toString().take(8)
        saveExtras(extras.copy(summaries = extras.summaries + MSummary(sid, nodeId, "")))
        selectedNodeId = "s:$sid"
        editingId = "s:$sid"
    }

    fun deleteExtra(key: String) {
        if (key.startsWith("s:")) {
            saveExtras(extras.copy(summaries = extras.summaries.filter { "s:" + it.id != key }))
        } else if (key.startsWith("l:")) {
            saveExtras(extras.copy(links = extras.links.filter { "l:" + it.id != key }))
        }
        selectedNodeId = null
    }

    fun outlineText(n: Node, depth: Int, sb: StringBuilder) {
        sb.append("  ".repeat(depth)).append("- ").append(n.text).append("\n")
        childrenOf(nodes, n.id).forEach { outlineText(it, depth + 1, sb) }
    }

    /** 删除主题：withChildren=false 时下级主题上移到被删主题的位置。 */
    fun deleteNodeAction(id: String, withChildren: Boolean) {
        scope.launch {
            val node = nodes.firstOrNull { it.id == id } ?: return@launch
            if (!withChildren) {
                val kids = childrenOf(nodes, node.id)
                val sibs = childrenOf(nodes, node.parentId)
                val merged = sibs.takeWhile { it.id != node.id } + kids +
                    sibs.dropWhile { it.id != node.id }.drop(1)
                merged.forEachIndexed { i, n -> repo.updateNode(n.copy(parentId = node.parentId, order = i)) }
            }
            repo.deleteNode(node)
            repo.refreshDocStats(docId)
            if (selectedNodeId == id) selectedNodeId = null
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
                    MindExport.exportImage(
                        context, docTitle, nodes, mindStyle, extras, hideWatermark
                    )
                }
                shareFile(context, file, "image/png", "分享思维导图")
            } catch (e: Exception) {
                toast("导出失败：${e.message ?: "未知错误"}")
            }
        }
    }

    LaunchedEffect(readOnly) {
        if (readOnly) {
            selectedNodeId = null
            editingId = null
            linkFrom = null
        }
    }

    // 进入编辑模式（开锁 / 带着开着的锁从编辑器切过来）：直接选中一个主题，出现 5 键工具条（官方图十二）。
    // 优先编辑器里最后点选的主题，没有就选第一个一级主题；空文档保持 3 键胶囊。
    LaunchedEffect(readOnly, nodes.isNotEmpty()) {
        if (!readOnly && selectedNodeId == null && editingId == null && nodes.isNotEmpty()) {
            val pref = DocFocus.last[docId]
            val start: Node? = nodes.firstOrNull { it.id == pref } ?: childrenOf(nodes, null).firstOrNull()
            if (start != null) {
                // 目标藏在折叠的上级里时，选中最外层那个折叠的上级（导图上看得见的那个）
                var res: Node = start
                var p: Node? = nodes.firstOrNull { it.id == start.parentId }
                while (p != null) {
                    if (p.collapsed) res = p
                    val q: Node = p
                    p = nodes.firstOrNull { it.id == q.parentId }
                }
                selectedNodeId = res.id
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Transparent,
        drawerContent = {
            TreeDrawer(
                currentDocId = docId,
                onOpenDoc = { id ->
                    scope.launch { drawerState.close() }
                    if (id != docId) nav.openEditor(id)
                },
                onClose = { scope.launch { drawerState.close() } },
                onHome = { scope.launch { drawerState.close() }; nav.home() },
                onTrash = { scope.launch { drawerState.close() }; nav.openTrash() }
            )
        }
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .onSizeChanged { rootH = it.height }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ---- 顶栏：与编辑器同一个顶栏（官方是同一个页面里换视图，顶栏不变） ----
            val barInk = if (palette.isDark) palette.icon else Color(0xFF1C1C1E)
            EditorTopBar(
                title = {
                    if (focusId != null) {
                        // 进入主题后：← + 面包屑（官方图二）：首页（下划线）/ 祖先 / 当前。
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "首页", color = palette.text, fontSize = 16.sp,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable { focusId = null }
                            )
                            focusChain.forEach { node ->
                                Text(" / ", color = palette.hint, fontSize = 16.sp)
                                Text(
                                    text = if (node.text.isBlank()) "无标题" else node.text,
                                    fontSize = 16.sp,
                                    color = if (node.id == focusId) palette.text else palette.textSecond,
                                    fontWeight = if (node.id == focusId) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    modifier = Modifier.clickable { focusId = node.id }
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (focusId != null) {
                        BarButton(39.dp, "返回", { focusId = null }) {
                            ArrowBackGlyph(tint = barInk, glyphSize = 22.dp)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BarButton(39.dp, "目录", { scope.launch { drawerState.open() } }) {
                                MenuGlyph(tint = barInk, glyphSize = 22.dp)
                            }
                            BarButton(39.dp, "返回", { nav.back() }) {
                                ArrowBackGlyph(tint = barInk, glyphSize = 22.dp)
                            }
                        }
                    }
                },
                actions = {
                    // 右二切换：导图里是“大纲”图标（点了原地回大纲）。
                    BarButton(36.dp, if (effectiveView == 0) "切换到导图" else "切换到大纲", {
                        if (effectiveView == 1) nav.backToEditor(docId) else setView(1)
                    }) {
                        if (effectiveView == 1) OutlineGlyph(tint = barInk, glyphSize = 24.dp)
                        else Icon(Icons.Outlined.AccountTree, contentDescription = null, tint = barInk)
                    }
                    Box {
                        BarButton(36.dp, "更多", { showMoreMenu = true }) {
                            com.xiaobu.app.ui.home.DotsGlyph(color = barInk, radius = 1.65.dp, spacing = 7.35.dp)
                        }
                    // 官方 ⋯ 菜单：顶行 撤销 / 回退 / 历史版本，分享 / 导出 / 上传，目录 / 设置 / 桌面，删除，统计。
                    // 导图页没有撤销栈，所以撤销 / 回退常灰；“保存为模板”“演示模式”“文档统计”不在官方这张菜单里，已移出。
                    if (showMoreMenu) {
                        val d = doc
                        OfficialMoreMenuPopup(
                            undoEnabled = false,
                            redoEnabled = false,
                            statsLines = listOf(
                                "文档统计：${d?.nodeCount ?: 0} 条主题，${d?.wordCount ?: 0} 字",
                                "创建时间：${d?.let { formatDate(it.createdAt) } ?: ""}",
                                "最后编辑：${d?.let { formatDate(it.updatedAt) } ?: ""}"
                            ),
                            onDismiss = { showMoreMenu = false },
                            onUndo = {},
                            onRedo = {},
                            onHistory = { showMoreMenu = false; nav.openHistory(docId) },
                            // 本地版“分享与协作”= 导出文件后用系统分享发送，和导出共用“导出为”面板。
                            onShare = { showMoreMenu = false; showExportSheet = true },
                            onExport = { showMoreMenu = false; showExportSheet = true },
                            onUpload = { showMoreMenu = false; toast("请回到大纲页面，选中主题后再添加文件") },
                            onToc = { showMoreMenu = false; scope.launch { drawerState.open() } },
                            onSettings = { showMoreMenu = false; showDisplaySheet = true },
                            onDesktop = { showMoreMenu = false; addToDesktop() },
                            onDelete = { showMoreMenu = false; showDeleteConfirm = true }
                        )
                    }
                    }
                }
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
                // ---- 画布视图：官方「结构 / 配色」样式引擎（图二、图十一、图十二） ----
                val reservePx = if (showStylePanel) {
                    (rootH * 0.62f - 60f * density.density).coerceAtLeast(0f)
                } else 0f
                MindCanvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    docTitle = drillNode?.text ?: docTitle,
                    nodes = shownNodes,
                    style = mindStyle,
                    extras = extras,
                    readOnly = readOnly,
                    selected = selectedNodeId,
                    linkPending = linkFrom != null,
                    editingId = editingId,
                    reservePx = reservePx,
                    fitKey = listOf(
                        mindStyle.struct, mindStyle.shape, mindStyle.line, showStylePanel,
                        nodes.isNotEmpty(), docTitle.isNotBlank(), presentIndex, focusId
                    ),
                    onSelect = { selectedNodeId = it },
                    onEdit = { editingId = it },
                    onToggleCollapse = { n ->
                        // 画布里的节点是视图副本（进入主题时 parentId 被置空），按 id 取原节点再写库
                        val orig = nodes.firstOrNull { it.id == n.id } ?: return@MindCanvas
                        scope.launch { repo.updateNode(orig.copy(collapsed = !orig.collapsed)) }
                    },
                    drilled = drillNode != null,
                    onDrill = { id -> focusId = id; selectedNodeId = null; editingId = null; presentIndex = -1 },
                    onToggleTodo = { n -> editNode(n.id) { it.copy(todoDone = !it.todoDone) } },
                    descEditId = descEditId,
                    tableEditId = tableEditId,
                    tableVersion = tableVersion,
                    onDescEdit = { id ->
                        descEditId = id
                        if (id != null) { tableEditId = null; editingId = null; selectedNodeId = id }
                    },
                    onTableEdit = { id ->
                        tableEditId = id
                        if (id != null) { descEditId = null; editingId = null; selectedNodeId = id }
                    },
                    onDescCommit = { id, t -> editNode(id) { it.copy(desc = t.trim().ifBlank { null }) } },
                    onTableChange = { id, data -> editNode(id) { it.copy(tableJson = tableToJson(data)) } },
                    onTableOp = { id, isRow, idx -> tableOp = Triple(id, isRow, idx) },
                    onAddChild = { addChildNode(it) },
                    onCommit = { id, text -> commitText(id, text) },
                    onMore = { moreNodeId = it },
                    onLinkTarget = { to ->
                        val from = linkFrom
                        linkFrom = null
                        if (from != null && from != to) {
                            val lid = java.util.UUID.randomUUID().toString().take(8)
                            saveExtras(extras.copy(links = extras.links + MLink(lid, from, to)))
                            selectedNodeId = "l:$lid"
                        }
                    },
                    onBlankTap = { if (showStylePanel) showStylePanel = false }
                )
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
            // 官方：点胶囊范围内的空白处不会穿透到后面的画布 / 大纲。
            .pointerInput(Unit) { detectTapGestures { } }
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
        } else if (showStylePanel) {
            BackHandler { showStylePanel = false }
            MindStylePanel(
                modifier = Modifier.align(Alignment.BottomCenter),
                style = mindStyle,
                onStyle = { setStyle(it) }
            )
        } else if (editingId == null) {
            val sel = selectedNodeId
            val pillMod = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .softCapsuleShadow(!palette.isDark, 24.dp)
                .background(palette.surface, RoundedCornerShape(24.dp))
                .pointerInput(Unit) { detectTapGestures { } }
            if (!readOnly && linkFrom != null) {
                // 添加连接线：等待点选目标主题
                Row(
                    modifier = pillMod.padding(horizontal = 18.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("点击要连接的主题", color = palette.text, fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp))
                    IconButton(onClick = { linkFrom = null }, modifier = Modifier.size(48.dp)) {
                        CloseGlyph(tint = palette.icon, glyphSize = 24.dp)
                    }
                }
            } else if (!readOnly && sel != null && (sel.startsWith("l:") || sel.startsWith("s:"))) {
                // 选中连接线 / 概要：只有删除
                Row(
                    modifier = pillMod.padding(horizontal = 18.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { deleteExtra(sel) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = palette.icon, modifier = Modifier.size(24.dp))
                    }
                }
            } else if (!readOnly && sel != null) {
                // 官方图一 / 图二：选中主题的工具条 [前插][后插][子主题] | [连接线][概要]。
                // 官方是“不能执行的键直接不显示”（MinderToolbarState.groups 按可执行性过滤），不是灰显：
                // 中心主题 / 进入主题后的当前主题没有同级，所以只剩 [子主题] | [连接线][概要]（图二）。
                val isRoot = sel == MIND_ROOT_ID
                val selNode = nodes.firstOrNull { it.id == sel }
                Row(
                    modifier = pillMod.padding(horizontal = 16.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isRoot) {
                        IconButton(
                            onClick = { selNode?.let { addSiblingBefore(it) } },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(painterResource(R.drawable.mm_tb_before), "前插同级主题", tint = palette.icon, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(11.dp))
                        IconButton(
                            onClick = { selNode?.let { addSiblingAfter(it) } },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(painterResource(R.drawable.mm_tb_after), "后插同级主题", tint = palette.icon, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(11.dp))
                    }
                    IconButton(onClick = { addChildNode(sel) }, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.mm_tb_child), "添加子主题", tint = palette.icon, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Box(Modifier.width(1.dp).height(24.dp).background(palette.divider))
                    Spacer(Modifier.width(9.dp))
                    IconButton(
                        onClick = { linkFrom = sel; toast("请点击要连接的主题") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(painterResource(R.drawable.mm_tb_connection), "添加连接线", tint = palette.icon, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(
                        onClick = { addSummary(sel) },
                        enabled = !isRoot, modifier = Modifier.size(48.dp)
                    ) {
                        Icon(painterResource(R.drawable.mm_tb_summary), "添加概要", tint = palette.icon.copy(alpha = if (isRoot) 0.3f else 1f), modifier = Modifier.size(24.dp))
                    }
                }
            } else {
                // 图二 / 图十一：3 键胶囊 [导图样式][展开/折叠][锁]
                Row(
                    modifier = pillMod.padding(horizontal = 18.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = { selectedNodeId = null; showStylePanel = true }, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.mm_tb_style), "思维导图样式", tint = palette.icon, modifier = Modifier.size(36.dp))
                    }
                    IconButton(onClick = { showExpandMenu = true }, modifier = Modifier.size(48.dp)) {
                        ExpandCollapseGlyph(tint = palette.icon, glyphSize = 19.dp)
                    }
                    IconButton(
                        onClick = {
                            readOnly = !readOnly
                            toast(if (readOnly) "进入阅读模式" else "可编辑")
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (readOnly) LockClosedGlyph(tint = palette.icon, glyphSize = 23.dp)
                        else LockOpenGlyph(tint = palette.icon, glyphSize = 23.dp)
                    }
                }
            }
        } else if (imeVisible && ((editingId != null && !editingId!!.startsWith("s:")) || descEditId != null || tableEditId != null)) {
            // 编辑主题时键盘上方的官方工具栏（图三）。点这些键先提交正在编辑的文字（输入框销毁时提交）。
            val eid = editingId ?: descEditId ?: tableEditId!!
            val isRootEdit = eid == MIND_ROOT_ID
            val eNode = if (isRootEdit) null else nodes.firstOrNull { it.id == eid }
            /** 点左排键：除“字体”外都先收起键盘（提交正在编辑的文字），再做事。 */
            fun leftKey(key: String) {
                if (key == "font") {
                    if (eNode == null) { toast("中心主题不能设置字体样式"); return }
                    showFontBar = !showFontBar
                    showHlBar = false; showColorBar = false; showSizeBar = false
                    return
                }
                if (eNode == null) { toast("中心主题不支持该功能"); return }
                showFontBar = false
                editingId = null
                descEditId = null
                tableEditId = null
                selectedNodeId = eid
                when (key) {
                    "todo" -> editNode(eid) { it.copy(isTodo = !it.isTodo, todoDone = false) }
                    "desc" -> descEditId = eid
                    "image" -> { pendingImageNodeId = eid; showImagePicker = true }
                    "table" -> {
                        if (eNode.tableJson.isNullOrBlank()) {
                            editNode(eid) { it.copy(tableJson = tableToJson(TableData(List(3) { List(3) { "" } }))) }
                        }
                        tableEditId = eid
                    }
                    "tag" -> tagNodeId = eid
                    "link" -> linkNodeId = eid
                    "icon" -> iconNodeId = eid
                }
            }
            Box(Modifier.align(Alignment.BottomCenter).background(if (palette.isDark) Color(0xFF26282A) else Color(0xFFF5F5F5))) {
                Column {
                    if (showFontBar && eNode != null) {
                        // 官方字体样式栏（同大纲）：粗体 / 斜体 / 下划线 / 删除线 / 荧光笔 / 文字颜色 / 标题字号
                        val order = remember { listOf("b", "i", "u", "strike", "highlight", "textcolor", "heading") }
                        Box(Modifier.fillMaxWidth()) {
                            FontBarRow(
                                order = order,
                                hidden = emptyList(),
                                bold = eNode.bold, italic = eNode.italic,
                                underline = eNode.underline, strike = eNode.strike,
                                highlight = eNode.highlight, hlColor = eNode.hlColor,
                                textColor = eNode.textColor, sizeLevel = eNode.sizeLevel,
                                onBold = { editNode(eid) { it.copy(bold = !it.bold) } },
                                onItalic = { editNode(eid) { it.copy(italic = !it.italic) } },
                                onUnderline = { editNode(eid) { it.copy(underline = !it.underline) } },
                                onStrike = { editNode(eid) { it.copy(strike = !it.strike) } },
                                onHighlight = {
                                    val on = eNode.highlight
                                    editNode(eid) { it.copy(highlight = !on) }
                                    showHlBar = !on; showColorBar = false; showSizeBar = false
                                },
                                onHighlightLong = { showHlBar = !showHlBar; showColorBar = false; showSizeBar = false },
                                onColor = {
                                    val on = eNode.textColor != 0
                                    editNode(eid) { it.copy(textColor = if (on) 0 else 0xFFDC2D1E.toInt()) }
                                    showColorBar = !on; showHlBar = false; showSizeBar = false
                                },
                                onColorLong = { showColorBar = !showColorBar; showHlBar = false; showSizeBar = false },
                                onSize = { showSizeBar = !showSizeBar; showHlBar = false; showColorBar = false },
                                highlightOpen = showHlBar, colorOpen = showColorBar, sizeOpen = showSizeBar
                            )
                            if (showHlBar || showColorBar || showSizeBar) {
                                FloatingAbove {
                                    Column {
                                        if (showHlBar) {
                                            HighlightPopupRow(order.indexOf("highlight"), eNode.highlight, eNode.hlColor) { idx ->
                                                editNode(eid) {
                                                    it.copy(
                                                        hlColor = idx.coerceAtMost(HighlightStyles.size - 2),
                                                        highlight = idx != HighlightStyles.size - 1
                                                    )
                                                }
                                            }
                                        }
                                        if (showColorBar) {
                                            ColorPopupRow(order.indexOf("textcolor"), eNode.textColor) { argb ->
                                                editNode(eid) { it.copy(textColor = argb) }
                                            }
                                        }
                                        if (showSizeBar) {
                                            SizePopupRow(order.indexOf("heading"), eNode.sizeLevel) { lvl ->
                                                editNode(eid) { it.copy(sizeLevel = lvl) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    MindKeyboardBar(
                        isRoot = isRootEdit,
                        onKey = { leftKey(it) },
                        onConnection = { editingId = null; descEditId = null; tableEditId = null; linkFrom = eid; toast("请点击要连接的主题") },
                        onSummary = { if (!isRootEdit) { editingId = null; descEditId = null; tableEditId = null; addSummary(eid) } },
                        onSiblingAfter = { if (!isRootEdit) { descEditId = null; tableEditId = null; nodes.firstOrNull { it.id == eid }?.let { addSiblingAfter(it) } } },
                        onChild = { descEditId = null; tableEditId = null; addChildNode(eid) }
                    )
                }
            }
        }
    }
    }

    // 编辑结束就收起字体栏
    LaunchedEffect(editingId, descEditId, tableEditId) {
        if (editingId != null) { descEditId = null; tableEditId = null }
        if (editingId == null && descEditId == null && tableEditId == null) {
            showFontBar = false; showHlBar = false; showColorBar = false; showSizeBar = false
        }
    }

    // ---- 键盘栏左排弹出的面板 / 对话框 ----
    linkNodeId?.let { id ->
        val n = nodes.firstOrNull { it.id == id }
        if (n == null) linkNodeId = null else LinkInputDialog(
            initial = n.linkUrl ?: "",
            onDismiss = { linkNodeId = null },
            onConfirm = { url -> editNode(id) { it.copy(linkUrl = url.ifBlank { null }) }; linkNodeId = null }
        )
    }
    tagNodeId?.let { id ->
        val n = nodes.firstOrNull { it.id == id }
        if (n == null) tagNodeId = null else TagPickerSheet(
            current = n.tag,
            onDismiss = { tagNodeId = null },
            onPick = { t -> editNode(id) { it.copy(tag = t) }; tagNodeId = null }
        )
    }
    iconNodeId?.let { id ->
        val n = nodes.firstOrNull { it.id == id }
        if (n == null) iconNodeId = null else EmojiIconSheet(
            current = n.icon,
            onDismiss = { iconNodeId = null },
            onPick = { e -> editNode(id) { it.copy(icon = e) }; iconNodeId = null },
            onClear = { editNode(id) { it.copy(icon = null) }; iconNodeId = null }
        )
    }
    tableOp?.let { req ->
        val target = nodes.firstOrNull { it.id == req.first }
        if (target == null) tableOp = null else {
            val base = parseTable(target.tableJson)
            fun apply(next: TableData?) {
                editNode(target.id) { it.copy(tableJson = next?.let { n -> tableToJson(n) }) }
                tableOp = null
                if (next == null) tableEditId = null
                tableVersion++
            }
            TableOpSheet(
                isRow = req.second,
                onDismiss = { tableOp = null },
                onAddBefore = { apply(if (req.second) base.addRowAt(req.third) else base.addColAt(req.third)) },
                onAddAfter = { apply(if (req.second) base.addRowAt(req.third + 1) else base.addColAt(req.third + 1)) },
                onDeleteTable = { apply(null) },
                onDelete = {
                    val next = if (req.second) base.deleteRowAt(req.third) else base.deleteColAt(req.third)
                    apply(if (next === base) null else next)
                }
            )
        }
    }
    if (showImagePicker) {
        ImagePickerFlow(
            onDismiss = { showImagePicker = false; pendingImageNodeId = null },
            onDone = { paths ->
                showImagePicker = false
                val nid = pendingImageNodeId
                pendingImageNodeId = null
                if (nid != null && paths.isNotEmpty()) {
                    scope.launch {
                        val all = repo.nodesOfNow(docId)
                        val n = all.firstOrNull { it.id == nid }
                        if (n != null) {
                            repo.updateNode(n.copy(imagePath = paths.first()))
                            // 多选的图：其余依次在它后面建同级主题，各挂一张（同大纲）。
                            var index = childrenOf(all, n.parentId).indexOfFirst { it.id == n.id } + 1
                            for (extra in paths.drop(1)) {
                                val created = repo.addNode(docId, n.parentId, index, "")
                                repo.updateNode(created.copy(imagePath = extra))
                                index++
                            }
                            repo.refreshDocStats(docId)
                        }
                    }
                }
            }
        )
    }

    // 更多操作（气泡里的 ⋯ / 长按主题）：官方底部面板（图四）+ 官方删除确认框
    val moreId = moreNodeId
    if (moreId != null) {
        val isRootMore = moreId == MIND_ROOT_ID
        val mNode = if (isRootMore) null else nodes.firstOrNull { it.id == moreId }
        if (!isRootMore && mNode == null) {
            moreNodeId = null
        } else {
            fun copyText() {
                val sb = StringBuilder()
                if (mNode != null) outlineText(mNode, 0, sb)
                else childrenOf(nodes, focusId).forEach { outlineText(it, 0, sb) }
                val cm = context.getSystemService(ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("xiaobu", sb.toString().trimEnd()))
            }
            MindMoreSheet(
                canEdit = !readOnly && mNode != null,
                onDismiss = { moreNodeId = null },
                onCopy = { moreNodeId = null; copyText(); toast("已复制") },
                onCut = {
                    moreNodeId = null
                    copyText()
                    mNode?.let { deleteNodeAction(it.id, true) }
                    toast("已剪切")
                },
                onDuplicate = {
                    moreNodeId = null
                    val m = mNode ?: return@MindMoreSheet
                    scope.launch {
                        childrenOf(nodes, m.parentId).filter { it.order > m.order }
                            .forEach { repo.updateNode(it.copy(order = it.order + 1)) }
                        val copy = repo.duplicateNode(docId, m, m.parentId, m.order + 1)
                        repo.refreshDocStats(docId)
                        selectedNodeId = copy.id
                    }
                },
                onDeleteSingle = { moreNodeId = null; mNode?.let { pendingDelete = it.id to false } },
                onDeleteTree = { moreNodeId = null; mNode?.let { pendingDelete = it.id to true } }
            )
        }
    }
    val pd = pendingDelete
    if (pd != null) {
        MindDeleteConfirmDialog(
            tree = pd.second,
            onConfirm = { pendingDelete = null; deleteNodeAction(pd.first, pd.second) },
            onDismiss = { pendingDelete = null }
        )
    }

    // ================= 弹层与弹窗 =================

    // 展开 / 折叠菜单（对照 G31）：居中悬浮白卡。
    if (showExpandMenu) {
        // 官方：胶囊正上方一张 80dp 宽的浅灰小卡，标题 12sp 灰字，四项 14sp 居中，项间短分隔线
        val menuBg = if (palette.isDark) palette.surface else OfficialColors.PopupBg
        val menuLine = if (palette.isDark) Color(0xFF3E3D3C) else Color(0xFFD9DADC)
        val menuInk = if (palette.isDark) palette.text else OfficialColors.Text
        Popup(
            alignment = Alignment.BottomCenter,
            offset = IntOffset(0, with(density) { -63.dp.roundToPx() }),
            onDismissRequest = { showExpandMenu = false }
        ) {
            Column(
                Modifier
                    .width(80.dp)
                    .background(menuBg, RoundedCornerShape(6.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.fillMaxWidth().height(47.dp), contentAlignment = Alignment.Center) {
                    Text("展开 / 折叠", color = OfficialColors.Hint3, fontSize = 12.sp, maxLines = 1)
                }
                val levels = listOf(
                    "全部主题" to { showExpandMenu = false; expandAll() },
                    "1 级主题" to { showExpandMenu = false; collapseLevel(1) },
                    "2 级主题" to { showExpandMenu = false; collapseLevel(2) },
                    "3 级主题" to { showExpandMenu = false; collapseLevel(3) }
                )
                levels.forEach { (label, action) ->
                    Box(Modifier.width(24.dp).height(0.5.dp).background(menuLine))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clickable { action() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = menuInk, fontSize = 14.sp, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(2.dp))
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

    // 系统返回：先退出当前的临时操作（节点文字编辑、大纲搜索），再离开思维导图。
    BackHandler(enabled = editingId != null || searchActive) {
        if (editingId != null) editingId = null
        else { searchActive = false; searchQuery = "" }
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
