@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.onSizeChanged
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
import com.xiaobu.app.ui.home.MenuIcons
import com.xiaobu.app.ui.home.lineIcon
import com.xiaobu.app.ui.AddCircleGlyph
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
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
import com.xiaobu.app.ui.settings.loadSecondaryToolbarKeys
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.ReminderUtil
import com.xiaobu.app.util.copyImageToPrivate
import com.xiaobu.app.util.formatDate
import com.xiaobu.app.util.formatEditTime
import com.xiaobu.app.util.getOrCreateTodayNote
import com.xiaobu.app.util.applyDailyNoteTemplate
import com.xiaobu.app.util.privateImageFile
import com.xiaobu.app.util.saveImagesToAlbum
import com.xiaobu.app.util.shareFile
import com.xiaobu.app.util.shareFiles
import com.xiaobu.app.util.shareText
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
/**
 * 查找结果（对照官方 EditorTitleBar / 编辑器 JS）：按“节点”为单位，一个节点一条，
 * 记正文与备注（描述）里各有几处匹配；上一个/下一个在节点之间跳。
 */
internal data class SearchMatch(val nodeId: String, val textCount: Int, val descCount: Int)

/** 查找匹配高亮色：官方实测约 #F8CEA2（淡橙底）。 */
private val SearchHighlightColor = Color(0xFFF8CEA2)

/** 按文档顺序（深度优先、同级按 order，折叠的也算）排列全部节点。 */
private fun docOrderNodes(all: List<Node>): List<Node> {
    val byParent = all.groupBy { it.parentId }.mapValues { (_, v) -> v.sortedBy { it.order } }
    val out = ArrayList<Node>(all.size)
    val seen = HashSet<String>()
    fun walk(pid: String?) {
        for (n in byParent[pid].orEmpty()) if (seen.add(n.id)) { out.add(n); walk(n.id) }
    }
    walk(null)
    return out
}

/** 官方用 RegExp(转义后的关键字, "gi")：纯文本、忽略大小写、不重叠。 */
private fun countIgnoreCase(text: String, q: String): Int {
    if (q.isEmpty()) return 0
    var c = 0
    var i = text.indexOf(q, 0, ignoreCase = true)
    while (i >= 0) { c++; i = text.indexOf(q, i + q.length, ignoreCase = true) }
    return c
}

/** 全文查找：正文 + 备注，忽略大小写；关键字为空（含纯空格也照搜）才不搜。 */
private fun findMatches(nodes: List<Node>, query: String): List<SearchMatch> {
    if (query.isEmpty()) return emptyList()
    val out = mutableListOf<SearchMatch>()
    for (n in docOrderNodes(nodes)) {
        val t = countIgnoreCase(n.text, query)
        val d = countIgnoreCase(n.desc, query)
        if (t + d > 0) out.add(SearchMatch(n.id, t, d))
    }
    return out
}

/** 只替换第一处（忽略大小写）；没有匹配返回 null。 */
private fun replaceFirstIgnoreCase(s: String, q: String, r: String): String? {
    val i = s.indexOf(q, 0, ignoreCase = true)
    return if (i < 0) null else s.replaceRange(i, i + q.length, r)
}

/** 给一段文字加查找高亮：每个匹配处淡橙底（VisualTransformation 用，不改原文）。 */
private fun highlightSearchMatches(text: AnnotatedString, query: String): AnnotatedString {
    if (query.isEmpty()) return text
    return buildAnnotatedString {
        append(text.text)
        var idx = text.text.indexOf(query, 0, ignoreCase = true)
        while (idx >= 0) {
            addStyle(SpanStyle(background = SearchHighlightColor), idx, idx + query.length)
            idx = text.text.indexOf(query, idx + query.length, ignoreCase = true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    nav: NavActions,
    docId: String,
    // 官方大纲 / 导图是同一个页面，进入的主题（drilledNodeId）共用：由 DocHost 提供。
    drillState: androidx.compose.runtime.MutableState<String?> =
        androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
) {
    val repo = App.repo
    val prefs = repo.prefs
    val palette = LocalPalette.current
    // 顶栏和底部胶囊图标：官方是近黑色。
    val barInk = if (palette.isDark) palette.icon else Color(0xFF1C1C1E)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ui = remember { EditorUi() }

    // 第一次数据库结果出来之前是 null：此时显示官方加载页，不要先闪出空白的“点击新增主题”再换成正文。
    // 注意：allNodes 必须是“读取时才取最新值”的委托属性（by），不能写成普通 val ——
    // 缩进 / 升级 / 移动等函数里的协程会在挂起之后再读 allNodes，普通 val 会一直是旧快照。
    val nodesHolder = repo.nodesOf(docId).collectAsState(initial = null as List<com.xiaobu.app.data.Node>?)
    val nodesLoaded by remember { androidx.compose.runtime.derivedStateOf { nodesHolder.value != null } }
    val allNodes: List<com.xiaobu.app.data.Node> by remember {
        androidx.compose.runtime.derivedStateOf { nodesHolder.value ?: emptyList() }
    }
    val fontSizePref by prefs.fontSize.collectAsState()
    val lineSpacingPref by prefs.lineSpacing.collectAsState()
    val markdownEnabled by prefs.markdownEnabled.collectAsState()
    val imageSizePref by prefs.imageSize.collectAsState()
    val descStylePref by prefs.descStyle.collectAsState()
    val fontFamilyPref by prefs.fontFamily.collectAsState()
    val outlineFamily = fontFamilyOf(fontFamilyPref)
    val enterTopicMode by prefs.enterTopicMode.collectAsState()
    val rememberPositionPref by prefs.rememberPosition.collectAsState()
    val toolbarOrderPref by prefs.toolbarOrder.collectAsState()
    val toolbarHiddenPref by prefs.toolbarHidden.collectAsState()

    // 官方文档加载页：读到文档之前显示转圈；文档不存在（被删等）显示失败页 + “返回”。
    // 标题输入框用 TextFieldValue（官方光标 / 光标手柄需要知道光标位置）；ui.titleText 仍是存库用的纯文本。
    LaunchedEffect(ui.titleText) {
        if (ui.titleField.text != ui.titleText) ui.titleField = TextFieldValue(ui.titleText, TextRange(ui.titleText.length))
    }
    val titleCursor = rememberOfficialCursor(ui.titleField, titleFontSizeSp(fontSizePref).toFloat())
    // 上次敲字的时间（毫秒）：退出编辑器时只等防抖保存真正需要的时间，
    // 没敲过字或超过 600ms 没敲字就立即返回，侧滑/返回键不再有 600ms 的“没反应”。
    var focusRootId by drillState
    LaunchedEffect(ui.focusedNodeId, ui.selectedNodeId) {
        (ui.focusedNodeId ?: ui.selectedNodeId)?.let { DocFocus.last[docId] = it }
    }
    // 退格删节点后焦点接力：上次删节点的时间（800ms 内键盘闪一下不算用户收键盘），
    // 以及光标要落到文字末尾的节点 id（删完接力到上一个节点 / 描述退回标题时用）。
    // 共用编辑区域（官方整个文档是一个可编辑区域）：唯一的行内输入框，换节点只换内容和位置。
    val activeEdit = remember { ActiveEdit() }
    val saveJobs = remember { HashMap<String, kotlinx.coroutines.Job>() }
    // 行内描述编辑：正在编辑描述的节点 id（null = 未编辑），对照官方图一/图二。
    // 官方：点工具栏“描述”图标刚进入笔记时，输入区先有一条浅灰长条底：0.3s 淡入、0.4s 时开始 0.3s 淡出（只剩光标）。
    LaunchedEffect(ui.descFlashNodeId) {
        if (ui.descFlashNodeId != null) {
            delay(400)
            ui.descFlashNodeId = null
        }
    }
    // 锁与导图页共用：锁上=阅读模式，打开=编辑模式
    var readOnly by remember(docId) { DocReadOnly.state(docId) }
    val searchFocusRequester = remember { FocusRequester() }
    // 二级菜单（Aa）里的按钮及顺序：与自定义工具栏页共用 SharedPreferences（toolbar_sub_order）。
    // 样式按钮也可以被拖进一级菜单，那时它们不在这个列表里、改由一级工具条显示。
    val subKeys = remember {
        loadSecondaryToolbarKeys(context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE))
    }
    var showSearch by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    // 查找匹配列表与当前匹配下标（对照官方图11/图12：继续/上下切换、替换当前）。
    // 展开/折叠菜单的锚点：胶囊第 3 个按钮在窗口中的位置（对照官方图6，菜单底贴其上方）。
    var searchReplaceMode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    // 键盘可见性：不用 WindowInsets.isImeVisible（未启用 edge-to-edge 时，API 30 以下
    // 设备用系统按钮收键盘后它不会回落为 false，导致光标和编辑工具栏残留）。
    // 改为监听窗口可见区域变化（adjustResize 下键盘弹起/收起都会触发布局）。
    val view = LocalView.current
    // 新建文档页（官方）：光标直接在标题上、弹键盘；编辑标题时键盘上方不显示底部功能栏。
    val titleFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    DisposableEffect(view) {
        val rect = android.graphics.Rect()
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            view.getWindowVisibleDisplayFrame(rect)
            val h = view.rootView.height
            ui.imeVisible = h - rect.bottom > h * 0.15f
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    val focusManager = LocalFocusManager.current
    // 官方：退出键盘后取消输入状态、不再显示光标（图一）。
    // 只处理 true -> false 的边沿：首次进入时键盘本来就没开，不做多余动作；
    // 图片选择器弹起时键盘也会收起，选图成功后回调会重新聚焦接回。
    // 正在编辑的表格格子（节点 id，行，列）；退出键盘/点标题/点描述时清空。
    // 声明放 LaunchedEffect 之前：退出键盘的边沿处理里要清它，声明在后会编译不过。
    LaunchedEffect(ui.imeVisible) {
        if (ui.imeVisible) {
            ui.hadIme = true
        } else if (ui.hadIme) {
            // 刚删过节点（800ms 内）：被删的输入框消失会让键盘闪一下，
            // 不是用户收键盘，不清焦点，光标留在上一个节点，删除才能继续。
            if (System.currentTimeMillis() - ui.lastDeleteAt < 800) return@LaunchedEffect
            ui.hadIme = false
            focusManager.clearFocus(force = true)
            ui.focusedNodeId = null
            ui.descEditingNodeId = null
            ui.focusedTableCell = null
        }
    }
    // 官方表格“操作”菜单：点行 / 列把手弹出
    // 格子内联编辑的最新内容（节点 id → 表格）；防抖写库前打开结构对话框时，
    // 对话框用这份最新内容初始化，避免 500ms 内的输入被旧库值覆盖。
    // 删表二次确认。
    // ---- v5 全量复刻（对照官方 4.3.3）：附件 / @文档 / 添加图标 / 列表标记 / 快捷键列表 / 导出与分享面板 /
    // 今日速记模板 / 恢复归档 / 新手引导 / 字号与荧光笔样式条 ----
    // 官方 @ / # 行内联想：在键盘上方的面板里选，查询词取自正文里触发符之后打的字。
    LaunchedEffect(ui.focusedNodeId) {
        if (ui.mention != null && ui.mention?.nodeId != ui.focusedNodeId) { ui.mention = null; ui.mentionQuery = "" }
    }
    // 多选：H1/H2/H3/T 弹窗 + Aa 格式栏位置（弹窗贴在格式栏上方）。
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val listState = rememberLazyListState()
    val undoStack = remember { ArrayDeque<List<Node>>() }
    val redoStack = remember { ArrayDeque<List<Node>>() }

    val bodySp = bodyFontSizeSp(fontSizePref)
    val lineMult = lineHeightMultiplier(lineSpacingPref)
    val visible = remember(allNodes, focusRootId) { flattenNodes(allNodes, focusRootId) }
    // 官方 focusWithoutScroll：焦点交接前先看目标节点在不在可见区，不在就先滚过去再聚焦。
    // 这边列表是懒加载，目标行不在屏幕上就根本没有输入框，焦点交接会落空（光标消失、键盘收起）。
    val visibleLatest = rememberUpdatedState(visible)
    LaunchedEffect(ui.focusAtEndNodeId, ui.scrollToNodeId) {
        val id = ui.scrollToNodeId ?: ui.focusAtEndNodeId ?: return@LaunchedEffect
        repeat(10) {
            val vi = visibleLatest.value.indexOfFirst { it.node.id == id }
            if (vi >= 0) {
                val info = listState.layoutInfo
                val item = info.visibleItemsInfo.firstOrNull { it.key == id }
                if (item == null) {
                    // 第 0 项是标题块，节点从第 1 项开始；目标放在视口上方约 1/4 处。
                    runCatching { listState.scrollToItem(vi + 1, -(info.viewportSize.height / 4)) }
                } else {
                    val bottom = info.viewportEndOffset - info.afterContentPadding
                    val over = item.offset + item.size - bottom
                    if (over > 0) listState.dispatchRawDelta(over.toFloat())
                    else if (item.offset < info.viewportStartOffset) {
                        listState.dispatchRawDelta((item.offset - info.viewportStartOffset).toFloat())
                    }
                }
                if (ui.scrollToNodeId == id) ui.scrollToNodeId = null
                return@LaunchedEffect
            }
            delay(50)
        }
    }
    // 折叠 / 展开动画（官方 collapse / extend，见文件尾 FoldAnim）。
    val foldAnimRef = rememberUpdatedState(ui.foldAnim)
    val visibleRef = rememberUpdatedState(visible)
    val selectedNode = allNodes.firstOrNull { it.id == ui.selectedNodeId }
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
        ui.doc = repo.getDoc(docId)
        ui.docMissing = ui.doc == null
        // 官方：新建文档（标题为空、一个主题都没有）进来时，光标直接落在标题上并弹出键盘，
        // 正文是灰色的“点击新增主题”；点它才建第一个主题（这时才出现黑圆点）。
        // 旧版这里会自动补一个空节点，所以新建后先看到圆点、没有键盘。
        if (ui.doc?.title.isNullOrBlank() && repo.nodesOfNow(docId).isEmpty()) {
            ui.focusTitleOnOpen = true
        }
    }
    // 标题输入框进入组合后再聚焦（最多重试 ~1 秒），然后弹键盘。
    LaunchedEffect(ui.focusTitleOnOpen, ui.titleLoaded) {
        if (!ui.focusTitleOnOpen || !ui.titleLoaded) return@LaunchedEffect
        for (i in 0 until 10) {
            if (runCatching { titleFocus.requestFocus() }.isSuccess) break
            delay(100)
        }
        keyboardController?.show()
        ui.focusTitleOnOpen = false
    }
    // 官方：进文档默认不显示输入光标（图 172619），点页面才出现光标；
    // 退出键盘后光标消失、回到无光标界面。所以进文档不自动聚焦/选中上次节点，
    // 只加载标题；lastNodeId 仍随焦点变化写库，但进文档时不再用它恢复焦点。
    LaunchedEffect(ui.doc) {
        val d = ui.doc ?: return@LaunchedEffect
        if (!ui.titleLoaded) {
            ui.titleText = d.title
            ui.titleLoaded = true
        }
    }
    // 标题防抖保存
    LaunchedEffect(ui.titleText) {
        if (!ui.titleLoaded) return@LaunchedEffect
        delay(500)
        val d = ui.doc ?: return@LaunchedEffect
        if (ui.titleText != d.title) {
            repo.updateDoc(d.copy(title = ui.titleText))
            ui.doc = d.copy(title = ui.titleText)
        }
    }
    // 记住浏览位置（只写 lastNodeId，不刷新 updatedAt）
    LaunchedEffect(ui.focusedNodeId) {
        val fid = ui.focusedNodeId ?: return@LaunchedEffect
        if (!rememberPositionPref) return@LaunchedEffect
        val d = repo.getDoc(docId) ?: return@LaunchedEffect
        if (d.lastNodeId != fid) repo.docs.update(d.copy(lastNodeId = fid))
    }

    // ---- v5：@文档引用标题缓存 ----
    LaunchedEffect(allNodes) {
        val ids = allNodes.mapNotNull { it.refDocId }.distinct()
        val missing = ids.filter { it !in ui.refTitles }
        if (missing.isNotEmpty()) {
            val found = withContext(Dispatchers.IO) {
                missing.mapNotNull { id -> repo.getDoc(id)?.let { id to it.title.ifBlank { "无标题" } } }
            }
            ui.refTitles = ui.refTitles + found
        }
    }
    // ---- v5：恢复归档 ----
    // 进入时：有上次异常退出留下的归档且内容与库不同 → 弹恢复；相同则静默清除。
    // 编辑后：3 秒防抖写快照。正常退出（exitEditor / 页面销毁）清除。
    LaunchedEffect(docId) {
        val arch = repo.recoveryOf(docId)
        if (arch != null) {
            val current = com.xiaobu.app.util.Json.nodesToJson(repo.nodesOfNow(docId))
            if (arch.snapshotJson != current) ui.recoveryArchive = arch else repo.clearRecovery(docId)
        }
        if (!DailyNotePrefs.guideDone()) ui.showGuide = true
    }
    LaunchedEffect(allNodes) {
        if (allNodes.isEmpty()) return@LaunchedEffect
        val json = com.xiaobu.app.util.Json.nodesToJson(allNodes)
        if (ui.recoveryBaseline == null) {
            ui.recoveryBaseline = json // 首次加载的内容不算“未保存修改”
            return@LaunchedEffect
        }
        if (json == ui.recoveryBaseline) return@LaunchedEffect
        delay(3000)
        repo.saveRecovery(docId, ui.doc?.title ?: ui.titleText, allNodes)
    }
    DisposableEffect(docId) {
        onDispose {
            val id = docId
            kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                runCatching { App.repo.clearRecovery(id) }
            }
        }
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
            ui.selectedNodeId = created.id
            ui.focusedNodeId = created.id
            ui.focusAtEndNodeId = created.id
        }
    }

    fun addChild(node: Node) {
        scope.launch {
            pushSnapshot()
            val created = repo.addNode(docId, node.id, childrenOf(allNodes, node.id).size, "")
            if (node.collapsed) repo.updateNode(node.copy(collapsed = false))
            repo.refreshDocStats(docId)
            ui.selectedNodeId = created.id
            ui.focusedNodeId = created.id
            ui.focusAtEndNodeId = created.id
        }
    }

    fun addRootNode() {
        scope.launch {
            // 官方 last-node：聚焦页里加在该主题的最后一个子节点，否则加在顶级最后。
            val created = repo.addNode(docId, focusRootId, childrenOf(allNodes, focusRootId).size, "")
            repo.refreshDocStats(docId)
            ui.selectedNodeId = created.id
            ui.focusedNodeId = created.id
            ui.focusAtEndNodeId = created.id
        }
    }

    fun deleteNode(node: Node) {
        scope.launch {
            pushSnapshot()
            repo.deleteNode(node)
            if (ui.selectedNodeId == node.id) ui.selectedNodeId = null
            if (ui.focusedNodeId == node.id) ui.focusedNodeId = null
            repo.refreshDocStats(docId)
            renumber(node.parentId)
        }
    }

    /**
     * 把节点挪到 newParentId 下的 newIndex 位置，并把新旧两边的兄弟顺序一次性理顺，
     * 所有改动合成一次事务写库（列表只刷新一次，不会出现“先缩进、再重排”的中间帧）。
     * 一律从最新的 allNodes 里取节点，不用调用时捕获的旧副本，避免把刚输入的文字覆盖回去。
     */
    suspend fun reparentBatch(cur: Node, newParentId: String?, newIndex: Int, expandId: String? = null) {
        val nodes = allNodes
        val out = LinkedHashMap<String, Node>()
        childrenOf(nodes, cur.parentId).filter { it.id != cur.id }.forEachIndexed { i, n ->
            if (n.order != i) out[n.id] = n.copy(order = i)
        }
        val newSibs = childrenOf(nodes, newParentId).filter { it.id != cur.id }.toMutableList()
        val ins = newIndex.coerceIn(0, newSibs.size)
        newSibs.add(ins, cur.copy(parentId = newParentId))
        newSibs.forEachIndexed { i, n ->
            val base = out[n.id] ?: n
            if (n.id == cur.id) out[n.id] = cur.copy(parentId = newParentId, order = i)
            else if (base.order != i) out[n.id] = base.copy(order = i)
        }
        if (expandId != null) {
            val e = out[expandId] ?: nodes.firstOrNull { it.id == expandId }
            if (e != null && e.collapsed) out[expandId] = e.copy(collapsed = false)
        }
        repo.updateNodes(out.values.toList())
    }

    fun indentNode(node: Node) {
        scope.launch {
            val nodes = allNodes
            // 取库里最新的这一条（刚输入的文字已经写库），不用界面快照，避免覆盖回旧文字。
            val cur = repo.nodes.getById(node.id) ?: return@launch
            val siblings = childrenOf(nodes, cur.parentId)
            val idx = siblings.indexOfFirst { it.id == cur.id }
            if (idx <= 0) {
                toast("已经是同级第一个，无法缩进")
                return@launch
            }
            pushSnapshot()
            val prev = siblings[idx - 1]
            reparentBatch(cur, prev.id, childrenOf(nodes, prev.id).size, expandId = prev.id)
        }
    }

    fun outdentNode(node: Node) {
        scope.launch {
            val nodes = allNodes
            // 取库里最新的这一条（刚输入的文字已经写库），不用界面快照，避免覆盖回旧文字。
            val cur = repo.nodes.getById(node.id) ?: return@launch
            val parentId = cur.parentId ?: run {
                toast("已经是顶级主题，无法提升")
                return@launch
            }
            val parent = nodes.firstOrNull { it.id == parentId } ?: return@launch
            pushSnapshot()
            val grandSiblings = childrenOf(nodes, parent.parentId)
            val parentIdx = grandSiblings.indexOfFirst { it.id == parent.id }
            reparentBatch(cur, parent.parentId, parentIdx + 1)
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

    /** 文字防抖 500ms 写库。任务按节点各自一份，不随“当前编辑的是哪个节点”取消，换节点时不会丢字。 */
    fun scheduleTextSave(id: String, text: String) {
        saveJobs[id]?.cancel()
        saveJobs[id] = scope.launch {
            delay(500)
            saveJobs.remove(id)
            val n = repo.nodes.getById(id) ?: return@launch
            if (n.text != text) repo.updateNode(n.copy(text = text))
        }
    }

    /** 节点被删 / 被合并时，丢掉它没写库的文字和排队的保存任务。 */
    fun dropPending(id: String) {
        saveJobs.remove(id)?.cancel()
        activeEdit.pending.remove(id)
    }

    /** 点按 / 长按某行文字：共用输入框接手，光标放在 sel。 */
    fun activateNode(node: Node, sel: TextRange) {
        if (readOnly || ui.multiSelecting) return
        val t = activeEdit.pending[node.id] ?: node.text
        activeEdit.value = TextFieldValue(t, TextRange(sel.start.coerceIn(0, t.length), sel.end.coerceIn(0, t.length)))
        activeEdit.nodeId = node.id
        ui.selectedNodeId = node.id
        ui.focusedNodeId = node.id
        ui.descEditingNodeId = null
        ui.resizingImageNodeId = null
    }

    /** 回车。对照官方 handleEnter（vendors js）：
     *  0. 空的待办节点：回车 = 取消待办（去掉复选框），不新建；
     *  1. 聚焦页的根节点：在它下面最前面新建一个空子节点；
     *  2. 空节点（没字、没描述、没图、没表格）且是父节点的最后一个子节点（父不是聚焦页根）：升一级，不新建；
     *  3. 光标在文字中间 / 最前面：以光标为界拆成两个节点——光标前的文字放到上面新建的节点
     *     （继承待办 / 字号 / 颜色 / 荧光笔 / 提醒 / 图标），原节点（连同子节点）留后半段并清掉提醒 / 图标、待办回到未完成；
     *     光标在最前面时焦点去新建的空节点，否则落到原节点开头；
     *  4. 光标在末尾：有展开的子节点 → 新节点作第一个子节点，否则作下一个兄弟；待办状态继承（未完成）。 */
    fun enterNode(node: Node, text: String, selStart: Int, selEnd: Int) {
        if (readOnly) return
        scope.launch {
            val all = repo.nodes.nodesOfNow(docId)
            val base = all.firstOrNull { it.id == node.id } ?: return@launch
            val noExtra = base.desc.isBlank() && base.imagePath.isNullOrBlank() && base.tableJson.isNullOrBlank()
            // 这个节点此刻输入框里的最新文字（还没写库的也算）。
            val s0 = selStart.coerceIn(0, text.length)
            val e0 = selEnd.coerceIn(s0, text.length)

            // 0. 空待办：取消待办
            if (text.isEmpty() && base.isTodo) {
                pushSnapshot()
                repo.updateNode(base.copy(text = "", isTodo = false, todoDone = false))
                activeEdit.pending[base.id] = ""
                return@launch
            }

            suspend fun insertAt(parentId: String?, pos: Int, t: String): Node {
                val sibs = childrenOf(repo.nodes.nodesOfNow(docId), parentId)
                sibs.drop(pos).forEach { repo.updateNode(it.copy(order = it.order + 1)) }
                return repo.addNode(docId, parentId, pos, t)
            }

            // 1. 聚焦页根节点
            if (base.id == focusRootId) {
                pushSnapshot()
                if (base.text != text) repo.updateNode(base.copy(text = text))
                activeEdit.pending[base.id] = text
                val created = insertAt(base.id, 0, "")
                if (base.isTodo) repo.updateNode(created.copy(isTodo = true))
                repo.refreshDocStats(docId)
                ui.selectedNodeId = created.id
                ui.focusedNodeId = created.id
                ui.focusAtEndNodeId = created.id
                return@launch
            }

            val sibs = childrenOf(all, base.parentId)
            val selfIdx = sibs.indexOfFirst { it.id == base.id }.coerceAtLeast(0)

            // 2. 空的最后一个子节点：升一级
            if (text.isEmpty() && noExtra && base.parentId != null && base.parentId != focusRootId &&
                selfIdx == sibs.size - 1
            ) {
                activeEdit.pending[base.id] = ""
                outdentNode(base)
                return@launch
            }

            // 3. 光标不在末尾：拆成两个节点
            if (e0 < text.length) {
                pushSnapshot()
                val before = text.substring(0, s0)
                val after = text.substring(e0)
                val created = insertAt(base.parentId, selfIdx, before)
                repo.updateNode(
                    created.copy(
                        isTodo = base.isTodo, todoDone = base.todoDone, remindAt = base.remindAt, icon = base.icon,
                        sizeLevel = base.sizeLevel, textColor = base.textColor,
                        highlight = base.highlight, hlColor = base.hlColor
                    )
                )
                val fresh = repo.nodes.getById(base.id) ?: base
                repo.updateNode(
                    fresh.copy(text = after, todoDone = false, remindAt = null, icon = null)
                )
                repo.refreshDocStats(docId)
                if (s0 == 0 && e0 == 0) {
                    ui.selectedNodeId = created.id
                    ui.focusedNodeId = created.id
                    ui.focusAtEndNodeId = created.id
                } else {
                    // 光标落到原节点开头；输入框还在这个节点上，直接改它的内容和光标。
                    activeEdit.pending[base.id] = after
                    activeEdit.value = TextFieldValue(after, TextRange(0))
                    activeEdit.nodeId = base.id
                    ui.selectedNodeId = base.id
                    ui.focusedNodeId = base.id
                }
                return@launch
            }

            // 4. 光标在末尾：新建节点
            pushSnapshot()
            if (base.text != text) repo.updateNode(base.copy(text = text))
            activeEdit.pending[base.id] = text
            val hasOpenChildren = all.any { it.parentId == base.id } && !base.collapsed
            val created = if (hasOpenChildren) insertAt(base.id, 0, "") else insertAt(base.parentId, selfIdx + 1, "")
            if (base.isTodo) repo.updateNode(created.copy(isTodo = true))
            repo.refreshDocStats(docId)
            ui.selectedNodeId = created.id
            ui.focusedNodeId = created.id
            ui.focusAtEndNodeId = created.id
        }
    }

    /** 退格交接：官方是一次 DOM 操作里把光标换到目标节点。这里同一步里把共用输入框的内容、
     *  所属节点、焦点全部换好（不再分两帧由效果去换），之后才去改库。caret 超出文字长度时落在末尾。 */
    fun handOff(target: Node, text: String, caret: Int) {
        activeEdit.value = TextFieldValue(text, TextRange(caret.coerceIn(0, text.length)))
        activeEdit.nodeId = target.id
        ui.selectedNodeId = target.id
        ui.focusedNodeId = target.id
    }

    /** 节点开头按退格（光标在最前面）。对照官方 mergeToPrevNode / mergeNodeToOther：
     *  - 有上一个兄弟：本节点有子节点 / 描述 / 图片 / 表格 → 什么都不做（不会连子节点一起删）；
     *    否则本节点没字 → 直接删，光标回到“上一个可见节点”末尾；有字 → 并到上一个兄弟末尾，
     *    光标停在接缝处。
     *  - 没有上一个兄弟：只有“完全空”的节点（没字、没子节点、没描述、没图片、没表格）才删，
     *    光标回到父节点末尾，顶级节点回到标题；其余什么都不做。
     *  - 全文档只剩 1 个节点时不删。
     *  node.text 传入的是输入框里的实时文字（防抖还没写库）。 */
    fun backspaceEmpty(node: Node) {
        if (allNodes.size <= 1) return
        val cur = allNodes.firstOrNull { it.id == node.id } ?: return
        val live = node.text
        val hasChildren = allNodes.any { it.parentId == cur.id }
        val hasExtra = cur.desc.isNotBlank() || !cur.tableJson.isNullOrBlank() || !cur.imagePath.isNullOrBlank()
        val isFocusRoot = node.id == focusRootId
        val siblings = childrenOf(allNodes, cur.parentId)
        val sibIdx = siblings.indexOfFirst { it.id == cur.id }
        val prevSib = siblings.getOrNull(sibIdx - 1)
        val idx = visible.indexOfFirst { it.node.id == cur.id }
        val prev = if (idx > 0) visible[idx - 1].node else null
        val parentId = cur.parentId

        if (isFocusRoot) {
            // 聚焦页的根节点（本页标题行）：只有完全空才删，删后回到上一级（顶级则回全部）。
            if (hasChildren || hasExtra || live.isNotEmpty()) return
            ui.lastDeleteAt = System.currentTimeMillis()
            val tops = allNodes.filter { it.parentId == null }.sortedBy { it.order }
            val i = tops.indexOfFirst { it.id == cur.id }
            val topPrev = if (parentId == null) (if (i > 0) tops[i - 1] else tops.getOrNull(i + 1)) else null
            scope.launch {
                pushSnapshot()
                dropPending(cur.id)
                repo.deleteNode(cur)
                repo.refreshDocStats(docId)
                focusRootId = parentId
                ui.selectedNodeId = topPrev?.id ?: parentId
                ui.focusedNodeId = topPrev?.id ?: parentId
                ui.focusAtEndNodeId = topPrev?.id ?: parentId
            }
            return
        }

        if (prevSib != null) {
            if (hasChildren || hasExtra) return
            ui.lastDeleteAt = System.currentTimeMillis()
            if (live.isEmpty()) {
                // 空节点：删掉，光标到上一个可见节点末尾。先交焦点、再删库。
                if (prev != null) {
                    handOff(prev, activeEdit.pending[prev.id] ?: prev.text, Int.MAX_VALUE)
                    ui.focusAtEndNodeId = prev.id
                }
                scope.launch {
                    pushSnapshot()
                    dropPending(cur.id)
                    repo.deleteNode(cur)
                    repo.refreshDocStats(docId)
                }
            } else {
                // 有字：并到上一个兄弟末尾，光标停在接缝（= 原来上一个兄弟文字末尾）。
                val prevText = activeEdit.pending[prevSib.id] ?: prevSib.text
                val merged = prevText + live
                // 合并后的文字先放进输入框和“未写库”记录里：库回写之前再按退格也是在合并后的文字上删，
                // 不会被旧文字覆盖。光标停在接缝处。
                activeEdit.pending[prevSib.id] = merged
                handOff(prevSib, merged, prevText.length)
                ui.scrollToNodeId = prevSib.id
                scope.launch {
                    pushSnapshot()
                    saveJobs.remove(prevSib.id)?.cancel()
                    repo.updateNode(prevSib.copy(text = merged))
                    dropPending(cur.id)
                    repo.deleteNode(cur)
                    repo.refreshDocStats(docId)
                }
            }
            return
        }

        // 没有上一个兄弟：只有完全空的节点才删。
        if (hasChildren || hasExtra || live.isNotEmpty()) return
        ui.lastDeleteAt = System.currentTimeMillis()
        if (parentId != null && prev != null) {
            handOff(prev, activeEdit.pending[prev.id] ?: prev.text, Int.MAX_VALUE)
            ui.focusAtEndNodeId = prev.id
        }
        scope.launch {
            pushSnapshot()
            dropPending(cur.id)
            repo.deleteNode(cur)
            repo.refreshDocStats(docId)
            if (parentId == null) {
                // 顶级第一个节点：光标回到标题（官方 titleEditor.focus）。
                ui.selectedNodeId = null
                ui.focusedNodeId = null
                var n = 0
                while (n < 10 && runCatching { titleFocus.requestFocus() }.isFailure) {
                    delay(50)
                    n++
                }
            }
        }
    }

    fun exitEditor() {
        // 只等防抖保存真正需要的时间：上次敲字超过 600ms，防抖早已落盘，立即返回；
        // 刚敲过字才等剩余时间（最多 600ms），保证最后一笔不丢。
        val waitMs = (600L - (System.currentTimeMillis() - ui.lastEditAt)).coerceIn(0L, 600L)
        scope.launch {
            if (waitMs > 0) delay(waitMs)
            val d = repo.getDoc(docId)
            if (d != null) {
                if (ui.titleText != d.title) repo.updateDoc(d.copy(title = ui.titleText))
                repo.refreshDocStats(docId)
                repo.saveVersion(repo.getDoc(docId) ?: d)
            }
            // 正常退出：清掉恢复归档（只有异常退出留下的归档才会在下次进入时提示恢复）。
            repo.clearRecovery(docId)
            nav.back()
        }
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
    // 官方上传图片流程：自绘相册页（相机胶卷 / 拍摄 / 预览 / 编辑 / 已完成）。
    if (ui.showImagePicker) {
        ImagePickerFlow(
            onDismiss = {
                ui.showImagePicker = false
                ui.pendingImageNodeId = null
            },
            onDone = { paths ->
                ui.showImagePicker = false
                val nid = ui.pendingImageNodeId
                ui.pendingImageNodeId = null
                if (nid != null && paths.isNotEmpty()) {
                    scope.launch {
                        val n = repo.nodesOfNow(docId).firstOrNull { it.id == nid }
                        if (n != null) {
                            // 第一张挂在当前节点；其余按选择顺序依次在它后面新建同级节点，各挂一张。
                            repo.updateNode(n.copy(imagePath = paths.first()))
                            var index = childrenOf(repo.nodesOfNow(docId), n.parentId).indexOfFirst { it.id == n.id } + 1
                            for (extra in paths.drop(1)) {
                                val created = repo.addNode(docId, n.parentId, index, "")
                                repo.updateNode(created.copy(imagePath = extra))
                                index++
                            }
                            repo.refreshDocStats(docId)
                        }
                        // 上传后光标回到该节点标题框（圆点后面直接打字）。
                        ui.selectedNodeId = nid
                        ui.focusedNodeId = nid
                    }
                }
            }
        )
    }

    // ---------- 文件（附件）选择：官方“文件”面板 → 选择文件，最大 50M ----------
    val attachPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val nid = ui.attachPickNode?.id
        ui.attachPickNode = null
        if (uri == null || nid == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val name = com.xiaobu.app.util.Attachments.displayName(context, uri)
            var size = -1L
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val i = c.getColumnIndex(android.provider.OpenableColumns.SIZE)
                        if (i >= 0 && !c.isNull(i)) size = c.getLong(i)
                    }
                }
            } catch (_: Exception) {
            }
            if (size > 50L * 1024 * 1024) {
                withContext(Dispatchers.Main) { toast("文件超过 50M，无法添加") }
                return@launch
            }
            val item = com.xiaobu.app.util.Attachments.copyToPrivate(context, uri, name)
            if (item == null) {
                withContext(Dispatchers.Main) { toast("文件添加失败") }
                return@launch
            }
            val n = repo.nodesOfNow(docId).firstOrNull { it.id == nid }
            if (n != null) {
                val list = com.xiaobu.app.util.Attachments.decode(n.attachments) + item
                repo.updateNode(n.copy(attachments = com.xiaobu.app.util.Attachments.encode(list)))
                ui.edited = true
                withContext(Dispatchers.Main) { ui.attachNode = n.copy(attachments = com.xiaobu.app.util.Attachments.encode(list)) }
            }
        }
    }

    /** 删除节点上的一个附件（同时删私有目录里的文件）。 */
    fun removeAttachment(node: Node, item: com.xiaobu.app.util.AttachmentItem) {
        scope.launch {
            val list = com.xiaobu.app.util.Attachments.decode(node.attachments).filter { it.path != item.path }
            val json = com.xiaobu.app.util.Attachments.encode(list)
            val fresh = repo.nodesOfNow(docId).firstOrNull { it.id == node.id } ?: node
            repo.updateNode(fresh.copy(attachments = json.ifBlank { null }))
            com.xiaobu.app.util.Attachments.file(context, item).delete()
            ui.edited = true
            ui.attachNode = fresh.copy(attachments = json)
            ui.previewAttachment = null
        }
    }

    // ---------- 图片类导出：先进预览页（官方 editor_export_fragment_layout） ----------
    fun openImagePreview(kind: String) {
        val d = ui.doc ?: return
        val mode = if (kind == "mindmap") "mindimage" else kind
        val pTitle = if (mode == "mindimage") "思维导图图片" else "大纲图片"
        ui.exportPreview = ExportPreviewState(pTitle, null, mode)
        scope.launch {
            try {
                val files = withContext(Dispatchers.IO) {
                    val src = if (ui.exportHideCloze) applyHideCloze(allNodes) else allNodes
                    when (mode) {
                        "longimage" -> listOf(ExportUtil.exportLongImage(context, d, src))
                        "multiimage" -> com.xiaobu.app.util.ExportMore.exportMultiImageFiles(context, d, src)
                        else -> listOf(
                            MindExport.exportImage(
                                context, d.title, src,
                                MindStyle.load(context, docId), MindExtras.load(context, docId),
                                prefs.hideWatermark.value
                            )
                        )
                    }
                }
                ui.exportPreview = ExportPreviewState(pTitle, files, mode)
            } catch (e: Exception) {
                ui.exportPreview = null
                toast("导出失败，请稍后重试！")
            }
        }
    }

    // ---------- 导出 ----------
    fun doExport(kind: String) {
        val d = ui.doc ?: return
        if (kind == "text") {
            // 分享为文本：直接走系统分享面板，不生成文件。
            shareText(context, ExportUtil.buildMarkdown(d, allNodes), "分享文本")
            return
        }
        if (kind == "longimage" || kind == "multiimage" || kind == "mindimage" || kind == "mindmap") {
            openImagePreview(kind)
            return
        }
        scope.launch {
            val (file, mime, title) = withContext(Dispatchers.IO) {
                // “隐藏全部挖空内容”：PDF 与图片导出时把挖空文字换成方块。
                val hide = ui.exportHideCloze
                fun src(): List<Node> = if (hide) applyHideCloze(allNodes) else allNodes
                val docxMime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                when (kind) {
                    "pdf", "mindpdf" -> Triple(ExportUtil.exportPdf(context, d, src()), "application/pdf", "导出 PDF")
                    "word", "docx" -> Triple(ExportUtil.exportWord(context, d, src()), docxMime, "导出 Word")
                    "longimage" -> Triple(ExportUtil.exportLongImage(context, d, src()), "image/png", "导出长图")
                    "multiimage" -> {
                        val f = com.xiaobu.app.util.ExportMore.exportMultiImages(context, d, src())
                        Triple(f, if (f.extension == "zip") "application/zip" else "image/png", "导出多图")
                    }
                    "mindmap", "mindimage" -> Triple(
                        ExportUtil.exportMindMapImage(
                            context, src(), MindMapThemes[0], true,
                            bodyFontSizeSp(fontSizePref), d.title
                        ),
                        "image/png", "导出思维导图图片"
                    )
                    "svg" -> Triple(
                        com.xiaobu.app.util.ExportMore.exportMindMapSvg(
                            context, src(), MindMapThemes[0], true, bodyFontSizeSp(fontSizePref), d.title
                        ),
                        "image/svg+xml", "导出思维导图 SVG"
                    )
                    "xmind" -> Triple(com.xiaobu.app.util.ExportMore.exportXmind(context, d, src()), "application/zip", "导出 XMind")
                    "opml" -> Triple(com.xiaobu.app.util.ExportMore.exportOpml(context, d, src()), "text/x-opml", "导出 OPML")
                    "freemind" -> Triple(com.xiaobu.app.util.ExportMore.exportFreeMind(context, d, src()), "text/xml", "导出 FreeMind")
                    "html" -> Triple(com.xiaobu.app.util.ExportMore.exportHtml(context, d, src()), "text/html", "导出 HTML")
                    else -> Triple(ExportUtil.exportMarkdown(context, d, src()), "text/markdown", "导出 Markdown")
                }
            }
            shareFile(context, file, mime, title)
        }
    }

    /** 添加到桌面（与导图页同款实现）：API 26+ 请求固定快捷方式。 */
    fun addToDesktop() {
        val d = ui.doc ?: return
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
            .filter { it.isNotEmpty() && it in ToolbarLabels }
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
                ui.showStylePanel = !ui.showStylePanel
                ui.fontExpanded = ui.showStylePanel
            }
            "desc" -> {
                val n = requireSelected() ?: return
                // 行内描述编辑：直接在节点标题下方输入，不弹对话框。
                // 官方 editNote：笔记已聚焦时再点，回到节点正文。
                if (!ui.multiSelecting) {
                    val opening = ui.descEditingNodeId != n.id
                    ui.descEditingNodeId = if (opening) n.id else null
                    ui.descFlashNodeId = if (opening) n.id else null
                }
            }
            "image" -> {
                // 官方：不用先打字/先选节点，直接传图；上传后光标回圆点后面打字。
                val n = selectedNode
                    ?: allNodes.firstOrNull { it.id == ui.focusedNodeId }
                    ?: visible.firstOrNull()?.node
                if (n != null) {
                    ui.pendingImageNodeId = n.id
                    ui.showImagePicker = true
                } else {
                    // 文档一个节点都没有：先建一个根节点再挂图。
                    scope.launch {
                        val created = repo.addNode(docId, null, childrenOf(allNodes, null).size, "")
                        repo.refreshDocStats(docId)
                        ui.selectedNodeId = created.id
                        ui.focusedNodeId = created.id
                        ui.pendingImageNodeId = created.id
                        ui.showImagePicker = true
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
                // 官方 insertTable：直接插入 3 行 3 列的空表格，不弹对话框（官方免费版 3 次上限这里不做）。
                if (n.tableJson.isNullOrBlank()) {
                    pushSnapshot()
                    val empty = TableData(List(3) { List(3) { "" } })
                    scope.launch { repo.updateNode(n.copy(tableJson = tableToJson(empty))) }
                }
            }
            "cloze" -> {
                val n = requireSelected() ?: return
                scope.launch { repo.updateNode(n.copy(clozeHidden = !n.clozeHidden)) }
                toast(if (n.clozeHidden) "已取消挖空" else "已设为挖空，点按可查看")
            }
            "tag" -> {
                val n = requireSelected() ?: return
                // 官方 # 是行内联想；光标在笔记里时正文没有触发位置，退回原来的选择面板。
                if (ui.descEditingNodeId != null) ui.tagPickerNode = n
                else if (ui.mention?.kind == '#') { ui.mention = null; ui.mentionQuery = "" }
                else { ui.mentionToken++; ui.mentionQuery = ""; ui.mention = MentionReq(n.id, '#', ui.mentionToken) }
            }
            "link" -> {
                val n = requireSelected() ?: return
                ui.linkNode = n
            }
            "icon" -> {
                val n = requireSelected() ?: return
                ui.emojiPickerNode = n
            }
            // 官方 @ 按钮：引用一篇文档（editor_at_tag_panel_layout）。
            "quote" -> {
                val n = requireSelected() ?: return
                if (ui.descEditingNodeId != null) ui.refPickerNode = n
                else if (ui.mention?.kind == '@') { ui.mention = null; ui.mentionQuery = "" }
                else { ui.mentionToken++; ui.mentionQuery = ""; ui.mention = MentionReq(n.id, '@', ui.mentionToken) }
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
        val targets = if (ui.multiSelecting) {
            allNodes.filter { it.id in ui.multiSelected }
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
                "color" -> ui.showColorRow = !ui.showColorRow
            }
        }
    }

    /** 节点及其全部后代的 id（官方：选中一个主题会连同它的子树一起选中，槽栏上合成一个高格子）。 */
    fun subtreeIds(nodeId: String): Set<String> {
        val ids = linkedSetOf(nodeId)
        fun collect(parentId: String?) {
            childrenOf(allNodes, parentId).forEach { child ->
                if (ids.add(child.id)) collect(child.id)
            }
        }
        collect(nodeId)
        return ids
    }

    /** 进入节点多选（对照官方 090005–091004）：长按行右侧灰色槽栏（或圆点 / ⋯ 菜单“多选”）进入。 */
    fun enterMultiSelect(nodeId: String?) {
        ui.multiSelecting = true
        ui.multiSelected = if (nodeId != null) subtreeIds(nodeId) else emptySet()
        ui.showStylePanel = false
        ui.fontExpanded = false
        ui.showMarkerPopup = false
        ui.showHeadingPopup = false
    }

    fun exitMultiSelect() {
        ui.multiSelecting = false
        ui.multiSelected = emptySet()
        ui.showStylePanel = false
        ui.showMarkerPopup = false
        ui.showHeadingPopup = false
    }

    // 系统返回（侧滑 / 返回键）：按官方逻辑一层一层退——先退出当前的临时操作（图片调大小、笔记编辑、
    // 节点多选、查找替换栏），都没有了才退出文档回到列表。
    BackHandler {
        when {
            ui.resizingImageNodeId != null -> ui.resizingImageNodeId = null
            ui.descEditingNodeId != null -> ui.descEditingNodeId = null
            ui.multiSelecting -> exitMultiSelect()
            showSearch -> {
                showSearch = false
                searchQuery = ""
                ui.searchMatches = emptyList()
                ui.searchMatchIndex = 0
                searchReplaceMode = false
            }
            else -> exitEditor()
        }
    }

    fun toggleMultiSelect(nodeId: String) {
        val ids = subtreeIds(nodeId)
        ui.multiSelected = if (nodeId in ui.multiSelected) ui.multiSelected - ids else ui.multiSelected + ids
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

    /** 下一个（官方）：节点下标 +1，到头回第一个。 */
    fun goToNextMatch() {
        if (ui.searchMatches.isEmpty()) return
        val next = if (ui.searchMatchIndex + 1 < ui.searchMatches.size) ui.searchMatchIndex + 1 else 0
        ui.searchMatchIndex = next
        jumpToMatch(ui.searchMatches[next])
    }

    /** 上一个（官方逻辑原样：下标 -1 若 >0 就用，否则跳到最后一个）。 */
    fun goToPrevMatch() {
        if (ui.searchMatches.isEmpty()) return
        val v = ui.searchMatchIndex - 1
        val prev = if (v > 0) v else ui.searchMatches.size - 1
        ui.searchMatchIndex = prev
        jumpToMatch(ui.searchMatches[prev])
    }

    /**
     * 替换（官方 replace-first）：只改当前下标那个节点——正文里第一处匹配，正文没有才改备注；忽略大小写。
     * 没有结果 / 只读 / 关键字为空 → 提示“没有可替换的内容”。替换后结果刷新，下标回到第一个。
     */
    fun replaceCurrentMatch() {
        val match = ui.searchMatches.getOrNull(ui.searchMatchIndex)
        if (readOnly || match == null || searchQuery.isEmpty()) { toast("没有可替换的内容"); return }
        scope.launch {
            pushSnapshot()
            val node = allNodes.firstOrNull { it.id == match.nodeId } ?: return@launch
            val t = replaceFirstIgnoreCase(node.text, searchQuery, ui.replaceText)
            if (t != null) {
                repo.updateNode(node.copy(text = t))
            } else {
                val d = replaceFirstIgnoreCase(node.desc, searchQuery, ui.replaceText)
                if (d != null) repo.updateNode(node.copy(desc = d))
            }
            repo.refreshDocStats(docId)
            delay(150)
            ui.searchMatches = findMatches(repo.nodesOfNow(docId), searchQuery)
            ui.searchMatchIndex = 0
        }
    }

    /**
     * 全部替换（官方 replace）：每个有匹配的节点，正文和备注里的所有出现处都换掉（忽略大小写）；
     * 关键字与替换内容完全相同时什么都不做；没有结果 / 只读 → 提示“没有可替换的内容”。
     */
    fun replaceAllMatches() {
        if (readOnly || ui.searchMatches.isEmpty() || searchQuery.isEmpty()) { toast("没有可替换的内容"); return }
        if (searchQuery == ui.replaceText) return
        scope.launch {
            pushSnapshot()
            val ids = ui.searchMatches.map { it.nodeId }.toSet()
            for (n in allNodes) {
                if (n.id !in ids) continue
                repo.updateNode(
                    n.copy(
                        text = n.text.replace(searchQuery, ui.replaceText, ignoreCase = true),
                        desc = n.desc.replace(searchQuery, ui.replaceText, ignoreCase = true)
                    )
                )
            }
            repo.refreshDocStats(docId)
            delay(150)
            ui.searchMatches = findMatches(repo.nodesOfNow(docId), searchQuery)
            ui.searchMatchIndex = 0
        }
    }

    /** 搜索输入变化：重算匹配并跳到第一处。 */
    fun onSearchQueryChange(query: String) {
        searchQuery = query
        if (query.isEmpty()) {
            ui.searchMatches = emptyList()
            ui.searchMatchIndex = 0
        } else {
            val matches = findMatches(allNodes, query)
            ui.searchMatches = matches
            ui.searchMatchIndex = 0
            if (matches.isNotEmpty()) jumpToMatch(matches[0])
        }
    }

    // 搜索态与节点内容变化时重算匹配（替换/改写后保持列表最新），下标越界时收敛。
    LaunchedEffect(allNodes, searchQuery) {
        if (searchQuery.isEmpty()) {
            if (ui.searchMatches.isNotEmpty()) ui.searchMatches = emptyList()
            if (ui.searchMatchIndex != 0) ui.searchMatchIndex = 0
        } else {
            val fresh = findMatches(allNodes, searchQuery)
            // 官方：每次结果刷新，当前下标都回到第一个。
            if (fresh != ui.searchMatches) { ui.searchMatches = fresh; ui.searchMatchIndex = 0 }
        }
    }

    // ---------- 官方加载页（editor_document_loading）----------
    if (ui.doc == null || !nodesLoaded) {
        com.xiaobu.app.ui.widgets.DocLoadingPage(
            failed = ui.docMissing,
            failTip = "无法打开该文档\n文档可能已被删除",
            onBack = { exitEditor() }
        )
        return
    }

    // ---------- 主界面 ----------
    ModalNavigationDrawer(
        drawerState = drawerState,
        // 官方左侧面板无遮罩（右侧编辑区不变暗），面板自带阴影。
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
        Scaffold(
            topBar = {
                if (showSearch) {
                    // 文内查找（对照官方 145605 / 145610 实测，密度 3.0）：
                    // 搜索条替代顶栏（高 56dp），灰条左 18dp、右缘 310dp、高 36dp、圆角 6dp，叉中心 x=334dp；
                    // 文字 14sp；标签区固定 72dp 宽，竖分隔线在条内 72dp 处（高 16dp），输入框起点在分隔线后 12dp；
                    // 替换条在其下 10dp：“替换为 | 输入 | ⌄ ⌃”，⌄⌃ 各占 36dp，输入与箭头间也有竖分隔线；
                    // 按钮行右对齐（右缘 310dp）、14sp 紫色、两按钮间距 24dp；底部一条细分隔线。
                    val fieldBg = palette.capsuleBg
                    val sepColor = palette.hint.copy(alpha = 0.45f)
                    val inputHint = palette.hint.copy(alpha = 0.7f)
                    Column(Modifier.background(palette.surface)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(start = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .background(fieldBg, RoundedCornerShape(6.dp)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // “查找 ⌄”：点按切换替换行（官方），展开时箭头翻转为 ⌃。
                                Row(
                                    Modifier
                                        .width(72.dp)
                                        .fillMaxHeight()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { searchReplaceMode = !searchReplaceMode }
                                        .padding(start = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("查找", fontSize = 14.sp, color = palette.hint, maxLines = 1)
                                    Icon(
                                        if (searchReplaceMode) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = palette.hint, modifier = Modifier.padding(start = 3.dp).size(18.dp)
                                    )
                                }
                                Box(Modifier.width(1.dp).height(16.dp).background(sepColor))
                                BasicTextField(
                                    cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.text),
                                    value = searchQuery,
                                    onValueChange = { onSearchQueryChange(it) },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
                                    // 键盘右下角显示绿色“继续”，按“继续”跳到下一处匹配（循环）。
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(onNext = { goToNextMatch() }),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp, end = 8.dp)
                                        .focusRequester(searchFocusRequester),
                                    decorationBox = { inner ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (searchQuery.isEmpty()) Text("输入关键词", color = inputHint, fontSize = 14.sp, maxLines = 1)
                                            inner()
                                        }
                                    }
                                )
                            }
                            Box(
                                Modifier
                                    .size(width = 48.dp, height = 36.dp)
                                    .semantics { contentDescription = "关闭查找" }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        showSearch = false
                                        searchQuery = ""
                                        ui.searchMatches = emptyList()
                                        ui.searchMatchIndex = 0
                                        searchReplaceMode = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CloseGlyph(tint = palette.icon, glyphSize = 20.dp)
                            }
                        }
                        if (searchReplaceMode) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 50.dp)
                                    .height(36.dp)
                                    .background(fieldBg, RoundedCornerShape(6.dp)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "替换为", fontSize = 14.sp, color = palette.hint, maxLines = 1,
                                    modifier = Modifier.width(72.dp).padding(start = 15.dp)
                                )
                                Box(Modifier.width(1.dp).height(16.dp).background(sepColor))
                                BasicTextField(
                                    cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.text),
                                    value = ui.replaceText,
                                    onValueChange = { ui.replaceText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp, end = 8.dp)
                                )
                                Box(Modifier.width(1.dp).height(16.dp).background(sepColor))
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .semantics { contentDescription = "下一个" }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { goToNextMatch() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = palette.hint, modifier = Modifier.size(22.dp))
                                }
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .semantics { contentDescription = "上一个" }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { goToPrevMatch() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = null, tint = palette.hint, modifier = Modifier.size(22.dp))
                                }
                            }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(end = 50.dp, top = 10.dp, bottom = 4.dp)
                                    .height(40.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "替换", color = XiaobuColors.Primary, fontSize = 14.sp, maxLines = 1,
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { replaceCurrentMatch() }
                                        .padding(vertical = 8.dp)
                                )
                                Text(
                                    "全部替换", color = XiaobuColors.Primary, fontSize = 14.sp, maxLines = 1,
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { replaceAllMatches() }
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(0.7.dp).background(palette.divider))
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
                            if (ui.multiSelecting) {
                                // 节点多选顶栏（对照官方 090046）：15sp、字距 -0.65sp、项间约 14dp、右边距 20dp。
                                Row(
                                    Modifier.padding(end = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val topActions: List<Pair<String, () -> Unit>> = listOf(
                                        "全选" to {
                                            ui.multiSelected = visible.flatMap { subtreeIds(it.node.id) }.toSet()
                                        },
                                        "反选" to {
                                            val keep = visible.map { it.node.id }.filter { it !in ui.multiSelected }
                                            ui.multiSelected = keep.flatMap { subtreeIds(it) }.toSet()
                                        },
                                        "退出" to { exitMultiSelect() }
                                    )
                                    for ((label, action) in topActions) {
                                        Text(
                                            label,
                                            color = XiaobuColors.Primary,
                                            fontSize = 15.sp,
                                            letterSpacing = (-0.65).sp,
                                            maxLines = 1,
                                            modifier = Modifier
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) { action() }
                                                .padding(vertical = 10.dp)
                                        )
                                    }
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
                                BarButton(36.dp, "更多", { ui.showMenu = true }) {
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
                    val nd = selectedNode
                    // 官方字体样式栏：粗体 / 斜体 / 下划线 / 删除线 / 荧光笔 / 文字颜色 / 标题（按自定义页隐藏项过滤）。
                    // 官方 note 状态表：光标在笔记里时荧光笔 / 文字颜色 / 标题 = hide。
                    val inNote = ui.descEditingNodeId != null && ui.descEditingNodeId == nd?.id
                    val fbOrder = subKeys.filterNot {
                        inNote && it in setOf("highlight", "textcolor", "heading")
                    }
                    fun anchorOf(k: String) = fbOrder.indexOf(k).coerceAtLeast(0)
                    fun apply(change: (Node) -> Node) {
                        val targets = if (ui.multiSelecting) allNodes.filter { it.id in ui.multiSelected }
                        else listOfNotNull(requireSelected())
                        scope.launch { targets.forEach { repo.updateNode(change(it)) } }
                    }
                    Column(Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth()) {
                            FontBarRow(
                                order = fbOrder,
                                hidden = emptyList(),
                                bold = nd?.bold == true, italic = nd?.italic == true,
                                underline = nd?.underline == true, strike = nd?.strike == true,
                                highlight = nd?.highlight == true, hlColor = nd?.hlColor ?: 0,
                                textColor = nd?.textColor ?: 0, sizeLevel = nd?.sizeLevel ?: 0,
                                onBold = { onStyleKey("bold") },
                                onItalic = { onStyleKey("italic") },
                                onUnderline = { onStyleKey("underline") },
                                onStrike = { onStyleKey("strike") },
                                // 官方：点一下切换荧光笔；刚打开时同时弹出颜色条，关掉时收起。
                                onHighlight = {
                                    val on = nd?.highlight == true
                                    if (nd != null || ui.multiSelecting) {
                                        apply { it.copy(highlight = !on) }
                                        ui.showHlBar = !on
                                        ui.showColorRow = false
                                        ui.showSizeBar = false
                                    }
                                },
                                onHighlightLong = { ui.showHlBar = !ui.showHlBar; ui.showColorRow = false; ui.showSizeBar = false },
                                // 官方：点一下套默认红 #dc2d1e 并弹出 6 色条，再点清除颜色。
                                onColor = {
                                    val on = (nd?.textColor ?: 0) != 0
                                    if (nd != null || ui.multiSelecting) {
                                        apply { it.copy(textColor = if (on) 0 else 0xFFDC2D1E.toInt()) }
                                        ui.showColorRow = !on
                                        ui.showHlBar = false
                                        ui.showSizeBar = false
                                    }
                                },
                                onColorLong = { ui.showColorRow = !ui.showColorRow; ui.showHlBar = false; ui.showSizeBar = false },
                                onSize = { ui.showSizeBar = !ui.showSizeBar; ui.showHlBar = false; ui.showColorRow = false },
                                highlightOpen = ui.showHlBar, colorOpen = ui.showColorRow, sizeOpen = ui.showSizeBar
                            )
                            if (ui.showHlBar || ui.showColorRow || ui.showSizeBar) {
                                FloatingAbove {
                                    Column {
                                    // 官方：弹出条是悬浮窗，贴在被点按钮上方、左边对齐，不推挤正文。
                                    if (ui.showHlBar) {
                                        HighlightPopupRow(anchorOf("highlight"), nd?.highlight == true, nd?.hlColor ?: 0) { idx ->
                                            apply { it.copy(hlColor = idx.coerceAtMost(HighlightStyles.size - 2), highlight = idx != HighlightStyles.size - 1) }
                                        }
                                    }
                                    if (ui.showColorRow) {
                                        ColorPopupRow(anchorOf("textcolor"), nd?.textColor ?: 0) { argb ->
                                            apply { it.copy(textColor = argb) }
                                        }
                                    }
                                    if (ui.showSizeBar) {
                                        SizePopupRow(anchorOf("heading"), nd?.sizeLevel ?: 0) { lvl ->
                                            apply { it.copy(sizeLevel = lvl) }
                                        }
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
                Column(Modifier.background(palette.surface)) {
                    when {
                        ui.multiSelecting -> {
                            // 节点多选底部栏（对照官方 090046–091004 实测，密度 3.0）：
                            // 浅灰 #F5F5F5、高 44dp、顶边 0.67dp #EAEAEA；左侧 5 个 48dp 按钮（Aa / 待办 / 编号 / 复制 / 删除），
                            // 竖分隔线（#CFCFCF，通高）后固定右侧 2 个 44dp 按钮（降级 / 升级）。
                            val barBg = if (palette.isDark) palette.capsuleBg else Color(0xFFF5F5F5)
                            val barLine = if (palette.isDark) palette.divider else Color(0xFFEAEAEA)
                            val pillBg = if (palette.isDark) palette.divider else Color(0xFFCFCFCF)
                            val barInk = if (palette.isDark) palette.icon else Color(0xFF1D1D1F)
                            val selNodes = allNodes.filter { it.id in ui.multiSelected }
                            val firstSel = selNodes.firstOrNull()
                            // 选区的“根”：父节点不在选区内的节点（按文档顺序）。删除/复制/升降级只对根操作，子树随根走。
                            val selRoots = visible.map { it.node }.filter {
                                it.id in ui.multiSelected && (it.parentId == null || it.parentId !in ui.multiSelected)
                            }
                            val topLine: Modifier.() -> Modifier = {
                                drawBehind { drawRect(barLine, Offset.Zero, Size(size.width, 0.67.dp.toPx())) }
                            }
                            if (ui.showStylePanel) {
                                if (ui.showColorRow) {
                                    Row(
                                        Modifier.fillMaxWidth().background(barBg).topLine().padding(start = 14.dp, top = 8.dp, bottom = 8.dp)
                                    ) {
                                        val colors = listOf(
                                            0 to "默认", 0xFFEF042A.toInt() to "红",
                                            0xFF3686FF.toInt() to "蓝", 0xFF4EB434.toInt() to "绿",
                                            0xFF5856D5.toInt() to "紫", 0xFFE67E22.toInt() to "橙"
                                        )
                                        for ((c, name) in colors) {
                                            Box(
                                                Modifier
                                                    .padding(end = 10.dp)
                                                    .size(28.dp)
                                                    .background(if (c == 0) pillBg else Color(c), RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        scope.launch { selNodes.forEach { repo.updateNode(it.copy(textColor = c)) } }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    if (firstSel?.textColor == c) "✓" else name,
                                                    color = if (c == 0) palette.text else Color.White,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                if (ui.showHlBar) {
                                    HighlightStyleBar(firstSel?.hlColor ?: 0) { idx ->
                                        scope.launch {
                                            selNodes.forEach {
                                                it.copy(hlColor = idx, highlight = idx != HighlightStyles.size - 1)
                                                    .let { n -> repo.updateNode(n) }
                                            }
                                        }
                                    }
                                }
                                // Aa 二级栏：B / I / U / S / 荧光笔 / 文字色 / H1，每格 41dp。
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .background(barBg)
                                        .topLine()
                                        .onGloballyPositioned { ui.fmtBarBounds = it.boundsInWindow() }
                                        .padding(start = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MultiBarBtn(41.dp, false, pillBg, { onStyleKey("bold") }) {
                                        Text("B", fontSize = 21.sp, fontWeight = FontWeight.Medium,
                                            color = if (firstSel?.bold == true) XiaobuColors.Primary else barInk)
                                    }
                                    MultiBarBtn(41.dp, false, pillBg, { onStyleKey("italic") }) {
                                        Text("I", fontSize = 21.sp, fontStyle = FontStyle.Italic,
                                            color = if (firstSel?.italic == true) XiaobuColors.Primary else barInk)
                                    }
                                    MultiBarBtn(41.dp, false, pillBg, { onStyleKey("underline") }) {
                                        Text("U", fontSize = 21.sp, textDecoration = TextDecoration.Underline,
                                            color = if (firstSel?.underline == true) XiaobuColors.Primary else barInk)
                                    }
                                    MultiBarBtn(41.dp, false, pillBg, { onStyleKey("strike") }) {
                                        Text("S", fontSize = 21.sp, textDecoration = TextDecoration.LineThrough,
                                            color = if (firstSel?.strike == true) XiaobuColors.Primary else barInk)
                                    }
                                    MultiBarBtn(41.dp, ui.showHlBar, pillBg, { onStyleKey("highlight") }, onLongClick = {
                                        ui.showHlBar = !ui.showHlBar
                                        ui.showColorRow = false
                                    }) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Outlined.Highlight, contentDescription = "荧光笔", tint = barInk, modifier = Modifier.size(20.dp))
                                            Box(Modifier.width(20.dp).height(2.dp).background(Color(0xFFFFEB3B)))
                                        }
                                    }
                                    MultiBarBtn(41.dp, ui.showColorRow, pillBg, { onStyleKey("color"); ui.showHlBar = false }) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("A", fontSize = 18.sp, color = barInk)
                                            Box(Modifier.width(16.dp).height(2.dp).background(Color(0xFFEF042A)))
                                        }
                                    }
                                    MultiBarBtn(41.dp, ui.showHeadingPopup, pillBg, { ui.showHeadingPopup = !ui.showHeadingPopup }) {
                                        Text("H₁", fontSize = 20.sp, fontWeight = FontWeight.Light, color = barInk)
                                    }
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().height(44.dp).background(barBg).topLine(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(start = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MultiBarBtn(48.dp, ui.showStylePanel, pillBg, {
                                        ui.showStylePanel = !ui.showStylePanel
                                        ui.fontExpanded = ui.showStylePanel
                                        ui.showMarkerPopup = false
                                        ui.showHeadingPopup = false
                                    }) {
                                        Text("Aa", fontSize = 20.sp, fontWeight = FontWeight.Light, color = barInk)
                                    }
                                    // 待办：选区全是待办则取消，否则全部设为待办（官方：行首圆点后出现复选框）。
                                    MultiBarBtn(48.dp, false, pillBg, {
                                        val allTodo = selNodes.isNotEmpty() && selNodes.all { it.isTodo }
                                        scope.launch {
                                            selNodes.forEach {
                                                repo.updateNode(it.copy(isTodo = !allTodo, todoDone = if (allTodo) false else it.todoDone))
                                            }
                                        }
                                        ui.showMarkerPopup = false
                                        ui.showHeadingPopup = false
                                    }) {
                                        Icon(Icons.Outlined.CheckBox, contentDescription = "待办", tint = barInk, modifier = Modifier.size(24.dp))
                                    }
                                    // 编号：弹出 数字 / 中文数字 / 罗马数字 / 英文字母（沿用键盘工具条同一个编号弹窗，多选时应用到全部选中节点）。
                                    MultiBarBtn(48.dp, ui.showMarkerPopup, pillBg, {
                                        ui.showMarkerPopup = !ui.showMarkerPopup
                                        ui.showHeadingPopup = false
                                    }) {
                                        Icon(Icons.Outlined.FormatListNumbered, contentDescription = "编号", tint = barInk, modifier = Modifier.size(24.dp))
                                    }
                                    // 复制：把选中主题（含子树）按缩进大纲复制到剪贴板。
                                    MultiBarBtn(48.dp, false, pillBg, {
                                        val sb = StringBuilder()
                                        fun emit(n: Node, depth: Int) {
                                            sb.append("  ".repeat(depth)).append("- ").append(n.text).append('\n')
                                            childrenOf(allNodes, n.id).forEach { emit(it, depth + 1) }
                                        }
                                        selRoots.forEach { emit(it, 0) }
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        cm.setPrimaryClip(android.content.ClipData.newPlainText("outline", sb.toString().trimEnd()))
                                        toast("已复制 ${selNodes.size} 个主题")
                                    }) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "复制", tint = barInk, modifier = Modifier.size(24.dp))
                                    }
                                    MultiBarBtn(48.dp, false, pillBg, {
                                        scope.launch {
                                            selRoots.forEach { deleteNode(it) }
                                            exitMultiSelect()
                                        }
                                    }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = barInk, modifier = Modifier.size(24.dp))
                                    }
                                }
                                Box(
                                    Modifier.width(0.67.dp).fillMaxHeight()
                                        .background(if (palette.isDark) palette.divider else Color(0xFFCFCFCF))
                                )
                                MultiBarBtn(44.dp, false, pillBg, { selRoots.forEach { outdentNode(it) } }) {
                                    IndentGlyph(decrease = true, tint = barInk)
                                }
                                MultiBarBtn(44.dp, false, pillBg, { selRoots.forEach { indentNode(it) } }) {
                                    IndentGlyph(decrease = false, tint = barInk)
                                }
                            }
                        }
                        ui.titleFocused && !readOnly -> {
                            // 官方：编辑标题时键盘上方不显示底部功能栏（也没有工具条）。
                        }
                        ui.imeVisible && (ui.focusedNodeId != null || ui.descEditingNodeId != null) && !readOnly -> {
                            // 键盘打开且有节点获得焦点：样式面板 + 工具条（对照 G9）。
                            // ui.focusedNodeId 条件是兜底：退出键盘清焦点后即使 ui.imeVisible
                            // 尚未回落，工具条也会立即收起、换回底部胶囊。
                            ui.mention?.let { m ->
                                InlineMentionPanel(
                                    kind = m.kind,
                                    query = ui.mentionQuery,
                                    excludeDocId = docId,
                                    onPickDoc = { id -> ui.mentionToken++; ui.mentionCommit = MentionCommit(m.nodeId, '@', id, ui.mentionToken) },
                                    onPickTag = { t -> ui.mentionToken++; ui.mentionCommit = MentionCommit(m.nodeId, '#', t, ui.mentionToken) }
                                )
                            }
                            if (ui.showStylePanel) stylePanel()
                            // 键盘上方工具栏（对照官方 editor_tool_bar_fragment 与 HorizontalAutoScaleScrollableView）：
                            // 顶部 0.5dp 细线；条高 44dp，底色浅 #F5F5F5 / 深 #26282A；
                            // 左侧可横向滚动（左内边距 6dp、右 8dp），每项宽度按官方算法在 41～48dp 间自适应，
                            // 让最后一项露出约半个，提示还能滑动；右侧固定区 87dp：竖线 + 升级 / 降级各占一半；
                            // 每项图标 20dp（官方矢量图），点按/激活时底下是 38×28dp 圆角块（浅 #CFCFD0 / 深 #47494B）。
                            val tbBg = if (palette.isDark) Color(0xFF26282A) else Color(0xFFF5F5F5)
                            val tbLine = if (palette.isDark) Color(0xFF3A3C3E) else Color(0xFFCFCFD0)
                            val tbPress = if (palette.isDark) Color(0xFF47494B) else Color(0xFFCFCFD0)
                            val tbInk = if (palette.isDark) Color(0xFFF4F4F5) else Color(0xFF1D1D1F)
                            Box(Modifier.fillMaxWidth().height(0.5.dp).background(tbLine))
                            val inTable = selectedNode?.tableJson?.isNotBlank() == true
                            // 降级 / 升级是否可用（供滚动条内的 indent / outdent 项用）。
                            val siblingsOfSelected = selectedNode?.let { n ->
                                allNodes.filter { it.parentId == n.parentId }
                            } ?: emptyList()
                            val canIndent = selectedNode != null && siblingsOfSelected.indexOf(selectedNode) > 0
                            val canOutdent = selectedNode?.parentId != null
                            // 官方 lz[...] 状态表（editor-ee7f6439.js）：
                            //  · 光标在笔记里：插图 / 待办 / 删除 / 复制 / 升降级 = disable；链接、图标 = hide
                            //  · 聚焦到当前钻取根节点：删除 / 复制 / 升降级 = disable
                            //  · 日期提醒（setTaskTime）仅当节点是待办时才显示
                            val tbEditingNote = ui.descEditingNodeId != null && ui.descEditingNodeId == selectedNode?.id
                            val tbIsDrillRoot = selectedNode != null && selectedNode?.id == focusRootId
                            fun tbHidden(key: String): Boolean = when (key) {
                                // 官方同机截图：光标在描述里时工具栏只剩 Aa/描述/图片/待办/表格/引用…，没有挖空
                                "link", "icon", "cloze" -> tbEditingNote
                                "remind" -> selectedNode?.isTodo != true
                                else -> false
                            }
                            fun tbDisabled(key: String): Boolean = when (key) {
                                "image", "todo" -> tbEditingNote || inTable
                                "cloze" -> inTable
                                "delete", "copy" -> tbEditingNote || tbIsDrillRoot
                                "indent" -> !canIndent || tbEditingNote || tbIsDrillRoot
                                "outdent" -> !canOutdent || tbEditingNote || tbIsDrillRoot
                                "undo" -> undoStack.isEmpty()
                                "redo" -> redoStack.isEmpty()
                                else -> false
                            }
                            @Composable
                            fun TbItem(key: String, itemWidth: Dp?, modifier: Modifier = Modifier) {
                                if (tbHidden(key)) return
                                val disabled = tbDisabled(key)
                                // 官方只有 font（字体栏展开）和 editNote（光标在笔记里）带 selected；
                                // 其余按钮只有 show / disable / hide 三态。
                                val active = when (key) {
                                    "font" -> ui.showStylePanel
                                    // 官方截图：光标在描述里时“描述”按钮没有选中底色（旧版有灰色药丸）。
                                    else -> false
                                }
                                val res = when (key) {
                                    "font" -> R.drawable.tb_font
                                    "desc" -> R.drawable.tb_desc
                                    "image" -> R.drawable.tb_image
                                    "todo" -> R.drawable.tb_todo
                                    "remind" -> R.drawable.tb_remind
                                    "table" -> R.drawable.tb_table
                                    "cloze" -> R.drawable.tb_cloze
                                    "quote" -> R.drawable.tb_quote
                                    "tag" -> R.drawable.tb_tag
                                    "link" -> R.drawable.tb_link
                                    "icon" -> R.drawable.tb_icon
                                    "delete" -> R.drawable.tb_delete
                                    "copy" -> R.drawable.tb_copy
                                    "undo" -> R.drawable.tb_undo
                                    "redo" -> R.drawable.tb_redo
                                    "indent" -> R.drawable.tb_indent
                                    else -> R.drawable.tb_outdent
                                }
                                val ink = if (disabled) tbInk.copy(alpha = 0.3f) else tbInk
                                // 灰色药丸只是“按下”的反馈：手指按下显示、抬起 / 取消立刻消失（官方）。
                                // 不再用 interactionSource 的按下状态——点“描述”后焦点跳进描述框、界面重组，
                                // 那个状态可能收不到“松开”而一直灰着；这里直接跟踪触摸，try/finally 保证一定复位。
                                var pressed by remember { mutableStateOf(false) }
                                // 点击动作用 rememberUpdatedState 包一层：pointerInput 不随每次重组重启，也不会拿到过期的闭包。
                                val tapAction by androidx.compose.runtime.rememberUpdatedState<() -> Unit> {
                                    val styleKey = toolbarStyleAction(key)
                                    if (styleKey != null) onStyleKey(styleKey) else onToolbarKey(key)
                                }
                                val base = if (itemWidth != null) modifier.width(itemWidth) else modifier
                                Box(base.fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    Box(
                                        Modifier
                                            .size(width = 38.dp, height = 28.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(if ((pressed && !disabled) || active) tbPress else Color.Transparent)
                                            .pointerInput(key, disabled) {
                                                detectTapGestures(
                                                    onPress = {
                                                        if (!disabled) {
                                                            pressed = true
                                                            try {
                                                                tryAwaitRelease()
                                                            } finally {
                                                                pressed = false
                                                            }
                                                        }
                                                    },
                                                    onTap = { if (!disabled) tapAction() }
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (key in setOf("b", "i", "u", "strike", "highlight", "textcolor", "heading")) {
                                            when (key) {
                                                "b" -> Text("B", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (selectedNode?.bold == true) XiaobuColors.Primary else ink)
                                                "i" -> Text("I", fontStyle = FontStyle.Italic, fontSize = 16.sp, color = if (selectedNode?.italic == true) XiaobuColors.Primary else ink)
                                                "u" -> Text("U", textDecoration = TextDecoration.Underline, fontSize = 16.sp, color = if (selectedNode?.underline == true) XiaobuColors.Primary else ink)
                                                "strike" -> Text("S", textDecoration = TextDecoration.LineThrough, fontSize = 17.sp, color = if (selectedNode?.strike == true) XiaobuColors.Primary else ink)
                                                "highlight" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(Icons.Outlined.Highlight, contentDescription = "荧光笔", tint = if (selectedNode?.highlight == true) XiaobuColors.Primary else ink, modifier = Modifier.size(20.dp))
                                                    Box(Modifier.width(20.dp).height(2.dp).background(Color(0xFFFFEB3B)))
                                                }
                                                "textcolor" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("A", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ink)
                                                    Box(Modifier.width(16.dp).height(2.dp).background(Color(0xFFEF042A)))
                                                }
                                                "heading" -> Text("H₁", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (selectedNode?.isTitle == true) XiaobuColors.Primary else ink)
                                            }
                                        } else {
                                            Icon(
                                                painterResource(res), contentDescription = toolbarLabels[key],
                                                tint = ink,
                                                modifier = Modifier.size(if (key == "cloze") 18.dp else 20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(tbBg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                                    val padL = 6f
                                    val padR = 8f
                                    val minW = 41f
                                    val maxW = 48f
                                    val shownKeys = toolbarKeys.filter { !tbHidden(it) }
                                    val n = shownKeys.size.coerceAtLeast(1)
                                    val avail = maxWidth.value - padL - padR
                                    // 官方 onMeasure：放得下就在 41～48 间撑满；放不下则让最后一项露出约半个。
                                    val itemW = when {
                                        avail >= n * minW -> if (avail >= n * maxW) maxW else avail / n
                                        else -> {
                                            val x = avail + padR
                                            val k = kotlin.math.floor(avail / minW).toInt() + 1
                                            if (k == n) x / (kotlin.math.floor(x / minW) - 0.6f)
                                            else x / (kotlin.math.floor(x / minW) + 0.4f)
                                        }
                                    }
                                    Row(
                                        Modifier
                                            .fillMaxHeight()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(start = padL.dp, end = padR.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for (key in shownKeys) TbItem(key, itemW.dp)
                                    }
                                }
                                Row(Modifier.width(87.dp).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.width(0.5.dp).fillMaxHeight().background(tbLine))
                                    TbItem("outdent", null, Modifier.weight(1f))
                                    TbItem("indent", null, Modifier.weight(1f))
                                }
                            }
                        }
                        // 官方：查找 / 替换栏的输入框拿着键盘时，键盘上方什么都不放（没有底部胶囊）。
                        showSearch && ui.imeVisible -> {}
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
                                            ui.focusedNodeId = null
                                            ui.descEditingNodeId = null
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
                                        onClick = { ui.showExpandMenu = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .onGloballyPositioned { ui.expandButtonBounds = it.boundsInWindow() }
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
            val multiSelectingRef = rememberUpdatedState(ui.multiSelecting)
            val selectedNodeIdRef = rememberUpdatedState(ui.selectedNodeId)
            val resizingImageNodeIdRef = rememberUpdatedState(ui.resizingImageNodeId)
            val revealedClozeRef = rememberUpdatedState(ui.revealedCloze)
            val focusedTableCellRef = rememberUpdatedState(ui.focusedTableCell)
            val pendingTableRef = rememberUpdatedState(ui.pendingTable)
            val descEditingNodeIdRef = rememberUpdatedState(ui.descEditingNodeId)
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
            val enterNodeRef = rememberUpdatedState(::enterNode)
            val onEnterAtStable: (Node, String, Int, Int) -> Unit = remember(enterNodeRef) { { node, text, a, b ->
                enterNodeRef.value(node, text, a, b)
            } }
            val onBackspaceEmptyStable: (Node) -> Unit = remember(backspaceEmptyRef) { { node ->
                backspaceEmptyRef.value(node)
            } }
            val onEditStable: () -> Unit = remember { { ui.lastEditAt = System.currentTimeMillis() } }
            val onFocusAtEndChangeStable: (String?) -> Unit = remember { { id -> ui.focusAtEndNodeId = id } }
            val onFocusStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                if (!readOnlyRef.value) {
                    ui.selectedNodeId = node.id
                    ui.focusedNodeId = node.id
                    ui.descEditingNodeId = null
                    ui.resizingImageNodeId = null
                }
            } }
            val activateNodeRef = rememberUpdatedState(::activateNode)
            val onActivateStable: (Node, TextRange) -> Unit = remember(activateNodeRef) { { node, sel ->
                activateNodeRef.value(node, sel)
            } }
            // 已写库的“未写库文字”记录清掉；节点没了的也清掉。
            LaunchedEffect(allNodes) {
                for (id in activeEdit.pending.keys.toList()) {
                    val n = allNodes.firstOrNull { it.id == id }
                    if (n == null || n.text == activeEdit.pending[id]) activeEdit.pending.remove(id)
                }
            }
            // 快捷键作用在当前获得焦点的节点上（没有焦点时用选中节点）。
            val onShortcutStable: (String) -> Unit = { action ->
                val n = allNodes.firstOrNull { it.id == ui.focusedNodeId }
                    ?: allNodes.firstOrNull { it.id == ui.selectedNodeId }
                when (action) {
                    "undo" -> undo()
                    "redo" -> redo()
                    "find" -> showSearch = true
                    "indent" -> if (n != null) indentNode(n)
                    "outdent" -> if (n != null) outdentNode(n)
                    "bold", "italic", "underline" -> if (n != null) {
                        ui.selectedNodeId = n.id
                        onStyleKey(action)
                    }
                }
            }
            val onBulletClickStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                // 官方：点黑圆心进入该节点的单独编辑页（聚焦），有无子节点都能进；
                // 折叠/展开改由行尾三角做。
                if (!readOnlyRef.value) {
                    ui.descEditingNodeId = null
                    focusRootId = node.id
                }
            } }
            val foldDensity = LocalDensity.current
            val onCollapseToggleStable: (Node) -> Unit = remember(scope, repo, readOnlyRef, allNodesRef, foldDensity) { { node ->
                // 行尾三角：折叠/展开子节点（有子节点才有效）。带官方的折叠 / 展开动画：
                // 折叠：子孙缩到 0.2 倍并淡出（ease），其后的行上移补位，动画结束后才真正写库；
                // 展开：先写库，新出现的子孙从 0.2 倍放大并淡入（ease-out），其后的行从上方滑下。
                if (!readOnlyRef.value) {
                    ui.descEditingNodeId = null
                    val all = allNodesRef.value
                    if (all.any { it.parentId == node.id }) {
                        val vis = visibleRef.value
                        val i = vis.indexOfFirst { it.node.id == node.id }
                        val plain = foldAnimRef.value != null || i < 0
                        if (plain) {
                            ui.foldAnim = null
                            scope.launch { repo.updateNode(node.copy(collapsed = !node.collapsed)) }
                        } else if (!node.collapsed) {
                            val depth = vis[i].depth
                            var j = i + 1
                            while (j < vis.size && vis[j].depth > depth) j++
                            val ids = vis.subList(i + 1, j).map { it.node.id }
                            if (ids.isEmpty()) {
                                scope.launch { repo.updateNode(node.copy(collapsed = true)) }
                            } else {
                                val fa = FoldAnim(node.id, true, ids, vis.getOrNull(j)?.node?.id)
                                fa.prepare(listState.layoutInfo, foldDensity)
                                ui.foldAnim = fa
                                scope.launch {
                                    fa.progress.animateTo(
                                        1f,
                                        androidx.compose.animation.core.tween(
                                            fa.durationMs, easing = androidx.compose.animation.core.LinearEasing
                                        )
                                    )
                                    if (foldAnimRef.value !== fa) return@launch
                                    repo.nodes.getById(node.id)?.let { repo.updateNode(it.copy(collapsed = true)) }
                                    delay(1500)
                                    if (foldAnimRef.value === fa) ui.foldAnim = null
                                }
                            }
                        } else {
                            val ids = expandedDescendantIds(all, node.id)
                            val fa = FoldAnim(node.id, false, ids, vis.getOrNull(i + 1)?.node?.id)
                            fa.prepare(listState.layoutInfo, foldDensity)
                            ui.foldAnim = fa
                            scope.launch {
                                repo.nodes.getById(node.id)?.let { repo.updateNode(it.copy(collapsed = false)) }
                                delay(1500)
                                if (foldAnimRef.value === fa) ui.foldAnim = null
                            }
                        }
                    }
                }
            } }
            val onTextClickEnterTopicStable: (Node) -> Unit = remember(readOnlyRef, selectedNodeIdRef) { { node ->
                if (!readOnlyRef.value) {
                    ui.descEditingNodeId = null
                    if (node.id != selectedNodeIdRef.value) focusRootId = node.id
                }
            } }
            val onTodoToggleStable: (Node) -> Unit = remember(scope, repo, readOnlyRef) { { node ->
                if (!readOnlyRef.value) {
                    ui.descEditingNodeId = null
                    scope.launch { repo.updateNode(node.copy(todoDone = !node.todoDone)) }
                }
            } }
            val onImageClickStable: (Node) -> Unit = remember(readOnlyRef, resizingImageNodeIdRef) { { node ->
                if (!readOnlyRef.value) {
                    ui.descEditingNodeId = null
                    if (resizingImageNodeIdRef.value == node.id) ui.resizingImageNodeId = null
                    else {
                        ui.resizingImageNodeId = null
                        ui.fullscreenImage = node
                    }
                }
            } }
            val onImageLongPressStable: (Node) -> Unit = remember(readOnlyRef) { { node ->
                if (!readOnlyRef.value) { ui.descEditingNodeId = null; ui.resizingImageNodeId = node.id }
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
                    ui.revealedCloze = if (revealedClozeRef.value.contains(node.id)) {
                        revealedClozeRef.value - node.id
                    } else {
                        revealedClozeRef.value + node.id
                    }
                }
            } }
            val onTableCellFocusStable: (Node, Int, Int, Boolean) -> Unit = remember(focusedTableCellRef) { { node, r, c, focused ->
                if (focused) {
                    ui.focusedTableCell = Triple(node.id, r, c)
                    ui.focusedNodeId = node.id
                    ui.selectedNodeId = node.id
                    ui.descEditingNodeId = null
                } else if (focusedTableCellRef.value?.first == node.id &&
                    focusedTableCellRef.value?.second == r && focusedTableCellRef.value?.third == c
                ) {
                    ui.focusedTableCell = null
                }
            } }
            val onTableDebouncedStable: (Node, TableData) -> Unit = remember(scope, repo, docId, pendingTableRef) { { node, data ->
                scope.launch {
                    repo.updateNode(node.copy(tableJson = tableToJson(data)))
                    if (pendingTableRef.value?.first == node.id) ui.pendingTable = null
                }
            } }
            val onTableCellChangeStable: (Node, TableData) -> Unit = remember { { node, data ->
                ui.pendingTable = node.id to data
            } }
            val onDescEditStable: (Node) -> Unit = remember(readOnlyRef, multiSelectingRef) { { node ->
                if (!readOnlyRef.value && !multiSelectingRef.value) {
                    ui.descEditingNodeId = node.id
                    // 官方：在笔记里打字时键盘上方也是功能栏，且以该节点为当前节点（插图/待办等置灰）。
                    ui.selectedNodeId = node.id
                }
            } }
            val onDescBlurStable: (Node) -> Unit = remember(descEditingNodeIdRef) { { node ->
                if (descEditingNodeIdRef.value == node.id) ui.descEditingNodeId = null
            } }
            val onDescDebouncedStable: (Node, String) -> Unit = remember(scope, repo, docId) { { node, text ->
                scope.launch { repo.updateNode(node.copy(desc = text)) }
            } }
            val focusRootIdState = rememberUpdatedState(focusRootId)
            val onBulletLongPressStable: (Node) -> Unit = remember(enterMultiSelectRef) { { node ->
                // 官方 getNodeBySidebarTarget：单独界面里被钻入的那个节点自己的槽栏不响应长按；
                // 它下面的子节点照常（含带三角的）。
                if (node.id != focusRootIdState.value) {
                    ui.descEditingNodeId = null
                    enterMultiSelectRef.value(node.id)
                }
            } }
            val onRowSelectToggleStable: (Node) -> Unit = remember(toggleMultiSelectRef) { { node ->
                ui.descEditingNodeId = null
                toggleMultiSelectRef.value(node.id)
            } }
            // 多选合并相邻选中行（圆角灰底 + 槽栏上的高格子）需要知道上下行是否也被选中。
            val rowPos = remember(visible) { visible.withIndex().associate { it.value.node.id to it.index } }
            // 动画收尾 / 展开动画起跑：折叠 —— 子孙行从列表里消失（已写库）后清掉动画；
            // 展开 —— 新行都出现后，等两帧量出真实高度，再开始放大 + 淡入。
            LaunchedEffect(rowPos, ui.foldAnim) {
                val fa = ui.foldAnim ?: return@LaunchedEffect
                if (fa.collapsing) {
                    if (fa.progress.value >= 1f && fa.ids.none { it in rowPos }) ui.foldAnim = null
                } else if (!fa.started && fa.ids.all { it in rowPos }) {
                    fa.started = true
                    scope.launch {
                        androidx.compose.runtime.withFrameNanos { }
                        androidx.compose.runtime.withFrameNanos { }
                        fa.prepare(listState.layoutInfo, foldDensity)
                        fa.progress.animateTo(
                            1f,
                            androidx.compose.animation.core.tween(
                                fa.durationMs, easing = androidx.compose.animation.core.LinearEasing
                            )
                        )
                        if (foldAnimRef.value === fa) ui.foldAnim = null
                    }
                }
            }
            val foldNow = ui.foldAnim
            val foldFollowIdx = if (foldNow == null) Int.MAX_VALUE
                else (foldNow.afterId?.let { rowPos[it] } ?: Int.MAX_VALUE)
            val foldChildrenShown = foldNow != null && foldNow.ids.firstOrNull()?.let { it in rowPos } == true
            Box(Modifier.fillMaxSize()) {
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
                            // 官方标题块比旧版高 1dp（第一行正文整体下移 3px）；顶部内边距同步减 1dp，标题文字位置不变。
                            .height(59.dp)
                            .rowEndStrip(palette.isDark)
                            .padding(start = 8.dp, top = 10.dp, end = 20.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.foundation.text.selection.LocalTextSelectionColors provides titleCursor.colors
                    ) {
                    BasicTextField(
                        value = ui.titleField,
                        onValueChange = {
                            if (!readOnly) {
                                ui.titleField = it
                                if (it.text != ui.titleText) {
                                    ui.titleText = it.text
                                    ui.lastEditAt = System.currentTimeMillis()
                                }
                            }
                        },
                        singleLine = true,
                        readOnly = readOnly,
                        cursorBrush = titleCursor.brush,
                        onTextLayout = titleCursor.onLayout,
                        textStyle = TextStyle(
                            color = palette.text,
                            fontSize = titleFontSizeSp(fontSizePref).sp,
                            // 官方光标高 30dp（24sp x 1.25），旧版 28dp。
                            lineHeight = (titleFontSizeSp(fontSizePref) * 1.25f).sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = outlineFamily
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(titleFocus)
                            .onFocusChanged { ui.titleFocused = it.isFocused }
                            .then(titleCursor.modifier),
                        decorationBox = { inner ->
                            if (ui.titleText.isEmpty()) {
                                Text(
                                    "无标题",
                                    color = Color(0xFF909398),
                                    fontSize = titleFontSizeSp(fontSizePref).sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = outlineFamily
                                )
                            }
                            inner()
                        }
                    )
                    }
                    }
                }
                if (visible.isEmpty()) {
                    item {
                        Text(
                            "点击新增主题",
                            color = palette.hint, fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { addRootNode() }
                                // 官方：文字中心与第一行圆点同高（离标题块底 15.7dp），旧版偏下约 18dp。
                                .padding(start = 8.dp, end = 20.dp, top = 5.5.dp, bottom = 24.dp)
                        )
                    }
                } else {
                    items(visible, key = { it.node.id }) { flat ->
                        NodeRow(
                            flat = flat,
                            bodySp = bodySp,
                            lineMult = lineMult,
                            descStylePref = descStylePref,
                            fontFamily = outlineFamily,
                            imageSizePref = imageSizePref,
                            markdownEnabled = markdownEnabled,
                            enterTopicMode = enterTopicMode,
                            readOnly = readOnly || ui.multiSelecting,
                            isSelected = flat.node.id == ui.selectedNodeId,
                            isFocused = flat.node.id == ui.focusedNodeId,
                            searchQuery = searchQuery,
                            clozeRevealed = ui.revealedCloze.contains(flat.node.id),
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
                            isImageResizing = flat.node.id == ui.resizingImageNodeId,
                            onImageResizeEnd = onImageResizeEndStable,
                            onMove = onMoveStable,
                            onLinkClick = onLinkClickStable,
                            onClozeToggle = onClozeToggleStable,
                            onTableCellFocus = onTableCellFocusStable,
                            isTableCellFocused = ui.focusedTableCell?.first == flat.node.id,
                            onTableDebounced = onTableDebouncedStable,
                            onTableCellChange = onTableCellChangeStable,
                            onDescEdit = onDescEditStable,
                            isDescEditing = flat.node.id == ui.descEditingNodeId,
                            descFlash = flat.node.id == ui.descFlashNodeId,
                            onDescBlur = onDescBlurStable,
                            onDescDebounced = onDescDebouncedStable,
                            multiSelecting = ui.multiSelecting,
                            multiSelected = flat.node.id in ui.multiSelected,
                            selTop = ui.multiSelecting && flat.node.id in ui.multiSelected &&
                                (rowPos[flat.node.id] ?: 0).let { it > 0 && visible[it - 1].node.id in ui.multiSelected },
                            selBottom = ui.multiSelecting && flat.node.id in ui.multiSelected &&
                                (rowPos[flat.node.id] ?: 0).let { it < visible.size - 1 && visible[it + 1].node.id in ui.multiSelected },
                            onBulletLongPress = onBulletLongPressStable,
                            onRowSelectToggle = onRowSelectToggleStable,
                            foldAnim = foldNow,
                            foldRole = when {
                                foldNow == null || !foldChildrenShown -> 0
                                flat.node.id in foldNow.idSet -> 1
                                (rowPos[flat.node.id] ?: -1) >= foldFollowIdx -> 2
                                else -> 0
                            },
                            arrowExpandedOverride = foldNow?.takeIf { it.parentId == flat.node.id }?.let { !it.collapsing },
                            focusAtEndNodeId = ui.focusAtEndNodeId,
                            onFocusAtEndChange = onFocusAtEndChangeStable,
                            // v5：列表标记序号（同级同类型连续编号）、@文档标题、附件点击
                            markerIndex = if (flat.node.marker == null) -1 else
                                childrenOf(allNodes, flat.node.parentId)
                                    .filter { it.marker == flat.node.marker }
                                    .indexOfFirst { it.id == flat.node.id },
                            refDocTitle = flat.node.refDocId?.let { ui.refTitles[it] },
                            onRefClick = { n ->
                                val rid = n.refDocId ?: return@NodeRow
                                scope.launch {
                                    if (repo.getDoc(rid) != null) nav.openEditor(rid) else toast("引用的文档已不存在")
                                }
                            },
                            onAttachmentClick = { n, item ->
                                ui.attachNode = n
                                ui.previewAttachment = item
                            },
                            tableSel = ui.tableMenu?.takeIf { it.nodeId == flat.node.id },
                            onTableMenu = { n, isRow, idx -> ui.tableMenu = TableMenuReq(n.id, isRow, idx) },
                            active = activeEdit,
                            onActivate = onActivateStable,
                            mentionReq = ui.mention?.takeIf { it.nodeId == flat.node.id },
                            mentionCommit = ui.mentionCommit?.takeIf { it.nodeId == flat.node.id },
                            onMentionQuery = { ui.mentionQuery = it },
                            onMentionCancel = { ui.mention = null; ui.mentionQuery = "" },
                            onMentionCommitted = { n, newText, mc ->
                                scope.launch {
                                    if (mc.kind == '@') {
                                        repo.updateNode(n.copy(text = newText, refDocId = mc.value))
                                        ui.refTitles = ui.refTitles + (mc.value to (repo.getDoc(mc.value)?.title?.ifBlank { "无标题" } ?: "文档"))
                                    } else {
                                        repo.updateNode(n.copy(text = newText, tag = mc.value))
                                    }
                                }
                                ui.mention = null
                                ui.mentionCommit = null
                                ui.mentionQuery = ""
                            },
                            onShortcut = { action ->
                                // 快捷键作用在当前获得焦点的节点上（没有焦点时用选中节点）。
                                val n = allNodes.firstOrNull { it.id == ui.focusedNodeId }
                                    ?: allNodes.firstOrNull { it.id == ui.selectedNodeId }
                                when (action) {
                                    "undo" -> undo()
                                    "redo" -> redo()
                                    "find" -> showSearch = true
                                    "indent" -> if (n != null) indentNode(n)
                                    "outdent" -> if (n != null) outdentNode(n)
                                    "bold", "italic", "underline" -> if (n != null) {
                                        ui.selectedNodeId = n.id
                                        onStyleKey(action)
                                    }
                                }
                            }
                        )
                    }
                    // 官方 .outliner-tree-footer：最后一行下面一条 30px 高的空白条，点一下在末尾新建节点
                    // （聚焦页里是该主题的最后一个子节点，否则是顶级最后一个），黑圆心 + 光标 + 键盘。
                    // 不管点的是哪一级旁边，都只建这一个位置的节点——不能建子节点。
                    item(key = "tree-footer") {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { if (!readOnly && !ui.multiSelecting) addRootNode() }
                        )
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
            // 共用编辑区域：唯一的行内输入框，盖在列表上（范围与列表一致，滚出去的部分裁掉）。
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .clipToBounds()
                    .onGloballyPositioned {
                        val o = it.positionInRoot()
                        if (ui.overlayOriginX != o.x) ui.overlayOriginX = o.x
                        if (ui.overlayOriginY != o.y) ui.overlayOriginY = o.y
                    }
            ) {
                val activeFlat = if (readOnly || ui.multiSelecting) null
                    else visible.firstOrNull { it.node.id == ui.focusedNodeId }
                if (activeFlat != null) {
                    ActiveNodeEditor(
                        node = activeFlat.node,
                        active = activeEdit,
                        originX = ui.overlayOriginX,
                        originY = ui.overlayOriginY,
                        listState = listState,
                        searchQuery = searchQuery,
                        holdFocus = ui.focusedTableCell?.first == activeFlat.node.id ||
                            ui.descEditingNodeId == activeFlat.node.id,
                        mentionReq = ui.mention?.takeIf { it.nodeId == activeFlat.node.id },
                        mentionCommit = ui.mentionCommit?.takeIf { it.nodeId == activeFlat.node.id },
                        focusAtEndNodeId = ui.focusAtEndNodeId,
                        onFocusAtEndChange = onFocusAtEndChangeStable,
                        onTextChange = { id, text -> scheduleTextSave(id, text) },
                        onEdit = onEditStable,
                        onEnter = onEnterAtStable,
                        onBackspaceEmpty = onBackspaceEmptyStable,
                        onFocus = onFocusStable,
                        onShortcut = onShortcutStable,
                        onMentionQuery = { ui.mentionQuery = it },
                        onMentionCancel = { ui.mention = null; ui.mentionQuery = "" },
                        onMentionCommitted = { n, newText, mc ->
                            scope.launch {
                                if (mc.kind == '@') {
                                    repo.updateNode(n.copy(text = newText, refDocId = mc.value))
                                    ui.refTitles = ui.refTitles + (mc.value to (repo.getDoc(mc.value)?.title?.ifBlank { "无标题" } ?: "文档"))
                                } else {
                                    repo.updateNode(n.copy(text = newText, tag = mc.value))
                                }
                            }
                            ui.mention = null
                            ui.mentionCommit = null
                            ui.mentionQuery = ""
                        }
                    )
                }
            }
            }
        }
    }

    // ---------- 弹窗 ----------
    // ⋯ 菜单：右侧浮动白卡（对照 G10/083203），非系统 DropdownMenu。
    EditorDialogs(
        ui = ui, nav = nav, docId = docId, allNodes = allNodes, visible = visible,
        selectedNode = selectedNode, drawerState = drawerState,
        undoStack = undoStack, redoStack = redoStack, attachPicker = attachPicker,
        toast = ::toast, downloadImageToGallery = ::downloadImageToGallery,
        pushSnapshot = ::pushSnapshot, undo = ::undo, redo = ::redo,
        removeAttachment = ::removeAttachment, openImagePreview = ::openImagePreview,
        doExport = ::doExport, addToDesktop = ::addToDesktop,
        toggleExpandAll = ::toggleExpandAll, toggleExpandLevel = ::toggleExpandLevel,
    )
}

/**
 * EditorScreen 末尾的所有弹窗 / 底部面板。官方也是把这些拆成独立小组件；
 * 拆出来后 EditorScreen 本体少了约 700 行，D8 寄存器压力随之下降。
 */
@Composable
private fun EditorDialogs(
    ui: EditorUi,
    nav: NavActions,
    docId: String,
    allNodes: List<com.xiaobu.app.data.Node>,
    visible: List<FlatNode>,
    selectedNode: Node?,
    drawerState: androidx.compose.material3.DrawerState,
    undoStack: ArrayDeque<List<Node>>,
    redoStack: ArrayDeque<List<Node>>,
    attachPicker: androidx.activity.compose.ManagedActivityResultLauncher<String, android.net.Uri?>,
    toast: (String) -> Unit,
    downloadImageToGallery: (Node) -> Unit,
    pushSnapshot: () -> Unit,
    undo: () -> Unit,
    redo: () -> Unit,
    removeAttachment: (Node, com.xiaobu.app.util.AttachmentItem) -> Unit,
    openImagePreview: (String) -> Unit,
    doExport: (String) -> Unit,
    addToDesktop: () -> Unit,
    toggleExpandAll: () -> Unit,
    toggleExpandLevel: (Int) -> Unit,
) {
    val repo = App.repo
    val prefs = repo.prefs
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    if (ui.showMenu) {
        val density = LocalDensity.current
        // 官方实测（同机截图）：卡片宽 224dp、圆角 8dp、纯白底；离屏幕右缘 8dp；
        // 顶边在状态栏下方 45.3dp（压在顶栏上，旧版 57dp / 宽 240dp / 圆角 16dp）。
        val topOffset = with(density) {
            WindowInsets.statusBars.getTop(density) + 45.33.dp.roundToPx()
        }
        val offsetX = with(density) { 8.dp.roundToPx() }
        val menuShape = RoundedCornerShape(8.dp)
        Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(-offsetX, topOffset),
            onDismissRequest = { ui.showMenu = false }
        ) {
            Column(
                Modifier
                    .width(224.dp)
                    .shadow(
                        16.dp, menuShape,
                        ambientColor = Color(0x40000000), spotColor = Color(0x40000000)
                    )
                    .background(palette.surface, menuShape)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    MenuTopAction(
                        icon = EditorMenuIcons.Undo, label = "撤销",
                        enabled = undoStack.isNotEmpty(),
                        onClick = { ui.showMenu = false; undo() }
                    )
                    MenuTopAction(
                        icon = EditorMenuIcons.Redo, label = "回退",
                        enabled = redoStack.isNotEmpty(),
                        onClick = { ui.showMenu = false; redo() }
                    )
                    MenuTopAction(
                        icon = MenuIcons.Restore, label = "历史版本",
                        enabled = true,
                        onClick = { ui.showMenu = false; nav.openHistory(docId) }
                    )
                }
                MenuCardDivider()
                Spacer(Modifier.height(8.dp))
                MenuCardRow(icon = MenuIcons.Share, label = "分享与协作") {
                    ui.showMenu = false; ui.showShareSheet = true
                }
                MenuCardRow(icon = EditorMenuIcons.Export, label = "导出") {
                    ui.showMenu = false; ui.showExportSheet = true
                }
                MenuCardRow(icon = EditorMenuIcons.UploadCloud, label = "上传文件") {
                    // 官方“文件”面板（editor_dialog_upload_file）：给当前节点添加附件。
                    ui.showMenu = false
                    val target = selectedNode
                        ?: allNodes.firstOrNull { it.id == ui.focusedNodeId }
                        ?: visible.firstOrNull()?.node
                        ?: allNodes.firstOrNull()
                    if (target != null) ui.attachNode = target else toast("文档还没有可添加文件的主题")
                }
                Spacer(Modifier.height(8.dp))
                MenuCardDivider()
                Spacer(Modifier.height(8.dp))
                MenuCardRow(icon = EditorMenuIcons.Toc, label = "目录") {
                    ui.showMenu = false; scope.launch { drawerState.open() }
                }
                MenuCardRow(icon = EditorMenuIcons.Template, label = "保存为模板") {
                    ui.showMenu = false; ui.showTemplateDialog = true
                }
                // 官方这张菜单里没有“今日速记”“快捷键列表”两项（对照同机截图），已移除；
                // 对应功能的代码（今日速记 / 快捷键帮助面板）仍保留，只是不再从这里进入。
                MenuCardRow(icon = EditorMenuIcons.Settings, label = "显示/功能设置", trailingChevron = true) {
                    ui.showMenu = false; ui.showSettings = true
                }
                MenuCardRow(icon = MenuIcons.AddToHome, label = "添加到桌面") {
                    ui.showMenu = false; addToDesktop()
                }
                Spacer(Modifier.height(8.dp))
                MenuCardDivider()
                Spacer(Modifier.height(8.dp))
                MenuCardRow(icon = MenuIcons.Trash, label = "删除", danger = true) {
                    ui.showMenu = false; ui.showDeleteConfirm = true
                }
                Spacer(Modifier.height(8.dp))
                MenuCardDivider()
                val d = ui.doc
                val statColor = if (palette.isDark) palette.hint else Color(0xFF777979)
                Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 13.2.dp, bottom = 9.2.dp)) {
                    Text(
                        "文档统计：${allNodes.size} 条主题，${allNodes.sumOf { it.text.length + it.desc.length }} 字",
                        color = statColor, fontSize = 11.sp, lineHeight = 16.2.sp
                    )
                    if (d != null) {
                        Text("创建时间：${formatDate(d.createdAt)}", color = statColor, fontSize = 11.sp, lineHeight = 16.2.sp)
                        Text("最后编辑：${formatDate(d.updatedAt)}", color = statColor, fontSize = 11.sp, lineHeight = 16.2.sp)
                    }
                }
            }
        }
    }

    // 导出：官方“导出为”底部面板（editor_export_select_menu）见下方 ExportSheet；
    // 隐藏水印与偏好共用，隐藏挖空只对本次导出生效。
    val hideWatermarkPref by prefs.hideWatermark.collectAsState()
    if (ui.showExportSheet) {
        ExportSheet(
            hideWatermark = hideWatermarkPref,
            onHideWatermarkChange = { prefs.setHideWatermark(it) },
            hideCloze = ui.exportHideCloze,
            onHideClozeChange = { ui.exportHideCloze = it },
            hasCloze = allNodes.any { it.clozeHidden },
            onDismiss = { ui.showExportSheet = false },
            onPick = { kind ->
                ui.showExportSheet = false
                doExport(kind)
            }
        )
    }
    ui.exportPreview?.let { st ->
        ExportPreviewDialog(
            state = st,
            onSwitch = { openImagePreview(it) },
            onShare = { st.files?.let { shareFiles(context, it, "image/png", "分享图片") } },
            onSave = {
                val fs = st.files
                if (fs != null) {
                    scope.launch {
                        val n = withContext(Dispatchers.IO) { saveImagesToAlbum(context, fs) }
                        toast(if (n > 0) "已保存到相册" else "保存失败")
                    }
                }
            },
            onDismiss = { ui.exportPreview = null }
        )
    }
    if (ui.showShareSheet) {
        ShareSheet(
            encrypted = ui.doc?.isEncrypted == true,
            onPassword = { ui.showShareSheet = false; ui.pwdTarget = ui.doc },
            onDismiss = { ui.showShareSheet = false },
            onExport = { kind ->
                ui.showShareSheet = false
                if (kind == "pick") ui.showExportSheet = true else doExport(kind)
            }
        )
    }
    // 文档密码：设置 / 取消（与首页文档菜单同一套对话框）。
    ui.pwdTarget?.let { d ->
        if (d.isEncrypted) {
            ConfirmDialog(
                title = "取消加密",
                message = "取消后打开该文档将不再需要密码，确定取消加密吗？",
                confirmText = "取消加密",
                onConfirm = {
                    ui.pwdTarget = null
                    scope.launch {
                        repo.setDocPassword(d, null)
                        ui.doc = repo.getDoc(docId)
                        toast("已取消加密")
                    }
                },
                onDismiss = { ui.pwdTarget = null }
            )
        } else {
            com.xiaobu.app.ui.home.PasswordDialog(
                title = "设置加密密码",
                isNew = true,
                onConfirm = { pw ->
                    ui.pwdTarget = null
                    scope.launch {
                        repo.setDocPassword(d, pw)
                        ui.doc = repo.getDoc(docId)
                        toast("已加密")
                    }
                },
                onDismiss = { ui.pwdTarget = null }
            )
        }
    }

    // 展开 / 折叠：对照官方截图逐像素实测复刻（屏宽 1080px、密度 3.0）：
    // 宽 80dp、高 216dp、圆角 4dp、无阴影、底色 #EFF0F2；菜单底距胶囊按钮顶 3dp；
    // 标题 12sp 次要色、四项 14sp，字距 -0.65sp（官方字距偏紧）；
    // 分隔线 24dp×0.67dp；各行高度 47/47/40/40/39.5dp（官方首项偏高），
    // 第 2~4 项文字比行中心高约 3.4dp（官方文字贴近上分隔线）。
    if (ui.showExpandMenu) {
        val density = LocalDensity.current
        val menuWidth = 80.dp
        val menuHeight = 216.dp
        val bounds = ui.expandButtonBounds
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
            onDismissRequest = { ui.showExpandMenu = false }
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
                            .clickable { ui.showExpandMenu = false; action() },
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

    if (ui.showSettings) {
        // 显示/功能设置（官方面板，大纲与导图共用）
        DisplaySettingsSheet(onDismiss = { ui.showSettings = false })
    }

    if (ui.showStats) {
        val d = ui.doc
        AlertDialog(
            onDismissRequest = { ui.showStats = false },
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
                TextButton(onClick = { ui.showStats = false }) { Text("关闭", color = XiaobuColors.Primary, fontSize = 15.sp) }
            },
            containerColor = palette.surface
        )
    }

    if (ui.showTemplateDialog) {
        TextInputDialog(
            title = "保存为模板",
            initial = ui.doc?.title ?: "",
            placeholder = "输入模板名",
            onConfirm = { name ->
                ui.showTemplateDialog = false
                if (name.isBlank()) {
                    toast("模板名不能为空")
                } else {
                    val d = ui.doc
                    if (d != null) {
                        scope.launch {
                            repo.saveAsTemplate(d, name)
                            toast("已保存为模板")
                        }
                    }
                }
            },
            onDismiss = { ui.showTemplateDialog = false }
        )
    }

    if (ui.showDeleteConfirm) {
        ConfirmDialog(
            title = "删除文档",
            message = "删除后将移入回收站，7 天内可恢复。确定删除「${ui.doc?.title ?: ""}」吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                ui.showDeleteConfirm = false
                val d = ui.doc
                if (d != null) {
                    scope.launch {
                        repo.trashDoc(d)
                        nav.home()
                    }
                }
            },
            onDismiss = { ui.showDeleteConfirm = false }
        )
    }

    // 全屏图片查看页（对照官方图三 170321）：黑底、图片 Fit 居中；左下角 x/y 药丸；
    // 右下角编辑/删除/下载；左右滑动切换本文档其他带图节点；点图片或按返回关闭。
    ui.fullscreenImage?.let { startNode ->
        val imageNodes = remember(allNodes) {
            visible.map { it.node }.filter { it.imagePath != null }
        }
        val startIndex = imageNodes.indexOfFirst { it.id == startNode.id }.coerceAtLeast(0)
        var page by remember(startNode.id) { mutableStateOf(startIndex) }
        val currentNode = imageNodes.getOrNull(page) ?: startNode
        Dialog(
            onDismissRequest = { ui.fullscreenImage = null },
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
                            .clickable { ui.fullscreenImage = null }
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
                        ui.annotatingNode = currentNode
                    }
                    ViewerCircleButton(icon = Icons.Outlined.Delete, desc = "删除") {
                        ui.deleteImageNode = currentNode
                    }
                    ViewerCircleButton(icon = Icons.Outlined.FileDownload, desc = "下载") {
                        downloadImageToGallery(currentNode)
                    }
                }
            }
        }
    }

    ui.deleteImageNode?.let { node ->
        ConfirmDialog(
            title = "删除图片",
            message = "确定删除该节点的图片吗？",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                scope.launch { repo.updateNode(node.copy(imagePath = null, imageWidthDp = null)) }
                ui.deleteImageNode = null
                ui.fullscreenImage = null
            },
            onDismiss = { ui.deleteImageNode = null }
        )
    }

    // 图片标注页（对照官方图四 170328）：取消丢弃回查看页，完成合成保存回编辑器。
    ui.annotatingNode?.let { node ->
        if (node.imagePath != null) {
            FullScreenImageDialog(onDismiss = { ui.annotatingNode = null }) { topPad ->
                ImageAnnotationEditor(
                    topInset = topPad,
                    sourceFile = privateImageFile(context, node.imagePath!!),
                    onCancel = { ui.annotatingNode = null },
                    onDone = { newFile ->
                        scope.launch {
                            repo.updateNode(node.copy(imagePath = "images/${newFile.name}"))
                        }
                        ui.annotatingNode = null
                        ui.fullscreenImage = null
                    }
                )
            }
        }
    }

    // 表格结构设置：只读预览 + 加减行列（内容在图一表格里直接输入，不在这里改）。
    // 初始化用格子内联编辑的最新内容（若有），否则用库值，避免覆盖 500ms 内的输入。
    ui.tableNode?.let { node ->
        var tableData by remember(node.id) {
            mutableStateOf(
                ui.pendingTable?.takeIf { it.first == node.id }?.second
                    ?: parseTable(node.tableJson)
            )
        }
        AlertDialog(
            onDismissRequest = { ui.tableNode = null },
            title = { Text("表格", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                TableEditor(initial = tableData, onChange = { tableData = it })
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repo.updateNode(node.copy(tableJson = tableToJson(tableData))) }
                    ui.tableNode = null
                }) { Text("保存", color = XiaobuColors.Primary, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { ui.showDeleteTableConfirm = true }) {
                        Text("删除表格", color = XiaobuColors.Danger, fontSize = 15.sp)
                    }
                    TextButton(onClick = { ui.tableNode = null }) { Text("取消", color = palette.hint, fontSize = 15.sp) }
                }
            },
            containerColor = palette.surface
        )
    }

    ui.tableMenu?.let { req ->
        val target = allNodes.firstOrNull { it.id == req.nodeId }
        if (target == null) {
            ui.tableMenu = null
        } else {
            // 用格子里最新输入的内容（防抖前）作基底，避免覆盖 500ms 内的输入。
            val base = ui.pendingTable?.takeIf { it.first == target.id }?.second ?: parseTable(target.tableJson)
            fun apply(next: TableData) {
                pushSnapshot()
                ui.pendingTable = null
                scope.launch { repo.updateNode(target.copy(tableJson = tableToJson(next))) }
                ui.tableMenu = null
            }
            TableOpSheet(
                isRow = req.isRow,
                onDismiss = { ui.tableMenu = null },
                onAddBefore = { apply(if (req.isRow) base.addRowAt(req.index) else base.addColAt(req.index)) },
                onAddAfter = { apply(if (req.isRow) base.addRowAt(req.index + 1) else base.addColAt(req.index + 1)) },
                onDeleteTable = {
                    pushSnapshot()
                    ui.pendingTable = null
                    scope.launch { repo.updateNode(target.copy(tableJson = null)) }
                    ui.tableMenu = null
                },
                onDelete = {
                    val next = if (req.isRow) base.deleteRowAt(req.index) else base.deleteColAt(req.index)
                    if (next === base) {
                        // 只剩最后一行 / 一列时再删，等于删掉整个表格。
                        pushSnapshot()
                        ui.pendingTable = null
                        scope.launch { repo.updateNode(target.copy(tableJson = null)) }
                        ui.tableMenu = null
                    } else apply(next)
                }
            )
        }
    }

    // 删表二次确认：确认后先推撤销快照（撤销可恢复表格），再删表。
    if (ui.showDeleteTableConfirm) {
        val node = ui.tableNode
        AlertDialog(
            onDismissRequest = { ui.showDeleteTableConfirm = false },
            title = { Text("删除表格", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = { Text("确定要删除这个表格吗？表格内容将一并删除，可用撤销恢复。", color = palette.text, fontSize = 15.sp) },
            confirmButton = {
                TextButton(onClick = {
                    if (node != null) {
                        pushSnapshot()
                        scope.launch { repo.updateNode(node.copy(tableJson = null)) }
                    }
                    ui.showDeleteTableConfirm = false
                    ui.tableNode = null
                }) { Text("删除", color = XiaobuColors.Danger, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { ui.showDeleteTableConfirm = false }) {
                    Text("取消", color = palette.hint, fontSize = 15.sp)
                }
            },
            containerColor = palette.surface
        )
    }

    // ---- v5：官方面板挂载（链接 / 标签 / 添加图标 / @文档 / 列表标记 / 快捷键 / 文件 / 预览 / 导出 / 分享 / 今日速记 / 引导 / 恢复）----
    ui.linkNode?.let { n ->
        LinkInputDialog(
            initial = n.linkUrl ?: "",
            onDismiss = { ui.linkNode = null },
            onConfirm = { url ->
                scope.launch { repo.updateNode(n.copy(linkUrl = url.ifBlank { null })) }
                ui.linkNode = null
            }
        )
    }
    ui.tagPickerNode?.let { n ->
        TagPickerSheet(
            current = n.tag,
            onDismiss = { ui.tagPickerNode = null },
            onPick = { t ->
                scope.launch { repo.updateNode(n.copy(tag = t)) }
                ui.tagPickerNode = null
            }
        )
    }
    ui.emojiPickerNode?.let { n ->
        EmojiIconSheet(
            current = n.icon,
            onDismiss = { ui.emojiPickerNode = null },
            onPick = { e ->
                scope.launch { repo.updateNode(n.copy(icon = e)) }
                ui.emojiPickerNode = null
            },
            onClear = {
                scope.launch { repo.updateNode(n.copy(icon = null)) }
                ui.emojiPickerNode = null
            }
        )
    }
    ui.refPickerNode?.let { n ->
        DocRefSheet(
            excludeDocId = docId,
            onDismiss = { ui.refPickerNode = null },
            onPick = { id ->
                scope.launch {
                    repo.updateNode(n.copy(refDocId = id))
                    ui.refTitles = ui.refTitles + (id to (repo.getDoc(id)?.title?.ifBlank { "无标题" } ?: "文档"))
                }
                ui.refPickerNode = null
            }
        )
    }
    if (ui.showMarkerPopup) {
        val n = selectedNode
        MarkerPopup(
            current = n?.marker,
            onDismiss = { ui.showMarkerPopup = false },
            onSelect = { m ->
                ui.showMarkerPopup = false
                val targets = if (ui.multiSelecting) allNodes.filter { it.id in ui.multiSelected } else listOfNotNull(n)
                scope.launch { targets.forEach { repo.updateNode(it.copy(marker = m)) } }
            }
        )
    }
    if (ui.showHeadingPopup && ui.multiSelecting && ui.showStylePanel) {
        HeadingPopup(
            anchor = ui.fmtBarBounds,
            current = allNodes.firstOrNull { it.id in ui.multiSelected }?.sizeLevel ?: 0,
            onDismiss = { ui.showHeadingPopup = false },
            onPick = { lvl ->
                ui.showHeadingPopup = false
                val targets = allNodes.filter { it.id in ui.multiSelected }
                scope.launch { targets.forEach { repo.updateNode(it.copy(sizeLevel = lvl)) } }
            }
        )
    }
    if (ui.showShortcutHelp) ShortcutHelpPopup { ui.showShortcutHelp = false }
    // “文件”面板始终读库里该节点的最新附件，避免添加/删除后面板显示旧值。
    ui.attachNode?.let { an ->
        val fresh = allNodes.firstOrNull { it.id == an.id } ?: an
        FileSheet(
            items = com.xiaobu.app.util.Attachments.decode(fresh.attachments),
            onDismiss = { ui.attachNode = null },
            onPick = { ui.attachPickNode = fresh; attachPicker.launch("*/*") },
            onOpen = { ui.attachNode = null; ui.previewAttachment = it },
            onSave = { toast(if (com.xiaobu.app.util.Attachments.saveToDownloads(context, it)) "已保存到“下载”目录" else "保存失败（系统未授予存储权限）") },
            onDelete = { removeAttachment(fresh, it) }
        )
    }
    ui.previewAttachment?.let { item ->
        val owner = allNodes.firstOrNull { node -> com.xiaobu.app.util.Attachments.decode(node.attachments).any { it.path == item.path } }
        FilePreviewSheet(
            item = item,
            onDismiss = { ui.previewAttachment = null },
            onOpen = { com.xiaobu.app.util.Attachments.openExternal(context, item) },
            onSave = { toast(if (com.xiaobu.app.util.Attachments.saveToDownloads(context, item)) "已保存到“下载”目录" else "保存失败（系统未授予存储权限）") },
            onDelete = {
                if (owner != null) removeAttachment(owner, item) else ui.previewAttachment = null
            }
        )
    }
    if (ui.showDailyNoteSheet) {
        val templates by repo.templates().collectAsState(initial = emptyList())
        DailyNoteTemplateSheet(
            templates = templates,
            onDismiss = { ui.showDailyNoteSheet = false; ui.dailyNoteTarget = null },
            onUse = { tpl ->
                ui.showDailyNoteSheet = false
                val target = ui.dailyNoteTarget
                ui.dailyNoteTarget = null
                scope.launch {
                    DailyNotePrefs.setTemplateId(tpl?.id)
                    if (target != null) applyDailyNoteTemplate(repo, target, tpl)
                    nav.openEditor(target?.id ?: getOrCreateTodayNote(repo).id)
                }
            }
        )
    }
    ui.recoveryArchive?.let { arch ->
        RecoveryDialog(
            title = arch.title,
            updatedAt = arch.updatedAt,
            nodeCount = com.xiaobu.app.util.Json.nodesFromJson(arch.snapshotJson, docId).size,
            onDiscard = {
                ui.recoveryArchive = null
                scope.launch { repo.clearRecovery(docId) }
            },
            onRestore = {
                ui.recoveryArchive = null
                scope.launch {
                    val restored = com.xiaobu.app.util.Json.nodesFromJson(arch.snapshotJson, docId)
                    repo.nodes.deleteByDoc(docId)
                    repo.nodes.insertAll(restored)
                    repo.refreshDocStats(docId)
                    repo.clearRecovery(docId)
                    toast("已恢复未保存的编辑")
                }
            }
        )
    }
    if (ui.showGuide) {
        EditorGuideDialog {
            ui.showGuide = false
            DailyNotePrefs.setGuideDone()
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
    fontFamily: androidx.compose.ui.text.font.FontFamily?,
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
    descFlash: Boolean = false,
    onDescBlur: (Node) -> Unit,
    onDescDebounced: (Node, String) -> Unit,
    multiSelecting: Boolean = false,
    multiSelected: Boolean = false,
    selTop: Boolean = false,
    selBottom: Boolean = false,
    onBulletLongPress: (Node) -> Unit = {},
    onRowSelectToggle: (Node) -> Unit = {},
    // 折叠 / 展开动画：本行角色（0 无、1 被折叠/展开的子孙、2 后面要补位的行）与动画对象；
    // 箭头方向在动画期间以动画为准（折叠时库里要等动画结束才写，箭头不能晚转）。
    foldAnim: FoldAnim? = null,
    foldRole: Int = 0,
    arrowExpandedOverride: Boolean? = null,
    // 敲字上报：编辑器用它记上次敲字时间，退出时只等防抖真正需要的时间。
    onEdit: () -> Unit = {},
    // 退格接力光标：要把光标落到文字末尾的节点 id，及改它的回调
    //（删节点接力到上一个节点、描述退格回标题时用；点按获得焦点时不用）。
    focusAtEndNodeId: String? = null,
    onFocusAtEndChange: (String?) -> Unit = {},
    // v5：列表标记序号（-1=无标记）、@文档引用的标题及点击、附件点击
    markerIndex: Int = -1,
    refDocTitle: String? = null,
    onRefClick: (Node) -> Unit = {},
    onAttachmentClick: (Node, com.xiaobu.app.util.AttachmentItem) -> Unit = { _, _ -> },
    // 硬件键盘快捷键动作：undo / redo / bold / italic / underline / find / indent / outdent
    onShortcut: (String) -> Unit = {},
    // 官方 @ / # 行内联想：触发请求、选中后的提交、查询词上报、取消、提交完成回调
    mentionReq: MentionReq? = null,
    mentionCommit: MentionCommit? = null,
    onMentionQuery: (String) -> Unit = {},
    onMentionCancel: () -> Unit = {},
    onMentionCommitted: (Node, String, MentionCommit) -> Unit = { _, _, _ -> },
    // 官方表格：点行 / 列把手弹“操作”菜单（TableMenuHandler），选中的行 / 列淡紫底
    tableSel: TableMenuReq? = null,
    onTableMenu: (Node, Boolean, Int) -> Unit = { _, _, _ -> },
    // 共用编辑区域：正在编辑的行只占位，真正的输入框是 EditorScreen 里唯一的 ActiveNodeEditor。
    active: ActiveEdit = remember { ActiveEdit() },
    onActivate: (Node, TextRange) -> Unit = { _, _ -> }
) {
    val node = flat.node
    val palette = LocalPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val isTitleStyle = node.isTitle || (markdownEnabled && node.text.startsWith("# "))
    // 字号样式（官方 editor_fontsize_style_list）：正文 / H1 / H2 / H3。
    val sizeLevel = node.sizeLevel.coerceIn(0, 3)
    val fontSize = when {
        sizeLevel == 1 -> bodySp + 10f
        sizeLevel == 2 -> bodySp + 6f
        sizeLevel == 3 -> bodySp + 3f
        isTitleStyle -> bodySp + 4f
        else -> bodySp
    }
    // 本行显示的文字：当前编辑的节点用共用输入框里的实时文字；其它行用“已敲但还没写库”的文字，否则用库里的。
    val isActiveRow = isFocused && !readOnly
    val liveText = if (active.nodeId == node.id) active.value.text else (active.pending[node.id] ?: node.text)
    // 滑动性能：没在编辑的行只画一段静态文字（BasicText），点按后由共用输入框接手。
    val staticLayout = remember(node.id) { arrayOfNulls<androidx.compose.ui.text.TextLayoutResult>(1) }
    // 图片长宽比：Coil 加载成功后取原图尺寸，加载前用官方实测比 0.46 占位。
    var imageRatio by remember(node.imagePath) { mutableStateOf(0.46f) }

    // 表格内容：本地 state + 500ms 防抖写库（与标题/描述同一套，不推撤销快照）。
    // 提到 if 外（条件 remember 会在表格增删时错位）；无表时直接返回，不写库。
    var tableData by remember(node.id, node.tableJson) { mutableStateOf(parseTable(node.tableJson)) }
    LaunchedEffect(tableData) {
        if (node.tableJson.isNullOrBlank()) return@LaunchedEffect
        delay(500)
        if (tableToJson(tableData) != node.tableJson) onTableDebounced(node, tableData)
    }
    // 描述行内编辑：与标题同一套保存方式（本地 state + 500ms 防抖写库，不推撤销快照）。
    var descText by remember(node.id, node.desc) { mutableStateOf(node.desc) }
    // 描述输入框同样用 TextFieldValue，套用官方光标。
    var descField by remember(node.id) { mutableStateOf(TextFieldValue(node.desc, TextRange(node.desc.length))) }
    LaunchedEffect(descText) {
        if (descField.text != descText) descField = TextFieldValue(descText, TextRange(descText.length))
    }
    val descCursor = rememberOfficialCursor(descField, bodySp - 2f)
    val descFocusRequester = remember { FocusRequester() }
    val descBlurScope = rememberCoroutineScope()
    var descHasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(descText) {
        if (descText == node.desc) return@LaunchedEffect
        delay(500)
        if (descText != node.desc) onDescDebounced(node, descText)
    }
    // 描述块顶在“本行坐标系”里的 y（像素）；-1 = 还没量到。给描述引导线定起点。
    val descAnchor = remember { DescAnchor() }
    var descTopPx by remember { mutableStateOf(-1f) }
    fun updateDescTop() {
        val r = descAnchor.row
        val d = descAnchor.desc
        if (r != null && d != null && r.isAttached && d.isAttached) {
            val y = r.localPositionOf(d, Offset.Zero).y
            if (kotlin.math.abs(y - descTopPx) > 0.5f) descTopPx = y
        }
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
        fontFamily = fontFamily,
        fontWeight = if (node.bold || isTitleStyle || sizeLevel > 0) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (decorations.isEmpty()) TextDecoration.None else TextDecoration.combine(decorations),
        // 荧光笔颜色（官方 7 色）：默认黄 #99FFFF26。
        background = if (node.highlight) highlightColorOf(node.hlColor) else Color.Transparent,
        lineHeight = (fontSize * lineMult).sp
    )
    // 匹配高亮改为文字橙色底（对照官方图12），不再整行浅紫底。
    // 缩进引导线（对照 G9/G12/G13）：子节点左侧竖线，从父圆点连到子圆点；
    // 有子节点且未折叠时，从本行圆点向下画到行底；有描述（或正在编辑描述）时
    // 也从圆点向下画同样的竖线覆盖描述区（对照官方图一/图二）。
    // 官方实测（同机截图）：引导线 1dp 宽、颜色 #DFE0E3；每级缩进 26dp；
    // 线画在父圆点正下方，从“父行底”一直连到最后一个后代行底，父圆点与线之间留空；
    // 行高 31.67dp（旧版 33.3dp），圆点中心距行顶 15.33dp。
    val guideColor = if (palette.isDark) palette.divider else Color(0xFFDFE0E3)
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (foldRole == 2 && foldAnim != null) Modifier.graphicsLayer {
                    // 后面的行：折叠时 min(0.8×时长,120ms) ease 上移；展开时整段时长 ease-out 从上方滑下。
                    val p = foldAnim.progress.value
                    val k = if (foldAnim.collapsing) {
                        val v = minOf(0.8f * foldAnim.durationMs, 120f)
                        FoldEase.transform((p * foldAnim.durationMs / v).coerceIn(0f, 1f))
                    } else {
                        1f - FoldEaseOut.transform(p)
                    }
                    translationY = -foldAnim.heightPx * k
                } else Modifier
            )
            // 多选：选中行的灰底（官方 #EBEDEC、圆角 4dp、相邻选中行合并成一块、右侧留出槽栏 + 12dp）。
            .then(
                if (multiSelected) Modifier.drawBehind {
                    val r = 4.dp.toPx()
                    val tl = if (selTop) 0f else r
                    val bl = if (selBottom) 0f else r
                    val path = androidx.compose.ui.graphics.Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                0f, 0f, size.width - 32.dp.toPx(), size.height,
                                androidx.compose.ui.geometry.CornerRadius(tl), androidx.compose.ui.geometry.CornerRadius(tl),
                                androidx.compose.ui.geometry.CornerRadius(bl), androidx.compose.ui.geometry.CornerRadius(bl)
                            )
                        )
                    }
                    drawPath(path, if (palette.isDark) palette.capsuleBg else Color(0xFFEBEDEC))
                } else Modifier
            )
            .then(
                if (multiSelecting) Modifier.multiEndCell(multiSelected, selTop, selBottom, palette.isDark)
                else Modifier.rowEndStrip(palette.isDark, foldAnim, foldRole, node.id)
            )
            // 只有带描述（要量描述块位置画引导线）的行才需要布局坐标；
            // 其余行不挂这个回调，滑动时每帧少一次回调。
            .then(
                if (node.desc.isNotBlank() || isDescEditing) Modifier.onGloballyPositioned { descAnchor.row = it; updateDescTop() }
                else Modifier
            )
            .drawBehind {
              withFoldY(foldAnim, foldRole, node.id) {
                val lineW = 1.dp.toPx()
                val bulletY = 15.33.dp.toPx()
                // 每个祖先层级各画一条贯穿本行的竖线：相邻行首尾相接，
                // 整体就是“父行底 → 最后一个后代行底”的连续引导线。
                for (level in 0 until flat.depth) {
                    val ax = (level * 26 + 12).dp.toPx()
                    drawLine(guideColor, Offset(ax, 0f), Offset(ax, size.height), strokeWidth = lineW)
                }
                // 本节点有描述 / 图片时画自己的竖线。官方：描述的线从“正文行底”（描述块上方 7.5dp）
                // 一直连到本行底，圆点和线之间留空；只有图片时仍从圆点往下。
                if (node.desc.isNotBlank() || isDescEditing || node.imagePath != null) {
                    val selfX = (flat.depth * 26 + 12).dp.toPx()
                    val hasDesc = node.desc.isNotBlank() || isDescEditing
                    val startY = if (hasDesc && node.imagePath == null && descTopPx >= 0f) {
                        descTopPx + 4.33.dp.toPx()
                    } else bulletY
                    drawLine(guideColor, Offset(selfX, startY), Offset(selfX, size.height), strokeWidth = lineW)
                }
              }
            }
            // 右侧灰色槽栏（最右 20dp）：多选时点按切换选中；普通模式下长按进入多选（官方行为）。
            .then(
                if (multiSelecting) Modifier.pointerInput(node.id) {
                    detectTapGestures { off ->
                        if (off.x >= size.width - 20.dp.toPx()) onRowSelectToggle(node)
                    }
                } else if (!readOnly) Modifier.pointerInput(node.id) {
                    // 官方 .outliner-node-sidebar 的 press 手势（整条槽栏含三角，约 250ms，抖动 >9dp 取消）。
                    // 用 Initial 阶段先于子控件拿到事件：三角的点击处理不会再吞掉长按；
                    // 没按够时间就松手 / 滑动，则一个事件都不消费，三角点按、列表滚动照常。
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        if (down.position.x < size.width - 20.dp.toPx()) return@awaitEachGesture
                        val slop = 9.dp.toPx()
                        val pressed = withTimeoutOrNull<Boolean>(250L) {
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                val c = ev.changes.firstOrNull { it.id == down.id }
                                    ?: return@withTimeoutOrNull false
                                if (!c.pressed) return@withTimeoutOrNull false
                                if ((c.position - down.position).getDistance() > slop) return@withTimeoutOrNull false
                            }
                            false
                        }
                        if (pressed == null) {
                            // 超时仍按着 = 长按：进入多选，并吞掉本次手势剩余事件（松手不再触发三角点击）。
                            onBulletLongPress(node)
                            do {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                ev.changes.forEach { it.consume() }
                            } while (ev.changes.any { it.pressed })
                        }
                    }
                } else Modifier
            )
            .padding(start = (flat.depth * 26).dp, top = 3.33.dp, bottom = 4.33.dp, end = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // 拖拽手柄默认不显示：长按圆点后出现，上下拖动换位（幕布样式）。
            var accumulated by remember { mutableStateOf(0f) }
            var dragActive by remember { mutableStateOf(false) }
            var moved by remember { mutableStateOf(false) }
            // 正文部分（拖拽手柄 / 圆点 / 待办框 / 图标 / 文字）：折叠 / 展开时 scale(.2) + 淡入淡出，
            // 原点在缩进左侧 13dp、父行底部；行尾三角属于槽栏，不跟着缩放，单独做 scaleY。
            Row(
                Modifier
                    .weight(1f)
                    .then(
                        if (foldRole == 1 && foldAnim != null) Modifier.graphicsLayer {
                            val a = foldAnim.sidebarScale()
                            alpha = a
                            val sc = 0.2f + 0.8f * a
                            scaleX = sc
                            scaleY = sc
                            val cy = foldAnim.childY[node.id] ?: 0f
                            transformOrigin = TransformOrigin(
                                (-13.dp.toPx()) / size.width.coerceAtLeast(1f),
                                -cy / size.height.coerceAtLeast(1f)
                            )
                        } else Modifier
                    ),
                verticalAlignment = Alignment.Top
            ) {
            if (dragActive) {
                DragGripGlyph(tint = palette.hint, modifier = Modifier.padding(top = 10.dp), glyphSize = 18.dp)
                Spacer(Modifier.width(2.dp))
            }
            // 圆点始终画；待办时在圆点后、正文前再加一个复选框（对照官方 165955）。
            // 官方 .bullet-wrapper：left:3px、宽 = 18px 的圆点框。所以可点区域是 18dp 宽（左右各缩 3dp）；
            // 同时关掉 Compose 的“最小 48dp 触摸区”——否则 24dp 的圆点会把点击范围扩到左右各 12dp，
            // 点正文第一个字旁边也会误进圆点（聚焦）。
            val baseViewConfig = androidx.compose.ui.platform.LocalViewConfiguration.current
            val noMinTouch = remember(baseViewConfig) {
                object : androidx.compose.ui.platform.ViewConfiguration by baseViewConfig {
                    override val minimumTouchTargetSize: androidx.compose.ui.unit.DpSize =
                        androidx.compose.ui.unit.DpSize.Zero
                }
            }
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalViewConfiguration provides noMinTouch
            ) {
            Box(
                Modifier
                    .height(24.dp)
                    // 列表标记文字（如“12.”）比 24dp 宽时按内容撑开。
                    .then(if (node.marker != null) Modifier.widthIn(min = 24.dp) else Modifier.width(24.dp))
                    .padding(horizontal = 3.dp)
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
                if (node.marker != null) {
                    // 列表标记：数字 / 中文数字 / 罗马数字 / 英文字母，替换圆点显示在原位。
                    Text(
                        markerLabel(node.marker, markerIndex), fontSize = 12.sp, maxLines = 1,
                        color = if (palette.isDark) palette.text else Color(0xFF636A70),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                } else {
                    // 多选时选中的、有文字且没有展开子树的节点：圆点外有一圈 18dp 浅灰圆盘（官方 091001）。
                    if (multiSelected && node.text.isNotBlank() && !(flat.hasChildren && !node.collapsed) && !(flat.hasChildren && node.collapsed)) {
                        Box(
                            Modifier
                                .size(18.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (palette.isDark) palette.divider else Color(0xFFDADCDF))
                        )
                    }
                    NodeBullet(
                        filled = flat.hasChildren,
                        collapsed = node.collapsed,
                        color = if (palette.isDark) palette.text else Color(0xFF636A70)
                    )
                }
            }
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
                    .padding(top = 0.8.dp)
                    .clickable(enabled = multiSelecting) { onRowSelectToggle(node) }
            ) {
                if (masked) {
                    Text(
                        text = "•".repeat(liveText.length.coerceAtLeast(3)),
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
                    // 排版必须和编辑模式（BasicTextField，无内边距）完全一致：官方阅读模式只是锁定编辑，
                    // 页面排版不变。旧版这里多了 4dp 上下内边距，所以切到阅读模式每一行都变高、文字也比圆点低。
                    Text(
                        text = highlightSearchMatches(AnnotatedString(liveText), searchQuery),
                        style = textStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (isActiveRow) {
                    // 正在编辑的行：只占位（透明文字，排版与共用输入框完全一致）。
                    // 真正的输入框是 EditorScreen 里唯一的 ActiveNodeEditor——官方整个文档共用一个可编辑区域，
                    // 换节点只是它换内容、换位置，键盘与焦点一直不断（旧版每行一个输入框，换行时焦点会空一帧）。
                    androidx.compose.runtime.SideEffect {
                        if (active.style != textStyle) active.style = textStyle
                        if (active.fontSp != fontSize) active.fontSp = fontSize
                        if (active.styleId != node.id) active.styleId = node.id
                    }
                    androidx.compose.runtime.DisposableEffect(node.id) {
                        onDispose { if (active.posId == node.id) active.posId = null }
                    }
                    androidx.compose.foundation.text.BasicText(
                        text = liveText,
                        style = textStyle.copy(
                            color = Color.Transparent,
                            background = Color.Transparent,
                            textDecoration = TextDecoration.None
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { c ->
                                val p = c.positionInRoot()
                                if (active.left != p.x) active.left = p.x
                                if (active.top != p.y) active.top = p.y
                                if (active.width != c.size.width) active.width = c.size.width
                                if (active.posId != node.id) active.posId = node.id
                            }
                    )
                } else {
                    // 没在编辑的行：静态文字，排版与输入框完全一致（同一个 textStyle、无内边距、占满宽度）。
                    // 点按：把光标放在点按处，共用输入框接手；长按：选中点到的词；
                    // “点主题文字进入该主题”模式下点按直接进入主题。
                    androidx.compose.foundation.text.BasicText(
                        text = highlightSearchMatches(AnnotatedString(liveText), searchQuery),
                        style = textStyle,
                        onTextLayout = { staticLayout[0] = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(node.id, enterTopicMode, flat.hasChildren, isSelected, liveText) {
                                detectTapGestures(
                                    onTap = { pos ->
                                        if (enterTopicMode == 1 && flat.hasChildren && !isSelected) {
                                            onTextClickEnterTopic(node)
                                        } else {
                                            val len = liveText.length
                                            val off = (staticLayout[0]?.getOffsetForPosition(pos) ?: len).coerceIn(0, len)
                                            onActivate(node, TextRange(off))
                                        }
                                    },
                                    onLongPress = { pos ->
                                        val l = staticLayout[0]
                                        val len = liveText.length
                                        if (l != null && len > 0) {
                                            val off = l.getOffsetForPosition(pos).coerceIn(0, len)
                                            onActivate(node, l.getWordBoundary(off))
                                        } else {
                                            onActivate(node, TextRange(len))
                                        }
                                    }
                                )
                            }
                    )
                }
                // 描述：非编辑时显示灰色文字（保持“第一行/全部”显示逻辑）；
                // 点描述进入行内编辑；编辑态即使为空也显示输入框（占位“添加描述”），
                // 退出后若为空则收起、不占行高。回车换行，不新建节点。
                // 官方 editNote：给笔记加 focus-highlight 类 400ms 后移除，.note 的 background-color 有
                // transition .3s（默认 ease），所以是：0.3s 淡入 → 停到 0.4s → 0.3s 淡出。
                // 颜色 rgba(100,106,115,.1)，深色 rgba(187,191,196,.1)。用透明度动画（不插颜色，避免过渡中发黑）。
                val descFlashAlpha by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (descFlash) 1f else 0f,
                    animationSpec = androidx.compose.animation.core.tween(
                        300, easing = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
                    ),
                    label = "descFlash"
                )
                val descFlashBg = (if (palette.isDark) Color(0xFFBBBFC4) else Color(0xFF646A73)).copy(alpha = 0.1f * descFlashAlpha)
                if (isDescEditing) {
                    // 软键盘删除键拦截：描述删空后再按删除，先收起描述行并把焦点交回标题，
                    // 光标落到标题文字末尾，再按就删节点。
                    BackspaceInterceptInput(
                        isEmpty = { descText.isEmpty() },
                        onEmptyBackspace = {
                            if (!readOnly) {
                                onDescBlur(node)
                                onFocusAtEndChange(node.id)
                                onFocus(node)
                            }
                        }
                    ) {
                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.foundation.text.selection.LocalTextSelectionColors provides descCursor.colors
                        ) {
                        BasicTextField(
                            value = descField,
                            onValueChange = {
                                if (!readOnly) {
                                    descField = it
                                    if (it.text != descText) {
                                        descText = it.text
                                        onEdit()
                                    }
                                }
                            },
                            readOnly = readOnly,
                            cursorBrush = descCursor.brush,
                            onTextLayout = descCursor.onLayout,
                            textStyle = TextStyle(
                                color = palette.hint,
                                fontSize = (bodySp - 2f).sp,
                                fontFamily = fontFamily,
                                lineHeight = ((bodySp - 2f) * lineMult).sp
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                            // 官方：描述为空时只有光标，没有“添加描述”占位字（旧版会显示灰色占位）。
                            decorationBox = { inner -> inner() },
                            modifier = Modifier
                                .fillMaxWidth()
                                // 官方：刚点“描述”图标时的浅灰长条底（高 24.33dp = 整个描述块，右侧缩 12dp），淡去后只剩光标
                                .drawBehind {
                                    if (descFlashBg.alpha > 0f) {
                                        drawRect(
                                            descFlashBg,
                                            Offset(0f, 4.33.dp.toPx()),
                                            Size(size.width - 12.dp.toPx(), 24.33.dp.toPx())
                                        )
                                    }
                                }
                                // 记录描述块顶（含上方留白）在行里的位置，给引导线定起点
                                .onGloballyPositioned { descAnchor.desc = it; updateDescTop() }
                                // 官方：描述块紧接正文行，总高 24.33dp，光标垂直居中；留白放在光标绘制之前，
                                // 否则自绘光标会画在文字上方（旧版光标偏高约 10dp）。
                                .padding(top = 7.8.dp)
                                .focusRequester(descFocusRequester)
                                .then(descCursor.modifier)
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
                        )
                        }
                    }
                } else if (node.desc.isNotBlank() && descStylePref != 2) {
                    // 描述显示样式：0 仅第一行 / 1 全显示 / 2 全隐藏（隐藏时整块不画，点主题进入描述仍可编辑）
                    val descTextShown = if (descStylePref == 0) node.desc.lineSequence().first() else node.desc
                    Text(
                        text = highlightSearchMatches(AnnotatedString(descTextShown), searchQuery),
                        color = palette.hint,
                        fontFamily = fontFamily,
                        fontSize = (bodySp - 2f).sp,
                        lineHeight = ((bodySp - 2f) * lineMult).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDescEdit(node) }
                            .onGloballyPositioned { descAnchor.desc = it; updateDescTop() }
                            .padding(top = 7.8.dp)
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
                // @文档引用（editor_at_doc_item_layout）：@ 图标 + 被引用文档标题，点按跳到那篇文档。
                if (node.refDocId != null) {
                    Row(
                        Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onRefClick(node) }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.AlternateEmail, contentDescription = "引用文档",
                            tint = XiaobuColors.Primary, modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "@${refDocTitle ?: "文档"}", fontSize = 14.sp,
                            color = if (palette.isDark) palette.text else OfficialColors.Ref,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // 附件（editor_item_upload_file）：类型色块 + 文件名 + 大小，点按打开预览。
                val attachments = remember(node.attachments) {
                    com.xiaobu.app.util.Attachments.decode(node.attachments)
                }
                for (a in attachments) {
                    val kind = com.xiaobu.app.util.Attachments.kind(a.name)
                    Row(
                        Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onAttachmentClick(node, a) }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(attachmentTint(kind)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(kind, fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            a.name, fontSize = 14.sp,
                            color = if (palette.isDark) palette.text else Color(0xFF585A5B),
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(com.xiaobu.app.util.Attachments.humanSize(a.size), fontSize = 12.sp, color = OfficialColors.Hint)
                    }
                }
                // 表格：格子直接输入。官方里点格子后，行左边、列上边出现把手，点把手选中该行 / 列并弹“操作”菜单
                // （在上面/下面添加行、删除当前行 / 在前面/后面添加列、删除当前列）。只读/多选时只显示文本。
                if (!node.tableJson.isNullOrBlank()) {
                    val tblEditable = !readOnly && !multiSelecting
                    val handleColor = if (palette.isDark) Color(0xFF47494B) else Color(0xFFCFCFD0)
                    val selTint = XiaobuColors.Primary.copy(alpha = 0.12f)
                    val colCount = tableData.rows.firstOrNull()?.size ?: 1
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        if (tblEditable) {
                            // 列把手：每列上方一条，点按选中整列。
                            Row(Modifier.fillMaxWidth().height(10.dp).padding(start = 12.dp)) {
                                for (c in 0 until colCount) {
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onTableMenu(node, false, c) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isTableCellFocused || (tableSel != null && !tableSel.isRow && tableSel.index == c)) {
                                            val on = tableSel != null && !tableSel.isRow && tableSel.index == c
                                            Box(
                                                Modifier
                                                    .fillMaxWidth(0.6f)
                                                    .height(4.dp)
                                                    .background(if (on) XiaobuColors.Primary else handleColor, RoundedCornerShape(2.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        tableData.rows.forEachIndexed { r, row ->
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                if (tblEditable) {
                                    // 行把手：每行左边一条，点按选中整行。
                                    Box(
                                        Modifier
                                            .width(12.dp)
                                            .fillMaxHeight()
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onTableMenu(node, true, r) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isTableCellFocused || (tableSel != null && tableSel.isRow && tableSel.index == r)) {
                                            val on = tableSel != null && tableSel.isRow && tableSel.index == r
                                            Box(
                                                Modifier
                                                    .width(4.dp)
                                                    .fillMaxHeight(0.6f)
                                                    .background(if (on) XiaobuColors.Primary else handleColor, RoundedCornerShape(2.dp))
                                            )
                                        }
                                    }
                                }
                                row.forEachIndexed { c, cell ->
                                    val inSel = tableSel != null &&
                                        ((tableSel.isRow && tableSel.index == r) || (!tableSel.isRow && tableSel.index == c))
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(if (inSel) selTint else Color.Transparent)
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
                                                cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.text),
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
                    // 官方（调整大小截图实测）：图片框左缘比正文起点靠左 4.67dp。
                    BoxWithConstraints(Modifier.padding(top = 4.dp).offset(x = (-4.67).dp)) {
                        val colWidthDp = maxWidth.value
                        // 官方：最小 50dp 宽（150px）；最大 290dp（870px，右缘离行尾竖栏约 11dp）。
                        val minWidthDp = 50f
                        val maxWidthDp = (colWidthDp - 6.67f).coerceAtLeast(minWidthDp)
                        val defaultWidthDp = colWidthDp * if (imageSizePref == 1) 0.63f else 0.4f
                        // 拖动中的实时宽度；初始为已保存宽度或偏好默认。
                        var dragWidthDp by remember(node.id, node.imageWidthDp) {
                            mutableStateOf(node.imageWidthDp ?: defaultWidthDp)
                        }
                        // 未手动调过宽度时，跟随大小偏好默认宽度。
                        LaunchedEffect(imageSizePref) {
                            if (node.imageWidthDp == null) dragWidthDp = defaultWidthDp
                        }
                        // 官方缩略图模式：每张图固定 120x120 方块（居中裁切），不能调宽度；大图按原比例。
                        val thumb = imageSizePref == 0
                        val widthDp = if (thumb) 120f else dragWidthDp.coerceIn(minWidthDp, maxWidthDp)
                        val selected = isImageResizing && !thumb
                        Box {
                            Box(
                                Modifier
                                    .width(widthDp.dp)
                                    .aspectRatio(if (thumb) 1f else imageRatio)
                                    .then(
                                        // 官方选中框：2dp 蓝 #3370FF 直角，画在图片范围内。
                                        if (selected) Modifier.border(2.dp, Color(0xFF3370FF)) else Modifier
                                    )
                                    .combinedClickable(
                                        onClick = { onImageClick(node) },
                                        onLongClick = { onImageLongPress(node) }
                                    )
                            ) {
                                AsyncImage(
                                    model = privateImageFile(context, node.imagePath!!),
                                    contentDescription = "节点图片",
                                    contentScale = if (thumb) androidx.compose.ui.layout.ContentScale.Crop
                                        else androidx.compose.ui.layout.ContentScale.Fit,
                                    onSuccess = { state ->
                                        val drawable = state.result.drawable
                                        val w = drawable.intrinsicWidth
                                        val h = drawable.intrinsicHeight
                                        if (w > 0 && h > 0) imageRatio = w.toFloat() / h
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // 官方选中态手柄：24dp 蓝 #3370FF 圆角方块，右下角向外凸出 7dp；拖动调宽度。
                            if (selected) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 7.dp, y = 7.dp)
                                        .size(24.dp)
                                        .background(
                                            Color(0xFF3370FF),
                                            RoundedCornerShape(8.dp)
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
                                                        .coerceIn(minWidthDp, maxWidthDp)
                                                }
                                            )
                                        }
                                )
                            }
                        }
                    }
                }
            }
            }
            // 行尾：多选模式为复选框；有子节点的行右缘显示折叠三角（对照官方图7–图10），
            // ▾ 已展开 / ▸ 已折叠，点按只切换该节点；无子节点的行不显示。
            if (multiSelecting) {
                // 选择框已改画在行尾灰色竖栏上（multiEndCell），这里不再放小复选框。
            } else if (flat.hasChildren) {
                Box(
                    Modifier
                        .then(
                            if (foldRole == 1 && foldAnim != null) Modifier.graphicsLayer {
                                scaleY = foldAnim.sidebarScale()
                                val cy = foldAnim.childY[node.id] ?: 0f
                                transformOrigin = TransformOrigin(0.5f, -cy / size.height.coerceAtLeast(1f))
                            } else Modifier
                        )
                        .layout { measurable, _ ->
                            val p = measurable.measure(Constraints.fixed(20.dp.roundToPx(), 24.dp.roundToPx()))
                            layout(0, p.height) { p.place(0, 0) }
                        }
                        .clickable { onCollapseToggle(node) },
                    contentAlignment = Alignment.Center
                ) {
                    CollapseTriangleGlyph(expanded = arrowExpandedOverride ?: !node.collapsed, tint = palette.hint, glyphSize = 18.dp)
                }
            }
        }
    }
}

/** 行尾浅灰竖栏：贴右边 20dp，行与行之间留 1dp 白缝（对照官方图 063323）。 */
private fun Modifier.rowEndStrip(
    dark: Boolean,
    fold: FoldAnim? = null,
    foldRole: Int = 0,
    nodeId: String = ""
): Modifier = drawBehind {
    withFoldY(fold, foldRole, nodeId) {
        val w = 20.dp.toPx()
        val gap = 0.5.dp.toPx()
        drawRect(
            color = if (dark) Color.White.copy(alpha = 0.04f) else Color(0xFFFAFAFA),
            topLeft = Offset(size.width - w, gap),
            size = Size(w, size.height - 2 * gap)
        )
    }
}

/**
 * 官方折叠 / 展开时，缩进引导线（.outliner-indent-container）和右侧槽栏（.outliner-node-sidebar）
 * 只做垂直缩放 scaleY(0 ↔ 1)，原点在父行底部（x=0, y=-childY）；正文（圆点 + 文字）才是 scale(.2) + 淡入淡出。
 * 这里在绘制时给这两样东西单独套 scaleY。
 */
private fun DrawScope.withFoldY(fa: FoldAnim?, role: Int, id: String, block: DrawScope.() -> Unit) {
    if (fa == null || role != 1) {
        block()
        return
    }
    val a = fa.sidebarScale()
    val cy = fa.childY[id] ?: 0f
    withTransform({ scale(1f, a, pivot = Offset(0f, -cy)) }) { block() }
}

private fun FoldAnim.sidebarScale(): Float {
    val p = progress.value
    return if (collapsing) 1f - FoldEase.transform(p) else FoldEaseOut.transform(p)
}

/** 编辑器顶栏：高 56dp，底部一条细分隔线。 */
@Composable
internal fun EditorTopBar(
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
internal fun BarButton(width: Dp, label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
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

// ---------- 树视图侧边栏（对照官方 091725 逐像素复刻，屏宽 1080px、密度 3.0） ----------
//
// 面板：宽 284dp、白底、右侧圆角 6dp、带投影；距内容区顶 12.7dp、底 14dp，无遮罩。
// 右上返回箭头（#92929C 细线，中心距顶 29dp、距面板右缘 27.7dp）；
// “文档”首行、文件夹行（▶ + 文件夹）、文档行（描边文档图标）、“回收站”末行，
// 文字 14sp、字距 -0.65sp、色 #595A5C；文件夹行高 30dp、文档行高 28.67dp；
// 当前文档整行 #F5F5F5 底（通栏，文字不变色）。

private val DrawerText = Color(0xFF595A5C)
private val DrawerGray = Color(0xFF92929C)

@Composable
private fun DrawerPx(w: Float, h: Float, draw: DrawScope.() -> Unit) {
    Canvas(Modifier.size((w / 3f).dp, (h / 3f).dp)) {
        val k = size.width / w
        scale(k, Offset.Zero) { draw() }
    }
}

/** 返回箭头 ←：45×41px，描边 3.2px 圆头。 */
@Composable
private fun DrawerBackArrow(tint: Color) {
    DrawerPx(45f, 41f) {
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(24f, 1.8f); lineTo(1.8f, 20.5f); lineTo(24f, 39.2f)
            moveTo(1.8f, 20.5f); lineTo(43.2f, 20.5f)
        }
        drawPath(
            p, tint,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                3.2f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}

/** “文档”首页图标：深灰小房子，底部一条白槽。46×40px。 */
@Composable
private fun DrawerHomeGlyph(tint: Color, slot: Color) {
    DrawerPx(46f, 40f) {
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(23f, 0f); lineTo(46f, 13.5f); lineTo(46f, 18.8f); lineTo(39.5f, 18.8f)
            lineTo(39.5f, 35f); quadraticBezierTo(39.5f, 40f, 34.5f, 40f); lineTo(11.5f, 40f)
            quadraticBezierTo(6.5f, 40f, 6.5f, 35f); lineTo(6.5f, 18.8f); lineTo(0f, 18.8f)
            lineTo(0f, 13.5f); close()
        }
        drawPath(p, tint)
        drawRoundRect(slot, Offset(17f, 30f), Size(12f, 3.2f), androidx.compose.ui.geometry.CornerRadius(1.6f))
    }
}

/** 折叠三角 ▶（展开时旋转 90°）：15×23px。 */
@Composable
private fun DrawerTriangle(expanded: Boolean) {
    Box(Modifier.rotate(if (expanded) 90f else 0f)) {
        DrawerPx(15f, 23f) {
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(0.5f, 0.8f); lineTo(14.5f, 11.5f); lineTo(0.5f, 22.2f); close()
            }
            drawPath(p, Color(0xFF969799))
        }
    }
}

/** 文件夹：灰紫色实心，左上有一小块深色背板。42×37px。 */
@Composable
private fun DrawerFolderGlyph() {
    DrawerPx(42f, 37f) {
        drawRoundRect(Color(0xFF5E5E66), Offset(0f, 0f), Size(20f, 9f), androidx.compose.ui.geometry.CornerRadius(4f))
        val tab = androidx.compose.ui.graphics.Path().apply {
            moveTo(18f, 0.8f); lineTo(24f, 0.8f); quadraticBezierTo(26f, 0.8f, 27.5f, 2.2f)
            lineTo(29f, 4f); lineTo(18f, 4f); close()
        }
        drawPath(tab, DrawerGray)
        drawRoundRect(DrawerGray, Offset(0f, 4f), Size(42f, 33f), androidx.compose.ui.geometry.CornerRadius(5f))
    }
}

/** 文档：灰色描边圆角矩形 + 四行“圆点 + 线”。36×42px。 */
@Composable
private fun DrawerDocGlyph() {
    val gray = Color(0xFFAFB0B0)
    DrawerPx(36f, 42f) {
        drawRoundRect(
            gray, Offset(1.5f, 1.5f), Size(33f, 39f), androidx.compose.ui.geometry.CornerRadius(4.5f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(3f)
        )
        val rows = listOf(10.5f, 16.5f, 22.5f, 28.5f)
        for (y in rows) drawCircle(gray, 1.5f, Offset(8f, y))
        val cap = androidx.compose.ui.graphics.StrokeCap.Round
        drawLine(gray, Offset(13f, rows[0]), Offset(29f, rows[0]), 2.2f, cap)
        drawLine(gray, Offset(13f, rows[1]), Offset(19f, rows[1]), 2.2f, cap)
        drawLine(gray, Offset(22f, rows[1]), Offset(29f, rows[1]), 2.2f, cap)
        drawLine(gray, Offset(13f, rows[2]), Offset(25f, rows[2]), 2.2f, cap)
        drawLine(gray, Offset(13f, rows[3]), Offset(29f, rows[3]), 2.2f, cap)
    }
}

/** 回收站：深灰垃圾桶，顶上一条盖、桶身两道白槽。42×44px。 */
@Composable
private fun DrawerTrashGlyph(tint: Color, slot: Color) {
    DrawerPx(42f, 44f) {
        drawRoundRect(tint, Offset(9f, 0f), Size(24f, 3.4f), androidx.compose.ui.geometry.CornerRadius(1.7f))
        drawRoundRect(tint, Offset(0f, 6.5f), Size(42f, 5.5f), androidx.compose.ui.geometry.CornerRadius(2.2f))
        val body = androidx.compose.ui.graphics.Path().apply {
            moveTo(4.5f, 11f); lineTo(37.5f, 11f); lineTo(37.5f, 39f)
            quadraticBezierTo(37.5f, 44f, 32.5f, 44f); lineTo(9.5f, 44f)
            quadraticBezierTo(4.5f, 44f, 4.5f, 39f); close()
        }
        drawPath(body, tint)
        drawRoundRect(slot, Offset(12.5f, 18f), Size(3f, 18f), androidx.compose.ui.geometry.CornerRadius(1.5f))
        drawRoundRect(slot, Offset(26.5f, 18f), Size(3f, 18f), androidx.compose.ui.geometry.CornerRadius(1.5f))
    }
}

@Composable
private fun DrawerLabel(text: String, color: Color) {
    Text(
        text, color = color, fontSize = 14.sp, letterSpacing = (-0.65).sp,
        maxLines = 1, overflow = TextOverflow.Ellipsis
    )
}

@Composable
internal fun TreeDrawer(
    currentDocId: String,
    onOpenDoc: (String) -> Unit,
    onClose: () -> Unit,
    onHome: () -> Unit,
    onTrash: () -> Unit
) {
    val palette = LocalPalette.current
    val textColor = if (palette.isDark) palette.text else DrawerText
    val panelBg = if (palette.isDark) palette.surface else Color.White
    val shape = RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)
    Box(
        Modifier
            .fillMaxHeight()
            .padding(top = 12.7.dp, bottom = 14.dp)
            .width(284.dp)
            .shadow(12.dp, shape, clip = false)
            .clip(shape)
            .background(panelBg)
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(44.8.dp))
            // “文档”首行：图标 18.3dp、文字 44.7dp
            Row(
                Modifier.fillMaxWidth().height(30.dp).clickable { onHome() }.padding(start = 18.3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DrawerHomeGlyph(if (palette.isDark) palette.icon else Color(0xFF48494B), panelBg)
                Spacer(Modifier.width(11.dp))
                DrawerLabel("文档", textColor)
            }
            Spacer(Modifier.height(1.7.dp))
            DocTreeLevel(parentId = null, depth = 0, currentDocId = currentDocId, onOpenDoc = onOpenDoc)
            Spacer(Modifier.height(1.2.dp))
            // “回收站”末行
            Row(
                Modifier.fillMaxWidth().height(30.dp).clickable { onTrash() }.padding(start = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DrawerTrashGlyph(if (palette.isDark) palette.icon else Color(0xFF595A5C), panelBg)
                Spacer(Modifier.width(11.3.dp))
                DrawerLabel("回收站", textColor)
            }
            Spacer(Modifier.height(24.dp))
        }
        // 右上返回箭头：中心距面板顶 29dp、距右缘 27.7dp，48dp 点击区。
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 5.dp, end = 3.7.dp)
                .size(48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onClose() },
            contentAlignment = Alignment.Center
        ) {
            DrawerBackArrow(if (palette.isDark) palette.hint else DrawerGray)
        }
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
    val textColor = if (palette.isDark) palette.text else DrawerText
    val docs by repo.docsIn(parentId).collectAsState(initial = emptyList())
    var expanded by remember { mutableStateOf(setOf<String>()) }
    val indent = (depth * 20).dp
    for (d in docs) {
        if (d.isFolder) {
            // 文件夹行（30dp）：▶ 在 23dp、文件夹图标在 41dp、文字在 67.7dp。
            val open = expanded.contains(d.id)
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clickable { expanded = if (open) expanded - d.id else expanded + d.id }
                    .padding(start = 23.dp + indent),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(5.dp), contentAlignment = Alignment.Center) { DrawerTriangle(open) }
                Spacer(Modifier.width(13.2.dp))
                DrawerFolderGlyph()
                Spacer(Modifier.width(12.7.dp))
                DrawerLabel(d.title.ifBlank { "无标题" }, textColor)
            }
            if (open) {
                DocTreeLevel(parentId = d.id, depth = depth + 1, currentDocId = currentDocId, onOpenDoc = onOpenDoc)
            }
        } else {
            // 文档行（28.67dp）：图标在 42dp、文字在 66dp；当前文档整行 #F5F5F5 通栏底，文字不变色。
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(28.67.dp)
                    .background(
                        if (d.id == currentDocId) (if (palette.isDark) palette.capsuleBg else Color(0xFFF5F5F5))
                        else Color.Transparent
                    )
                    .clickable { onOpenDoc(d.id) }
                    .padding(start = 42.dp + indent),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DrawerDocGlyph()
                Spacer(Modifier.width(12.dp))
                DrawerLabel(d.title.ifBlank { "无标题" }, textColor)
            }
        }
    }
}

// ---------- ⋯ 菜单浮动卡（对照 G10） ----------

/** ⋯ 菜单专用线性图标（24 视口、1.4 描边，轮廓对照官方截图描的）。分享 / 历史 / 桌面 / 删除复用 [MenuIcons]。 */
private object EditorMenuIcons {
    val Undo = lineIcon("Undo", "M9 14 L4.5 9.5 L9 5 M4.5 9.5 H14 Q19.5 9.5 19.5 14.8 Q19.5 20 14 20 H10")
    val Redo = lineIcon("Redo", "M15 14 L19.5 9.5 L15 5 M19.5 9.5 H10 Q4.5 9.5 4.5 14.8 Q4.5 20 10 20 H14")
    val Export = lineIcon(
        "Export",
        "M3 14 V19 Q3 21 5 21 H19 Q21 21 21 19 V14 M12 3.5 V15 M7.3 10.3 L12 15 L16.7 10.3"
    )
    val UploadCloud = lineIcon(
        "UploadCloud",
        "M7 17.2 C4.6 17.2 3 15.5 3 13.4 C3 11.5 4.3 10 6 9.6 C6.4 6.9 8.7 4.8 11.4 4.8 C13.7 4.8 15.6 6.2 16.4 8.1 C19 8.1 21 10.1 21 12.7 C21 15.2 19.1 17.2 16.7 17.2 M12 21 V12.5 M8.8 15.4 L12 12.2 L15.2 15.4"
    )
    val Toc = lineIcon(
        "Toc",
        "M5.5 3 H18.5 Q21 3 21 5.5 V18.5 Q21 21 18.5 21 H5.5 Q3 21 3 18.5 V5.5 Q3 3 5.5 3 Z M7.5 8.5 H16.5 M7.5 12 H16.5 M7.5 15.5 H16.5"
    )
    val Template = lineIcon(
        "Template",
        "M5 3 H19 Q21 3 21 5 V8 Q21 10 19 10 H5 Q3 10 3 8 V5 Q3 3 5 3 Z M5 13.5 H11.5 Q13 13.5 13 15 V19 Q13 20.5 11.5 20.5 H5 Q3 20.5 3 19 V15 Q3 13.5 5 13.5 Z M16.5 13.5 H19 Q21 13.5 21 15 V19 Q21 20.5 19 20.5 H16.5 Q15.5 20.5 15.5 19.5 V14.5 Q15.5 13.5 16.5 13.5 Z"
    )
    val Settings = lineIcon(
        "Settings",
        "M3 6.5 H21 M14 4.2 V8.8 M3 12 H21 M8 9.7 V14.3 M3 17.5 H21 M15 15.2 V19.8"
    )
    val Chevron = lineIcon("Chevron", "M9.5 6 L15.5 12 L9.5 18")
}

/** ⋯ 菜单分隔线：0.67dp，左右各缩 14dp（官方实测）。 */
@Composable
private fun MenuCardDivider() {
    val palette = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(0.67.dp)
            .background(palette.divider)
    )
}

/**
 * ⋯ 菜单顶行的一列：24dp 图标 + 12sp 文字。官方实测：图标中心离卡顶 28.2dp、文字中心 50.2dp；
 * 不可用时图标和文字都是浅灰 #B5B5B5（比旧版浅）。
 */
@Composable
private fun RowScope.MenuTopAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val disabled = if (palette.isDark) palette.hint else Color(0xFFB5B5B5)
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(enabled = enabled) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.2.dp))
        Icon(
            icon, contentDescription = label,
            tint = if (enabled) palette.icon else disabled,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(1.1.dp))
        Text(
            label, fontSize = 12.sp, lineHeight = 16.sp,
            color = if (enabled) palette.text else disabled
        )
    }
}

/**
 * ⋯ 菜单行：行高 40dp、图标 22dp（中心离卡左 23.8dp）、文字 15sp（起点离卡左约 42.7dp）、
 * 右侧 ›（中心离卡右 24.2dp）；danger 时图标与文字为红色。数值均量自官方同机截图。
 */
@Composable
private fun MenuCardRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    danger: Boolean = false,
    trailingChevron: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    val iconColor = if (danger) XiaobuColors.Danger else palette.icon
    val textColor = if (danger) XiaobuColors.Danger else palette.text
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable { onClick() }
            .padding(start = 12.8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(7.4.dp))
        Text(label, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
        if (trailingChevron) {
            Icon(EditorMenuIcons.Chevron, contentDescription = null, tint = palette.hint, modifier = Modifier.size(24.dp))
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


/** 行尾竖栏（多选态）：未选中=浅靛蓝描边空格，选中=#7979DD 实心 + 白色对勾；相邻选中行合成一个高格子（官方 090046/090055）。 */
private fun Modifier.multiEndCell(selected: Boolean, selTop: Boolean, selBottom: Boolean, dark: Boolean): Modifier = drawBehind {
    val w = 20.dp.toPx()
    val gap = 0.5.dp.toPx()
    val left = size.width - w
    val top = if (selected && selTop) 0f else gap
    val bottom = size.height - (if (selected && selBottom) 0f else gap)
    if (selected) {
        drawRect(Color(0xFF7979DD), Offset(left, top), Size(w, bottom - top))
        if (!selTop) {
            val cx = size.width - w / 2f
            val cy = 16.dp.toPx()
            val check = androidx.compose.ui.graphics.Path().apply {
                moveTo(cx - 4.85.dp.toPx(), cy + 0.4.dp.toPx())
                lineTo(cx - 1.3.dp.toPx(), cy + 3.65.dp.toPx())
                lineTo(cx + 4.85.dp.toPx(), cy - 3.65.dp.toPx())
            }
            drawPath(
                check, Color.White,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    1.4.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
        }
    } else {
        val bw = 1.dp.toPx()
        drawRect(
            if (dark) Color.White.copy(alpha = 0.04f) else Color(0xFFF7F9FF),
            Offset(left, top), Size(w, bottom - top)
        )
        drawRect(
            if (dark) Color(0xFF5856D5).copy(alpha = 0.5f) else Color(0xFFB9C0F4),
            Offset(left + bw / 2f, top + bw / 2f), Size(w - bw, bottom - top - bw),
            style = androidx.compose.ui.graphics.drawscope.Stroke(bw)
        )
    }
}

/** 多选底栏 / Aa 栏上的一个按钮：固定宽度、通高点击区，激活时底下一个 38×28dp 灰色胶囊。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun MultiBarBtn(
    width: Dp,
    active: Boolean,
    pill: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .width(width)
            .fillMaxHeight()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (active) Box(Modifier.size(38.dp, 28.dp).clip(RoundedCornerShape(14.dp)).background(pill))
        content()
    }
}

/** H1 / H2 / H3 / T 弹窗（官方 091004）：白底 0.67dp #CCC 描边圆角卡片，贴在 Aa 格式栏上方、右缘留 10dp。 */
@Composable
private fun HeadingPopup(anchor: Rect?, current: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val palette = LocalPalette.current
    val density = LocalDensity.current
    val gapAbove = with(density) { 6.3.dp.roundToPx() }
    val gapRight = with(density) { 10.dp.roundToPx() }
    val provider = remember(anchor, gapAbove, gapRight) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val a = anchor ?: return IntOffset.Zero
                return IntOffset(
                    windowSize.width - popupContentSize.width - gapRight,
                    (a.top - gapAbove - popupContentSize.height).roundToInt().coerceAtLeast(0)
                )
            }
        }
    }
    val ink = if (palette.isDark) palette.text else Color(0xFF1D1D1F)
    val pill = if (palette.isDark) palette.divider else Color(0xFFD8D8DA)
    Popup(popupPositionProvider = provider, onDismissRequest = onDismiss) {
        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (palette.isDark) palette.surface else Color.White)
                .border(0.67.dp, if (palette.isDark) palette.divider else Color(0xFFCCCCCC), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for ((label, lvl) in listOf("H₁" to 1, "H₂" to 2, "H₃" to 3, "T" to 0)) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (current == lvl) pill else Color.Transparent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPick(lvl) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 18.sp, fontWeight = FontWeight.Light, color = ink)
                }
            }
        }
    }
}

/** 一级工具条上的样式按钮（从二级菜单拖进来的）对应的 onStyleKey 参数；不是样式按钮返回 null。 */
private fun toolbarStyleAction(key: String): String? = when (key) {
    "b" -> "bold"
    "i" -> "italic"
    "u" -> "underline"
    "strike" -> "strike"
    "highlight" -> "highlight"
    "textcolor" -> "color"
    "heading" -> "title"
    else -> null
}


/**
 * 官方光标（对照官方 114324 实测，密度 3.0）：宽 1dp（官方 3px；系统/Compose 默认 2dp 太粗）、
 * 高 = 1.2 倍字号（官方 60px；原来按行高画，偏高 7px）、色 #17181A、500ms 闪烁；
 * 打字、移动光标时保持常亮。系统光标隐藏，由 [modifier] 在字段上自绘。
 * 光标手柄（蓝紫水滴）：官方打字时不显示，点按后短暂出现再消失——这里点按后显示 4 秒，打字立即隐藏；
 * 选中文字时的两个手柄照常显示。
 */
internal class OfficialCursorState(
    val modifier: Modifier,
    val onLayout: (androidx.compose.ui.text.TextLayoutResult) -> Unit,
    val colors: androidx.compose.foundation.text.selection.TextSelectionColors,
    /** 系统光标画笔：默认透明（改用自绘光标）；单行文字超出输入框需横向滚动时回退为系统光标。 */
    val brush: androidx.compose.ui.graphics.Brush
)

@Composable
internal fun rememberOfficialCursor(
    value: TextFieldValue,
    fontSizeSp: Float,
    inkOverride: Color? = null
): OfficialCursorState {
    val palette = LocalPalette.current
    var focused by remember { mutableStateOf(false) }
    var layout by remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
    var fieldW by remember { mutableStateOf(0) }
    var blinkOn by remember { mutableStateOf(true) }
    var handleOn by remember { mutableStateOf(false) }
    var lastText by remember { mutableStateOf(value.text) }
    // 闪烁：文字或光标位置变化时先常亮，再每 500ms 翻转。
    LaunchedEffect(focused, value.text, value.selection) {
        blinkOn = true
        while (focused) {
            delay(500)
            blinkOn = !blinkOn
        }
    }
    // 光标手柄：只改了光标位置（点按 / 拖动）→ 显示 4 秒；文字变了（打字 / 删除）→ 立即隐藏。
    // 只对获得焦点的输入框有意义：没焦点的行（滑动时成批进入屏幕）不再一进屏就改状态、
    // 触发第二次重组并挂一个 4 秒计时器——这是内容多时滑动卡顿的主因之一。
    LaunchedEffect(focused, value.text, value.selection) {
        if (value.text != lastText) {
            lastText = value.text
            handleOn = false
        } else if (focused) {
            handleOn = true
            delay(4000)
            handleOn = false
        } else {
            handleOn = false
        }
    }
    val base = androidx.compose.foundation.text.selection.LocalTextSelectionColors.current
    val showHandle = !value.selection.collapsed || handleOn
    val colors = androidx.compose.foundation.text.selection.TextSelectionColors(
        handleColor = if (showHandle) base.handleColor else Color.Transparent,
        backgroundColor = base.backgroundColor
    )
    // inkOverride：导图里中心主题是黑底白字，光标要跟着文字色。
    val ink = inkOverride ?: if (palette.isDark) palette.text else Color(0xFF17181A)
    // 单行输入框里文字比框宽（会横向滚动）时，自绘光标位置不准，回退到系统光标。
    val overflow = fieldW > 0 && (layout?.size?.width ?: 0) > fieldW
    val cursorModifier = Modifier
        .onFocusChanged { focused = it.isFocused }
        .onSizeChanged { fieldW = it.width }
        .drawWithContent {
            drawContent()
            val l = layout
            if (focused && blinkOn && !overflow && value.selection.collapsed && l != null) {
                val off = value.selection.start.coerceIn(0, l.layoutInput.text.length)
                val r = l.getCursorRect(off)
                val w = 1.dp.toPx()
                val h = fontSizeSp.sp.toPx() * 1.2f
                val cy = (r.top + r.bottom) / 2f
                val x = r.left.coerceIn(0f, (size.width - w).coerceAtLeast(0f))
                drawRect(ink, Offset(x, cy - h / 2f), Size(w, h))
            }
        }
    val brush = if (overflow) androidx.compose.ui.graphics.SolidColor(ink)
    else androidx.compose.ui.graphics.SolidColor(Color.Transparent)
    return OfficialCursorState(cursorModifier, { layout = it }, colors, brush)
}

/**
 * 官方折叠 / 展开动画（vendors JS 的 collapse / extend + editor.html 的 outliner-start-collapsing-node 等）：
 * - 时长 = 100 + 50 × clamp((被动画行总高 dp − 200) / 600, 0, 1.2) ms（100~160ms）；
 * - 子孙：scale 0.2 + 透明度 0（折叠 ease、展开 ease-out），原点在父行底部；
 * - 其后的行：折叠时 min(0.8 × 时长, 120ms) ease 上移补位；展开时从上方 ease-out 滑回原位。
 * progress 只在绘制阶段读取（graphicsLayer），动画期间不触发重组。
 */
@androidx.compose.runtime.Stable
internal class FoldAnim(
    val parentId: String,
    val collapsing: Boolean,
    val ids: List<String>,
    val afterId: String?
) {
    val idSet: Set<String> = ids.toHashSet()
    val progress = androidx.compose.animation.core.Animatable(0f)
    var heightPx by androidx.compose.runtime.mutableFloatStateOf(0f)
    var durationMs by androidx.compose.runtime.mutableIntStateOf(100)
    var childY: Map<String, Float> = emptyMap()
    var started = false

    /** 用列表里已有的行高量出每个子孙离“父行底”的距离和总高（没量到的按官方行高 31.67dp 估）。 */
    fun prepare(info: androidx.compose.foundation.lazy.LazyListLayoutInfo, density: androidx.compose.ui.unit.Density) {
        val sizes = HashMap<Any, Int>()
        info.visibleItemsInfo.forEach { sizes[it.key] = it.size }
        val est = with(density) { 31.67.dp.toPx() }
        var y = 0f
        val m = HashMap<String, Float>()
        for (id in ids) {
            m[id] = y
            y += sizes[id]?.toFloat() ?: est
        }
        childY = m
        heightPx = y
        val hDp = y / density.density
        durationMs = (100f + 50f * ((hDp - 200f) / 600f).coerceIn(0f, 1.2f)).toInt()
    }
}

private val FoldEase = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
private val FoldEaseOut = androidx.compose.animation.core.CubicBezierEasing(0f, 0f, 0.58f, 1f)

/** 展开某节点后会新出现的全部子孙（子孙自己折叠的不展开），按显示顺序。 */
private fun expandedDescendantIds(all: List<Node>, id: String): List<String> {
    val by = all.groupBy { it.parentId }.mapValues { (_, v) -> v.sortedBy { it.order } }
    val out = ArrayList<String>()
    fun walk(pid: String) {
        for (c in by[pid].orEmpty()) {
            out += c.id
            if (!c.collapsed) walk(c.id)
        }
    }
    walk(id)
    return out
}

/** 本行 / 描述块的布局坐标，用来算描述引导线的起点（不参与重组，只在布局回调里写）。 */
private class DescAnchor {
    var row: androidx.compose.ui.layout.LayoutCoordinates? = null
    var desc: androidx.compose.ui.layout.LayoutCoordinates? = null
}

/**
 * 共用编辑区域的状态。官方整个文档是同一个可编辑区域，换节点只是光标换位置、键盘不断；
 * 这里同样只保留一个常驻输入框（[ActiveNodeEditor]），换节点只换它的内容和位置。
 */
@androidx.compose.runtime.Stable
internal class ActiveEdit {
    /** 输入框里的文字属于哪个节点。 */
    var nodeId by mutableStateOf<String?>(null)
    var value by mutableStateOf(TextFieldValue(""))
    /** 正在编辑的行发布的文字样式 / 字号（样式属于哪个节点）。 */
    var style by mutableStateOf<TextStyle?>(null)
    var styleId by mutableStateOf<String?>(null)
    var fontSp by mutableStateOf(16f)
    /** 正在编辑的行里文字区域的位置（窗口坐标）和宽度（像素），位置属于哪个节点。 */
    var left by mutableStateOf(0f)
    var top by mutableStateOf(0f)
    var width by mutableStateOf(0)
    var posId by mutableStateOf<String?>(null)
    /** 已敲但还没写库的文字（节点 id → 文字）。 */
    val pending = androidx.compose.runtime.mutableStateMapOf<String, String>()
}

/**
 * 唯一的行内输入框：盖在列表上，位置跟着“正在编辑的那一行”的占位文字走。
 * 换节点时输入框本身不销毁、不换焦点，只换内容和位置，所以输入法连接不断、键盘不会收起再弹出。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ActiveNodeEditor(
    node: Node,
    active: ActiveEdit,
    originX: Float,
    originY: Float,
    listState: androidx.compose.foundation.lazy.LazyListState,
    searchQuery: String,
    holdFocus: Boolean,
    mentionReq: MentionReq?,
    mentionCommit: MentionCommit?,
    focusAtEndNodeId: String?,
    onFocusAtEndChange: (String?) -> Unit,
    onTextChange: (String, String) -> Unit,
    onEdit: () -> Unit,
    onEnter: (Node, String, Int, Int) -> Unit,
    onBackspaceEmpty: (Node) -> Unit,
    onFocus: (Node) -> Unit,
    onShortcut: (String) -> Unit,
    onMentionQuery: (String) -> Unit,
    onMentionCancel: () -> Unit,
    onMentionCommitted: (Node, String, MentionCommit) -> Unit
) {
    val density = LocalDensity.current
    val keyboardCtl = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val nodeNow by rememberUpdatedState(node)
    val style = active.style

    // 换节点：输入框里换成新节点的文字（光标在末尾），输入框本身不换。
    LaunchedEffect(node.id) {
        if (active.nodeId != node.id) {
            val t = active.pending[node.id] ?: node.text
            active.value = TextFieldValue(t, TextRange(t.length))
            active.nodeId = node.id
        }
    }
    // 要焦点并弹键盘（表格格子 / 描述正在编辑时不抢）。输入框要等样式发布后才挂上，所以带上 style 是否就绪。
    LaunchedEffect(node.id, holdFocus, style != null) {
        if (!holdFocus && style != null) {
            runCatching { focusRequester.requestFocus() }
            keyboardCtl?.show()
        }
    }
    // 退格接力 / 描述退格回标题：光标落到文字末尾。
    LaunchedEffect(node.id, focusAtEndNodeId, active.nodeId, holdFocus) {
        if (focusAtEndNodeId == node.id && active.nodeId == node.id) {
            val t = active.value.text
            active.value = active.value.copy(selection = TextRange(t.length))
            onFocusAtEndChange(null)
            if (!holdFocus) runCatching { focusRequester.requestFocus() }
        }
    }
    // 库里的文字变了（撤销等）且本地没有未写库的输入：同步文字、保留光标。
    LaunchedEffect(node.text) {
        if (active.nodeId == node.id && active.pending[node.id] == null && node.text != active.value.text) {
            val sel = active.value.selection
            val end = node.text.length
            active.value = active.value.copy(
                text = node.text,
                selection = TextRange(sel.start.coerceIn(0, end), sel.end.coerceIn(0, end))
            )
        }
    }
    // 行内联想：触发符在正文里的位置（-1=没在联想）。工具栏点 @ / # 时在光标处插入触发符，
    // 之后光标与触发符之间打的字就是查询词；触发符被删、光标退到触发符前或换行就取消。
    var mentionAnchor by remember(node.id) { mutableStateOf(-1) }
    var mentionChar by remember(node.id) { mutableStateOf('@') }
    LaunchedEffect(mentionReq?.token) {
        val m = mentionReq ?: return@LaunchedEffect
        val v = active.value
        val t = v.text
        val c = v.selection.start.coerceIn(0, t.length)
        mentionAnchor = c
        mentionChar = m.kind
        val nt = t.substring(0, c) + m.kind + t.substring(c)
        active.value = TextFieldValue(nt, TextRange(c + 1))
        active.pending[node.id] = nt
        onTextChange(node.id, nt)
        runCatching { focusRequester.requestFocus() }
        onMentionQuery("")
    }
    LaunchedEffect(mentionCommit?.token) {
        val mc = mentionCommit ?: return@LaunchedEffect
        val a = mentionAnchor
        val t = active.value.text
        var newText = t
        var caret = active.value.selection.start
        if (a in 0 until t.length && t[a] == mc.kind) {
            val end = caret.coerceIn(a + 1, t.length)
            newText = t.removeRange(a, end)
            caret = a
        }
        mentionAnchor = -1
        active.value = TextFieldValue(newText, TextRange(caret.coerceIn(0, newText.length)))
        active.pending[node.id] = newText
        onTextChange(node.id, newText)
        onMentionCommitted(nodeNow, newText, mc)
    }
    fun trackMention(v: TextFieldValue) {
        val a = mentionAnchor
        if (a < 0) return
        if (mentionReq == null) { mentionAnchor = -1; return }
        val t = v.text
        val c = v.selection.start.coerceAtMost(t.length)
        if (a >= t.length || t[a] != mentionChar || c <= a || t.substring(a + 1, c).contains('\n')) {
            mentionAnchor = -1
            onMentionCancel()
        } else {
            onMentionQuery(t.substring(a + 1, c))
        }
    }

    if (style != null) {
        // 位置、样式、文字都换到当前节点之前先不显示（透明），输入框本身一直在、一直有焦点。
        val ready = active.nodeId == node.id && active.styleId == node.id &&
            active.posId == node.id && active.width > 0
        val oc = rememberOfficialCursor(active.value, active.fontSp)
        val vt = remember(searchQuery) {
            VisualTransformation { input ->
                TransformedText(highlightSearchMatches(input, searchQuery), OffsetMapping.Identity)
            }
        }
        // 输入框不在列表里面，手指在这一行上竖着滑时把滚动转给列表。
        val scrollToList = remember(listState) {
            object : NestedScrollConnection {
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (available.y == 0f) return Offset.Zero
                    val used = listState.dispatchRawDelta(-available.y)
                    return Offset(0f, -used)
                }
            }
        }
        Box(
            Modifier
                // 没就绪时挪到裁剪区外，透明的输入框不会挡住下面列表的点按 / 滑动。
                .offset {
                    if (ready) IntOffset((active.left - originX).roundToInt(), (active.top - originY).roundToInt())
                    else IntOffset(-100000, -100000)
                }
                .width(with(density) { active.width.coerceAtLeast(1).toDp() })
                .graphicsLayer { alpha = if (ready) 1f else 0f }
                .nestedScroll(scrollToList)
        ) {
            // 软键盘删除键拦截：光标在最前面时按删除（空节点删除 / 有字合并到上一个兄弟），见 backspaceEmpty。
            BackspaceInterceptInput(
                isEmpty = {
                    val v = active.value
                    v.text.isEmpty() || (v.selection.collapsed && v.selection.start == 0)
                },
                onEmptyBackspace = { onBackspaceEmpty(nodeNow.copy(text = active.value.text)) }
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.foundation.text.selection.LocalTextSelectionColors provides oc.colors
                ) {
                    BasicTextField(
                        cursorBrush = oc.brush,
                        value = active.value,
                        onValueChange = { v ->
                            val changed = v.text != active.value.text
                            active.value = v
                            if (changed) {
                                active.pending[node.id] = v.text
                                onTextChange(node.id, v.text)
                            }
                            onEdit()
                            trackMention(v)
                        },
                        textStyle = style,
                        onTextLayout = oc.onLayout,
                        // 匹配文字橙色高亮（对照官方图12），不改原文。
                        visualTransformation = vt,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = {
                            val v = active.value
                            onEnter(nodeNow, v.text, v.selection.min, v.selection.max)
                        }),
                        // 官方：空节点圆点后面没有任何占位字。
                        decorationBox = { inner -> inner() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { if (it.isFocused) onFocus(nodeNow) }
                            .then(oc.modifier)
                            .onKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                val ctrl = event.isCtrlPressed || event.isMetaPressed
                                val v = active.value
                                when {
                                    event.key == Key.Backspace &&
                                        (v.text.isEmpty() || (v.selection.collapsed && v.selection.start == 0)) -> {
                                        onBackspaceEmpty(nodeNow.copy(text = v.text))
                                        true
                                    }
                                    ctrl && event.key == Key.Z -> {
                                        onShortcut(if (event.isShiftPressed) "redo" else "undo")
                                        true
                                    }
                                    ctrl && event.key == Key.Y -> {
                                        onShortcut("redo")
                                        true
                                    }
                                    ctrl && event.key == Key.B -> {
                                        onShortcut("bold")
                                        true
                                    }
                                    ctrl && event.key == Key.I -> {
                                        onShortcut("italic")
                                        true
                                    }
                                    ctrl && event.key == Key.U -> {
                                        onShortcut("underline")
                                        true
                                    }
                                    ctrl && event.key == Key.F -> {
                                        onShortcut("find")
                                        true
                                    }
                                    event.key == Key.Tab -> {
                                        onShortcut(if (event.isShiftPressed) "outdent" else "indent")
                                        true
                                    }
                                    else -> false
                                }
                            }
                    )
                }
            }
        }
    }
}


/** EditorScreen 的界面状态集中放这里：D8 对超大方法的寄存器有上限，几十个 `by remember` 局部变量改成一个对象的属性。 */
@androidx.compose.runtime.Stable
internal class EditorUi {
    var doc by mutableStateOf<Doc?>(null)
    var docMissing by mutableStateOf(false)
    var titleText by mutableStateOf("")
    var titleField by mutableStateOf(TextFieldValue(""))
    var lastEditAt by mutableLongStateOf(0L)
    var titleLoaded by mutableStateOf(false)
    var selectedNodeId by mutableStateOf<String?>(null)
    var focusedNodeId by mutableStateOf<String?>(null)
    var lastDeleteAt by mutableStateOf(0L)
    var scrollToNodeId by mutableStateOf<String?>(null)
    var focusAtEndNodeId by mutableStateOf<String?>(null)
    var overlayOriginX by mutableStateOf(0f)
    var overlayOriginY by mutableStateOf(0f)
    var descEditingNodeId by mutableStateOf<String?>(null)
    var descFlashNodeId by mutableStateOf<String?>(null)
    var showMenu by mutableStateOf(false)
    var showExportMenu by mutableStateOf(false)
    var showStylePanel by mutableStateOf(false)
    var fontExpanded by mutableStateOf(false)
    var showColorRow by mutableStateOf(false)
    var replaceText by mutableStateOf("")
    var searchMatches by mutableStateOf<List<SearchMatch>>(emptyList())
    var searchMatchIndex by mutableStateOf(0)
    var showSettings by mutableStateOf(false)
    var showStats by mutableStateOf(false)
    var showTemplateDialog by mutableStateOf(false)
    var showDeleteConfirm by mutableStateOf(false)
    var showExpandMenu by mutableStateOf(false)
    var expandButtonBounds by mutableStateOf<Rect?>(null)
    var multiSelecting by mutableStateOf(false)
    var multiSelected by mutableStateOf(setOf<String>())
    var imeVisible by mutableStateOf(false)
    var titleFocused by mutableStateOf(false)
    var focusTitleOnOpen by mutableStateOf(false)
    var hadIme by mutableStateOf(false)
    var focusedTableCell by mutableStateOf<Triple<String, Int, Int>?>(null)
    var fullscreenImage by mutableStateOf<Node?>(null)
    var annotatingNode by mutableStateOf<Node?>(null)
    var resizingImageNodeId by mutableStateOf<String?>(null)
    var tableNode by mutableStateOf<Node?>(null)
    var tableMenu by mutableStateOf<TableMenuReq?>(null)
    var pendingTable by mutableStateOf<Pair<String, TableData>?>(null)
    var showDeleteTableConfirm by mutableStateOf(false)
    var inputTarget by mutableStateOf<Pair<String, Node>?>(null)
    var deleteImageNode by mutableStateOf<Node?>(null)
    var revealedCloze by mutableStateOf(setOf<String>())
    var attachNode by mutableStateOf<Node?>(null)
    var attachPickNode by mutableStateOf<Node?>(null)
    var previewAttachment by mutableStateOf<com.xiaobu.app.util.AttachmentItem?>(null)
    var refPickerNode by mutableStateOf<Node?>(null)
    var mention by mutableStateOf<MentionReq?>(null)
    var mentionQuery by mutableStateOf("")
    var mentionCommit by mutableStateOf<MentionCommit?>(null)
    var mentionToken by mutableStateOf(0)
    var tagPickerNode by mutableStateOf<Node?>(null)
    var emojiPickerNode by mutableStateOf<Node?>(null)
    var linkNode by mutableStateOf<Node?>(null)
    var showMarkerPopup by mutableStateOf(false)
    var showHeadingPopup by mutableStateOf(false)
    var fmtBarBounds by mutableStateOf<Rect?>(null)
    var showShortcutHelp by mutableStateOf(false)
    var showExportSheet by mutableStateOf(false)
    var showShareSheet by mutableStateOf(false)
    var exportHideCloze by mutableStateOf(false)
    var exportPreview by mutableStateOf<ExportPreviewState?>(null)
    var showDailyNoteSheet by mutableStateOf(false)
    var showGuide by mutableStateOf(false)
    var showSizeBar by mutableStateOf(false)
    var showHlBar by mutableStateOf(false)
    var recoveryArchive by mutableStateOf<com.xiaobu.app.data.RecoveryArchive?>(null)
    var pwdTarget by mutableStateOf<Doc?>(null)
    var dailyNoteTarget by mutableStateOf<Doc?>(null)
    var refTitles by mutableStateOf<Map<String, String>>(emptyMap())
    var edited by mutableStateOf(false)
    var foldAnim by mutableStateOf<FoldAnim?>(null)
    var recoveryBaseline by mutableStateOf<String?>(null)
    var pendingImageNodeId by mutableStateOf<String?>(null)
    var showImagePicker by mutableStateOf(false)
}
