package com.xiaobu.app.ui.editor

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.KeyEvent
import android.view.ViewTreeObserver
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertEmoticon
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import coil.compose.AsyncImage
import com.xiaobu.app.App
import com.xiaobu.app.MainActivity
import com.xiaobu.app.R
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.home.softCapsuleShadow
import com.xiaobu.app.ui.home.DotsGlyph
import com.xiaobu.app.ui.AddCircleGlyph
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Size
import com.xiaobu.app.ui.MenuGlyph
import com.xiaobu.app.ui.OutlineGlyph
import com.xiaobu.app.ui.CheckGlyph
import com.xiaobu.app.ui.ChevronUpGlyph
import com.xiaobu.app.ui.CloseGlyph
import com.xiaobu.app.ui.CollapseTriangleGlyph
import com.xiaobu.app.ui.DragGripGlyph
import com.xiaobu.app.ui.ExpandCollapseGlyph
import com.xiaobu.app.ui.LockClosedGlyph
import com.xiaobu.app.ui.LockOpenGlyph
import com.xiaobu.app.ui.SearchGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.settings.ToolbarDefaultHidden
import com.xiaobu.app.ui.settings.ToolbarDefaultOrder
import com.xiaobu.app.ui.settings.ToolbarLabels
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.ReminderUtil
import com.xiaobu.app.util.copyImageToPrivate
import com.xiaobu.app.util.formatDate
import com.xiaobu.app.util.formatEditTime
import com.xiaobu.app.util.privateImageFile
import com.xiaobu.app.util.shareFile
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import java.util.Calendar

/**
 * 大纲编辑器（核心屏，按幕布 4.3.3 编辑器样式，对照 audit2）。
 *
 * - 顶栏只有菜单 / 返回 / 导图切换 / 更多；文档标题是内容区第一行大字。
 *   聚焦时面包屑移到顶栏内（← + 首页/祖先/当前）；文内查找时搜索框取代顶栏。
 * - 节点为小实心圆点（待办为方形复选框）；点圆点或行尾三角折叠/展开子节点；
 *   长按圆点后未拖动进入节点多选；拖拽手柄默认隐藏，长按圆点拖动时才出现。
 *   子节点左侧有竖向引导线；折叠且有子节点的圆点外有一圈浅灰圆盘。
 * - 底部：键盘打开时为工具条（左侧滚动条 + 右侧固定降级/升级，含挖空无代码）；
 *   键盘关闭时为白色胶囊（⊕ / 锁 / 展开折叠 / 查找）；多选时为底部操作条。
 * - 回车新建同级节点；空节点按退格删除并回到上一节点。
 * - 撤销/重做为节点快照栈：结构变化（增删/缩进/移动/复制/替换/恢复）前快照。
 * - 文本变化防抖 500ms 写库；离开时保存一个历史版本。
 * - 图片/表格/挖空/待办/提醒/样式/标签/链接/图标/描述均按 Node 字段实现。
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
/** 查找匹配：节点 id + 是否在描述里 + 匹配起始下标（对照官方图11/图12）。 */
private data class SearchMatch(val nodeId: String, val inDesc: Boolean, val start: Int)

/** 查找匹配高亮色：官方实测约 #F8CEA2（淡橙底）。 */
private val SearchHighlightColor = Color(0xFFF8CEA2)

/** 查找全部匹配（标题与描述内每个出现位置各记一条）。 */
private fun findMatches(nodes: List<Node>, query: String): List<SearchMatch> {
    if (query.isEmpty()) return emptyList()
    val out = mutableListOf<SearchMatch>()
    for (n in nodes) {
        var i = n.text.indexOf(query)
        while (i >= 0) {
            out.add(SearchMatch(n.id, false, i))
            i = n.text.indexOf(query, i + query.length)
        }
        var j = n.desc.indexOf(query)
        while (j >= 0) {
            out.add(SearchMatch(n.id, true, j))
            j = n.desc.indexOf(query, j + query.length)
        }
    }
    return out
}

/** 给一段文字加查找高亮：每个匹配处淡橙底（VisualTransformation 用，不改原文）。 */
private fun highlightSearchMatches(text: AnnotatedString, query: String): AnnotatedString {
    if (query.isEmpty()) return text
    return buildAnnotatedString {
        append(text.text)
        var idx = text.text.indexOf(query)
        while (idx >= 0) {
            addStyle(SpanStyle(background = SearchHighlightColor), idx, idx + query.length)
            idx = text.text.indexOf(query, idx + query.length)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(nav: NavActions, docId: String) {
    val repo = App.repo
    val prefs = repo.prefs
    val palette = LocalPalette.current
    // 顶栏和底部胶囊图标：官方是近黑色。
    val barInk = if (palette.isDark) palette.icon else Color(0xFF1C1C1E)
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
    // 上次敲字的时间（毫秒）：退出编辑器时只等防抖保存真正需要的时间，
    // 没敲过字或超过 600ms 没敲字就立即返回，侧滑/返回键不再有 600ms 的“没反应”。
    var lastEditAt by remember { mutableLongStateOf(0L) }
    var titleLoaded by remember { mutableStateOf(false) }
    var focusRootId by remember { mutableStateOf<String?>(null) }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var focusedNodeId by remember { mutableStateOf<String?>(null) }
    // 退格删节点后焦点接力：上次删节点的时间（800ms 内键盘闪一下不算用户收键盘），
    // 以及光标要落到文字末尾的节点 id（删完接力到上一个节点 / 描述退回标题时用）。
    var lastDeleteAt by remember { mutableStateOf(0L) }
    var focusAtEndNodeId by remember { mutableStateOf<String?>(null) }
    // 行内描述编辑：正在编辑描述的节点 id（null = 未编辑），对照官方图一/图二。
    var descEditingNodeId by remember { mutableStateOf<String?>(null) }
    var readOnly by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    // 二级菜单（Aa）隐藏项：与自定义工具栏页共用 SharedPreferences 键。
    val subHidden = remember {
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
            .getStringSet("toolbar_sub_hidden", emptySet())?.toList() ?: emptyList()
    }
    var showStylePanel by remember { mutableStateOf(false) }
    var fontExpanded by remember { mutableStateOf(false) }
    var showColorRow by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    // 查找匹配列表与当前匹配下标（对照官方图11/图12：继续/上下切换、替换当前）。
    var searchMatches by remember { mutableStateOf<List<SearchMatch>>(emptyList()) }
    var searchMatchIndex by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showExpandMenu by remember { mutableStateOf(false) }
    // 展开/折叠菜单的锚点：胶囊第 3 个按钮在窗口中的位置（对照官方图6，菜单底贴其上方）。
    var expandButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var multiSelecting by remember { mutableStateOf(false) }
    var multiSelected by remember { mutableStateOf(setOf<String>()) }
    var searchReplaceMode by remember { mutableStateOf(false) }
    // 键盘可见性：不用 WindowInsets.isImeVisible（未启用 edge-to-edge 时，API 30 以下
    // 设备用系统按钮收键盘后它不会回落为 false，导致光标和编辑工具栏残留）。
    // 改为监听窗口可见区域变化（adjustResize 下键盘弹起/收起都会触发布局）。
    val view = LocalView.current
    var imeVisible by remember { mutableStateOf(false) }
    DisposableEffect(view) {
        val rect = android.graphics.Rect()
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            view.getWindowVisibleDisplayFrame(rect)
            val h = view.rootView.height
            imeVisible = h - rect.bottom > h * 0.15f
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    val focusManager = LocalFocusManager.current
    // 官方：退出键盘后取消输入状态、不再显示光标（图一）。
    // 只处理 true -> false 的边沿：首次进入时键盘本来就没开，不做多余动作；
    // 图片选择器弹起时键盘也会收起，选图成功后回调会重新聚焦接回。
    var hadIme by remember { mutableStateOf(false) }
    // 正在编辑的表格格子（节点 id，行，列）；退出键盘/点标题/点描述时清空。
    // 声明放 LaunchedEffect 之前：退出键盘的边沿处理里要清它，声明在后会编译不过。
    var focusedTableCell by remember { mutableStateOf<Triple<String, Int, Int>?>(null) }
    LaunchedEffect(imeVisible) {
        if (imeVisible) {
            hadIme = true
        } else if (hadIme) {
            // 刚删过节点（800ms 内）：被删的输入框消失会让键盘闪一下，
            // 不是用户收键盘，不清焦点，光标留在上一个节点，删除才能继续。
            if (System.currentTimeMillis() - lastDeleteAt < 800) return@LaunchedEffect
            hadIme = false
            focusManager.clearFocus(force = true)
            focusedNodeId = null
            descEditingNodeId = null
            focusedTableCell = null
        }
    }
    var fullscreenImage by remember { mutableStateOf<Node?>(null) }
    var annotatingNode by remember { mutableStateOf<Node?>(null) }
    var resizingImageNodeId by remember { mutableStateOf<String?>(null) }
    var tableNode by remember { mutableStateOf<Node?>(null) }
    // 格子内联编辑的最新内容（节点 id → 表格）；防抖写库前打开结构对话框时，
    // 对话框用这份最新内容初始化，避免 500ms 内的输入被旧库值覆盖。
    var pendingTable by remember { mutableStateOf<Pair<String, TableData>?>(null) }
    // 删表二次确认。
    var showDeleteTableConfirm by remember { mutableStateOf(false) }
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

    // 打开文内查找时自动聚焦输入框、弹出键盘（对照 G13/083326）。
    LaunchedEffect(showSearch) {
        if (showSearch) searchFocusRequester.requestFocus()
    }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    /** 把节点图片存到系统相册（Android 10+ 用 MediaStore，无需额外权限）。 */
    fun downloadImageToGallery(node: Node) {
        val path = node.imagePath ?: return
        val file = privateImageFile(context, path)
        if (!file.exists()) {
            toast("图片不存在")
            return
        }
        try {
            val resolver = context.contentResolver
            val name = "xiaobu_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/小布")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri == null) {
                toast("保存失败")
                return
            }
            var ok = false
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
                ok = true
            }
            if (!ok) {
                toast("保存失败")
                return
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            }
            toast("已保存到相册")
        } catch (e: Exception) {
            e.printStackTrace()
            toast("保存失败：${e.message}")
        }
    }

    // ---------- 文档加载 / 空文档补一个空节点 / 记住位置 ----------
    LaunchedEffect(docId) {
        doc = repo.getDoc(docId)
        delay(400)
        if (repo.nodesOfNow(docId).isEmpty()) {
            repo.addNode(docId, null, 0, "")
        }
    }
    // 官方：进文档默认不显示输入光标（图 172619），点页面才出现光标；
    // 退出键盘后光标消失、回到无光标界面。所以进文档不自动聚焦/选中上次节点，
    // 只加载标题；lastNodeId 仍随焦点变化写库，但进文档时不再用它恢复焦点。
    LaunchedEffect(doc) {
        val d = doc ?: return@LaunchedEffect
        if (!titleLoaded) {
            titleText = d.title
            titleLoaded = true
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

    /** 空节点按退格删除，并回到上一可见节点。
     * 官方：删到只剩第一行（唯一可见节点），这一级的圆心不能再删；
     * 否则文档会剩 0 个节点、没地方打字。直接留住该节点，焦点不动。
     * 但“只剩一个”要按整个文档算，不能按当前聚焦页算：
     * 聚焦子页里 visible 含焦点根节点本身，删光子节点后 visible 只剩根节点，
     * 旧的 visible.size<=1 会卡住、根节点的圆心删不掉，用户就删不回上一级。
     * 改成全文档只剩 1 个节点时才不删；删焦点根节点后回到上一级。 */
    fun backspaceEmpty(node: Node) {
        if (allNodes.size <= 1) return
        lastDeleteAt = System.currentTimeMillis()
        val idx = visible.indexOfFirst { it.node.id == node.id }
        val prev = if (idx > 0) visible[idx - 1].node else null
        val isFocusRoot = node.id == focusRootId
        val parentId = node.parentId
        // 顶级聚焦根节点没有父级时，接力给上一个顶级兄弟（没有则下一个），不然光标消失。
        val topPrev = if (isFocusRoot && parentId == null) {
            val tops = allNodes.filter { it.parentId == null }.sortedBy { it.order }
            val i = tops.indexOfFirst { it.id == node.id }
            if (i > 0) tops[i - 1] else tops.getOrNull(i + 1)
        } else null
        scope.launch {
            pushSnapshot()
            repo.deleteNode(node)
            repo.refreshDocStats(docId)
            if (isFocusRoot) {
                // 删的是当前聚焦的根节点：回到上一级（顶级则回全部）。
                focusRootId = parentId
                selectedNodeId = topPrev?.id ?: parentId
                focusedNodeId = topPrev?.id ?: parentId
                focusAtEndNodeId = topPrev?.id ?: parentId
            } else if (prev != null) {
                selectedNodeId = prev.id
                focusedNodeId = prev.id
                focusAtEndNodeId = prev.id
            }
        }
    }

    fun exitEditor() {
        // 只等防抖保存真正需要的时间：上次敲字超过 600ms，防抖早已落盘，立即返回；
        // 刚敲过字才等剩余时间（最多 600ms），保证最后一笔不丢。
        val waitMs = (600L - (System.currentTimeMillis() - lastEditAt)).coerceIn(0L, 600L)
        scope.launch {
            if (waitMs > 0) delay(waitMs)
            val d = repo.getDoc(docId)
            if (d != null) {
                if (titleText != d.title) repo.updateDoc(d.copy(title = titleText))
                repo.refreshDocStats(docId)
                repo.saveVersion(repo.getDoc(docId) ?: d)
            }
            nav.back()
        }
    }

    BackHandler {
        // 图片调大小选中态按返回：先退出选中态；描述编辑中按返回：先退出描述编辑；否则退出编辑器。
        if (resizingImageNodeId != null) resizingImageNodeId = null
        else if (descEditingNodeId != null) descEditingNodeId = null
        else exitEditor()
    }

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
        pendingImageNodeId = null
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val path = copyImageToPrivate(context, uri)
            if (path != null) {
                val n = repo.nodesOfNow(docId).firstOrNull { it.id == nid }
                if (n != null) repo.updateNode(n.copy(imagePath = path))
                // 上传后光标回到该节点标题框（圆点后面直接打字）。
                withContext(Dispatchers.Main) {
                    selectedNodeId = nid
                    focusedNodeId = nid
                }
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

    /** 添加到桌面（与导图页同款实现）：API 26+ 请求固定快捷方式。 */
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
            putExtra("docId", d.id)
        }
        val info = ShortcutInfo.Builder(context, "doc_${d.id}")
            .setShortLabel(if (d.title.isBlank()) "无标题" else d.title.take(10))
            .setIntent(intent)
            .setIcon(Icon.createWithResource(context, R.mipmap.ic_launcher))
            .build()
        sm.requestPinShortcut(info, null)
    }

    // ---------- 工具栏菜单（对照 G9/G27：与自定义工具栏页共用同一份默认顺序；
    // 默认隐藏日期提醒；无“代码”项，第 6 位是挖空） ----------
    val defaultOrder = ToolbarDefaultOrder
    val toolbarKeys = remember(toolbarOrderPref, toolbarHiddenPref) {
        val hidden = if (toolbarOrderPref.isBlank() && toolbarHiddenPref.isBlank()) {
            ToolbarDefaultHidden.toSet()
        } else {
            toolbarHiddenPref.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        val ordered = toolbarOrderPref.split(",").map { it.trim() }
            .filter { it.isNotEmpty() && it in defaultOrder }
        (ordered + defaultOrder.filter { it !in ordered }).filter { it !in hidden }
    }
    val toolbarLabels = ToolbarLabels

    fun requireSelected(): Node? {
        val n = selectedNode
        if (n == null) toast("先点选一个节点")
        return n
    }

    fun onToolbarKey(key: String) {
        when (key) {
            "font" -> {
                showStylePanel = !showStylePanel
                fontExpanded = showStylePanel
            }
            "desc" -> {
                val n = requireSelected() ?: return
                // 行内描述编辑：直接在节点标题下方输入，不弹对话框。
                if (!multiSelecting) descEditingNodeId = n.id
            }
            "image" -> {
                // 官方：不用先打字/先选节点，直接传图；上传后光标回圆点后面打字。
                val n = selectedNode
                    ?: allNodes.firstOrNull { it.id == focusedNodeId }
                    ?: visible.firstOrNull()?.node
                if (n != null) {
                    pendingImageNodeId = n.id
                    imagePicker.launch("image/*")
                } else {
                    // 文档一个节点都没有：先建一个根节点再挂图。
                    scope.launch {
                        val created = repo.addNode(docId, null, childrenOf(allNodes, null).size, "")
                        repo.refreshDocStats(docId)
                        selectedNodeId = created.id
                        focusedNodeId = created.id
                        pendingImageNodeId = created.id
                        imagePicker.launch("image/*")
                    }
                }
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
            "indent" -> {
                val n = requireSelected() ?: return
                indentNode(n)
            }
            "outdent" -> {
                val n = requireSelected() ?: return
                outdentNode(n)
            }
            "undo" -> undo()
            "redo" -> redo()
        }
    }

    fun onStyleKey(key: String) {
        // 多选模式：样式批量应用到全部选中节点；否则只应用到当前选中节点。
        val targets = if (multiSelecting) {
            allNodes.filter { it.id in multiSelected }
        } else {
            val n = requireSelected() ?: return
            listOf(n)
        }
        if (targets.isEmpty()) {
            toast("先点选一个节点")
            return
        }
        scope.launch {
            when (key) {
                "bold" -> targets.forEach { repo.updateNode(it.copy(bold = !it.bold)) }
                "italic" -> targets.forEach { repo.updateNode(it.copy(italic = !it.italic)) }
                "underline" -> targets.forEach { repo.updateNode(it.copy(underline = !it.underline)) }
                "strike" -> targets.forEach { repo.updateNode(it.copy(strike = !it.strike)) }
                "highlight" -> targets.forEach { repo.updateNode(it.copy(highlight = !it.highlight)) }
                "title" -> targets.forEach { repo.updateNode(it.copy(isTitle = !it.isTitle)) }
                "color" -> showColorRow = !showColorRow
            }
        }
    }

    /** 进入节点多选（对照 G22–G24）：长按节点或 ⋯ 菜单“多选”进入。 */
    fun enterMultiSelect(nodeId: String?) {
        multiSelecting = true
        multiSelected = if (nodeId != null) setOf(nodeId) else emptySet()
        showStylePanel = false
        fontExpanded = false
    }

    fun exitMultiSelect() {
        multiSelecting = false
        multiSelected = emptySet()
    }

    fun toggleMultiSelect(nodeId: String) {
        multiSelected = if (nodeId in multiSelected) multiSelected - nodeId else multiSelected + nodeId
    }

    /** 节点在大纲中的深度（根级 0）：沿 parentId 上溯，带环保护。 */
    fun depthOf(node: Node): Int {
        var depth = 0
        var pid = node.parentId
        val seen = mutableSetOf<String>()
        while (pid != null && seen.add(pid)) {
            depth++
            pid = allNodes.firstOrNull { it.id == pid }?.parentId
        }
        return depth
    }

    /** 展开/折叠菜单（对照官方图6–图10）：菜单项是切换开关，toast 反映实际执行的动作。 */
    fun toggleExpandAll() {
        scope.launch {
            val withChildren = allNodes.filter { n -> allNodes.any { it.parentId == n.id } }
            if (withChildren.any { it.collapsed }) {
                withChildren.filter { it.collapsed }.forEach { repo.updateNode(it.copy(collapsed = false)) }
                toast("『展开』所有主题")
            } else {
                withChildren.forEach { repo.updateNode(it.copy(collapsed = true)) }
                toast("『收缩』所有主题")
            }
            repo.refreshDocStats(docId)
        }
    }

    /** N 级主题（用户补充：1 级 = 根节点 depth 0，2 级 = depth 1，3 级 = depth 2）。
     *  展开：把深度 < N 的有子节点全部展开（链式展开，使第 N 级内容可见，如图 9）；
     *  收起：只收起深度 == N-1 的节点（第 N 级主题本身），第 N 级内容隐藏、上级仍可见（如图 10，2/3 级同理）。 */
    fun toggleExpandLevel(level: Int) {
        scope.launch {
            val targets = allNodes.filter { depthOf(it) < level && allNodes.any { c -> c.parentId == it.id } }
            if (targets.any { it.collapsed }) {
                targets.filter { it.collapsed }.forEach { repo.updateNode(it.copy(collapsed = false)) }
                toast("『展开』第 $level 级的所有主题")
            } else {
                targets.filter { depthOf(it) == level - 1 }.forEach { repo.updateNode(it.copy(collapsed = true)) }
                toast("『收缩』第 $level 级的所有主题")
            }
            repo.refreshDocStats(docId)
        }
    }

    /** 跳到指定匹配：先展开全部祖先节点，再滚动到该行。 */
    fun jumpToMatch(match: SearchMatch) {
        scope.launch {
            var pid = allNodes.firstOrNull { it.id == match.nodeId }?.parentId
            val seen = mutableSetOf<String>()
            while (pid != null && seen.add(pid)) {
                val parent = allNodes.firstOrNull { it.id == pid }
                if (parent == null) break
                if (parent.collapsed) repo.updateNode(parent.copy(collapsed = false))
                pid = parent.parentId
            }
            delay(150)
            val flat = flattenNodes(repo.nodesOfNow(docId), focusRootId)
            val vi = flat.indexOfFirst { it.node.id == match.nodeId }
            if (vi >= 0) runCatching { listState.scrollToItem(vi + 1) }
        }
    }

    fun goToNextMatch() {
        if (searchMatches.isEmpty()) return
        val next = (searchMatchIndex + 1) % searchMatches.size
        searchMatchIndex = next
        jumpToMatch(searchMatches[next])
    }

    fun goToPrevMatch() {
        if (searchMatches.isEmpty()) return
        val prev = (searchMatchIndex - 1 + searchMatches.size) % searchMatches.size
        searchMatchIndex = prev
        jumpToMatch(searchMatches[prev])
    }

    /** 替换当前匹配（只替换这一处），随后跳到下一处匹配。 */
    fun replaceCurrentMatch() {
        val match = searchMatches.getOrNull(searchMatchIndex) ?: return
        if (searchQuery.isEmpty()) return
        scope.launch {
            pushSnapshot()
            val node = allNodes.firstOrNull { it.id == match.nodeId } ?: return@launch
            if (match.inDesc) {
                repo.updateNode(node.copy(desc = node.desc.replaceRange(match.start, match.start + searchQuery.length, replaceText)))
            } else {
                repo.updateNode(node.copy(text = node.text.replaceRange(match.start, match.start + searchQuery.length, replaceText)))
            }
            repo.refreshDocStats(docId)
            delay(150)
            val fresh = findMatches(repo.nodesOfNow(docId), searchQuery)
            searchMatches = fresh
            if (fresh.isEmpty()) {
                searchMatchIndex = 0
            } else {
                searchMatchIndex = searchMatchIndex.coerceAtMost(fresh.size - 1)
                jumpToMatch(fresh[searchMatchIndex])
            }
        }
    }

    /** 全部替换：所有节点标题与描述内的全部出现位置。 */
    fun replaceAllMatches() {
        if (searchQuery.isEmpty()) return
        scope.launch {
            pushSnapshot()
            for (n in allNodes) {
                if (n.text.contains(searchQuery) || n.desc.contains(searchQuery)) {
                    repo.updateNode(
                        n.copy(
                            text = n.text.replace(searchQuery, replaceText),
                            desc = n.desc.replace(searchQuery, replaceText)
                        )
                    )
                }
            }
            repo.refreshDocStats(docId)
            searchMatches = emptyList()
            searchMatchIndex = 0
        }
    }

    /** 搜索输入变化：重算匹配并跳到第一处。 */
    fun onSearchQueryChange(query: String) {
        searchQuery = query
        if (query.isBlank()) {
            searchMatches = emptyList()
            searchMatchIndex = 0
        } else {
            val matches = findMatches(allNodes, query)
            searchMatches = matches
            searchMatchIndex = 0
            if (matches.isNotEmpty()) jumpToMatch(matches[0])
        }
    }

    // 搜索态与节点内容变化时重算匹配（替换/改写后保持列表最新），下标越界时收敛。
    LaunchedEffect(allNodes, searchQuery) {
        if (searchQuery.isBlank()) {
            if (searchMatches.isNotEmpty()) searchMatches = emptyList()
            if (searchMatchIndex != 0) searchMatchIndex = 0
        } else {
            val fresh = findMatches(allNodes, searchQuery)
            if (fresh != searchMatches) searchMatches = fresh
            if (fresh.isEmpty()) {
                if (searchMatchIndex != 0) searchMatchIndex = 0
            } else if (searchMatchIndex >= fresh.size) {
                searchMatchIndex = fresh.size - 1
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
                if (showSearch) {
                    // 文内查找（对照官方图 165937/165944 实测）：浅灰圆角条置顶，X 在条外右侧。
                    // 搜索条：左 18dp、宽约 292dp、高 46dp、顶距状态栏约 16dp、底色 #EFF0F2；
                    // 条右缘约 310dp，叉中心约 333dp。替换条与按钮右缘同约 310dp。
                    Column(Modifier.background(palette.surface)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 2.dp, top = 16.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .background(palette.capsuleBg, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // “查找 ⌄”：点按直接切换替换行（官方图12），箭头随之翻转。
                                Row(
                                    Modifier.clickable { searchReplaceMode = !searchReplaceMode },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("查找", fontSize = 16.sp, color = palette.hint)
                                    Icon(
                                        if (searchReplaceMode) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = palette.hint, modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box(
                                    Modifier
                                        .padding(horizontal = 8.dp)
                                        .width(1.dp)
                                        .height(18.dp)
                                        .background(palette.divider)
                                )
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { onSearchQueryChange(it) },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                                    // 键盘右下角显示绿色“继续”，按“继续”跳到下一处匹配（循环）。
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(onNext = { goToNextMatch() }),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(searchFocusRequester),
                                    decorationBox = { inner ->
                                        if (searchQuery.isEmpty()) Text("输入关键词", color = palette.hint, fontSize = 16.sp)
                                        inner()
                                    }
                                )
                            }
                            IconButton(onClick = {
                                showSearch = false
                                searchQuery = ""
                                searchMatches = emptyList()
                                searchMatchIndex = 0
                                searchReplaceMode = false
                            }) {
                                CloseGlyph(tint = palette.icon, glyphSize = 20.dp)
                            }
                        }
                        if (searchReplaceMode) {
                            // 第二行（官方图 165944）：“替换为 | 输入框 | ⌄ ^”，下方右对齐紫色替换按钮。
                            // 替换条与搜索条同宽同左、右缘约 310dp；按钮右缘也约 310dp。
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 50.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .background(palette.capsuleBg, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("替换为", fontSize = 16.sp, color = palette.hint)
                                    Box(
                                        Modifier
                                            .padding(horizontal = 8.dp)
                                            .width(1.dp)
                                            .height(18.dp)
                                            .background(palette.divider)
                                    )
                                    BasicTextField(
                                        value = replaceText,
                                        onValueChange = { replaceText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { inner ->
                                            if (replaceText.isEmpty()) Text("输入替换内容", color = palette.hint, fontSize = 16.sp)
                                            inner()
                                        }
                                    )
                                    IconButton(onClick = { goToNextMatch() }) {
                                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "下一个", tint = palette.hint, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { goToPrevMatch() }) {
                                        Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = "上一个", tint = palette.hint, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(end = 50.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { replaceCurrentMatch() },
                                    enabled = searchMatches.isNotEmpty()
                                ) { Text("替换", color = XiaobuColors.Primary) }
                                TextButton(
                                    onClick = { replaceAllMatches() },
                                    enabled = searchMatches.isNotEmpty()
                                ) { Text("全部替换", color = XiaobuColors.Primary) }
                            }
                        }
                    }
                } else {
                    EditorTopBar(
                        // 幕布样式：顶栏不显示标题；左侧为菜单 + 返回，右侧为导图切换 + 更多。
                        // 聚焦时面包屑移到顶栏内（对照 G32）：← + 首页（下划线）/ 祖先 / 当前。
                        title = {
                            if (focusRootId != null) {
                                Row(
                                    Modifier.horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "首页", color = palette.text, fontSize = 16.sp,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier.clickable { focusRootId = null }
                                    )
                                    for (crumb in breadcrumb) {
                                        Text(" / ", color = palette.hint, fontSize = 16.sp)
                                        val isLast = crumb.id == focusRootId
                                        Text(
                                            crumb.text.ifBlank { "无标题" },
                                            color = if (isLast) palette.text else palette.textSecond,
                                            fontSize = 16.sp,
                                            fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            modifier = Modifier.clickable { focusRootId = crumb.id }
                                        )
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            if (focusRootId != null) {
                                BarButton(39.dp, "返回", { focusRootId = null }) {
                                    ArrowBackGlyph(tint = barInk, glyphSize = 22.dp)
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BarButton(39.dp, "目录", { scope.launch { drawerState.open() } }) {
                                        MenuGlyph(tint = barInk, glyphSize = 22.dp)
                                    }
                                    BarButton(39.dp, "返回", { exitEditor() }) {
                                        ArrowBackGlyph(tint = barInk, glyphSize = 22.dp)
                                    }
                                }
                            }
                        },
                        actions = {
                            if (multiSelecting) {
                                // 节点多选顶栏（对照 G22–G24）：全选 / 反选 / 退出。
                                TextButton(onClick = {
                                    multiSelected = visible.map { it.node.id }.toSet()
                                }) { Text("全选", color = XiaobuColors.Primary, fontSize = 16.sp) }
                                TextButton(onClick = {
                                    val all = visible.map { it.node.id }.toSet()
                                    multiSelected = all - multiSelected
                                }) { Text("反选", color = XiaobuColors.Primary, fontSize = 16.sp) }
                                TextButton(onClick = { exitMultiSelect() }) {
                                    Text("退出", color = XiaobuColors.Primary, fontSize = 16.sp)
                                }
                            } else {
                                BarButton(36.dp, "思维导图", {
                                    // 官方：点导图图标进导图页（图二），每次都落在导图视图。
                                    // 导图页按文档记视图偏好，不先写死会落到它内部的大纲视图。
                                    context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
                                        .edit().putInt("mindmap_view_$docId", 1).apply()
                                    nav.openMindMap(docId)
                                }) {
                                    OutlineGlyph(tint = barInk, glyphSize = 24.dp)
                                }
                                BarButton(36.dp, "更多", { showMenu = true }) {
                                    DotsGlyph(color = barInk, radius = 1.65.dp, spacing = 7.35.dp)
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                // 样式面板（Aa 二级菜单，对照 G33）：只显示 7 个字形 + 颜色行。
                // 按自定义页的二级菜单隐藏项过滤。
                val stylePanel: @Composable () -> Unit = {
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
                            if ("b" !in subHidden) StyleGlyph(text = "B", weight = FontWeight.Bold, active = selectedNode?.bold == true) { onStyleKey("bold") }
                            if ("i" !in subHidden) StyleGlyph(text = "I", style = FontStyle.Italic, active = selectedNode?.italic == true) { onStyleKey("italic") }
                            if ("u" !in subHidden) StyleGlyph(text = "U", underline = true, active = selectedNode?.underline == true) { onStyleKey("underline") }
                            if ("strike" !in subHidden) StyleGlyph(text = "S", strike = true, active = selectedNode?.strike == true) { onStyleKey("strike") }
                            if ("highlight" !in subHidden) {
                                // 荧光笔：笔形图标 + 黄色下划线。
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedNode?.highlight == true) palette.capsuleBg else Color.Transparent)
                                        .clickable { onStyleKey("highlight") }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Outlined.Highlight, contentDescription = "荧光笔",
                                            tint = palette.icon, modifier = Modifier.size(20.dp)
                                        )
                                        Box(Modifier.width(20.dp).height(2.dp).background(Color(0xFFFFEB3B)))
                                    }
                                }
                            }
                            if ("textcolor" !in subHidden) {
                                // 文字颜色：A + 红色下划线。
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (showColorRow) palette.capsuleBg else Color.Transparent)
                                        .clickable { onStyleKey("color") }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("A", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text)
                                        Box(Modifier.width(16.dp).height(2.dp).background(Color(0xFFEF042A)))
                                    }
                                }
                            }
                            if ("heading" !in subHidden) StyleGlyph(text = "H₁", weight = FontWeight.Bold, active = selectedNode?.isTitle == true) { onStyleKey("title") }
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
                    Divider(color = palette.divider)
                }
                Column(Modifier.background(palette.surface)) {
                    when {
                        multiSelecting -> {
                            // 节点多选底部操作条（对照 G22–G24）：浅灰底，图标全灰。
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(palette.capsuleBg)
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TextButton(onClick = { showStylePanel = !showStylePanel; fontExpanded = showStylePanel }) {
                                    Text("Aa", color = palette.icon, fontWeight = FontWeight.Normal, fontSize = 15.sp)
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        allNodes.filter { it.id in multiSelected }.forEach {
                                            repo.updateNode(it.copy(isTodo = !it.isTodo, todoDone = false))
                                        }
                                    }
                                }) {
                                    Icon(Icons.Outlined.CheckBox, contentDescription = "待办", tint = palette.icon, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { toast("本地版暂不支持编号") }) {
                                    Icon(Icons.Outlined.FormatListNumbered, contentDescription = "编号", tint = palette.icon, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        allNodes.filter { it.id in multiSelected }.forEach { duplicateNode(it) }
                                        toast("已复制 ${multiSelected.size} 个节点")
                                    }
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "复制", tint = palette.icon, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        allNodes.filter { it.id in multiSelected }.forEach { deleteNode(it) }
                                        exitMultiSelect()
                                    }
                                }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = palette.icon, modifier = Modifier.size(20.dp))
                                }
                                Box(
                                    Modifier
                                        .padding(horizontal = 8.dp)
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(palette.divider)
                                )
                                IconButton(onClick = {
                                    scope.launch {
                                        allNodes.filter { it.id in multiSelected }.forEach { outdentNode(it) }
                                    }
                                }) {
                                    IndentGlyph(decrease = true, tint = palette.icon)
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        allNodes.filter { it.id in multiSelected }.forEach { indentNode(it) }
                                    }
                                }) {
                                    IndentGlyph(decrease = false, tint = palette.icon)
                                }
                            }
                            if (showStylePanel) stylePanel()
                        }
                        imeVisible && focusedNodeId != null && !readOnly -> {
                            // 键盘打开且有节点获得焦点：样式面板 + 工具条（对照 G9）。
                            // focusedNodeId 条件是兜底：退出键盘清焦点后即使 imeVisible
                            // 尚未回落，工具条也会立即收起、换回底部胶囊。
                            if (showStylePanel) stylePanel()
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val inTable = selectedNode?.tableJson?.isNotBlank() == true
                                val emptyNode = selectedNode != null && selectedNode.text.isBlank() &&
                                    selectedNode.imagePath == null && selectedNode.tableJson.isNullOrBlank()
                                // 降级 / 升级是否可用（供滚动条内的 indent / outdent 项用）。
                                val siblingsOfSelected = selectedNode?.let { n ->
                                    allNodes.filter { it.parentId == n.parentId }
                                } ?: emptyList()
                                val canIndent = selectedNode != null && siblingsOfSelected.indexOf(selectedNode) > 0
                                val canOutdent = selectedNode?.parentId != null
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState())
                                        .padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    for ((index, key) in toolbarKeys.withIndex()) {
                                        // 撤销/重做间距按官方加宽（官方中心距约 41dp，我方原 34dp）。
                                        if (key == "redo" && index > 0 && toolbarKeys[index - 1] == "undo") {
                                            Spacer(Modifier.width(5.dp))
                                        }
                                        val disabled = when (key) {
                                            "image" -> inTable
                                            "todo" -> inTable
                                            "cloze" -> inTable
                                            "indent" -> !canIndent
                                            "outdent" -> !canOutdent
                                            else -> false
                                        }
                                        val tint = if (disabled) palette.hint else palette.icon
                                        Box(
                                            Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = !disabled) { onToolbarKey(key) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            when (key) {
                                                "font" -> Text(
                                                    "Aa", fontWeight = FontWeight.Normal, fontSize = 15.sp,
                                                    color = palette.icon,
                                                    modifier = Modifier
                                                        .background(
                                                            if (showStylePanel) palette.capsuleBg else Color.Transparent,
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                                "desc" -> DescGlyphIcon(tint)
                                                "image" -> Icon(Icons.Outlined.Image, contentDescription = "图片", tint = tint, modifier = Modifier.size(20.dp))
                                                "todo" -> Icon(
                                                    Icons.Outlined.CheckBox, contentDescription = "待办",
                                                    tint = if (selectedNode?.isTodo == true) XiaobuColors.Primary else tint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                "remind" -> Icon(Icons.Outlined.AccessTime, contentDescription = "日期提醒", tint = tint, modifier = Modifier.size(20.dp))
                                                "table" -> Icon(
                                                    Icons.Outlined.GridOn, contentDescription = "表格",
                                                    tint = if (inTable) XiaobuColors.Primary else tint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                "cloze" -> Text("[…]", fontWeight = FontWeight.Normal, fontSize = 14.sp, color = tint)
                                                "quote" -> Text("@", fontWeight = FontWeight.Normal, fontSize = 16.sp, color = tint)
                                                "tag" -> Text("#", fontWeight = FontWeight.Normal, fontSize = 16.sp, color = tint)
                                                "link" -> Icon(Icons.Outlined.Link, contentDescription = "链接", tint = tint, modifier = Modifier.size(20.dp))
                                                "icon" -> Icon(Icons.Outlined.InsertEmoticon, contentDescription = "主题图标", tint = tint, modifier = Modifier.size(20.dp))
                                                "delete" -> Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = tint, modifier = Modifier.size(20.dp))
                                                "copy" -> Icon(Icons.Outlined.ContentCopy, contentDescription = "复制", tint = tint, modifier = Modifier.size(20.dp))
                                                "indent" -> IndentGlyph(decrease = false, tint = tint)
                                                "outdent" -> IndentGlyph(decrease = true, tint = tint)
                                                "undo" -> Icon(Icons.Outlined.Undo, contentDescription = "撤销", tint = if (undoStack.isEmpty()) palette.hint else tint, modifier = Modifier.size(20.dp))
                                                "redo" -> Icon(Icons.Outlined.Redo, contentDescription = "重做", tint = if (redoStack.isEmpty()) palette.hint else tint, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                                // 固定右侧：竖分隔线 + 升级 / 降级（对照官方图二：撤销/重做在滚动条内，升降级固定在右）。
                                Box(
                                    Modifier
                                        .padding(horizontal = 4.dp)
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(palette.divider)
                                )
                                Box(
                                    Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = canOutdent) { onToolbarKey("outdent") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IndentGlyph(decrease = true, tint = if (canOutdent) palette.icon else palette.hint)
                                }
                                // 升级/降级间距按官方加宽（官方中心距约 43dp，我方原 32dp）。
                                Spacer(Modifier.width(11.dp))
                                Box(
                                    Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = canIndent) { onToolbarKey("indent") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IndentGlyph(decrease = false, tint = if (canIndent) palette.icon else palette.hint)
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            Divider(color = palette.divider)
                        }
                        else -> {
                            // 键盘关闭：白色胶囊（对照官方图 061715 实测：宽约 252dp、高约 48dp、
                            // 离底约 12dp；4 个 48dp 按钮、中心距 60dp、图标墨迹约 20dp）。
                            // 宽 252 = 横向内边距 12×2 + 按钮 48×4 + 间距 12×3；图标中心
                            // 90/150/210/270dp，与官方 90/151/210/270 一致。
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp, top = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    Modifier
                                        .softCapsuleShadow(!palette.isDark, 24.dp)
                                        .background(palette.surface, RoundedCornerShape(24.dp))
                                        .padding(horizontal = 18.dp, vertical = 0.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // ① ⊕：官方点底部加号是黑圆心换行，永远换第一级行（新建顶级节点），
                                    // 不跟当前选中节点的层级走。旧版按选中节点插同级，选中深层节点会插出子级。
                                    IconButton(onClick = {
                                        if (readOnly) {
                                            toast("只读模式下不能新增主题")
                                        } else {
                                            addRootNode()
                                        }
                                    }, modifier = Modifier.size(48.dp)) {
                                        // ⊕：Material 图标墨迹比标称小（20dp 时圆约 17dp），
                                        // 用 24dp 使圆径约 20dp，与官方实测一致。
                                        AddCircleGlyph(tint = barInk, modifier = Modifier.semantics { contentDescription = "新增主题" })
                                    }
                                    // ② 锁：阅读/书写模式切换。图2/图4 为开（可编辑），图5 为闭（阅读模式）。
                                    IconButton(onClick = {
                                        readOnly = !readOnly
                                        if (readOnly) {
                                            focusManager.clearFocus()
                                            focusedNodeId = null
                                            descEditingNodeId = null
                                            toast("进入阅读模式")
                                        } else {
                                            toast("可编辑")
                                        }
                                    }, modifier = Modifier.size(48.dp)) {
                                        // 锁：自绘宽矩形锁体（对照官方图 164652/164655），
                                        // 不是 Material 的方形锁。开锁=可编辑，闭锁=阅读模式。
                                        // 只是读写切换，不弹密码，与加密无关。
                                        if (readOnly) LockClosedGlyph(tint = barInk, glyphSize = 24.dp)
                                        else LockOpenGlyph(tint = barInk, glyphSize = 24.dp)
                                    }
                                    // ③ 展开/折叠：菜单锚定在该按钮上方（对照官方图6）。
                                    IconButton(
                                        onClick = { showExpandMenu = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .onGloballyPositioned { expandButtonBounds = it.boundsInWindow() }
                                    ) {
                                        ExpandCollapseGlyph(tint = barInk, glyphSize = 20.dp)
                                    }
                                    // ④ 查找：打开顶部搜索栏（对照官方图11）。
                                    IconButton(onClick = { showSearch = true }, modifier = Modifier.size(48.dp)) {
                                        SearchGlyph(tint = barInk, glyphSize = 20.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            containerColor = palette.bg
        ) { padding ->
            // 稳定回调（点按/滚动卡顿的主因）：之前这 20 多个 lambda 直接写在 items 里，
            // 每次重组都新建实例，导致全部行重组。改成 remember 固定实例，内部读最新值
            // 的用 rememberUpdatedState 包一层、回调里读 .value；局部函数用函数引用包一层。
            // 打字/描述/表格防抖保存不再连带刷统计（统计只在增删节点与退出时刷）。
            val readOnlyRef = rememberUpdatedState(readOnly)
            val multiSelectingRef = rememberUpdatedState(multiSelecting)
            val selectedNodeIdRef = rememberUpdatedState(selectedNodeId)
            val resizingImageNodeIdRef = rememberUpdatedState(resizingImageNodeId)
            val revealedClozeRef = rememberUpdatedState(revealedCloze)
            val focusedTableCellRef = rememberUpdatedState(focusedTableCell)
            val pendingTableRef = rememberUpdatedState(pendingTable)
            val descEditingNodeIdRef = rememberUpdatedState(descEditingNodeId)
            val allNodesRef = rememberUpdatedState(allNodes)
            val addSiblingAfterRef = rememberUpdatedState(::addSiblingAfter)
            val backspaceEmptyRef = rememberUpdatedState(::backspaceEmpty)
            val moveNodeRef = rememberUpdatedState(::moveNode)
            val enterMultiSelectRef = rememberUpdatedState(::enterMultiSelect)
            val toggleMultiSelectRef = rememberUpdatedState(::toggleMultiSelect)
            val onTextDebouncedStable: (Node, String) -> Unit = remember(scope, repo, docId) { { node, text ->
                scope.launch { repo.updateNode(node.copy(text = text)) }
            } }
            val onEnterStable: (Node, String) -> Unit = remember(scope, repo, docId, addSiblingAfterRef) { { node, text ->
                scope.launch { repo.updateNode(node.copy(text = text)) }
                addSiblingAfterRef.value(node, "")
            } }
            val onBackspaceEmptyStable: (Node) -> Unit = remember(backspaceEmptyRef) { { node ->
                backspaceEmptyRef.value(node)
            } }
            val onEditStable: () -> Unit = remember { { lastEditAt = System.currentTimeMillis() } }
            val onFocusAtEndChangeStable: (String?) -> Unit = remember { { id -> focusAtEndNodeId = id } }
            val onFocusStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                if (!readOnlyRef.value) {
                    selectedNodeId = node.id
                    focusedNodeId = node.id
                    descEditingNodeId = null
                    resizingImageNodeId = null
                }
            } }
            val onBulletClickStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                // 官方：点黑圆心进入该节点的单独编辑页（聚焦），有无子节点都能进；
                // 折叠/展开改由行尾三角做。
                if (!readOnlyRef.value) {
                    descEditingNodeId = null
                    focusRootId = node.id
                }
            } }
            val onCollapseToggleStable: (Node) -> Unit = remember(scope, repo, readOnlyRef, allNodesRef) { { node ->
                // 行尾三角：折叠/展开子节点（有子节点才有效）。
                if (!readOnlyRef.value) {
                    descEditingNodeId = null
                    if (allNodesRef.value.any { it.parentId == node.id }) {
                        scope.launch { repo.updateNode(node.copy(collapsed = !node.collapsed)) }
                    }
                }
            } }
            val onTextClickEnterTopicStable: (Node) -> Unit = remember(readOnlyRef, selectedNodeIdRef) { { node ->
                if (!readOnlyRef.value) {
                    descEditingNodeId = null
                    if (node.id != selectedNodeIdRef.value) focusRootId = node.id
                }
            } }
            val onTodoToggleStable: (Node) -> Unit = remember(scope, repo, readOnlyRef) { { node ->
                if (!readOnlyRef.value) {
                    descEditingNodeId = null
                    scope.launch { repo.updateNode(node.copy(todoDone = !node.todoDone)) }
                }
            } }
            val onImageClickStable: (Node) -> Unit = remember(readOnlyRef, resizingImageNodeIdRef) { { node ->
                if (!readOnlyRef.value) {
                    descEditingNodeId = null
                    if (resizingImageNodeIdRef.value == node.id) resizingImageNodeId = null
                    else {
                        resizingImageNodeId = null
                        fullscreenImage = node
                    }
                }
            } }
            val onImageLongPressStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                if (!readOnlyRef.value) { descEditingNodeId = null; resizingImageNodeId = node.id }
            } }
            val onImageResizeEndStable: (Node, Float) -> Unit = remember(scope, repo) { { node, widthDp ->
                scope.launch { repo.updateNode(node.copy(imageWidthDp = widthDp)) }
            } }
            val onMoveStable: (Node, Boolean) -> Unit = remember(readOnlyRef, moveNodeRef) { { node, up ->
                if (!readOnlyRef.value) moveNodeRef.value(node, up)
            } }
            val onLinkClickStable: (String) -> Unit = remember(readOnlyRef, context) { { url ->
                if (!readOnlyRef.value) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) {
                        toast("无法打开链接")
                    }
                }
            } }
            val onClozeToggleStable: (Node) -> Unit = remember(readOnlyRef, revealedClozeRef) { { node ->
                if (!readOnlyRef.value) {
                    revealedCloze = if (revealedClozeRef.value.contains(node.id)) {
                        revealedClozeRef.value - node.id
                    } else {
                        revealedClozeRef.value + node.id
                    }
                }
            } }
            val onTableCellFocusStable: (Node, Int, Int, Boolean) -> Unit = remember(focusedTableCellRef) { { node, r, c, focused ->
                if (focused) {
                    focusedTableCell = Triple(node.id, r, c)
                    focusedNodeId = node.id
                    selectedNodeId = node.id
                    descEditingNodeId = null
                } else if (focusedTableCellRef.value?.first == node.id &&
                    focusedTableCellRef.value?.second == r && focusedTableCellRef.value?.third == c
                ) {
                    focusedTableCell = null
                }
            } }
            val onTableDebouncedStable: (Node, TableData) -> Unit = remember(scope, repo, docId, pendingTableRef) { { node, data ->
                scope.launch {
                    repo.updateNode(node.copy(tableJson = tableToJson(data)))
                    if (pendingTableRef.value?.first == node.id) pendingTable = null
                }
            } }
            val onTableCellChangeStable: (Node, TableData) -> Unit = remember { { node, data ->
                pendingTable = node.id to data
            } }
            val onDescEditStable: (Node) -> Unit = remember(readOnlyRef, multiSelectingRef) { { node ->
                if (!readOnlyRef.value && !multiSelectingRef.value) descEditingNodeId = node.id
            } }
            val onDescBlurStable: (Node) -> Unit = remember(descEditingNodeIdRef) { { node ->
                if (descEditingNodeIdRef.value == node.id) descEditingNodeId = null
            } }
            val onDescDebouncedStable: (Node, String) -> Unit = remember(scope, repo, docId) { { node, text ->
                scope.launch { repo.updateNode(node.copy(desc = text)) }
            } }
            val onBulletLongPressStable: (Node) -> Unit = remember(enterMultiSelectRef) { { node ->
                descEditingNodeId = null
                enterMultiSelectRef.value(node.id)
            } }
            val onRowSelectToggleStable: (Node) -> Unit = remember(toggleMultiSelectRef) { { node ->
                descEditingNodeId = null
                toggleMultiSelectRef.value(node.id)
            } }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(start = 12.dp)
            ) {
                // 文档标题：内容区第一行（幕布样式），空时显示浅灰“无标题”。
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .rowEndStrip(palette.isDark)
                            .padding(start = 8.dp, top = 11.dp, end = 20.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                    BasicTextField(
                        value = titleText,
                        onValueChange = { if (!readOnly) { titleText = it; lastEditAt = System.currentTimeMillis() } },
                        singleLine = true,
                        readOnly = readOnly,
                        textStyle = TextStyle(
                            color = palette.text,
                            fontSize = titleFontSizeSp(fontSizePref).sp,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (titleText.isEmpty()) {
                                Text(
                                    "无标题",
                                    color = Color(0xFF909398),
                                    fontSize = titleFontSizeSp(fontSizePref).sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            inner()
                        }
                    )
                    }
                }
                if (visible.isEmpty()) {
                    item {
                        Text(
                            "点击新增主题",
                            color = palette.hint, fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { addRootNode() }
                                .padding(start = 8.dp, end = 20.dp, top = 24.dp, bottom = 24.dp)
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
                            readOnly = readOnly || multiSelecting,
                            isSelected = flat.node.id == selectedNodeId,
                            isFocused = flat.node.id == focusedNodeId,
                            searchQuery = searchQuery,
                            clozeRevealed = revealedCloze.contains(flat.node.id),
                            onTextDebounced = onTextDebouncedStable,
                            onEnter = onEnterStable,
                            onBackspaceEmpty = onBackspaceEmptyStable,
                            onEdit = onEditStable,
                            onFocus = onFocusStable,
                            onBulletClick = onBulletClickStable,
                            onCollapseToggle = onCollapseToggleStable,
                            onTextClickEnterTopic = onTextClickEnterTopicStable,
                            onTodoToggle = onTodoToggleStable,
                            onImageClick = onImageClickStable,
                            onImageLongPress = onImageLongPressStable,
                            isImageResizing = flat.node.id == resizingImageNodeId,
                            onImageResizeEnd = onImageResizeEndStable,
                            onMove = onMoveStable,
                            onLinkClick = onLinkClickStable,
                            onClozeToggle = onClozeToggleStable,
                            onTableCellFocus = onTableCellFocusStable,
                            isTableCellFocused = focusedTableCell?.first == flat.node.id,
                            onTableDebounced = onTableDebouncedStable,
                            onTableCellChange = onTableCellChangeStable,
                            onDescEdit = onDescEditStable,
                            isDescEditing = flat.node.id == descEditingNodeId,
                            onDescBlur = onDescBlurStable,
                            onDescDebounced = onDescDebouncedStable,
                            multiSelecting = multiSelecting,
                            multiSelected = flat.node.id in multiSelected,
                            onBulletLongPress = onBulletLongPressStable,
                            onRowSelectToggle = onRowSelectToggleStable,
                            focusAtEndNodeId = focusAtEndNodeId,
                            onFocusAtEndChange = onFocusAtEndChangeStable
                        )
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }

    // ---------- 弹窗 ----------
    // ⋯ 菜单：右侧浮动白卡（对照 G10/083203），非系统 DropdownMenu。
    if (showMenu) {
        val density = LocalDensity.current
        val topOffset = with(density) {
            WindowInsets.statusBars.getTop(density) + 57.dp.roundToPx()
        }
        val offsetX = with(density) { 12.dp.roundToPx() }
        Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(-offsetX, topOffset),
            onDismissRequest = { showMenu = false }
        ) {
            Column(
                Modifier
                    .width(240.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(palette.surface, RoundedCornerShape(16.dp))
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    MenuTopAction(
                        icon = Icons.Outlined.Undo, label = "撤销",
                        enabled = undoStack.isNotEmpty(),
                        onClick = { showMenu = false; undo() }
                    )
                    MenuTopAction(
                        icon = Icons.Outlined.Redo, label = "回退",
                        enabled = redoStack.isNotEmpty(),
                        onClick = { showMenu = false; redo() }
                    )
                    MenuTopAction(
                        icon = Icons.Outlined.History, label = "历史版本",
                        enabled = true,
                        onClick = { showMenu = false; nav.openHistory(docId) }
                    )
                }
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 12.dp))
                MenuCardRow(icon = Icons.Outlined.Share, label = "分享与协作") {
                    showMenu = false; doExport("md")
                }
                MenuCardRow(icon = Icons.Outlined.FileDownload, label = "导出") {
                    showMenu = false; showExportMenu = true
                }
                MenuCardRow(icon = Icons.Outlined.CloudUpload, label = "上传文件") {
                    showMenu = false; toast("本地版文档已保存在本机，无需上传")
                }
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 12.dp))
                MenuCardRow(icon = Icons.Outlined.List, label = "目录") {
                    showMenu = false; scope.launch { drawerState.open() }
                }
                MenuCardRow(icon = Icons.Outlined.Dashboard, label = "保存为模板") {
                    showMenu = false; showTemplateDialog = true
                }
                MenuCardRow(icon = Icons.Outlined.Tune, label = "显示/功能设置", trailingChevron = true) {
                    showMenu = false; showSettings = true
                }
                MenuCardRow(icon = Icons.Outlined.AddToHomeScreen, label = "添加到桌面") {
                    showMenu = false; addToDesktop()
                }
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 12.dp))
                MenuCardRow(icon = Icons.Outlined.Delete, label = "删除", danger = true) {
                    showMenu = false; showDeleteConfirm = true
                }
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 12.dp))
                val d = doc
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        "文档统计：${allNodes.size} 条主题，${allNodes.sumOf { it.text.length + it.desc.length }} 字",
                        color = palette.hint, fontSize = 12.sp
                    )
                    if (d != null) {
                        Text("创建时间：${formatDate(d.createdAt)}", color = palette.hint, fontSize = 12.sp)
                        Text("最后编辑：${formatDate(d.updatedAt)}", color = palette.hint, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // 导出格式选择（⋯ 菜单“导出”的二级卡）。
    if (showExportMenu) {
        val density = LocalDensity.current
        val topOffset = with(density) {
            WindowInsets.statusBars.getTop(density) + 57.dp.roundToPx()
        }
        val offsetX = with(density) { 12.dp.roundToPx() }
        Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(-offsetX, topOffset),
            onDismissRequest = { showExportMenu = false }
        ) {
            Column(
                Modifier
                    .width(240.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(palette.surface, RoundedCornerShape(16.dp))
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    "导出", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 12.dp))
                for ((kind, label) in listOf(
                    "md" to "Markdown", "pdf" to "PDF", "word" to "Word",
                    "longimage" to "长图", "mindmap" to "思维导图图片"
                )) {
                    MenuCardRow(icon = Icons.Outlined.FileDownload, label = label) {
                        showExportMenu = false; doExport(kind)
                    }
                }
            }
        }
    }

    // 展开 / 折叠：对照官方截图逐像素实测复刻（屏宽 1080px、密度 3.0）：
    // 宽 80dp、高 216dp、圆角 4dp、无阴影、底色 #EFF0F2；菜单底距胶囊按钮顶 3dp；
    // 标题 12sp 次要色、四项 14sp，字距 -0.65sp（官方字距偏紧）；
    // 分隔线 24dp×0.67dp；各行高度 47/47/40/40/39.5dp（官方首项偏高），
    // 第 2~4 项文字比行中心高约 3.4dp（官方文字贴近上分隔线）。
    if (showExpandMenu) {
        val density = LocalDensity.current
        val menuWidth = 80.dp
        val menuHeight = 216.dp
        val bounds = expandButtonBounds
        // 用窗口坐标直接定位。旧写法 Popup(alignment, offset) 的 offset 是相对父布局原点的，
        // 原点在状态栏下方，整体下移一个状态栏高度，菜单会压到胶囊上（图一的错位）。
        val positionProvider = remember(bounds, density) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize
                ): IntOffset {
                    val b = bounds ?: return IntOffset.Zero
                    val gap = with(density) { 3.dp.toPx() }
                    val x = (b.center.x - popupContentSize.width / 2f).roundToInt()
                        .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
                    val y = (b.top - gap - popupContentSize.height).roundToInt().coerceAtLeast(0)
                    return IntOffset(x, y)
                }
            }
        }
        val dividerColor = Color(0xFFD8D8D8)
        val itemHeights = listOf(47.dp, 40.dp, 40.dp, 39.5.dp)
        val textShifts = listOf(0.dp, (-3.4).dp, (-3.4).dp, (-3.4).dp)
        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = { showExpandMenu = false }
        ) {
            Column(
                Modifier
                    .width(menuWidth)
                    .height(menuHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.capsuleBg)
            ) {
                Box(
                    Modifier.fillMaxWidth().height(47.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "展开 / 折叠",
                        color = palette.text.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        letterSpacing = (-0.65).sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1
                    )
                }
                Box(
                    Modifier.align(Alignment.CenterHorizontally).width(24.dp).height(0.67.dp)
                        .background(dividerColor)
                )
                val levels = listOf(
                    "全部主题" to { toggleExpandAll() },
                    "1 级主题" to { toggleExpandLevel(1) },
                    "2 级主题" to { toggleExpandLevel(2) },
                    "3 级主题" to { toggleExpandLevel(3) }
                )
                levels.forEachIndexed { idx, (label, action) ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(itemHeights[idx])
                            .clickable { showExpandMenu = false; action() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = palette.text,
                            fontSize = 14.sp,
                            letterSpacing = (-0.65).sp,
                            maxLines = 1,
                            modifier = Modifier.offset(y = textShifts[idx])
                        )
                    }
                    if (idx < levels.size - 1) {
                        Box(
                            Modifier.align(Alignment.CenterHorizontally).width(24.dp).height(0.67.dp)
                                .background(dividerColor)
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        // 显示/功能设置：底部弹层（对照 G15/090303），白卡 + ⌃⌄ 步进器。
        val appearance by prefs.appearance.collectAsState()
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.bg
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "显示/功能设置", color = palette.text, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showSettings = false },
                        modifier = Modifier
                            .size(32.dp)
                            .background(palette.capsuleBg, CircleShape)
                    ) {
                        CloseGlyph(tint = palette.hint, glyphSize = 18.dp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    SettingStepperRow(
                        label = "图片显示",
                        value = if (imageSizePref == 1) "大图" else "小图",
                        onUp = { prefs.setImageSize(if (imageSizePref == 1) 0 else 1) },
                        onDown = { prefs.setImageSize(if (imageSizePref == 1) 0 else 1) }
                    )
                    Divider(color = palette.divider)
                    SettingStepperRow(
                        label = "字体大小",
                        value = when (fontSizePref) { 0 -> "小"; 2 -> "大"; else -> "默认" },
                        onUp = { prefs.setFontSize((fontSizePref + 1) % 3) },
                        onDown = { prefs.setFontSize((fontSizePref + 2) % 3) }
                    )
                    Divider(color = palette.divider)
                    // 原图“字体样式 | 跟随系统”：本地无字体族偏好，映射为外观（跟随系统/浅色/深色）。
                    SettingStepperRow(
                        label = "字体样式",
                        value = when (appearance) { 0 -> "跟随系统"; 1 -> "浅色"; else -> "深色" },
                        onUp = { prefs.setAppearance((appearance + 1) % 3) },
                        onDown = { prefs.setAppearance((appearance + 2) % 3) }
                    )
                    Divider(color = palette.divider)
                    SettingStepperRow(
                        label = "行间距",
                        value = when (lineSpacingPref) { 0 -> "紧凑"; 2 -> "宽松"; else -> "默认" },
                        onUp = { prefs.setLineSpacing((lineSpacingPref + 1) % 3) },
                        onDown = { prefs.setLineSpacing((lineSpacingPref + 2) % 3) }
                    )
                    Divider(color = palette.divider)
                    SettingStepperRow(
                        label = "描述显示样式",
                        value = if (descStylePref == 0) "第一行" else "全部",
                        onUp = { prefs.setDescStyle(if (descStylePref == 0) 1 else 0) },
                        onDown = { prefs.setDescStyle(if (descStylePref == 0) 1 else 0) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Markdown", color = palette.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Switch(checked = markdownEnabled, onCheckedChange = { prefs.setMarkdown(it) })
                }
            }
        }
    }

    if (showStats) {
        val d = doc
        AlertDialog(
            onDismissRequest = { showStats = false },
            title = { Text("文档统计", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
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
                TextButton(onClick = { showStats = false }) { Text("关闭", color = XiaobuColors.Primary, fontSize = 15.sp) }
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

    // 全屏图片查看页（对照官方图三 170321）：黑底、图片 Fit 居中；左下角 x/y 药丸；
    // 右下角编辑/删除/下载；左右滑动切换本文档其他带图节点；点图片或按返回关闭。
    fullscreenImage?.let { startNode ->
        val imageNodes = remember(allNodes) {
            visible.map { it.node }.filter { it.imagePath != null }
        }
        val startIndex = imageNodes.indexOfFirst { it.id == startNode.id }.coerceAtLeast(0)
        var page by remember(startNode.id) { mutableStateOf(startIndex) }
        val currentNode = imageNodes.getOrNull(page) ?: startNode
        Dialog(
            onDismissRequest = { fullscreenImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                var dragOffsetX by remember { mutableStateOf(0f) }
                if (currentNode.imagePath != null) {
                    AsyncImage(
                        model = privateImageFile(context, currentNode.imagePath!!),
                        contentDescription = "图片",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                            .pointerInput(imageNodes.size, page) {
                                // 从屏幕两侧 24dp 内开始的横滑属于系统返回手势区：不消费、不跟手，
                                // 让侧滑返回接管；中间区域的横滑才切图。
                                var edgeDrag = false
                                detectHorizontalDragGestures(
                                    onDragStart = { edgeDrag = it.x < 24.dp.toPx() || it.x > size.width - 24.dp.toPx() },
                                    onDragEnd = {
                                        if (!edgeDrag) {
                                            when {
                                                dragOffsetX < -160f && page < imageNodes.size - 1 -> page++
                                                dragOffsetX > 160f && page > 0 -> page--
                                            }
                                        }
                                        dragOffsetX = 0f
                                        edgeDrag = false
                                    },
                                    onDragCancel = { dragOffsetX = 0f; edgeDrag = false },
                                    onHorizontalDrag = { change, dragAmount ->
                                        if (!edgeDrag) {
                                            change.consume()
                                            dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-600f, 600f)
                                        }
                                    }
                                )
                            }
                            .clickable { fullscreenImage = null }
                    )
                } else {
                    Text(
                        "图片不存在",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                // 左下角 x/y 药丸（y 为本文档带图节点数）。
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 24.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        "${page + 1}/${imageNodes.size.coerceAtLeast(1)}",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
                // 右下角三个黑色圆形按钮：编辑 / 删除 / 下载。
                Row(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ViewerCircleButton(icon = Icons.Outlined.Edit, desc = "编辑") {
                        annotatingNode = currentNode
                    }
                    ViewerCircleButton(icon = Icons.Outlined.Delete, desc = "删除") {
                        deleteImageNode = currentNode
                    }
                    ViewerCircleButton(icon = Icons.Outlined.FileDownload, desc = "下载") {
                        downloadImageToGallery(currentNode)
                    }
                }
            }
        }
    }

    deleteImageNode?.let { node ->
        ConfirmDialog(
            title = "删除图片",
            message = "确定删除该节点的图片吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                scope.launch { repo.updateNode(node.copy(imagePath = null, imageWidthDp = null)) }
                deleteImageNode = null
                fullscreenImage = null
            },
            onDismiss = { deleteImageNode = null }
        )
    }

    // 图片标注页（对照官方图四 170328）：取消丢弃回查看页，完成合成保存回编辑器。
    annotatingNode?.let { node ->
        if (node.imagePath != null) {
            Dialog(
                onDismissRequest = { annotatingNode = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                ImageAnnotationEditor(
                    sourceFile = privateImageFile(context, node.imagePath!!),
                    onCancel = { annotatingNode = null },
                    onDone = { newFile ->
                        scope.launch {
                            repo.updateNode(node.copy(imagePath = "images/${newFile.name}"))
                        }
                        annotatingNode = null
                        fullscreenImage = null
                    }
                )
            }
        }
    }

    // 表格结构设置：只读预览 + 加减行列（内容在图一表格里直接输入，不在这里改）。
    // 初始化用格子内联编辑的最新内容（若有），否则用库值，避免覆盖 500ms 内的输入。
    tableNode?.let { node ->
        var tableData by remember(node.id) {
            mutableStateOf(
                pendingTable?.takeIf { it.first == node.id }?.second
                    ?: parseTable(node.tableJson)
            )
        }
        AlertDialog(
            onDismissRequest = { tableNode = null },
            title = { Text("表格", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                TableEditor(initial = tableData, onChange = { tableData = it })
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repo.updateNode(node.copy(tableJson = tableToJson(tableData))) }
                    tableNode = null
                }) { Text("保存", color = XiaobuColors.Primary, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDeleteTableConfirm = true }) {
                        Text("删除表格", color = XiaobuColors.Danger, fontSize = 15.sp)
                    }
                    TextButton(onClick = { tableNode = null }) { Text("取消", color = palette.hint, fontSize = 15.sp) }
                }
            },
            containerColor = palette.surface
        )
    }

    // 删表二次确认：确认后先推撤销快照（撤销可恢复表格），再删表。
    if (showDeleteTableConfirm) {
        val node = tableNode
        AlertDialog(
            onDismissRequest = { showDeleteTableConfirm = false },
            title = { Text("删除表格", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text("确定要删除这个表格吗？表格内容将一并删除，可用撤销恢复。", color = palette.text, fontSize = 15.sp) },
            confirmButton = {
                TextButton(onClick = {
                    if (node != null) {
                        pushSnapshot()
                        scope.launch { repo.updateNode(node.copy(tableJson = null)) }
                    }
                    showDeleteTableConfirm = false
                    tableNode = null
                }) { Text("删除", color = XiaobuColors.Danger, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteTableConfirm = false }) {
                    Text("取消", color = palette.hint, fontSize = 15.sp)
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
        }
    }
}

/** 显示/功能设置行：标签 | 值 + 上下小 chevron 步进器（对照 G15）。 */
@Composable
private fun SettingStepperRow(
    label: String,
    value: String,
    onUp: () -> Unit,
    onDown: () -> Unit
) {
    val palette = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = palette.textSecond, fontSize = 15.sp)
        Spacer(Modifier.width(8.dp))
        Column {
            ChevronUpGlyph(tint = palette.hint, modifier = Modifier.clickable { onUp() })
            Icon(
                Icons.Outlined.KeyboardArrowDown, contentDescription = "下一项",
                tint = palette.hint,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onDown() }
            )
        }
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
    onCollapseToggle: (Node) -> Unit,
    onTextClickEnterTopic: (Node) -> Unit,
    onTodoToggle: (Node) -> Unit,
    onImageClick: (Node) -> Unit,
    onImageLongPress: (Node) -> Unit,
    isImageResizing: Boolean = false,
    onImageResizeEnd: (Node, Float) -> Unit = { _, _ -> },
    onMove: (Node, Boolean) -> Unit,
    onLinkClick: (String) -> Unit,
    onClozeToggle: (Node) -> Unit,
    // 表格格子直接输入：本节点是否有格子正获得焦点（标题抢焦点时要让位），
    // 格子焦点变化上报（节点，行，列，是否获得焦点），格子内容防抖写库，
    // 格子每次敲字上报最新表格（供结构对话框初始化，避免覆盖 500ms 内的输入）。
    isTableCellFocused: Boolean = false,
    onTableCellFocus: (Node, Int, Int, Boolean) -> Unit = { _, _, _, _ -> },
    onTableDebounced: (Node, TableData) -> Unit = { _, _ -> },
    onTableCellChange: (Node, TableData) -> Unit = { _, _ -> },
    onDescEdit: (Node) -> Unit,
    isDescEditing: Boolean,
    onDescBlur: (Node) -> Unit,
    onDescDebounced: (Node, String) -> Unit,
    multiSelecting: Boolean = false,
    multiSelected: Boolean = false,
    onBulletLongPress: (Node) -> Unit = {},
    onRowSelectToggle: (Node) -> Unit = {},
    // 敲字上报：编辑器用它记上次敲字时间，退出时只等防抖真正需要的时间。
    onEdit: () -> Unit = {},
    // 退格接力光标：要把光标落到文字末尾的节点 id，及改它的回调
    //（删节点接力到上一个节点、描述退格回标题时用；点按获得焦点时不用）。
    focusAtEndNodeId: String? = null,
    onFocusAtEndChange: (String?) -> Unit = {}
) {
    val node = flat.node
    val palette = LocalPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val isTitleStyle = node.isTitle || (markdownEnabled && node.text.startsWith("# "))
    val fontSize = if (isTitleStyle) bodySp + 4f else bodySp
    var textValue by remember(node.id) {
        mutableStateOf(TextFieldValue(node.text, TextRange(node.text.length)))
    }
    // 库里的文字变了（撤销、别的设备）时才同步文字、保留光标；
    // 只记 node.id，不记 node.text——防抖保存后库值追上本地文字时，
    // 若重建 TextFieldValue 会把光标弹到末尾（在中间打字会被打断）。
    LaunchedEffect(node.text) {
        if (node.text != textValue.text) {
            val sel = textValue.selection
            val end = node.text.length
            textValue = textValue.copy(
                text = node.text,
                selection = TextRange(sel.start.coerceIn(0, end), sel.end.coerceIn(0, end))
            )
        }
    }
    val focusRequester = remember { FocusRequester() }
    // 图片长宽比：Coil 加载成功后取原图尺寸，加载前用官方实测比 0.46 占位。
    var imageRatio by remember(node.imagePath) { mutableStateOf(0.46f) }

    // 文本防抖 500ms 写库（只看文字本身，选区变化不触发）。
    LaunchedEffect(textValue.text) {
        delay(500)
        if (textValue.text != node.text) onTextDebounced(node, textValue.text)
    }
    // 表格内容：本地 state + 500ms 防抖写库（与标题/描述同一套，不推撤销快照）。
    // 提到 if 外（条件 remember 会在表格增删时错位）；无表时直接返回，不写库。
    var tableData by remember(node.id, node.tableJson) { mutableStateOf(parseTable(node.tableJson)) }
    LaunchedEffect(tableData) {
        if (node.tableJson.isNullOrBlank()) return@LaunchedEffect
        delay(500)
        if (tableToJson(tableData) != node.tableJson) onTableDebounced(node, tableData)
    }
    LaunchedEffect(isFocused, isTableCellFocused) {
        // 格子获得焦点时不抢回标题（否则点格子会被标题夺走焦点）。
        if (isFocused && !isTableCellFocused) {
            // 退格接力来的焦点：光标明确落到文字末尾，接住继续删；
            // 点按获得的焦点不走这里，光标留在点按位置。
            if (flat.node.id == focusAtEndNodeId) {
                textValue = textValue.copy(selection = TextRange(textValue.text.length))
                onFocusAtEndChange(null)
            }
            runCatching { focusRequester.requestFocus() }
        }
    }

    // 描述行内编辑：与标题同一套保存方式（本地 state + 500ms 防抖写库，不推撤销快照）。
    var descText by remember(node.id, node.desc) { mutableStateOf(node.desc) }
    val descFocusRequester = remember { FocusRequester() }
    val descBlurScope = rememberCoroutineScope()
    var descHasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(descText) {
        delay(500)
        if (descText != node.desc) onDescDebounced(node, descText)
    }
    LaunchedEffect(isDescEditing) {
        if (isDescEditing) runCatching { descFocusRequester.requestFocus() }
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
    // 匹配高亮改为文字橙色底（对照官方图12），不再整行浅紫底。
    // 缩进引导线（对照 G9/G12/G13）：子节点左侧竖线，从父圆点连到子圆点；
    // 有子节点且未折叠时，从本行圆点向下画到行底；有描述（或正在编辑描述）时
    // 也从圆点向下画同样的竖线覆盖描述区（对照官方图一/图二）。
    val guideColor = palette.divider
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (multiSelected) palette.capsuleBg else Color.Transparent)
            .then(if (multiSelecting) Modifier else Modifier.rowEndStrip(palette.isDark))
            .drawBehind {
                val lineW = 1.dp.toPx()
                val bulletY = 16.dp.toPx()
                if (flat.depth > 0) {
                    val parentX = ((flat.depth - 1) * 30 + 12).dp.toPx()
                    drawLine(guideColor, Offset(parentX, 0f), Offset(parentX, bulletY), strokeWidth = lineW)
                }
                if ((flat.hasChildren && !node.collapsed) || node.desc.isNotBlank() || isDescEditing || node.imagePath != null) {
                    val selfX = (flat.depth * 30 + 12).dp.toPx()
                    drawLine(guideColor, Offset(selfX, bulletY), Offset(selfX, size.height), strokeWidth = lineW)
                }
            }
            .padding(start = (flat.depth * 30).dp, top = 4.5.dp, bottom = 4.5.dp, end = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // 拖拽手柄默认不显示：长按圆点后出现，上下拖动换位（幕布样式）。
            var accumulated by remember { mutableStateOf(0f) }
            var dragActive by remember { mutableStateOf(false) }
            var moved by remember { mutableStateOf(false) }
            if (dragActive) {
                DragGripGlyph(tint = palette.hint, modifier = Modifier.padding(top = 10.dp), glyphSize = 18.dp)
                Spacer(Modifier.width(2.dp))
            }
            // 圆点始终画；待办时在圆点后、正文前再加一个复选框（对照官方 165955）。
            Box(
                Modifier
                    .size(24.dp)
                    .pointerInput(node.id, readOnly) {
                        // 阅读模式：圆点拖拽手柄禁用。
                        if (!readOnly) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    accumulated = 0f
                                    dragActive = true
                                    moved = false
                                },
                                onDragEnd = {
                                    dragActive = false
                                    // 长按圆点后未拖动：进入节点多选（对照 G22–G24）。
                                    if (!moved) onBulletLongPress(node)
                                },
                                onDragCancel = { dragActive = false },
                                onDrag = { _, dragAmount ->
                                    accumulated += dragAmount.y
                                    val threshold = 48f * density.density
                                    if (accumulated > threshold) {
                                        onMove(node, false)
                                        accumulated = 0f
                                        moved = true
                                    } else if (accumulated < -threshold) {
                                        onMove(node, true)
                                        accumulated = 0f
                                        moved = true
                                    }
                                }
                            )
                        }
                    }
                    // 官方点圆点没有按下底色：默认的 clickable 会在 24dp 方块上画灰色涟漪，
                    // 所以关掉 indication（点击和长按手势逻辑不变）。
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBulletClick(node) },
                contentAlignment = Alignment.Center
            ) {
                NodeBullet(
                    filled = flat.hasChildren,
                    collapsed = node.collapsed,
                    color = if (palette.isDark) palette.text else Color(0xFF636A70),
                    dotSize = 6.dp
                )
            }
            if (node.isTodo) {
                Spacer(Modifier.width(10.dp))
                TodoCheckbox(
                    checked = node.todoDone,
                    onClick = { onTodoToggle(node) },
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
            Spacer(Modifier.width(7.dp))
            // 图标 emoji
            if (!node.icon.isNullOrBlank()) {
                Text(node.icon!!, fontSize = fontSize.sp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
            }
            // 正文：挖空未揭示时显示遮罩文字，点按揭示；否则为可编辑文本框。
            val masked = node.clozeHidden && !clozeRevealed
            Column(
                Modifier
                    .weight(1f)
                    .clickable(enabled = multiSelecting) { onRowSelectToggle(node) }
            ) {
                if (masked) {
                    Text(
                        text = "•".repeat(textValue.text.length.coerceAtLeast(3)),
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
                } else if (readOnly) {
                    // 阅读模式：只读展示，不聚焦、不出光标、不弹键盘；匹配文字橙色高亮（对照官方图12）。
                    Text(
                        text = highlightSearchMatches(AnnotatedString(textValue.text), searchQuery),
                        style = textStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                } else {
                    // 软键盘删除键拦截：空文本时删节点（硬件键盘走 onKeyEvent；
                    // 软键盘删除不走 KeyEvent，见文件尾 BackspaceInterceptInput）。
                    BackspaceInterceptInput(
                        isEmpty = { textValue.text.isEmpty() },
                        onEmptyBackspace = { if (!readOnly) onBackspaceEmpty(node) }
                    ) {
                        BasicTextField(
                            value = textValue,
                            onValueChange = { if (!readOnly) { textValue = it; onEdit() } },
                            readOnly = readOnly,
                            textStyle = textStyle,
                            // 匹配文字橙色高亮（对照官方图12），不改原文。
                            visualTransformation = remember(searchQuery) {
                                VisualTransformation { input ->
                                    TransformedText(highlightSearchMatches(input, searchQuery), OffsetMapping.Identity)
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { onEnter(node, textValue.text) }),
                            decorationBox = { inner ->
                                // 空子节点占位“添加”（对照 122442）；根级空节点无占位；有图片的空节点不占位。
                                if (textValue.text.isEmpty() && flat.depth > 0 && node.imagePath == null) {
                                    Box {
                                        Text("添加", color = palette.hint, fontSize = fontSize.sp)
                                        inner()
                                    }
                                } else inner()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { if (it.isFocused) onFocus(node) }
                                .onKeyEvent { event ->
                                    // 回车由 keyboardActions.onNext 统一处理（软键盘与硬件键盘都走 IME），
                                    // 这里只处理空节点退格，避免一次回车新建两个节点。
                                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                    if (event.key == Key.Backspace && textValue.text.isEmpty()) {
                                        onBackspaceEmpty(node)
                                        true
                                    } else false
                                }
                                .clickable(enabled = enterTopicMode == 1 && flat.hasChildren && !isSelected) {
                                    onTextClickEnterTopic(node)
                                }
                        )
                    }
                }
                // 描述：非编辑时显示灰色文字（保持“第一行/全部”显示逻辑）；
                // 点描述进入行内编辑；编辑态即使为空也显示输入框（占位“添加描述”），
                // 退出后若为空则收起、不占行高。回车换行，不新建节点。
                if (isDescEditing) {
                    // 软键盘删除键拦截：描述删空后再按删除，先收起描述行并把焦点交回标题，
                    // 光标落到标题文字末尾，再按就删节点。
                    BackspaceInterceptInput(
                        isEmpty = { descText.isEmpty() },
                        onEmptyBackspace = {
                            if (!readOnly) {
                                onDescBlur(node)
                                onFocusAtEndChange(node.id)
                                runCatching { focusRequester.requestFocus() }
                            }
                        }
                    ) {
                        BasicTextField(
                            value = descText,
                            onValueChange = { if (!readOnly) { descText = it; onEdit() } },
                            readOnly = readOnly,
                            textStyle = TextStyle(
                                color = palette.hint,
                                fontSize = (bodySp - 2f).sp,
                                lineHeight = ((bodySp - 2f) * lineMult).sp
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                            decorationBox = { inner ->
                                if (descText.isEmpty()) {
                                    Box {
                                        Text("添加描述", color = palette.hint, fontSize = (bodySp - 2f).sp)
                                        inner()
                                    }
                                } else inner()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(descFocusRequester)
                                .onFocusChanged {
                                    descHasFocus = it.isFocused
                                    if (!it.isFocused) {
                                        // 延迟退出：切到另一节点描述时 onDescEdit 会先改状态，
                                        // 200ms 内焦点回到本框则不退出，避免误清。
                                        descBlurScope.launch {
                                            delay(200)
                                            if (!descHasFocus) onDescBlur(node)
                                        }
                                    }
                                }
                                .padding(top = 2.dp)
                        )
                    }
                } else if (node.desc.isNotBlank()) {
                    val descTextShown = if (descStylePref == 0) node.desc.lineSequence().first() else node.desc
                    Text(
                        text = highlightSearchMatches(AnnotatedString(descTextShown), searchQuery),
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
                // 表格：格子直接输入（单行，行高统一）。只读/多选时只显示文本。
                // 结构设置（加减行列/删表）走工具栏表格按钮打开的对话框，不再点表格进对话框。
                if (!node.tableJson.isNullOrBlank()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        tableData.rows.forEachIndexed { r, row ->
                            Row(Modifier.fillMaxWidth()) {
                                row.forEachIndexed { c, cell ->
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .border(1.dp, palette.divider)
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                    ) {
                                        if (readOnly || multiSelecting) {
                                            Text(
                                                cell.ifBlank { " " }, color = palette.text,
                                                fontSize = 13.sp, maxLines = 1
                                            )
                                        } else {
                                            BasicTextField(
                                                value = cell,
                                                onValueChange = { v ->
                                                    val rows = tableData.rows.map { it.toMutableList() }
                                                    rows[r][c] = v
                                                    val next = TableData(rows.map { it.toList() })
                                                    tableData = next
                                                    onTableCellChange(node, next)
                                                    onEdit()
                                                },
                                                singleLine = true,
                                                textStyle = TextStyle(color = palette.text, fontSize = 13.sp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { state ->
                                                        onTableCellFocus(node, r, c, state.isFocused)
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // 图片节点：按原始长宽比显示（官方约 180dp 宽、约占屏宽一半），
                // 大图/小图偏好改控制宽度，不再固定高度裁切；长按进入选中态可拖手柄调宽度。
                if (node.imagePath != null) {
                    BoxWithConstraints(Modifier.padding(top = 4.dp)) {
                        val colWidthDp = maxWidth.value
                        val defaultWidthDp = colWidthDp * if (imageSizePref == 1) 0.63f else 0.4f
                        // 拖动中的实时宽度；初始为已保存宽度或偏好默认。
                        var dragWidthDp by remember(node.id, node.imageWidthDp) {
                            mutableStateOf(node.imageWidthDp ?: defaultWidthDp)
                        }
                        // 未手动调过宽度时，跟随大小偏好默认宽度。
                        LaunchedEffect(imageSizePref) {
                            if (node.imageWidthDp == null) dragWidthDp = defaultWidthDp
                        }
                        val widthDp = dragWidthDp.coerceIn(100f, colWidthDp)
                        val selected = isImageResizing
                        Box {
                            Box(
                                Modifier
                                    .width(widthDp.dp)
                                    .aspectRatio(imageRatio)
                                    .then(
                                        if (selected) Modifier.border(
                                            2.dp,
                                            XiaobuColors.Primary,
                                            RoundedCornerShape(2.dp)
                                        ) else Modifier
                                    )
                                    .combinedClickable(
                                        onClick = { onImageClick(node) },
                                        onLongClick = { onImageLongPress(node) }
                                    )
                            ) {
                                AsyncImage(
                                    model = privateImageFile(context, node.imagePath!!),
                                    contentDescription = "节点图片",
                                    onSuccess = { state ->
                                        val drawable = state.result.drawable
                                        val w = drawable.intrinsicWidth
                                        val h = drawable.intrinsicHeight
                                        if (w > 0 && h > 0) imageRatio = w.toFloat() / h
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // 选中态手柄：右下角 22dp 蓝色圆角方块，半压在图片右下角外；拖动调宽度。
                            if (selected) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 11.dp, y = 11.dp)
                                        .size(22.dp)
                                        .background(
                                            XiaobuColors.Primary,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .pointerInput(node.id) {
                                            detectDragGestures(
                                                onDragEnd = { onImageResizeEnd(node, dragWidthDp) },
                                                onDragCancel = {
                                                    dragWidthDp =
                                                        node.imageWidthDp ?: defaultWidthDp
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragWidthDp = (dragWidthDp + dragAmount.x / density.density)
                                                        .coerceIn(100f, colWidthDp)
                                                }
                                            )
                                        }
                                )
                            }
                        }
                    }
                }
            }
            // 行尾：多选模式为复选框；有子节点的行右缘显示折叠三角（对照官方图7–图10），
            // ▾ 已展开 / ▸ 已折叠，点按只切换该节点；无子节点的行不显示。
            if (multiSelecting) {
                Box(
                    Modifier
                        .padding(top = 2.dp, start = 8.dp)
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (multiSelected) XiaobuColors.Primary else Color.Transparent)
                        .border(
                            1.5.dp,
                            if (multiSelected) XiaobuColors.Primary else XiaobuColors.Primary.copy(alpha = 0.5f),
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { onRowSelectToggle(node) },
                    contentAlignment = Alignment.Center
                ) {
                    if (multiSelected) {
                        CheckGlyph(tint = Color.White, glyphSize = 16.dp)
                    }
                }
            } else if (flat.hasChildren) {
                Box(
                    Modifier
                        .layout { measurable, _ ->
                            val p = measurable.measure(Constraints.fixed(20.dp.roundToPx(), 24.dp.roundToPx()))
                            layout(0, p.height) { p.place(0, 0) }
                        }
                        .clickable { onCollapseToggle(node) },
                    contentAlignment = Alignment.Center
                ) {
                    CollapseTriangleGlyph(expanded = !node.collapsed, tint = palette.hint, glyphSize = 18.dp)
                }
            }
        }
    }
}

/** 行尾浅灰竖栏：贴右边 20dp，行与行之间留 1dp 白缝（对照官方图 063323）。 */
private fun Modifier.rowEndStrip(dark: Boolean): Modifier = drawBehind {
    val w = 20.dp.toPx()
    val gap = 0.5.dp.toPx()
    drawRect(
        color = if (dark) Color.White.copy(alpha = 0.04f) else Color(0xFFFAFAFA),
        topLeft = Offset(size.width - w, gap),
        size = Size(w, size.height - 2 * gap)
    )
}

/** 编辑器顶栏：高 56dp，底部一条细分隔线。 */
@Composable
private fun EditorTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    val palette = LocalPalette.current
    Column(Modifier.background(palette.surface)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            navigationIcon()
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) { title() }
            actions()
        }
        Box(Modifier.fillMaxWidth().height(0.7.dp).background(palette.divider))
    }
}

/** 顶栏按钮：宽度按官方图标间距给定，高 48dp。 */
@Composable
private fun BarButton(width: Dp, label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(width = width, height = 48.dp)
            .semantics { contentDescription = label }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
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

// ---------- ⋯ 菜单浮动卡（对照 G10） ----------

/** ⋯ 菜单顶行三列：图标 + 文字，纵向居中。 */
@Composable
private fun RowScope.MenuTopAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon, contentDescription = label,
            tint = if (enabled) palette.icon else palette.hint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label, fontSize = 13.sp,
            color = if (enabled) palette.icon else palette.hint
        )
    }
}

/** ⋯ 菜单行：图标 + 文字 + 可选右侧 ›；danger 时文字与图标为红色。 */
@Composable
private fun MenuCardRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    danger: Boolean = false,
    trailingChevron: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val color = if (danger) XiaobuColors.Danger else palette.icon
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = color, modifier = Modifier.weight(1f))
        if (trailingChevron) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = palette.hint, modifier = Modifier.size(18.dp))
        }
    }
}

// ---------- Aa 二级菜单字形（对照 G33） ----------

/** 样式字形按钮：B / I / U / S̶ / H₁；选中态为浅灰圆角药丸底。 */
@Composable
private fun StyleGlyph(
    text: String,
    weight: FontWeight = FontWeight.Normal,
    style: FontStyle = FontStyle.Normal,
    active: Boolean = false,
    underline: Boolean = false,
    strike: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) palette.capsuleBg else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = 16.sp, fontWeight = weight, fontStyle = style, color = palette.text,
            textDecoration = when {
                underline -> TextDecoration.Underline
                strike -> TextDecoration.LineThrough
                else -> TextDecoration.None
            }
        )
    }
}

/** 描述图标（对照 G27）：三横线，中间一行缩进。 */
@Composable
private fun DescGlyphIcon(tint: Color, modifier: Modifier = Modifier) {
    // 官方形状（对照图一/图二）：顶部短横线靠左 + 左侧竖线 + 两条居中短横线。
    Canvas(modifier.size(20.dp)) {
        val stroke = 1.5.dp.toPx()
        drawLine(
            tint, Offset(size.width * 0.08f, size.height * 0.25f),
            Offset(size.width * 0.45f, size.height * 0.25f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        drawLine(
            tint, Offset(size.width * 0.10f, size.height * 0.42f),
            Offset(size.width * 0.10f, size.height * 0.78f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        drawLine(
            tint, Offset(size.width * 0.22f, size.height * 0.50f),
            Offset(size.width * 0.62f, size.height * 0.50f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        drawLine(
            tint, Offset(size.width * 0.22f, size.height * 0.75f),
            Offset(size.width * 0.62f, size.height * 0.75f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
    }
}

/** 降级 / 升级字形（对照 G9）：竖线 + 箭头，无横线。decrease=true 为降级（⇤）。 */
@Composable
private fun IndentGlyph(decrease: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val stroke = 1.5.dp.toPx()
        val midY = size.height / 2f
        // 官方实测（图二 171911，20dp 画布换算）：竖线在 0.12w（升级）/ 0.88w（降级），高 0.2h–0.8h；
        // 箭头尖在 0.27w / 0.73w，与竖线留约 0.15w 间隙，箭头根在 0.55w / 0.45w，头高 ±0.28h。
        // 原写法尖在 0.15w、竖线在 0.18w，箭头尖穿过竖线、两根斜线贴着竖线，画出来像 K。
        val barX = if (decrease) size.width * 0.12f else size.width * 0.88f
        drawLine(
            tint, Offset(barX, size.height * 0.2f), Offset(barX, size.height * 0.8f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        val tipX = if (decrease) size.width * 0.27f else size.width * 0.73f
        val baseX = if (decrease) size.width * 0.55f else size.width * 0.45f
        val tailX = if (decrease) size.width * 0.88f else size.width * 0.12f
        drawLine(tint, Offset(tipX, midY), Offset(tailX, midY), strokeWidth = stroke, cap = StrokeCap.Round)
        val headHalf = size.height * 0.28f
        drawLine(tint, Offset(tipX, midY), Offset(baseX, midY - headHalf), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(tipX, midY), Offset(baseX, midY + headHalf), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/** 全屏图片查看页右下角的黑色圆形按钮（对照官方图三，约 36dp）。 */
@Composable
private fun ViewerCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(36.dp)
            .background(Color.Black.copy(alpha = 0.85f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/**
 * 软键盘删除键拦截（Compose 1.7.0，BOM 2024.09.00）。
 *
 * 为什么不用 LocalTextInputService 包 TextInputService：1.7.0 的 CoreTextField 根本不读
 * 这个 CompositionLocal，它在内部自己创建 TextInputService（foundation 1.7.0
 * CoreTextField.kt 约 224 行），所以包一层 TextInputService 不会生效。
 *
 * 实际链路：软键盘删除键 → InputConnection.deleteSurroundingText(1, 0)
 * （部分输入法走 sendKeyEvent KEYCODE_DEL）→ RecordingInputConnection 转成
 * DeleteSurroundingTextCommand → EditProcessor 在空文本上是空操作，onValueChange
 * 不触发，所以空节点按删除没反应。拦截点是 1.7 的 InterceptPlatformTextInput：
 * 拦截器在输入法会话建立时拿到 request，把 createInputConnection 返回的连接包一层，
 * 在删除操作上先判断文本是否为空。
 *
 * 硬件键盘不走 InputConnection（走 View 按键分发 → Modifier.onKeyEvent），与这条路
 * 互斥，不会一次删除触发两次。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun BackspaceInterceptInput(
    isEmpty: () -> Boolean,
    onEmptyBackspace: () -> Unit,
    content: @Composable () -> Unit
) {
    InterceptPlatformTextInput(
        interceptor = PlatformTextInputInterceptor { request, nextHandler ->
            val wrapped = PlatformTextInputMethodRequest { outAttributes ->
                BackspaceInterceptConnection(
                    request.createInputConnection(outAttributes),
                    isEmpty,
                    onEmptyBackspace
                )
            }
            nextHandler.startInputMethod(wrapped)
        },
        content = content
    )
}

/** 包在输入法连接外层：空文本上向前删一个字符时消费掉并触发回调，其余原样透传。 */
private class BackspaceInterceptConnection(
    target: InputConnection,
    private val isEmpty: () -> Boolean,
    private val onEmptyBackspace: () -> Unit
) : InputConnectionWrapper(target, true) {
    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
        if (afterLength == 0 && beforeLength > 0 && isEmpty()) {
            onEmptyBackspace()
            return true
        }
        return super.deleteSurroundingText(beforeLength, afterLength)
    }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        if (afterLength == 0 && beforeLength > 0 && isEmpty()) {
            onEmptyBackspace()
            return true
        }
        return super.deleteSurroundingTextInCodePoints(beforeLength, afterLength)
    }

    override fun sendKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_DEL && isEmpty()) {
            onEmptyBackspace()
            return true
        }
        return super.sendKeyEvent(event)
    }
}
