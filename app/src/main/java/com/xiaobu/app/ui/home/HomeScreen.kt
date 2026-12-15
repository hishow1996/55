package com.xiaobu.app.ui.home

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.zIndex
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.xiaobu.app.App
import com.xiaobu.app.MainActivity
import com.xiaobu.app.R
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.HouseOutlineGlyph
import com.xiaobu.app.ui.SmileyFilledGlyph
import com.xiaobu.app.ui.SmileyOutlineGlyph
import com.xiaobu.app.ui.CheckGlyph
import com.xiaobu.app.ui.CloseGlyph
import com.xiaobu.app.ui.DocFilledGlyph
import com.xiaobu.app.ui.MindMapFilledGlyph
import com.xiaobu.app.ui.FolderFilledGlyph
import com.xiaobu.app.ui.ImportFilledGlyph
import com.xiaobu.app.ui.AudioWaveGlyph
import com.xiaobu.app.ui.ClipboardOutlineGlyph
import com.xiaobu.app.ui.CoverImages
import com.xiaobu.app.ui.CoverPresets
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.settings.SettingsTextDialog
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.formatEditTime
import com.xiaobu.app.util.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 首页：顶部“全部 / 捷径”切换 + 文档列表 + 底部悬浮胶囊导航（首页 / + / 我的）。
 * 文件夹用内部栈维护，系统返回键先退文件夹；长按文档进多选模式。
 * “我的”在同一屏内切换，不走导航。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = App.repo

    var bottomTab by remember { mutableStateOf(0) } // 0=首页 1=我的
    var topTab by remember { mutableStateOf(0) } // 0=全部 1=捷径
    var folderStack by remember { mutableStateOf(listOf<Doc>()) }
    var showAllShortcuts by remember { mutableStateOf(false) } // 快速访问“全部 >”打开的全部快捷文档列表
    var selecting by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var menuDoc by remember { mutableStateOf<Doc?>(null) }
    // 更换封面目标（文件夹菜单“更换封面”点开颜色选择器）。
    var coverTarget by remember { mutableStateOf<Doc?>(null) }
    var quickAccessDoc by remember { mutableStateOf<Doc?>(null) } // 长按快速访问卡片弹出的单卡片菜单
    var showNewSheet by remember { mutableStateOf(false) }
    // 导入文件（对照官方：先弹“导入文件提醒”→ 选文件 → “导入确认” → 导入成功）
    var showImportSheet by remember { mutableStateOf(false) }
    var importKind by remember { mutableStateOf(ImportKind.OPML) }
    var importUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var importName by remember { mutableStateOf("") }
    val importPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = com.xiaobu.app.util.Attachments.displayName(context, uri).ifBlank { "导入文档" }
            val ext = name.substringAfterLast('.', "").lowercase()
            if (ext !in importKind.exts) {
                Toast.makeText(context, "不支持导入该文件格式", Toast.LENGTH_SHORT).show()
            } else {
                importName = name
                importUri = uri
            }
        }
    }
    var showCoverSheet by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Doc?>(null) }
    var encryptTarget by remember { mutableStateOf<Doc?>(null) }
    var decryptTarget by remember { mutableStateOf<Doc?>(null) }
    var unlockDoc by remember { mutableStateOf<Doc?>(null) }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(0) } // 0=列表 1=宫格
    // 0=按编辑时间 1=按标题 2=按创建时间 3=自定义排序（排序方式会记住）
    var sortMode by remember { mutableStateOf(HomeSortPref.get(context)) }
    var showTopMenu by remember { mutableStateOf(false) }
    var showManualSort by remember { mutableStateOf(false) } // 自定义排序面板
    // 官方：长按文件拖动（换位置 / 拖进文件夹），见 FileDrag.kt
    val dragState = remember { FileDragState() }
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    var dragBoxRoot by remember { mutableStateOf(Offset.Zero) }
    var dragBoxSize by remember { mutableStateOf(IntSize.Zero) }
    var dragCancelRect by remember { mutableStateOf<Rect?>(null) }
    val dragHaptic = LocalHapticFeedback.current
    val dragDen = LocalDensity.current
    // 官方列表用 RecyclerView 默认动画（删除 120ms → 后面的行上移 250ms → 新增 120ms 淡入，先后衔接）。
    // 只在拖动期间和松手后 0.7 秒内启用，避免进文件夹 / 切标签页时整页淡入淡出。
    var dragAnimating by remember { mutableStateOf(false) }
    LaunchedEffect(dragState.active) {
        if (dragState.active) dragAnimating = true
        else {
            kotlinx.coroutines.delay(700)
            dragAnimating = false
        }
    }
    val itemAnimOn = dragState.active || dragAnimating
    val itemMoveEasing = remember { androidx.compose.animation.core.CubicBezierEasing(0.42f, 0f, 0.58f, 1f) }

    // 官方拖动用的是系统拖拽：松手没被接收（拖到“取消”/空白处）时，拖动卡片会飞回开始拖动的位置，
    // 时长 195ms + 路程/屏幕对角线 × 180ms（195~375ms），减速曲线 (0.33,0,0.67,1)，透明度 0.7 → 0.35；
    // 被接收（调整顺序 / 移入文件夹）则直接消失。
    var dragGhost by remember { mutableStateOf<DragGhost?>(null) }
    val ghostProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    val ghostEasing = remember { androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.67f, 1f) }
    LaunchedEffect(dragGhost) {
        val g = dragGhost ?: return@LaunchedEffect
        ghostProgress.snapTo(0f)
        ghostProgress.animateTo(
            1f,
            androidx.compose.animation.core.tween(g.durationMs, easing = ghostEasing)
        )
        dragGhost = null
    }
    var shareDoc by remember { mutableStateOf<Doc?>(null) }

    val currentParentId = folderStack.lastOrNull()?.id
    // 启动闪屏修复：Flow 首次发射前以前用 emptyList() 当初始值，导致先画一帧
    // “暂无文档，点击 + 新建”/“没有文档”空状态，再跳到真实列表。现在初始值为 null（未加载），
    // 未加载时不画列表区；从编辑页返回首页时用上次的快照当初始值，避免回到首页再闪一次。
    val docsState by rememberFlowState(currentParentId, HomeCache.docs[currentParentId], repo.docsIn(currentParentId)) {
        HomeCache.docs = HomeCache.docs + (currentParentId to it)
    }
    val shortcutState by rememberFlowState(Unit, HomeCache.shortcuts, repo.shortcutDocs()) { HomeCache.shortcuts = it }
    val recentState by rememberFlowState(Unit, HomeCache.recent, repo.recentDocs(10)) { HomeCache.recent = it }
    val docs: List<Doc> = docsState ?: emptyList()
    val shortcutDocs: List<Doc> = shortcutState ?: emptyList()
    val recentDocs: List<Doc> = recentState ?: emptyList()
    val homeReady = if (topTab == 0) docsState != null else (shortcutState != null && recentState != null)
    // 排序后的文档列表（排序在内存里做，不动数据层）
    val displayDocs = remember(docs, sortMode) {
        when (sortMode) {
            1 -> docs.sortedBy { it.title }
            2 -> docs.sortedByDescending { it.createdAt }
            // 自定义排序：文件夹在前，组内按保存的序号；序号相同的（新建的）按编辑时间倒序。
            3 -> docs.sortedWith(
                compareByDescending<Doc> { it.isFolder }
                    .thenBy { it.manualOrder }
                    .thenByDescending { it.updatedAt }
            )
            else -> docs
        }
    }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    // ---------- 官方文件拖动（rf.d）：仅“自定义排序”时可调整顺序，其余排序只能拖进文件夹 ----------
    val reorderEnabled = sortMode == 3
    // 拖动时被拖的文件从列表里“抽走”（官方 m0）
    val shownDocs = if (dragState.active) displayDocs.filter { it.id !in dragState.dragIds } else displayDocs
    val dragDefaultTitle = if (reorderEnabled) "调整顺序或移动至" else "移动至"

    fun dragHitAt(p: Offset): DragHit? {
        if (viewMode == 0) {
            for (info in listState.layoutInfo.visibleItemsInfo) {
                val top = info.offset.toFloat()
                val bottom = top + info.size
                if (p.y >= top && p.y < bottom && info.index in shownDocs.indices) {
                    return DragHit(info.index, Rect(0f, top, dragBoxSize.width.toFloat(), bottom))
                }
            }
        } else {
            for (info in gridState.layoutInfo.visibleItemsInfo) {
                val l = info.offset.x.toFloat()
                val t = info.offset.y.toFloat()
                val r = l + info.size.width
                val b = t + info.size.height
                if (p.x >= l && p.x < r && p.y >= t && p.y < b && info.index in shownDocs.indices) {
                    return DragHit(info.index, Rect(l, t, r, b))
                }
            }
        }
        return null
    }

    fun updateDragHover(p: Offset) {
        dragState.pointer = p
        val over = dragCancelRect?.contains(p + dragBoxRoot) == true
        if (over != dragState.overCancel) {
            dragState.overCancel = over
            if (over) dragHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            dragState.title = if (over) "取消" else null
        }
        val inside = p.x >= 0f && p.y >= 0f && p.x <= dragBoxSize.width && p.y <= dragBoxSize.height
        val hit = if (over || !inside) null else dragHitAt(p)
        if (hit == null) {
            dragState.clearHover()
            return
        }
        val d = dragDen.density
        val r = hit.rect
        val quarter = r.height / 4f // 官方宫格也用高度的 1/4
        var after = Int.MIN_VALUE
        var line: Rect? = null
        var vertical = false
        if (reorderEnabled) {
            if (viewMode == 0) {
                if (p.y - r.top < quarter) {
                    after = hit.index - 1
                    line = Rect(16f * d, r.top - 1f * d, r.right - 16f * d, r.top + 1f * d)
                } else if (r.bottom - p.y < quarter) {
                    after = hit.index
                    line = Rect(16f * d, r.bottom - 1f * d, r.right - 16f * d, r.bottom + 1f * d)
                }
            } else {
                vertical = true
                if (p.x - r.left < quarter) {
                    after = hit.index - 1
                    line = Rect(r.left - 6f * d, r.top + 16f * d, r.left - 4f * d, r.top + 122f * d)
                } else if (r.right - p.x < quarter) {
                    after = hit.index
                    line = Rect(r.right + 4f * d, r.top + 16f * d, r.right + 6f * d, r.top + 122f * d)
                }
            }
        }
        dragState.hoverIndex = hit.index
        if (after != Int.MIN_VALUE) {
            // 调整顺序：显示紫色插入线，不高亮文件夹
            dragState.wantReorder = true
            dragState.wantMove = false
            dragState.insertAfter = after
            dragState.moveTargetId = null
            dragState.lineRect = line
            dragState.lineVertical = vertical
            dragState.title = "调整顺序"
        } else {
            // 中间一半：移动到该条目（只有文件夹才有效）
            dragState.wantReorder = false
            dragState.wantMove = true
            dragState.lineRect = null
            val target = shownDocs.getOrNull(hit.index)
            if (target != null && target.isFolder) {
                dragState.moveTargetId = target.id
                dragState.title = "移动至“" + target.title.ifBlank { "无标题" } + "”"
            } else {
                dragState.moveTargetId = null
                dragState.title = null
            }
        }
    }

    fun finishDrag(canceled: Boolean) {
        val overCancel = dragState.overCancel
        val wantMove = dragState.wantMove
        val wantReorder = dragState.wantReorder
        val idx = dragState.hoverIndex
        val after = dragState.insertAfter
        val ids = dragState.dragIds
        val target = shownDocs.getOrNull(idx)
        val moving = displayDocs.filter { it.id in ids }
        val rest = shownDocs
        val ghostDoc = dragState.dragDoc
        val ghostFrom = dragState.pointer
        val ghostTo = dragState.origin
        dragState.reset()
        var accepted = false
        // 官方：拖到“取消”上 / 空白处 / 被系统取消 → 文件恢复原位，什么都不改。
        if (!(canceled || overCancel || idx < 0 || moving.isEmpty())) {
            if (wantMove) {
                if (target != null && target.isFolder) {
                    accepted = true
                    scope.launch {
                        moving.forEach { repo.moveDoc(it, target.id) }
                        toast("移动成功")
                    }
                }
            } else if (wantReorder) {
                accepted = true
                val insertAt = (after + 1).coerceIn(0, rest.size)
                val newOrder = rest.toMutableList().also { it.addAll(insertAt, moving) }
                scope.launch {
                    newOrder.forEachIndexed { i, d -> repo.docs.setManualOrder(d.id, i + 1) }
                    toast("调整顺序成功")
                }
            }
        }
        if (!accepted && ghostDoc != null) {
            val dm = context.resources.displayMetrics
            val diag = kotlin.math.hypot(dm.widthPixels.toFloat(), dm.heightPixels.toFloat())
            val dist = (ghostFrom - ghostTo).getDistance()
            val ms = 195 + (dist / diag * (375 - 195)).toInt().coerceIn(0, 180)
            dragGhost = DragGhost(ghostDoc, ghostFrom, ghostTo, ms)
        }
    }

    val dragHoverUpdater = rememberUpdatedState<(Offset) -> Unit>({ updateDragHover(it) })
    // 官方 rf.d$b：手指离列表上下边缘 200px 内自动滚动，速度随靠近程度增大，最大 40px/帧。
    LaunchedEffect(dragState.active) {
        if (!dragState.active) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            val h = (if (viewMode == 0) listState.layoutInfo.viewportSize.height else gridState.layoutInfo.viewportSize.height).toFloat()
            val y = dragState.pointer.y
            val ratio = when {
                y < 200f -> -((200f - y) / 200f).coerceAtMost(1f)
                y > h - 200f -> ((y + 200f - h) / 200f).coerceAtMost(1f)
                else -> 0f
            }
            val delta = (ratio * 40f).toInt()
            if (delta != 0) {
                val canScroll = if (viewMode == 0) {
                    if (delta > 0) listState.canScrollForward else listState.canScrollBackward
                } else {
                    if (delta > 0) gridState.canScrollForward else gridState.canScrollBackward
                }
                if (canScroll) {
                    if (viewMode == 0) listState.scrollBy(delta.toFloat()) else gridState.scrollBy(delta.toFloat())
                    dragHoverUpdater.value(dragState.pointer)
                }
            }
        }
    }

    /** 打开文档：文件夹进栈；加密文档先验证密码；普通文档进编辑器。 */
    fun openDoc(doc: Doc) {
        if (doc.isFolder) {
            folderStack = folderStack + doc
            // 文件夹内容只在“全部”页显示；从捷径页（最近编辑/快捷卡片）点文件夹时
            // 也要切到“全部”页，否则画面停在捷径、看着像点不开。
            topTab = 0
            return
        }
        if (doc.isEncrypted) {
            unlockError = null
            unlockDoc = doc
            return
        }
        nav.openEditor(doc.id)
    }

    /** 在当前文件夹下新建文档/文件夹；isMindMap=true 时打开导图页。 */
    fun createNew(title: String, isFolder: Boolean, isMindMap: Boolean = false) {
        scope.launch {
            val doc = repo.createDoc(title, parentId = currentParentId, isFolder = isFolder)
            if (isFolder) {
                toast("文件夹已创建")
            } else if (isMindMap) {
                nav.openMindMap(doc.id)
            } else {
                nav.openEditor(doc.id)
            }
        }
    }

    /** 粘贴文字：每非空行一个顶级节点，前导空格成子节点，建文档开编辑器。 */
    fun pasteTextAsDoc() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        if (text.isBlank()) {
            toast("剪贴板为空")
            return
        }
        scope.launch {
            val doc = repo.createDoc("粘贴的文字", parentId = currentParentId)
            var topOrder = 0
            var childOrder = 0
            var lastTopId: String? = null
            for (rawLine in text.lines()) {
                if (rawLine.isBlank()) continue
                val leading = rawLine.takeWhile { it == ' ' || it == '\t' }.length
                val content = rawLine.trim()
                if (leading > 0 && lastTopId != null) {
                    repo.addNode(doc.id, lastTopId, childOrder++, content)
                } else {
                    val node = repo.addNode(doc.id, null, topOrder++, content)
                    lastTopId = node.id
                    childOrder = 0
                }
            }
            repo.refreshDocStats(doc.id)
            nav.openEditor(doc.id)
        }
    }

    /** 添加到桌面：API 26+ 用 ShortcutManager 请求固定快捷方式，低版本 Toast 提示。 */
    fun addToDesktop(doc: Doc) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            toast("当前系统版本不支持添加到桌面")
            return
        }
        val sm = context.getSystemService(ShortcutManager::class.java)
        if (sm == null || !sm.isRequestPinShortcutSupported) {
            toast("当前设备不支持添加到桌面")
            return
        }
        // 快捷方式打开应用并携带 docId；MainActivity 收到后可直接打开对应文档。
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra("docId", doc.id)
        }
        val info = ShortcutInfo.Builder(context, "doc_${doc.id}")
            .setShortLabel(if (doc.title.isBlank()) "无标题" else doc.title.take(10))
            .setIntent(intent)
            .setIcon(Icon.createWithResource(context, R.mipmap.ic_launcher))
            .build()
        sm.requestPinShortcut(info, null)
    }

    fun exitSelecting() {
        selecting = false
        selectedIds = emptySet()
    }

    // 系统返回键：多选模式先退出多选，其次退“快速访问全部”页，再退文件夹。
    BackHandler(enabled = selecting || folderStack.isNotEmpty() || showAllShortcuts) {
        if (selecting) exitSelecting()
        else if (showAllShortcuts) showAllShortcuts = false
        else if (folderStack.isNotEmpty()) folderStack = folderStack.dropLast(1)
    }

    // 在主页上再按一次返回键才退出应用（对照官方 Main_PressAgainToExit）。
    val exitContext = context
    var lastBackAt by remember { mutableStateOf(0L) }
    BackHandler(enabled = !(selecting || folderStack.isNotEmpty() || showAllShortcuts)) {
        val now = System.currentTimeMillis()
        if (now - lastBackAt < 2000) {
            (exitContext as? Activity)?.finish()
        } else {
            lastBackAt = now
            Toast.makeText(exitContext, "再按一次返回键，退出应用", Toast.LENGTH_SHORT).show()
        }
    }

    // 页面底色与状态栏/导航栏同色（对照官方图实测）：首页 #F9F9F9，“我的”页 #F7F7F7。
    val pageBg = when {
        palette.isDark -> palette.bg
        bottomTab == 0 -> Color(0xFFF9F9F9)
        else -> MinePageBg
    }
    val window = (LocalView.current.context as? Activity)?.window
    DisposableEffect(window, pageBg, palette.isDark) {
        val bar = if (palette.isDark) android.graphics.Color.WHITE else pageBg.toArgb()
        window?.statusBarColor = bar
        window?.navigationBarColor = bar
        onDispose {
            window?.statusBarColor = android.graphics.Color.WHITE
            window?.navigationBarColor = android.graphics.Color.WHITE
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showAllShortcuts) {
                // ---- 快速访问“全部 >”：全部快捷文档列表（对照官方图 054909） ----
                // 官方整页底色 #F9F9F9（含顶栏），底部胶囊仍显示。
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (palette.isDark) palette.bg else Color(0xFFF9F9F9))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { showAllShortcuts = false },
                            contentAlignment = Alignment.Center
                        ) {
                            ArrowBackGlyph(tint = palette.icon, glyphSize = 16.dp)
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "快速访问",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { nav.openSearch() }) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "搜索",
                                tint = palette.icon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (shortcutDocs.isEmpty()) {
                    EmptyState(text = "暂无快速访问", icon = Icons.Outlined.Description)
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        items(shortcutDocs, key = { it.id }) { doc ->
                            DocRow(
                                doc = doc,
                                selecting = selecting,
                                selected = doc.id in selectedIds,
                                showEditPrefix = false,
                                onClick = {
                                    if (selecting) {
                                        selectedIds =
                                            if (doc.id in selectedIds) selectedIds - doc.id
                                            else selectedIds + doc.id
                                    } else {
                                        openDoc(doc)
                                    }
                                },
                                onLongClick = {
                                    // 官方：长按文件/文档打开 … 菜单（文件夹菜单或文档菜单），
                                    // 不直接进多选；多选从菜单里的“多选”进。
                                    if (!selecting) menuDoc = doc
                                },
                                onMoreClick = { menuDoc = doc }
                            )
                            RowDivider()
                        }
                    }
                }
                }
            } else if (bottomTab == 0) {
                // ---- 顶部栏：全部 / 捷径 + 搜索（尺寸对照官方图二 180333，高 48dp） ----
                val headerInk = if (palette.isDark) palette.icon else Color(0xFF1C1C1E)
                if (dragState.active) {
                    // 官方：拖动文件时顶栏换成“← 调整顺序或移动至 …… 拖到这里取消”
                    DragHeaderBar(
                        title = dragState.title ?: dragDefaultTitle,
                        overCancel = dragState.overCancel,
                        pageBg = pageBg,
                        ink = headerInk,
                        onCancelBounds = { dragCancelRect = it }
                    )
                } else Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBg)
                        .height(48.dp)
                        .padding(start = if (folderStack.isEmpty()) 18.dp else 9.8.dp, end = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (folderStack.isEmpty()) {
                        HeaderTab("全部", selected = topTab == 0) { topTab = 0 }
                        Spacer(Modifier.width(18.dp))
                        HeaderTab("捷径", selected = topTab == 1) { topTab = 1 }
                        Spacer(Modifier.weight(1f))
                    } else {
                        // 官方（图 202110）：打开文件夹后顶栏变成“← 文件夹名”，没有“全部 / 捷径”标签，
                        // 也没有面包屑；返回箭头退一级，文件夹名 20sp 粗体、与标签同一基线。
                        Box(
                            modifier = Modifier
                                .padding(top = 9.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .semantics { contentDescription = "返回" }
                                .clickable { folderStack = folderStack.dropLast(1) },
                            contentAlignment = Alignment.Center
                        ) {
                            ArrowBackGlyph(tint = headerInk, glyphSize = 16.dp)
                        }
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .weight(1f)
                                .padding(bottom = 5.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Box(Modifier.height(26.dp), contentAlignment = Alignment.CenterStart) {
                                Text(
                                    text = folderStack.last().title.ifBlank { "无标题" },
                                    fontSize = 20.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headerInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (selecting) {
                        // 官方“完成”：16sp（旧版 18sp），文字右缘离屏 24dp，中心与顶栏标签对齐（比旧版低 1.7dp）。
                        Box(
                            modifier = Modifier
                                .padding(top = 6.67.dp)
                                .height(40.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { exitSelecting() }
                                .padding(start = 10.dp, end = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "完成", color = XiaobuColors.Primary, fontSize = 16.sp)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(top = 9.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .semantics { contentDescription = "搜索" }
                                .clickable { nav.openSearch() },
                            contentAlignment = Alignment.Center
                        ) {
                            SearchLineGlyph(tint = headerInk)
                        }
                        // 顶栏 ··· 菜单：右侧浮动卡片（对照 G0 082946 / G2 083015）。
                        Box {
                            Box(
                                modifier = Modifier
                                    .padding(top = 9.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .semantics { contentDescription = "更多" }
                                    .clickable { showTopMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                DotsGlyph(color = headerInk, radius = 1.85.dp, spacing = 6.8.dp)
                            }
                            if (showTopMenu) {
                                TopMenuPopup(
                                    topTab = topTab,
                                    viewMode = viewMode,
                                    sortMode = sortMode,
                                    onDismiss = { showTopMenu = false },
                                    onSync = { showTopMenu = false; toast("数据已保存在本机，无需同步") },
                                    onMultiSelect = { showTopMenu = false; selecting = true },
                                    onSort = { mode ->
                                        sortMode = mode
                                        HomeSortPref.set(context, mode)
                                        showTopMenu = false
                                    },
                                    onCustomSort = {
                                        // 官方：点“自定义排序”只是切换排序方式（并提示“长按文件拖拽即可进行自定义排序”），
                                        // 之后在列表里长按文件拖动来调整顺序，没有单独的排序面板。
                                        sortMode = 3
                                        HomeSortPref.set(context, 3)
                                        showTopMenu = false
                                        toast("长按文件拖拽即可进行自定义排序")
                                    },
                                    onView = { mode -> viewMode = mode; showTopMenu = false }
                                )
                            }
                            // 自定义排序（官方“自定义排序”）：面板里上下调整，保存后首页按此顺序显示。
                            if (showManualSort) {
                                ManualSortSheet(
                                    initial = displayDocs,
                                    onDismiss = { showManualSort = false },
                                    onSave = { ordered ->
                                        showManualSort = false
                                        scope.launch {
                                            ordered.forEachIndexed { i, d -> repo.docs.setManualOrder(d.id, i + 1) }
                                            sortMode = 3
                                            HomeSortPref.set(context, 3)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (!homeReady) {
                    // 数据还没读出来：官方加载页——顶栏与底部胶囊照常显示，中间区域正中一个转圈，不闪空状态。
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        com.xiaobu.app.ui.widgets.OfficialSpinner()
                    }
                } else if (topTab == 0) {
                    // （官方无面包屑：文件夹内顶栏已是“← 文件夹名”，返回箭头 / 系统返回键退一级。）
                    // ---- 文档列表（列表 / 宫格两种视图） ----
                    val dragGestureModifier = Modifier.fileDragGesture(
                        enabled = !selecting,
                        hitTest = { dragHitAt(it) },
                        onLongPress = { hit ->
                            val doc = shownDocs.getOrNull(hit.index)
                            if (doc == null || selecting) false
                            else {
                                dragState.pressedId = doc.id
                                dragHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                true
                            }
                        },
                        onDragStart = { hit, p ->
                            val doc = shownDocs.getOrNull(hit.index)
                            if (doc != null) {
                                dragState.dragDoc = doc
                                dragState.dragIds = setOf(doc.id)
                                dragState.pressedId = null
                                dragState.origin = p
                                dragState.active = true
                                dragHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                updateDragHover(p)
                            }
                        },
                        onDragMove = { updateDragHover(it) },
                        onDragEnd = { _, canceled -> finishDrag(canceled) },
                        onReleaseWithoutDrag = { hit ->
                            // 官方：长按后不拖动直接松手 → 显示文件设置菜单
                            dragState.pressedId = null
                            val doc = shownDocs.getOrNull(hit.index)
                            if (doc != null) menuDoc = doc
                        },
                        onPressCancel = { dragState.pressedId = null }
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .onGloballyPositioned {
                                dragBoxRoot = it.positionInRoot()
                                dragBoxSize = it.size
                            }
                    ) {
                    if (viewMode == 0) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize().then(dragGestureModifier),
                            contentPadding = PaddingValues(bottom = 110.dp)
                        ) {
                            if (displayDocs.isEmpty()) {
                                item {
                                    if (folderStack.isEmpty()) {
                                        EmptyState(
                                            text = "暂无文档，点击 + 新建",
                                            icon = Icons.Outlined.Description
                                        )
                                    } else {
                                        // 空文件夹：开盖纸盒插画 + “没有文档”（对照官方 202110）。
                                        FolderEmptyState()
                                    }
                                }
                            }
                            items(shownDocs, key = { it.id }) { doc ->
                                Column(
                                    Modifier.fillMaxWidth().animateItem(
                                        fadeInSpec = if (itemAnimOn) androidx.compose.animation.core.tween(
                                            120, delayMillis = if (dragState.active) 0 else 250
                                        ) else null,
                                        placementSpec = if (itemAnimOn) androidx.compose.animation.core.tween(
                                            250, delayMillis = if (dragState.active) 120 else 0, easing = itemMoveEasing
                                        ) else null,
                                        fadeOutSpec = if (itemAnimOn) androidx.compose.animation.core.tween(120) else null
                                    )
                                ) {
                                DocRow(
                                    doc = doc,
                                    highlighted = doc.id == dragState.pressedId || doc.id == dragState.moveTargetId,
                                    selecting = selecting,
                                    selected = doc.id in selectedIds,
                                    onClick = {
                                        if (selecting) {
                                            selectedIds =
                                                if (doc.id in selectedIds) selectedIds - doc.id
                                                else selectedIds + doc.id
                                        } else {
                                            openDoc(doc)
                                        }
                                    },
                                    // 长按由容器的拖动手势统一处理（不动松手 → 弹菜单；拖动 → 换位置 / 移入文件夹）
                                    onLongClick = {},
                                    onMoreClick = { menuDoc = doc },
                                    onSelectClick = {
                                        selectedIds =
                                            if (doc.id in selectedIds) selectedIds - doc.id
                                            else selectedIds + doc.id
                                    }
                                )
                                RowDivider()
                                }
                            }
                        }
                    } else if (displayDocs.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            if (folderStack.isEmpty()) {
                                EmptyState(
                                    text = "暂无文档，点击 + 新建",
                                    icon = Icons.Outlined.Description
                                )
                            } else {
                                FolderEmptyState()
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = gridState,
                            modifier = Modifier.fillMaxSize().then(dragGestureModifier),
                            // 同机截图实测官方宫格：左右边距 18dp，列距 9.33dp，行距 9dp，卡片 157x138dp。
                            contentPadding = PaddingValues(
                                start = 18.dp, end = 18.dp, top = 9.33.dp, bottom = 110.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(9.33.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            gridItems(shownDocs, key = { it.id }) { doc ->
                                Box(
                                    Modifier.animateItem(
                                        fadeInSpec = if (itemAnimOn) androidx.compose.animation.core.tween(
                                            120, delayMillis = if (dragState.active) 0 else 250
                                        ) else null,
                                        placementSpec = if (itemAnimOn) androidx.compose.animation.core.tween(
                                            250, delayMillis = if (dragState.active) 120 else 0, easing = itemMoveEasing
                                        ) else null,
                                        fadeOutSpec = if (itemAnimOn) androidx.compose.animation.core.tween(120) else null
                                    )
                                ) {
                                DocGridCard(
                                    doc = doc,
                                    highlighted = doc.id == dragState.pressedId || doc.id == dragState.moveTargetId,
                                    selecting = selecting,
                                    selected = doc.id in selectedIds,
                                    onClick = {
                                        if (selecting) {
                                            selectedIds =
                                                if (doc.id in selectedIds) selectedIds - doc.id
                                                else selectedIds + doc.id
                                        } else {
                                            openDoc(doc)
                                        }
                                    },
                                    // 长按由容器的拖动手势统一处理（不动松手 → 弹菜单；拖动 → 换位置 / 移入文件夹）
                                    onLongClick = {},
                                    onMoreClick = { menuDoc = doc }
                                )
                                }
                            }
                        }
                    }
                    if (dragState.active) {
                        // 插入线（官方 base_color_b650，2dp；列表横线左右各缩 16dp，宫格竖线 106dp 高）
                        dragState.lineRect?.let { r ->
                            Box(
                                Modifier
                                    .offset { IntOffset(r.left.toInt(), r.top.toInt()) }
                                    .size(
                                        with(dragDen) { r.width.toDp() },
                                        with(dragDen) { r.height.toDp() }
                                    )
                                    .background(DragLineColor)
                            )
                        }
                        // 跟手的文件卡片：官方实测 = “白色悬浮卡”（屏宽 - 4dp × 63.6dp）× 0.629，透明度 0.7，手指在正中间。
                        val dd = dragState.dragDoc
                        if (dd != null) {
                            DragCardOverlay(
                                doc = dd, viewMode = viewMode, boxWidthPx = dragBoxSize.width,
                                density = dragDen,
                                center = { dragState.pointer },
                                alpha = { 1f }
                            )
                        }
                    }
                    // 松手没被接收：卡片飞回起点（减速曲线），边飞边淡到一半透明。
                    dragGhost?.let { g ->
                        DragCardOverlay(
                            doc = g.doc, viewMode = viewMode, boxWidthPx = dragBoxSize.width,
                            density = dragDen,
                            center = {
                                val t = ghostProgress.value
                                Offset(
                                    g.from.x + (g.to.x - g.from.x) * t,
                                    g.from.y + (g.to.y - g.from.y) * t
                                )
                            },
                            alpha = { 1f - 0.5f * ghostProgress.value }
                        )
                    }
                    }
                } else {
                    // ---- 捷径 tab ----
                    LazyColumn(
                        // 对照官方捷径页：底色 #F9F9F9（全部页是白色），卡片为白色。
                        modifier = Modifier
                            .weight(1f)
                            .background(if (palette.isDark) palette.bg else Color(0xFFF9F9F9)),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        item {
                            Row(
                                // 同机截图实测：顶栏短横线到“快速访问”文字中心官方约 28dp（旧版 17dp），
                                // 水平边距 18dp，文字 14sp，闪电 15dp。
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 11.3.dp, top = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 官方闪电 11.3x15.3dp、线宽 1dp、浅灰 #9A9A9A，墨迹左缘离屏 20.3dp，文字起点 40.3dp。
                                FlashOutlineGlyph(
                                    tint = if (palette.isDark) palette.hint else Color(0xFF9A9A9A),
                                    size = 15.33.dp,
                                    strokeWidth = 1.dp,
                                    modifier = Modifier.padding(start = 2.33.dp)
                                )
                                Spacer(Modifier.width(8.6.dp))
                                Text(text = "快速访问", fontSize = 14.sp, color = palette.hint)
                                // 官方右上角“全部 >”（有快捷文档时才显示，无文档时不显示，对照官方图 191927）。
                                if (shortcutDocs.isNotEmpty()) {
                                    Spacer(Modifier.weight(1f))
                                    Row(
                                        modifier = Modifier.clickable { showAllShortcuts = true },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "全部", fontSize = 14.sp, color = palette.hint)
                                        // 官方“全部”与箭头间距比旧版大 2.7dp，箭头右缘离屏 16dp。
                                        Spacer(Modifier.width(2.7.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronRight,
                                            contentDescription = null,
                                            tint = palette.hint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (shortcutDocs.isEmpty()) {
                            // 官方无文档时是一张白卡：空盒子插画 + “没有文档”（对照官方图 191927）。
                            // 同机截图（官方 vs 小布，同一设备同一密度）实测：官方白卡高约 136dp，
                            // 盒子离卡顶约 41dp、盒子 52x42dp，“没有文档” 12sp，卡底到“最近编辑”文字中心约 45dp。
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 18.dp, end = 18.dp, top = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(136.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.surface),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Spacer(Modifier.height(41.dp))
                                        EmptyBoxGlyph()
                                        Spacer(Modifier.height(12.dp))
                                        Text(text = "没有文档", fontSize = 12.sp, color = palette.hint)
                                    }
                                    // 卡底到“最近编辑”文字中心：官方约 45dp（旧版约 53dp）。
                                    Spacer(Modifier.height(20.dp))
                                }
                            }
                        } else {
                            // 官方是横向一排卡片（可左右滑），不是两列网格。
                            item {
                                // 同机截图实测（官方 vs 小布）：卡片顶比旧版低 4.3dp；卡底到“最近编辑”文字中心 45dp
                                // （旧版 31dp）；横排右侧在离屏 13dp 处裁切（第三张卡被切掉一截）。
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth().padding(end = 13.dp),
                                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.33.dp, bottom = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(shortcutDocs, key = { it.id }) { doc ->
                                        ShortcutCard(
                                            doc = doc,
                                            onClick = { openDoc(doc) },
                                            onLongClick = { quickAccessDoc = doc }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Row(
                                // 官方：标题到第一行文档标题中心约 51dp（旧版 48dp）；时钟 17dp、文字 14sp、左边距 18dp。
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null,
                                    tint = palette.hint,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(text = "最近编辑", fontSize = 14.sp, color = palette.hint)
                            }
                        }
                        if (recentDocs.isEmpty()) {
                            item {
                                EmptyState(
                                    text = "暂无最近编辑的文档",
                                    icon = Icons.Outlined.Description
                                )
                            }
                        }
                        items(recentDocs, key = { it.id }) { doc ->
                            DocRow(
                                doc = doc,
                                showEditPrefix = false,
                                onClick = { openDoc(doc) },
                                onLongClick = {
                                    // 捷径页最近编辑长按之前没接线（默认空实现），
                                    // 与其他列表一致：长按开 … 菜单（文件夹菜单或文档菜单）。
                                    if (!selecting) menuDoc = doc
                                },
                                onMoreClick = { menuDoc = doc }
                            )
                            RowDivider()
                        }
                    }
                }
            } else {
                // ---- 我的页 ----
                MineTab(nav = nav, onOpenShortcuts = { topTab = 1; bottomTab = 0 })
            }
        }

        // ---- 多选模式底部操作栏 ----
        if (selecting && bottomTab == 0) {
            // 官方：没选时三张卡（移动 / 删除 / 更换封面）；选中后只有移动 / 删除——
            // 只有选中的全是文件夹时才保留“更换封面”（文档没有封面可换）。
            val pickedDocs = (docs + shortcutDocs + recentDocs).filter { it.id in selectedIds }
            val onlyFolders = pickedDocs.isNotEmpty() && pickedDocs.all { it.isFolder }
            MultiSelectBar(
                count = selectedIds.size,
                showCoverAction = selectedIds.isEmpty() || onlyFolders,
                onClose = { exitSelecting() },
                onMove = {
                    if (selectedIds.isEmpty()) {
                        toast("请先选择文档")
                    } else {
                        val ids = selectedIds.toList()
                        exitSelecting()
                        nav.openMove(ids)
                    }
                },
                onDelete = {
                    if (selectedIds.isEmpty()) toast("请先选择文档")
                    else showDeleteSelectedConfirm = true
                },
                onChangeCover = {
                    if (selectedIds.isEmpty()) toast("请先选择文档")
                    else showCoverSheet = true
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // ---- 底部悬浮胶囊导航（快速访问全部页也显示，对照官方图 054909） ----
        // 房子在此页已是选中态（bottomTab == 0），点它不跳页，仍留在此页；笑脸未选中，点它去我的页。
        if (!selecting) {
            BottomCapsuleNav(
                bottomTab = bottomTab,
                onHomeClick = { bottomTab = 0 },
                onMineClick = { bottomTab = 1; showAllShortcuts = false },
                onAddClick = { showNewSheet = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // ================= 弹窗与 BottomSheet =================

    // 新建 BottomSheet（对照官方图 145448 逐像素复刻：底色 #F7F7F7、顶圆角 12dp、遮罩 15%、无拖动横杠）。
    if (showNewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.surface else Color(0xFFF7F7F7),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.5f else 0.15f),
            dragHandle = null
        ) {
            NewSheetContent(
                onDismiss = { showNewSheet = false },
                // 标题留空：编辑页显示灰色“无标题”占位、光标在标题上（列表里空标题仍显示“无标题”）。
                onOutline = { showNewSheet = false; createNew("", isFolder = false) },
                onMindMap = { showNewSheet = false; createNew("无标题", isFolder = false, isMindMap = true) },
                onFolder = { showNewSheet = false; showCreateFolder = true },
                onPaste = { showNewSheet = false; pasteTextAsDoc() },
                onTemplates = { showNewSheet = false; nav.openTemplates() },
                onUnsupported = { name -> toast("$name：后续版本支持") },
                onImport = { showNewSheet = false; showImportSheet = true }
            )
        }
    }

    if (showImportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showImportSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.bg else MenuSheetStyle.LightBg,
            shape = MenuSheetStyle.Shape,
            scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.5f else 0.15f),
            dragHandle = null
        ) {
            ImportSheetContent(
                onDismiss = { showImportSheet = false },
                onPick = { kind ->
                    showImportSheet = false
                    importKind = kind
                    importPicker.launch(arrayOf("*/*"))
                }
            )
        }
    }
    importUri?.let { uri ->
        ConfirmDialog(
            title = "导入确认",
            message = "是否导入「$importName」为小布文档？",
            confirmText = "导入",
            onConfirm = {
                importUri = null
                val parentId = folderStack.lastOrNull()?.id
                scope.launch {
                    val msg = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                ?: return@withContext "导入失败，请稍后重试！"
                            if (bytes.size > 20 * 1024 * 1024) return@withContext "导入文件过大"
                            val result = com.xiaobu.app.util.ImportUtil.parse(importName, bytes)
                            if (result.rows.isEmpty()) return@withContext "不支持导入该文件格式"
                            repo.createDocFromOutline(result.title, result.rows, parentId = parentId)
                            "导入成功"
                        }.getOrElse { "导入失败，请稍后重试！" }
                    }
                    toast(msg)
                }
            },
            onDismiss = { importUri = null }
        )
    }

    // 文档 … 菜单 BottomSheet（对照 G3：浅灰底 + 白卡）
    menuDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { menuDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.bg else MenuSheetStyle.LightBg,
            shape = MenuSheetStyle.Shape,
            scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.5f else 0.15f),
            // 官方菜单顶部没有拖动横杠。
            dragHandle = null
        ) {
            // 文件夹与单纯文档的 … 菜单不一样（对照官方图二 144852）：文件夹是三张卡
            // （重命名 / 移动 / 更换封面）+ 快速访问 / 加密 / 多选 / 删除；文档是四张卡
            // （重命名 / 移动 / 复制 / 分享与协作）+ 快速访问 / 加密 / 多选 / 添加到桌面 / 删除。
            if (doc.isFolder) {
                FolderMenuSheet(
                    doc = doc,
                    onDismiss = { menuDoc = null },
                    onRename = { renameTarget = doc; menuDoc = null },
                    onMove = { menuDoc = null; nav.openMove(listOf(doc.id)) },
                    onChangeCover = { coverTarget = doc; menuDoc = null },
                    onToggleShortcut = {
                        scope.launch {
                            repo.setShortcut(doc, !doc.isShortcut)
                            menuDoc = doc.copy(isShortcut = !doc.isShortcut)
                            toast(if (!doc.isShortcut) "已添加到快速访问" else "已取消快速访问")
                        }
                    },
                    onEncrypt = {
                        menuDoc = null
                        if (doc.isEncrypted) decryptTarget = doc else encryptTarget = doc
                    },
                    onMultiSelect = { menuDoc = null; selecting = true; selectedIds = setOf(doc.id) },
                    onDelete = {
                        menuDoc = null
                        scope.launch {
                            repo.trashDoc(doc)
                            toast("已移入回收站")
                        }
                    }
                )
            } else {
                DocMenuSheet(
                    doc = doc,
                    onDismiss = { menuDoc = null },
                    onRename = { renameTarget = doc; menuDoc = null },
                    onMove = { menuDoc = null; nav.openMove(listOf(doc.id)) },
                    onDuplicate = {
                        menuDoc = null
                        scope.launch {
                            repo.duplicateDoc(doc)
                            toast("已复制")
                        }
                    },
                    onShare = { shareDoc = doc; menuDoc = null },
                    onToggleShortcut = {
                        scope.launch {
                            repo.setShortcut(doc, !doc.isShortcut)
                            menuDoc = doc.copy(isShortcut = !doc.isShortcut)
                            toast(if (!doc.isShortcut) "已添加到快速访问" else "已取消快速访问")
                        }
                    },
                    onEncrypt = {
                        menuDoc = null
                        if (doc.isEncrypted) decryptTarget = doc else encryptTarget = doc
                    },
                    onMultiSelect = { menuDoc = null; selecting = true; selectedIds = setOf(doc.id) },
                    onAddToDesktop = { menuDoc = null; addToDesktop(doc) },
                    onDelete = {
                        menuDoc = null
                        scope.launch {
                            repo.trashDoc(doc)
                            toast("已移入回收站")
                        }
                    }
                )
            }
        }
    }

    // 更换封面 BottomSheet（对照官方图二/图三）：官方这个弹层顶部有拖动横杠，
    // 与文档/文件夹菜单（无横杠）不同，这里保留默认 dragHandle。
    coverTarget?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { coverTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.bg
        ) {
            CoverPickerSheet(
                doc = doc,
                onDismiss = { coverTarget = null },
                onPickSolid = { color ->
                    scope.launch {
                        repo.setCover(doc, color)
                        coverTarget = null
                        toast(if (color == 0) "已恢复默认封面" else "已更换封面")
                    }
                },
                onPickImage = { key ->
                    scope.launch {
                        repo.setCoverImage(doc, key)
                        coverTarget = null
                        toast("已更换封面")
                    }
                }
            )
        }
    }

    // 快速访问卡片长按 BottomSheet（对照官方图 191557）：浅灰底 + 一张白卡（带斜线闪电 + “快速访问”），点后取消快速访问。
    quickAccessDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { quickAccessDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight,
            // 与文档菜单一致：官方顶部没有拖动横杠。
            dragHandle = null
        ) {
            QuickAccessSheet(
                doc = doc,
                onDismiss = { quickAccessDoc = null },
                onRemove = {
                    quickAccessDoc = null
                    scope.launch {
                        repo.setShortcut(doc, false)
                        toast("已取消快速访问")
                    }
                }
            )
        }
    }

    // 分享与协作 BottomSheet（本地版：导出文件后系统分享，无云端链接）
    shareDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { shareDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
        ) {
            ShareDocSheet(
                doc = doc,
                onDismiss = { shareDoc = null },
                onExport = { kind ->
                    shareDoc = null
                    scope.launch {
                        try {
                            val nodes = repo.nodesOfNow(doc.id)
                            val file = withContext(Dispatchers.IO) {
                                when (kind) {
                                    1 -> ExportUtil.exportPdf(context, doc, nodes)
                                    2 -> ExportUtil.exportLongImage(context, doc, nodes)
                                    else -> ExportUtil.exportMarkdown(context, doc, nodes)
                                }
                            }
                            val mime = when (kind) {
                                1 -> "application/pdf"
                                2 -> "image/png"
                                else -> "text/markdown"
                            }
                            shareFile(context, file, mime, "分享文档")
                        } catch (e: Exception) {
                            toast("导出失败：${e.message ?: "未知错误"}")
                        }
                    }
                }
            )
        }
    }

    // 更换封面 BottomSheet（多选）
    if (showCoverSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCoverSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "更换封面",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showCoverSheet = false }) {
                        CloseGlyph(tint = palette.hint, glyphSize = 24.dp)
                    }
                }
                Text(
                    text = "将应用到已选的 ${selectedIds.size} 项",
                    fontSize = 13.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                CoverColorPicker(currentColor = 0) { color ->
                    scope.launch {
                        selectedIds.forEach { id ->
                            repo.getDoc(id)?.let { repo.setCover(it, color) }
                        }
                        showCoverSheet = false
                        exitSelecting()
                        toast("封面已更换")
                    }
                }
            }
        }
    }

    // 重命名输入框
    renameTarget?.let { doc ->
        InputDialog(
            title = "重命名",
            initialText = doc.title,
            placeholder = "文档名称",
            onConfirm = { name ->
                renameTarget = null
                if (name.isEmpty()) {
                    toast("名称不能为空")
                } else {
                    scope.launch {
                        repo.updateDoc(doc.copy(title = name))
                        toast("已重命名")
                    }
                }
            },
            onDismiss = { renameTarget = null }
        )
    }

    // 新建文件夹输入框
    if (showCreateFolder) {
        InputDialog(
            title = "新建文件夹",
            placeholder = "文件夹名称",
            onConfirm = { name ->
                showCreateFolder = false
                if (name.isEmpty()) {
                    toast("名称不能为空")
                } else {
                    createNew(name, isFolder = true)
                }
            },
            onDismiss = { showCreateFolder = false }
        )
    }

    // 设置加密密码
    encryptTarget?.let { doc ->
        PasswordDialog(
            title = "设置加密密码",
            isNew = true,
            onConfirm = { pw ->
                encryptTarget = null
                scope.launch {
                    repo.setDocPassword(doc, pw)
                    toast("已加密")
                }
            },
            onDismiss = { encryptTarget = null }
        )
    }

    // 取消加密二次确认
    decryptTarget?.let { doc ->
        ConfirmDialog(
            title = "取消加密",
            message = "取消后打开该文档将不再需要密码，确定取消加密吗？",
            confirmText = "取消加密",
            onConfirm = {
                decryptTarget = null
                scope.launch {
                    repo.setDocPassword(doc, null)
                    toast("已取消加密")
                }
            },
            onDismiss = { decryptTarget = null }
        )
    }

    // 加密文档打开前验证密码
    unlockDoc?.let { doc ->
        PasswordDialog(
            title = "输入密码",
            errorText = unlockError,
            onConfirm = { pw ->
                if (repo.checkDocPassword(doc, pw)) {
                    unlockDoc = null
                    nav.openEditor(doc.id)
                } else {
                    unlockError = "密码错误，请重试"
                }
            },
            onDismiss = { unlockDoc = null }
        )
    }

    // 多选删除二次确认
    if (showDeleteSelectedConfirm) {
        ConfirmDialog(
            title = "删除所选文档",
            message = "将把已选的 ${selectedIds.size} 项移入回收站，可在回收站中恢复。",
            confirmText = "移入回收站",
            danger = true,
            onConfirm = {
                showDeleteSelectedConfirm = false
                val ids = selectedIds.toList()
                exitSelecting()
                scope.launch {
                    ids.forEach { id -> repo.getDoc(id)?.let { repo.trashDoc(it) } }
                    toast("已移入回收站")
                }
            },
            onDismiss = { showDeleteSelectedConfirm = false }
        )
    }
}

/** 捷径 tab 的快速访问卡片（对照官方图 191557/150954）：横向一排，卡片 136x90dp，白底，DocCover 图标 + 单行标题。长按弹取消快速访问的单卡片菜单。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ShortcutCard(doc: Doc, modifier: Modifier = Modifier, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    val palette = LocalPalette.current
    Column(
        modifier = modifier
            .width(136.dp)
            .height(90.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (palette.isDark) palette.capsuleBg else palette.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 12.dp, top = 18.dp, end = 12.dp, bottom = 14.5.dp)
    ) {
        // 官方实测（同机截图）：文档图标 21.3x25.6dp（比列表图标大 6.7%），墨迹左缘 / 顶缘离卡片 17.3dp；
        // 标题 14sp 加粗（Medium，旧版 16sp 常规），标题墨迹中心离卡顶 66.7dp。
        Box(
            modifier = Modifier
                .padding(start = 3.dp)
                .graphicsLayer { scaleX = 1.067f; scaleY = 1.067f }
        ) {
            DocCover(doc)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = if (doc.title.isBlank()) "无标题" else doc.title,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 宫格视图卡片（对照官方宫格，同机截图逐像素量）：
 * 白卡 157x138dp、圆角 8dp、无描边；图标（文件夹 / 文档）按列表图标放大 2 倍后居中，
 * 离卡顶 26dp；标题 16sp 居中、日期“编辑于 …” 12sp 居中（超长省略）；右上角横排 ···。
 * 旧版不区分文件夹，一律画文档图标，所以文件夹封面 / 图案在宫格里不显示——现在直接复用 [DocCover]。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun DocGridCard(
    doc: Doc,
    highlighted: Boolean = false,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val palette = LocalPalette.current
    val dateColor = if (palette.isDark) palette.hint else Color(0xFFB2B2B2)
    val dotsColor = if (palette.isDark) palette.hint else Color(0xFF787A7C)
    // 文档的矩形封面（照片 / 渐变 / 纯色，32x38dp）放大 1.4 倍；文件夹和默认文档图标放大 2 倍。
    val rectCover = !doc.isFolder && (doc.coverImage != null || doc.coverPreset != 0 || doc.coverColor != 0)
    val iconScale = if (rectCover) 1.4f else 2f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .then(
                if (highlighted) Modifier.zIndex(1f).shadow(8.dp, RoundedCornerShape(8.dp))
                else Modifier
            )
            .clip(RoundedCornerShape(8.dp))
            .background(if (palette.isDark) palette.capsuleBg else palette.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        // 图标：文件夹字形从画布顶 1 个单位起画，所以画布顶比文档高 2dp 对齐（墨迹都在离卡顶 26dp）。
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (doc.isFolder) 24.dp else 26.dp)
                .size(52.dp, 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale }) {
                DocCover(doc)
            }
        }
        // 标题：16sp，两侧留 13.5dp，居中，超长省略。
        Text(
            text = if (doc.title.isBlank()) "无标题" else doc.title,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            color = palette.text,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 13.5.dp, end = 13.5.dp, top = 82.6.dp)
        )
        // 日期：12sp，两侧留 11.5dp，居中，超长省略（官方形如“编辑于 2026/12/08 16:...”）。
        Text(
            text = "编辑于 " + formatEditTime(doc.updatedAt),
            fontSize = 12.sp,
            lineHeight = 15.sp,
            color = dateColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 11.5.dp, end = 11.5.dp, top = 107.15.dp)
        )
        if (selecting) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) XiaobuColors.Primary else Color.White)
                    .border(
                        1.5.dp,
                        if (selected) XiaobuColors.Primary else palette.hint,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    CheckGlyph(tint = Color.White, glyphSize = 14.dp)
                }
            }
        } else {
            // 右上角横排三点：墨迹 14dp 宽、点径约 2.3dp、点距 5.8dp，中心离右缘 18dp、离顶 17.5dp。
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(36.dp, 35.dp)
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(14.dp, 3.dp)) {
                    val r = 1.17.dp.toPx()
                    val cy = size.height / 2
                    drawCircle(dotsColor, r, Offset(r, cy))
                    drawCircle(dotsColor, r, Offset(size.width / 2, cy))
                    drawCircle(dotsColor, r, Offset(size.width - r, cy))
                }
            }
        }
    }
}

/** 多选模式底部操作栏：已选择 N 项 + 移动 / 删除 / 更换封面。 */
@Composable
private fun MultiSelectBar(
    count: Int,
    showCoverAction: Boolean,
    onClose: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    onChangeCover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MenuSheetStyle.Shape)
            .background(if (palette.isDark) palette.bg else MenuSheetStyle.LightBg)
            // 多选操作栏同样不让点击穿透到后面的文档行。
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { }
            .padding(bottom = 25.6.dp)
    ) {
        MenuSheetHeader(title = "已选择 $count 项", onDismiss = onClose)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MenuActionCard(MenuIcons.Move, "移动", onMove, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Trash, "删除", onDelete, Modifier.weight(1f), lightTint = XiaobuColors.Danger)
            if (showCoverAction) {
                MenuActionCard(
                    MenuIcons.Cover, "更换封面", onChangeCover, Modifier.weight(1f),
                    lightTint = MenuSheetStyle.LightCoverIcon
                )
            }
        }
    }
}

@Composable
private fun MultiSelectAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    danger: Boolean = false
) {
    val palette = LocalPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (danger) XiaobuColors.Danger else palette.icon,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (danger) XiaobuColors.Danger else palette.text
        )
    }
}

/** 首页列表快照：进程内缓存，仅用来给 [rememberFlowState] 当初始值（避免首帧空白/空状态闪烁）。 */
private object HomeCache {
    var docs: Map<String?, List<Doc>> = emptyMap()
    var shortcuts: List<Doc>? = null
    var recent: List<Doc>? = null
}

/**
 * 订阅 Flow，初始值为 [cached]（null 表示还没加载）。key 变化时重置为新 key 的缓存值，
 * 每次发射后回调 [onEmit] 更新快照。
 */
@Composable
internal fun <T> rememberFlowState(key: Any?, cached: T?, flow: Flow<T>, onEmit: (T) -> Unit): State<T?> {
    val state = remember(key) { mutableStateOf(cached) }
    LaunchedEffect(key) {
        flow.collect {
            state.value = it
            onEmit(it)
        }
    }
    return state
}

/** 顶栏标签：20sp，选中加粗 + 18×2dp 短横线。 */
@Composable
private fun HeaderTab(text: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else Color(0xFF1C1C1E)
    val gray = if (palette.isDark) palette.hint else Color(0xFF757479)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height(46.dp)
                // 官方点“全部 / 捷径”没有按下底色，所以关掉默认涟漪。
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(bottom = 5.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(Modifier.height(26.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = text,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    letterSpacing = 0.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) ink else gray
                )
            }
        }
        Box(
            Modifier
                .width(18.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(if (selected) ink else Color.Transparent)
        )
    }
}

/** 顶栏搜索放大镜（20dp，线宽 1.7dp）。 */
@Composable
private fun SearchLineGlyph(tint: Color) {
    Canvas(Modifier.size(20.dp)) {
        val d = 1.dp.toPx()
        val s = 1.7f * d
        drawCircle(tint, radius = 8f * d, center = Offset(8.9f * d, 8.9f * d), style = Stroke(width = s))
        drawLine(tint, Offset(14.6f * d, 14.6f * d), Offset(19f * d, 19f * d), s, StrokeCap.Round)
    }
}

/** 底部悬浮胶囊导航：首页 / 黑色横向椭圆 + / 我的（对照 G0/G7）。 */
@Composable
private fun BottomCapsuleNav(
    bottomTab: Int,
    onHomeClick: () -> Unit,
    onMineClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    val capsule = if (palette.isDark) palette.capsuleBg else Color.White
    val ink = if (palette.isDark) palette.icon else Color(0xFF1C1C1E)
    // 304×56dp 白色胶囊，距底 16dp（对照官方图二 180333）。
    Box(
        modifier = modifier
            .padding(bottom = 16.dp)
            .size(width = 304.dp, height = 56.dp)
            .softCapsuleShadow(!palette.isDark, 28.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(capsule)
            // 官方：点胶囊范围内的空白处不会穿透到后面的文档（旧版只有三个按钮吃点击，其余区域穿透）。
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { }
    ) {
        IconButton(
            onClick = onHomeClick,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 34.dp).size(48.dp)
        ) {
            if (bottomTab == 0) {
                HouseFilledGlyph(tint = ink, doorColor = capsule)
            } else {
                HouseOutlineGlyph(tint = ink)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 72.dp, height = 40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (palette.isDark) Color.Black else ink)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "新建",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        IconButton(
            onClick = onMineClick,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 34.dp).size(48.dp)
        ) {
            if (bottomTab == 1) {
                SmileyFilledGlyph(featureColor = capsule, glyphSize = 26.5.dp)
            } else {
                SmileyOutlineGlyph(tint = ink, glyphSize = 26.5.dp)
            }
        }
    }
}

/** 新建 BottomSheet 内容。 */
@Composable
private fun NewDocSheet(
    onDismiss: () -> Unit,
    onOutline: () -> Unit,
    onMindMap: () -> Unit,
    onFolder: () -> Unit,
    onPaste: () -> Unit,
    onTemplates: () -> Unit,
    onUnsupported: (String) -> Unit
) {
    val palette = LocalPalette.current
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "新建",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            // 关闭钮按官方：36dp 浅灰圆 + 20dp 深色细线 ✕。原 IconButton 会被强制撑到 48dp 触摸区，
            // 圆过大、✕ 显得小；改用 Box 固定 36dp（同文档菜单）。
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.capsuleBg)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                CloseGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
        }
        // 两行图标按官方等宽四列排布：每项 weight(1f)，图标在各自等宽列内居中，
        // 两行图标中心对齐、间距相等。原 SpaceEvenly 按标签宽度分项（导入 2 字窄、语音转大纲 5 字宽），
        // 第一行中心距 273/253/212px 不等、两行错位 29-78px；官方行内距约 252px、两行错位仅约 15px。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // 第一行：官方是实心彩色图标（对照图 191855），不是描边；颜色为官方实测值。
            NewSheetItem(label = "大纲笔记", tint = Color(0xFF5050D0), onClick = onOutline, modifier = Modifier.weight(1f), iconContent = { DocFilledGlyph(tint = Color(0xFF5050D0)) })
            NewSheetItem(label = "思维导图", tint = Color(0xFF40B030), onClick = onMindMap, modifier = Modifier.weight(1f), iconContent = { MindMapFilledGlyph(tint = Color(0xFF40B030)) })
            NewSheetItem(label = "文件夹", tint = Color(0xFF787890), onClick = onFolder, modifier = Modifier.weight(1f), iconContent = { FolderFilledGlyph(tint = Color(0xFF787890)) })
            NewSheetItem(label = "导入", tint = Color(0xFF787890), onClick = { onUnsupported("导入") }, modifier = Modifier.weight(1f), iconContent = { ImportFilledGlyph(tint = Color(0xFF787890)) })
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // 第二行：粘贴是素面剪贴板（官方无行内线）、语音转大纲是音频波形（官方不是麦克风）。
            NewSheetItem(label = "粘贴文字", tint = palette.icon, onClick = onPaste, modifier = Modifier.weight(1f), iconContent = { ClipboardOutlineGlyph(tint = palette.icon) })
            NewSheetItem(icon = Icons.Outlined.PhotoCamera, label = "拍照扫描", tint = palette.icon, onClick = { onUnsupported("拍照扫描") }, modifier = Modifier.weight(1f))
            NewSheetItem(icon = Icons.Outlined.PictureAsPdf, label = "文档提取", tint = palette.icon, onClick = { onUnsupported("文档提取") }, modifier = Modifier.weight(1f))
            NewSheetItem(label = "语音转大纲", tint = palette.icon, onClick = { onUnsupported("语音转大纲") }, modifier = Modifier.weight(1f), iconContent = { AudioWaveGlyph(tint = palette.icon) })
        }
        Spacer(Modifier.height(16.dp))
        Divider(color = palette.divider, modifier = Modifier.padding(horizontal = 16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTemplates() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "从模板创建",
                fontSize = 15.sp,
                color = palette.text
            )
            Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null, tint = palette.hint)
        }
    }
}

/** 新建 / 文档菜单的图标入口；card=true 时为白色圆角卡（对照 G3/G5）。 */
@Composable
private fun NewSheetItem(
    icon: ImageVector? = null,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    card: Boolean = false,
    modifier: Modifier = Modifier,
    iconContent: (@Composable () -> Unit)? = null
) {
    val palette = LocalPalette.current
    val base = if (card) {
        Modifier
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
    } else {
        Modifier
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .then(base)
            .clickable { onClick() }
            .padding(horizontal = if (card) 4.dp else 8.dp, vertical = if (card) 16.dp else 4.dp)
    ) {
        if (iconContent != null) {
            iconContent()
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(text = label, fontSize = 13.sp, color = palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** 文档 … 菜单：重命名 / 移动 / 复制 / 分享与协作 + 快速访问 / 加密 / 多选 / 添加到桌面 / 删除。 */
@Composable
private fun DocMenuSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onDuplicate: () -> Unit,
    onShare: () -> Unit,
    onToggleShortcut: () -> Unit,
    onEncrypt: () -> Unit,
    onMultiSelect: () -> Unit,
    onAddToDesktop: () -> Unit,
    onDelete: () -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        MenuSheetHeader(title = doc.title.ifBlank { "无标题" }, onDismiss = onDismiss)
        MenuActionRow {
            MenuActionCard(MenuIcons.Rename, "重命名", onRename, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Move, "移动", onMove, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Copy, "复制", onDuplicate, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Share, "分享与协作", onShare, Modifier.weight(1f))
        }
        MenuListGroup {
            MenuGroupRow("快速访问", if (doc.isShortcut) MenuIcons.FlashOff else MenuIcons.Flash, onToggleShortcut)
            MenuGroupRow("加密", MenuIcons.Lock, onEncrypt)
            MenuGroupRow("多选", MenuIcons.MultiSelect, onMultiSelect)
            MenuGroupRow("添加到桌面", MenuIcons.AddToHome, onAddToDesktop)
            MenuGroupRow("删除", MenuIcons.Trash, onDelete, danger = true, divider = false)
        }
    }
}

/** 文件夹 … 菜单：重命名 / 移动 / 更换封面 + 快速访问 / 加密 / 多选 / 删除（没有复制、分享、添加到桌面）。 */
@Composable
private fun FolderMenuSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onChangeCover: () -> Unit,
    onToggleShortcut: () -> Unit,
    onEncrypt: () -> Unit,
    onMultiSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        MenuSheetHeader(title = doc.title.ifBlank { "无标题" }, onDismiss = onDismiss)
        MenuActionRow {
            MenuActionCard(MenuIcons.Rename, "重命名", onRename, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Move, "移动", onMove, Modifier.weight(1f))
            MenuActionCard(MenuIcons.Cover, "更换封面", onChangeCover, Modifier.weight(1f), lightTint = MenuSheetStyle.LightCoverIcon)
        }
        MenuListGroup {
            MenuGroupRow("快速访问", if (doc.isShortcut) MenuIcons.FlashOff else MenuIcons.Flash, onToggleShortcut)
            MenuGroupRow("加密", MenuIcons.Lock, onEncrypt)
            MenuGroupRow("多选", MenuIcons.MultiSelect, onMultiSelect)
            MenuGroupRow("删除", MenuIcons.Trash, onDelete, danger = true, divider = false)
        }
    }
}

/** 更换封面（对照官方图二/图三 152347/152353）：
 * 底部弹层带拖动横杠、标题“更换封面”居中，内容可滚动，分组：
 * 纯色（8 格实测色）/ 流体渐变（8）/ 自然肌理 / 自然植被 / 抽象色彩 / 地质地貌（各 4）。
 * 每组 4 列圆角竖卡，选中项外圈灰环。纯色写 coverColor，照片写 coverImage。 */
@Composable
private fun CoverPickerSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onPickSolid: (Int) -> Unit,
    onPickImage: (String) -> Unit
) {
    val palette = LocalPalette.current
    Column(modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                text = "更换封面",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.capsuleBg)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                CloseGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // 纯色。
            CoverSectionTitle("纯色")
            CoverGrid(
                count = CoverPresets.solidColors.size,
                isSelected = { i -> doc.coverImage == null && doc.coverPreset == 0 && doc.coverColor == CoverPresets.solidColors[i] },
                onClick = { i -> onPickSolid(CoverPresets.solidColors[i]) }
            ) { i ->
                Box(Modifier.fillMaxSize().background(Color(CoverPresets.solidColors[i])))
            }
            // 真实照片分组。
            CoverImages.sections.forEach { section ->
                CoverSectionTitle(section.title)
                CoverGrid(
                    count = section.keys.size,
                    isSelected = { i -> doc.coverImage == section.keys[i] },
                    onClick = { i -> onPickImage(section.keys[i]) }
                ) { i ->
                    val bmp = CoverImages.rememberBitmap(section.keys[i])
                    if (bmp != null) {
                        androidx.compose.foundation.Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize().background(palette.capsuleBg))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { onPickSolid(0) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("恢复默认封面", color = palette.hint, fontSize = 15.sp)
            }
        }
    }
}

/** 封面分组标题。 */
@Composable
private fun CoverSectionTitle(title: String) {
    val palette = LocalPalette.current
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = palette.text,
        modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
    )
}

/** 封面 4 列网格：每格竖卡（宽:高约 0.83），选中项外圈灰环 + 4dp 白隙。 */
@Composable
private fun CoverGrid(
    count: Int,
    isSelected: (Int) -> Boolean,
    onClick: (Int) -> Unit,
    content: @Composable (Int) -> Unit
) {
    val rows = (0 until count).chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { i ->
                    val selected = isSelected(i)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.83f)
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(2.dp, Color(0xFF9E9E9E), RoundedCornerShape(12.dp))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (selected) 4.dp else 0.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onClick(i) }
                        ) {
                            content(i)
                        }
                    }
                }
                // 补齐不满 4 个的最后一行，保持列宽一致。
                repeat(4 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** 快速访问卡片长按菜单（对照官方图 191557）：浅灰底 sheet，标题 + ✕，一张白卡（带斜线闪电 + “快速访问”），点后取消快速访问。 */
@Composable
private fun QuickAccessSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onRemove: () -> Unit
) {
    val palette = LocalPalette.current
    Column(modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (doc.title.isBlank()) "无标题" else doc.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            // 关闭钮与文档菜单一致：36dp 浅灰圆 + 20dp 深色细线 ✕。
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.capsuleBg)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                CloseGlyph(tint = palette.icon, glyphSize = 20.dp)
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.surface)
                .clickable { onRemove() }
                .padding(vertical = 14.dp)
        ) {
            FlashOffOutlineGlyph(tint = palette.icon, size = 26.dp)
            Spacer(Modifier.height(10.dp))
            Text(text = "快速访问", fontSize = 15.sp, color = palette.text)
        }
    }
}

/** 分享与协作 BottomSheet（本地版）：导出 Markdown / PDF / 长图后用系统分享发送。 */
@Composable
private fun ShareDocSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onExport: (Int) -> Unit
) {
    val palette = LocalPalette.current
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "分享与协作",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                CloseGlyph(tint = palette.hint, glyphSize = 24.dp)
            }
        }
        Text(
            text = "本地版没有云端分享链接，导出文件后可用微信、QQ 等应用发送给好友。",
            fontSize = 13.sp,
            color = palette.hint,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(8.dp))
        MenuListRow(
            label = "导出为 Markdown",
            onClick = { onExport(0) }
        )
        MenuListRow(
            label = "导出为 PDF",
            onClick = { onExport(1) }
        )
        MenuListRow(
            label = "导出为长图",
            onClick = { onExport(2) }
        )
    }
}

/** 菜单列表行：只有文字 + 右侧图标，左侧无图标（对照 G3）。 */
@Composable
private fun MenuListRow(
    label: String,
    danger: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { m -> if (onClick != null) m.clickable { onClick() } else m }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = if (danger) XiaobuColors.Danger else palette.text,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

/** 实心圆角五边形房子（自绘，选中态首页图标）：五个角倒圆约 2dp，下部 3/4 处一条胶囊底色横线当门。 */
@Composable
private fun HouseFilledGlyph(tint: Color, doorColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        val pts = listOf(
            Offset(w * 0.5f, h * 0.09f),
            Offset(w * 0.88f, h * 0.41f),
            Offset(w * 0.88f, h * 0.90f),
            Offset(w * 0.12f, h * 0.90f),
            Offset(w * 0.12f, h * 0.41f)
        )
        val r = 3.dp.toPx()
        val path = Path()
        for (i in pts.indices) {
            val prev = pts[(i + pts.size - 1) % pts.size]
            val curr = pts[i]
            val next = pts[(i + 1) % pts.size]
            val d1 = (curr - prev).getDistance()
            val d2 = (next - curr).getDistance()
            val p1 = curr + (prev - curr) * (minOf(r, d1 / 2f) / d1)
            val p2 = curr + (next - curr) * (minOf(r, d2 / 2f) / d2)
            if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
            path.quadraticBezierTo(curr.x, curr.y, p2.x, p2.y)
        }
        path.close()
        drawPath(path, tint)
        drawLine(
            doorColor,
            Offset(w * 0.36f, h * 0.75f),
            Offset(w * 0.64f, h * 0.75f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/** 闪电折线轮廓路径（Material FlashOn 外形）：供镂空闪电与带斜线闪电共用。 */
private fun flashBoltPath(w: Float, h: Float): Path {
    return Path().apply {
        moveTo(w * 0.18f, h * 0.06f)
        lineTo(w * 0.18f, h * 0.50f)
        lineTo(w * 0.36f, h * 0.50f)
        lineTo(w * 0.36f, h * 0.94f)
        lineTo(w * 0.82f, h * 0.38f)
        lineTo(w * 0.58f, h * 0.38f)
        lineTo(w * 0.82f, h * 0.06f)
        close()
    }
}

/**
 * 镂空闪电（自绘描边）：对照官方“快速访问”闪电逐像素描的轮廓——斜体、圆角，
 * 顶边向右倾、右侧有一个小缺口、尾部收成圆尖；旧版是方正的直立闪电（线更粗）。
 * [size] 是高度，宽度 = 0.74 x 高度（官方标题行图标 11.3x15.3dp、行右侧 8.7x11.3dp）。
 * 官方标题行线宽约 1dp、行右侧约 0.8dp，所以线宽由调用处传入。
 * 公开给 HomeComponents 的 DocRow 复用（快速访问标记）。
 */
@Composable
fun FlashOutlineGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    strokeWidth: Dp = 1.dp
) {
    Canvas(modifier.size(width = size * 0.74f, height = size)) {
        val w = this.size.width
        val h = this.size.height
        fun p(u: Float, v: Float) = Offset(u * w, v * h)
        val bolt = Path().apply {
            val a = p(0.265f, 0.043f)
            moveTo(a.x, a.y)
            listOf(
                p(0.853f, 0.054f), // 右上角
                p(0.750f, 0.359f), // 右侧缺口内角
                p(0.926f, 0.522f), // 缺口右尖
                p(0.368f, 0.957f), // 底部尖
                p(0.265f, 0.891f), // 尾部左下
                p(0.324f, 0.620f), // 尾部左上内角
                p(0.044f, 0.413f)  // 左尖
            ).forEach { lineTo(it.x, it.y) }
            close()
        }
        drawPath(
            bolt, tint,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** 带斜线的镂空闪电（1.5dp 细线自绘）：已加入快速访问时用，同一闪电轮廓 + 一条左上到右下的斜线。 */
@Composable
private fun FlashOffOutlineGlyph(tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.5.dp.toPx()
        drawPath(
            flashBoltPath(w, h), tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            tint,
            Offset(w * 0.18f, h * 0.10f),
            Offset(w * 0.82f, h * 0.90f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/** 空盒子插画（对照官方“没有文档”空状态）：等距视角的开盖纸盒，52x42dp，body 近似立方体；顶面开口 + 左右前面 + 4 个翻盖，带渐变 shading。深色模式整体压暗 0.6，避免白盒子在深色卡片上过亮。 */
@Composable
private fun EmptyBoxGlyph(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Canvas(
        modifier
            .size(52.dp, 42.dp)
            .alpha(if (palette.isDark) 0.6f else 1f)
    ) {
        val w = size.width
        val h = size.height
        fun pt(fx: Float, fy: Float) = Offset(w * fx, h * fy)
        fun pp(fx: Float, fy: Float): Pair<Float, Float> = (w * fx) to (h * fy)
        fun poly(vararg pts: Pair<Float, Float>) = Path().apply {
            moveTo(pts[0].first, pts[0].second)
            for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second)
            close()
        }
        // 后翻盖（最远，先画）
        drawPath(
            poly(pp(0.08f, 0.42f), pp(0.50f, 0.22f), pp(0.40f, 0.0f), pp(0.0f, 0.20f)),
            Color(0xFFEDEDF0)
        )
        drawPath(
            poly(pp(0.50f, 0.22f), pp(0.92f, 0.42f), pp(1.0f, 0.20f), pp(0.60f, 0.0f)),
            Color(0xFFEDEDF0)
        )
        // 顶面开口（盒内，偏暗显深度）
        drawPath(
            poly(pp(0.50f, 0.22f), pp(0.92f, 0.42f), pp(0.50f, 0.62f), pp(0.08f, 0.42f)),
            Brush.linearGradient(
                listOf(Color(0xFFBCBCC2), Color(0xFF9E9EA6)),
                start = pt(0.50f, 0.22f), end = pt(0.50f, 0.62f)
            )
        )
        // 左前面
        drawPath(
            poly(pp(0.08f, 0.42f), pp(0.50f, 0.62f), pp(0.50f, 1.0f), pp(0.08f, 0.80f)),
            Brush.linearGradient(
                listOf(Color(0xFFF4F4F6), Color(0xFFD9D9DE)),
                start = pt(0.30f, 0.42f), end = pt(0.30f, 1.0f)
            )
        )
        // 右前面（稍暗）
        drawPath(
            poly(pp(0.92f, 0.42f), pp(0.50f, 0.62f), pp(0.50f, 1.0f), pp(0.92f, 0.80f)),
            Brush.linearGradient(
                listOf(Color(0xFFECECF0), Color(0xFFC9C9CF)),
                start = pt(0.70f, 0.42f), end = pt(0.70f, 1.0f)
            )
        )
        // 前翻盖（最近）
        drawPath(
            poly(pp(0.08f, 0.42f), pp(0.50f, 0.62f), pp(0.38f, 0.80f), pp(0.0f, 0.60f)),
            Color(0xFFF6F6F8)
        )
        drawPath(
            poly(pp(0.50f, 0.62f), pp(0.92f, 0.42f), pp(1.0f, 0.60f), pp(0.62f, 0.80f)),
            Color(0xFFF6F6F8)
        )
    }
}

/**
 * 空文件夹空状态（对照官方 202110，屏宽 1080px、密度 3.0）：
 * 开盖纸盒插画 91×70.7dp，离列表顶 308dp；插画底到“没有文档”文字中心 30dp；文字 14sp、字距 -0.65sp、灰色。
 */
@Composable
private fun FolderEmptyState(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 308.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmptyBoxGlyph(Modifier.size(91.dp, 70.7.dp))
        Spacer(Modifier.height(20.dp))
        Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "没有文档",
                fontSize = 14.sp,
                letterSpacing = (-0.65).sp,
                color = palette.hint
            )
        }
    }
}

// ---------- 首页顶栏 ··· 菜单浮动卡（对照 G0/G2） ----------

/** 首页顶栏 ··· 菜单：右侧浮动白卡；“全部”页含多选与排序，“捷径”页只有同步与视图。 */
@Composable
private fun TopMenuPopup(
    topTab: Int,
    viewMode: Int,
    sortMode: Int,
    onDismiss: () -> Unit,
    onSync: () -> Unit,
    onMultiSelect: () -> Unit,
    onSort: (Int) -> Unit,
    onCustomSort: () -> Unit,
    onView: (Int) -> Unit
) {
    val palette = LocalPalette.current
    val density = LocalDensity.current
    val topOffset = with(density) {
        WindowInsets.statusBars.getTop(density) + 64.dp.roundToPx()
    }
    val offsetX = with(density) { 12.dp.roundToPx() }
    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(-offsetX, topOffset),
        onDismissRequest = onDismiss
    ) {
        Column(
            Modifier
                .width(240.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .background(palette.surface, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("操作", color = palette.hint, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            TopMenuRow(label = "立即同步", icon = Icons.Outlined.Sync, onClick = onSync)
            if (topTab == 0) {
                TopMenuRow(label = "多选", icon = Icons.Outlined.CheckCircleOutline, onClick = onMultiSelect)
            }
            if (topTab == 0) {
                Spacer(Modifier.height(12.dp))
                Text("排序方式", color = palette.hint, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortPill(label = "按编辑时间", selected = sortMode == 0, modifier = Modifier.weight(1f), onClick = { onSort(0) })
                    SortPill(label = "按创建时间", selected = sortMode == 2, modifier = Modifier.weight(1f), onClick = { onSort(2) })
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortPill(label = "按标题", selected = sortMode == 1, modifier = Modifier.weight(1f), onClick = { onSort(1) })
                    SortPill(label = "自定义排序", selected = sortMode == 3, modifier = Modifier.weight(1f), onClick = onCustomSort)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("视图", color = palette.hint, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortPill(label = "列表", selected = viewMode == 0, icon = Icons.Outlined.ViewList, modifier = Modifier.weight(1f), onClick = { onView(0) })
                SortPill(label = "网格", selected = viewMode == 1, icon = Icons.Outlined.GridView, modifier = Modifier.weight(1f), onClick = { onView(1) })
            }
        }
    }
}

/** 浮动卡内的操作行：文字 + 右侧图标。 */
@Composable
private fun TopMenuRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = palette.text, modifier = Modifier.weight(1f))
        Icon(icon, contentDescription = null, tint = palette.icon, modifier = Modifier.size(18.dp))
    }
}

/** 药丸按钮：选中态为紫边框 + 浅紫底 + 紫字，其余为浅灰底黑字。 */
@Composable
private fun SortPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Row(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) XiaobuColors.Primary.copy(alpha = 0.08f) else palette.capsuleBg)
            .border(
                1.dp,
                if (selected) XiaobuColors.Primary else Color.Transparent,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) XiaobuColors.Primary else palette.icon, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            label, fontSize = 13.sp,
            color = if (selected) XiaobuColors.Primary else palette.text,
            maxLines = 1
        )
    }
}
