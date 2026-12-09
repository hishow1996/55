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
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.xiaobu.app.ui.PencilOutlineGlyph
import com.xiaobu.app.ui.FolderMoveGlyph
import com.xiaobu.app.ui.CopyOutlineGlyph
import com.xiaobu.app.ui.ShareOutlineGlyph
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
import com.xiaobu.app.ui.CoverTagGlyph
import com.xiaobu.app.ui.SwapHorizGlyph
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
    var showCoverSheet by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Doc?>(null) }
    var encryptTarget by remember { mutableStateOf<Doc?>(null) }
    var decryptTarget by remember { mutableStateOf<Doc?>(null) }
    var unlockDoc by remember { mutableStateOf<Doc?>(null) }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(0) } // 0=列表 1=宫格
    var sortMode by remember { mutableStateOf(0) } // 0=按编辑时间 1=按标题 2=按创建时间
    var showTopMenu by remember { mutableStateOf(false) }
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
            else -> docs
        }
    }

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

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

    // 首页底色与状态栏/导航栏同为 #F9F9F9（对照官方图实测），离开首页换回白色。
    val pageBg = if (!palette.isDark && bottomTab == 0) Color(0xFFF9F9F9) else palette.bg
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBg)
                        .height(48.dp)
                        .padding(start = 18.dp, end = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    HeaderTab("全部", selected = topTab == 0) { topTab = 0 }
                    Spacer(Modifier.width(18.dp))
                    HeaderTab("捷径", selected = topTab == 1) { topTab = 1 }
                    Spacer(Modifier.weight(1f))
                    if (selecting) {
                        TextButton(onClick = { exitSelecting() }, modifier = Modifier.padding(top = 5.dp)) {
                            Text(text = "完成", color = XiaobuColors.Primary, fontSize = 18.sp)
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
                                    onSort = { mode -> sortMode = mode; showTopMenu = false },
                                    onCustomSort = { showTopMenu = false; toast("自定义排序即将上线") },
                                    onView = { mode -> viewMode = mode; showTopMenu = false }
                                )
                            }
                        }
                    }
                }

                if (!homeReady) {
                    // 数据还没读出来：留空白（顶栏与底部胶囊照常显示），不闪空状态。
                    Spacer(Modifier.weight(1f))
                } else if (topTab == 0) {
                    // ---- 文件夹面包屑 ----
                    if (folderStack.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "全部",
                                fontSize = 13.sp,
                                color = XiaobuColors.Primary,
                                modifier = Modifier.clickable { folderStack = emptyList() }
                            )
                            folderStack.forEachIndexed { index, folder ->
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.hint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = folder.title.ifBlank { "无标题" },
                                    fontSize = 13.sp,
                                    color = if (index == folderStack.lastIndex) palette.text else XiaobuColors.Primary,
                                    modifier = Modifier.clickable {
                                        folderStack = folderStack.take(index + 1)
                                    }
                                )
                            }
                        }
                    }
                    // ---- 文档列表（列表 / 宫格两种视图） ----
                    if (viewMode == 0) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 110.dp)
                        ) {
                            if (displayDocs.isEmpty()) {
                                item {
                                    EmptyState(
                                        text = "暂无文档，点击 + 新建",
                                        icon = Icons.Outlined.Description
                                    )
                                }
                            }
                            items(displayDocs, key = { it.id }) { doc ->
                                DocRow(
                                    doc = doc,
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
                                    onLongClick = {
                                        // 官方：长按文件/文档打开 … 菜单（文件夹菜单或文档菜单），
                                        // 不直接进多选；多选从菜单里的“多选”进。
                                        if (!selecting) menuDoc = doc
                                    },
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
                    } else if (displayDocs.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            EmptyState(
                                text = "暂无文档，点击 + 新建",
                                icon = Icons.Outlined.Description
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            gridItems(displayDocs, key = { it.id }) { doc ->
                                DocGridCard(
                                    doc = doc,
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
                                    onLongClick = {
                                        // 官方：长按文件/文档打开 … 菜单（文件夹菜单或文档菜单），
                                        // 不直接进多选；多选从菜单里的“多选”进。
                                        if (!selecting) menuDoc = doc
                                    },
                                    onMoreClick = { menuDoc = doc }
                                )
                            }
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
                                    .padding(start = 18.dp, end = 18.dp, top = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FlashOutlineGlyph(
                                    tint = palette.hint,
                                    size = 15.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(text = "快速访问", fontSize = 14.sp, color = palette.hint)
                                // 官方右上角“全部 >”（有快捷文档时才显示，无文档时不显示，对照官方图 191927）。
                                if (shortcutDocs.isNotEmpty()) {
                                    Spacer(Modifier.weight(1f))
                                    Row(
                                        modifier = Modifier.clickable { showAllShortcuts = true },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "全部", fontSize = 14.sp, color = palette.hint)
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
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 6.dp),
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
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 15.dp),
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
            MultiSelectBar(
                count = selectedIds.size,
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

    // 新建 BottomSheet（对照官方图 191855：无拖动横杠）。
    if (showNewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
            dragHandle = null
        ) {
            NewDocSheet(
                onDismiss = { showNewSheet = false },
                onOutline = { showNewSheet = false; createNew("无标题", isFolder = false) },
                onMindMap = { showNewSheet = false; createNew("无标题", isFolder = false, isMindMap = true) },
                onFolder = { showNewSheet = false; showCreateFolder = true },
                onPaste = { showNewSheet = false; pasteTextAsDoc() },
                onTemplates = { showNewSheet = false; nav.openTemplates() },
                onUnsupported = { name -> toast("$name：后续版本支持") }
            )
        }
    }

    // 文档 … 菜单 BottomSheet（对照 G3：浅灰底 + 白卡）
    menuDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { menuDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.bg,
            // 官方菜单顶部没有拖动横杠；去掉后内容上移约 22dp，标题离顶约 28dp，与官方一致。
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
            .padding(start = 12.dp, top = 18.dp, end = 12.dp, bottom = 12.dp)
    ) {
        // 图标离卡片左缘 17dp（标题离左缘 12dp，图标再进 5dp），与官方一致。
        Box(modifier = Modifier.padding(start = 5.dp)) {
            DocCover(doc)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = if (doc.title.isBlank()) "无标题" else doc.title,
            fontSize = 16.sp,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** 宫格视图卡片：封面大图 + 标题 + 日期；长按进多选（对照 G0 宫格模式）。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DocGridCard(
    doc: Doc,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.surface)
                .border(1.dp, palette.divider, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (doc.coverColor != 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(doc.coverColor))
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = palette.hint,
                    modifier = Modifier.size(28.dp)
                )
            }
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
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (doc.title.isBlank()) "无标题" else doc.title,
                fontSize = 14.sp,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (!selecting) {
                IconButton(onClick = onMoreClick, modifier = Modifier.size(26.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "更多操作",
                        tint = palette.hint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Text(text = formatEditTime(doc.updatedAt), fontSize = 12.sp, color = palette.hint)
    }
}

/** 多选模式底部操作栏：已选择 N 项 + 移动 / 删除 / 更换封面。 */
@Composable
private fun MultiSelectBar(
    count: Int,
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
            .background(palette.bg)
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "已选择 $count 项",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(28.dp)
                    .background(palette.capsuleBg, CircleShape)
            ) {
                CloseGlyph(tint = palette.hint, glyphSize = 18.dp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MultiSelectAction(icon = Icons.Outlined.SwapHoriz, label = "移动", onClick = onMove)
            MultiSelectAction(icon = Icons.Outlined.Delete, label = "删除", onClick = onDelete, danger = true)
            MultiSelectAction(icon = Icons.Outlined.Image, label = "更换封面", onClick = onChangeCover)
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
private fun <T> rememberFlowState(key: Any?, cached: T?, flow: Flow<T>, onEmit: (T) -> Unit): State<T?> {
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
                .clickable(onClick = onClick)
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

/** 文档 … 菜单 BottomSheet（对照 G3）：重命名 / 移动 / 复制 / 分享与协作 + 快速访问 / 加密 / 多选 / 添加到桌面 / 删除。 */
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
            // 关闭钮按官方：36dp 浅灰圆 + 20dp 深色细线 ✕。原 IconButton 会被强制撑到 48dp 触摸区，
            // 圆过大、✕ 显得小；改用 Box 固定 36dp。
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NewSheetItem(label = "重命名", tint = palette.icon, onClick = onRename, card = true, modifier = Modifier.weight(1f), iconContent = { PencilOutlineGlyph(tint = palette.icon) })
            NewSheetItem(label = "移动", tint = palette.icon, onClick = onMove, card = true, modifier = Modifier.weight(1f), iconContent = { FolderMoveGlyph(tint = palette.icon) })
            NewSheetItem(label = "复制", tint = palette.icon, onClick = onDuplicate, card = true, modifier = Modifier.weight(1f), iconContent = { CopyOutlineGlyph(tint = palette.icon) })
            NewSheetItem(label = "分享与协作", tint = palette.icon, onClick = onShare, card = true, modifier = Modifier.weight(1f), iconContent = { ShareOutlineGlyph(tint = palette.icon) })
        }
        Spacer(Modifier.height(12.dp))
        // 列表在一个白色圆角容器内、行间细分隔线；各行左侧无图标（对照 G3）。
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
        ) {
            MenuListRow(
                label = "快速访问",
                trailing = {
                    if (doc.isShortcut) {
                        FlashOffOutlineGlyph(tint = palette.icon)
                    } else {
                        FlashOutlineGlyph(tint = palette.icon)
                    }
                },
                onClick = onToggleShortcut
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "加密",
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.hint,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onEncrypt
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "多选",
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircleOutline,
                        contentDescription = null,
                        tint = palette.icon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onMultiSelect
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "添加到桌面",
                trailing = {
                    AddToHomeGlyph(tint = palette.icon)
                },
                onClick = onAddToDesktop
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "删除",
                danger = true,
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = XiaobuColors.Danger,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onDelete
            )
        }
    }
}

/** 文件夹 … 菜单（对照官方图二 144852）：与单纯文档不一样——
 * 只有三张卡（重命名 / 移动 / 更换封面，没有复制与分享与协作），
 * 列表只有快速访问 / 加密 / 多选 / 删除（没有添加到桌面）。
 * 移动图标是左右双向箭头（SwapHorizGlyph），不是文档的文件夹+箭头。 */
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NewSheetItem(label = "重命名", tint = palette.icon, onClick = onRename, card = true, modifier = Modifier.weight(1f), iconContent = { PencilOutlineGlyph(tint = palette.icon) })
            NewSheetItem(label = "移动", tint = palette.icon, onClick = onMove, card = true, modifier = Modifier.weight(1f), iconContent = { SwapHorizGlyph(tint = palette.icon) })
            NewSheetItem(label = "更换封面", tint = palette.icon, onClick = onChangeCover, card = true, modifier = Modifier.weight(1f), iconContent = { CoverTagGlyph(tint = palette.icon) })
        }
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
        ) {
            MenuListRow(
                label = "快速访问",
                trailing = {
                    if (doc.isShortcut) {
                        FlashOffOutlineGlyph(tint = palette.icon)
                    } else {
                        FlashOutlineGlyph(tint = palette.icon)
                    }
                },
                onClick = onToggleShortcut
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "加密",
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.hint,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onEncrypt
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "多选",
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircleOutline,
                        contentDescription = null,
                        tint = palette.icon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onMultiSelect
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 16.dp))
            MenuListRow(
                label = "删除",
                danger = true,
                trailing = {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = XiaobuColors.Danger,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = onDelete
            )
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

/** “我的”页 tab（对照 G6/G7）：🔔 / 头像昵称 ID / 统计 / 今日状态卡片 / 入口列表。 */
@Composable
private fun MineTab(nav: NavActions, onOpenShortcuts: () -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    val docCount by repo.docs.docCount().collectAsState(initial = 0)
    val totalWords by repo.docs.totalWords().collectAsState(initial = 0)
    val installDate by repo.prefs.installDate.collectAsState()
    val daysUsed = remember(installDate) { daysSinceInstall(installDate) }
    val wordsText = if (totalWords >= 10000) {
        String.format(Locale.getDefault(), "%.1f万", totalWords / 10000.0)
    } else {
        totalWords.toString()
    }
    // 本地 ID：由安装日期派生，8 位数字（不照搬官方账号 ID）
    val localId = remember(installDate) {
        if (installDate.isBlank()) "——"
        else kotlin.math.abs(installDate.hashCode()).toString().padStart(8, '0').take(8)
    }
    // 今日状态词 + 近 49 天打卡圆点（7×7，对照 G7/083056）
    var todayStatusText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        todayStatusText = repo.getTodayStatus()?.status?.takeIf { it.isNotEmpty() }
    }
    val month0 = remember { monthPrefix(0) }
    val month1 = remember { monthPrefix(-1) }
    val s0 by repo.statusesOfMonth(month0).collectAsState(initial = emptyList())
    val s1 by repo.statusesOfMonth(month1).collectAsState(initial = emptyList())
    val checkedDates = remember(s0, s1) { (s0 + s1).map { it.date }.toSet() }
    val last49Days = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        (0 until 49).map {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_MONTH, -48 + it)
            fmt.format(cal.time)
        }
    }

    var showNotice by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showChangelog by remember { mutableStateOf(false) }

    // 顶部留出状态栏高度 + 额外留白：避免内容顶到屏幕边缘、统计数字被截半
    // （实机截图里统计数字只露一半，即顶部留白不足 / 中途滚动所致）。
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 右上角铃铛（带红点）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Box {
                IconButton(onClick = { showNotice = true }, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "通知",
                        tint = palette.icon,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(XiaobuColors.Danger2)
                )
            }
        }
        // 头像：紫底“布”字圆（本地无账号头像，用字标代替）
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(XiaobuColors.Primary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "布", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text(text = "小布用户", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.text)
        Spacer(Modifier.height(4.dp))
        Text(text = "ID: $localId", fontSize = 13.sp, color = palette.hint)
        Spacer(Modifier.height(16.dp))
        // 统计：使用天数 / 文档篇数 / 编辑字数，数字之间有竖细分隔线（对照 G6/G7）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(value = daysUsed.toString(), label = "使用天数")
            Box(Modifier.width(1.dp).height(28.dp).background(palette.divider))
            StatItem(value = docCount.toString(), label = "文档篇数")
            Box(Modifier.width(1.dp).height(28.dp).background(palette.divider))
            StatItem(value = wordsText, label = "编辑字数")
        }
        Spacer(Modifier.height(8.dp))
        // 今日状态卡片（对照 G7）：左侧状态词 + 右侧 7×7 打卡圆点（淡紫为已打卡）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight)
                .clickable { nav.openDayStatus() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "今日状态", fontSize = 13.sp, color = palette.hint)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = todayStatusText ?: "蓄势待发",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.text
                )
                Spacer(Modifier.height(4.dp))
                Text(text = "点击打卡今日状态", fontSize = 12.sp, color = palette.hint)
            }
            Column {
                last49Days.chunked(7).forEach { week ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(bottom = 3.dp)
                    ) {
                        week.forEach { day ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (day in checkedDates) Color(0xFFA5A3E8)
                                        else palette.divider
                                    )
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // 入口列表（G6/G7 顺序）：分在 3 个白色圆角卡内，行间细分隔线。
        MineEntryCard {
            MineEntryRow(
                icon = Icons.Outlined.EmojiEvents, label = "幕布精选", redDot = true,
                onClick = { nav.openTemplates() }
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 52.dp))
            MineEntryRow(
                iconContent = { StarOutlineGlyph(tint = palette.icon) }, label = "我的精选收藏",
                onClick = onOpenShortcuts
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 52.dp))
            MineEntryRow(
                iconContent = { BookOutlineGlyph(tint = palette.icon) }, label = "玩转幕布",
                onClick = { showHelp = true }
            )
        }
        Spacer(Modifier.height(12.dp))
        MineEntryCard {
            MineEntryRow(
                icon = Icons.Outlined.Cloud, label = "云空间", sub = "本地存储 · 仅本机",
                onClick = { nav.openBackup() }
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 52.dp))
            MineEntryRow(icon = Icons.Outlined.Delete, label = "回收站", onClick = { nav.openTrash() })
        }
        Spacer(Modifier.height(12.dp))
        MineEntryCard {
            MineEntryRow(icon = Icons.Outlined.Settings, label = "通用设置", onClick = { nav.openSettings() })
            Divider(color = palette.divider, modifier = Modifier.padding(start = 52.dp))
            MineEntryRow(
                icon = Icons.Outlined.HelpOutline, label = "帮助与反馈",
                onClick = { showHelp = true }
            )
            Divider(color = palette.divider, modifier = Modifier.padding(start = 52.dp))
            MineEntryRow(
                icon = Icons.Outlined.Article, label = "更新日志",
                onClick = { showChangelog = true }
            )
        }
    }

    if (showNotice) {
        ConfirmDialog(
            title = "通知",
            message = "欢迎使用小布本地版。\n\n暂无新通知。",
            confirmText = "知道了",
            onConfirm = { showNotice = false },
            onDismiss = { showNotice = false }
        )
    }
    if (showHelp) {
        SettingsTextDialog(
            title = "玩转幕布",
            text = "小布使用指南\n\n" +
                "· 点 + 新建大纲笔记、思维导图或文件夹\n" +
                "· 大纲里回车新建节点，点小圆点折叠 / 展开\n" +
                "· 点右上角图标可以在大纲和思维导图之间切换\n" +
                "· 节点可以设待办、日期提醒、表格、挖空、标签、链接\n" +
                "· 文档菜单里可以重命名、移动、复制、加密、分享\n" +
                "· 模板中心有内置模板，一键生成文档\n" +
                "· 全部数据只保存在本机，可在备份与恢复里导出备份文件",
            onDismiss = { showHelp = false }
        )
    }
    if (showChangelog) {
        SettingsTextDialog(
            title = "更新日志",
            text = "版本 1.0.0\n\n" +
                "· 大纲编辑：无限层级、折叠、拖拽、待办\n" +
                "· 思维导图：大纲一键转导图、缩放、折叠\n" +
                "· 导出：Markdown / PDF / 长图 / 导图图片\n" +
                "· 模板中心、回收站、今日状态打卡\n" +
                "· 应用锁与文档加密、自定义工具栏\n" +
                "· 全部数据仅保存在本机",
            onDismiss = { showChangelog = false }
        )
    }
}

/** 月份前缀 "yyyy-MM"，offset 为相对本月的偏移（0=本月，-1=上月）。 */
private fun monthPrefix(offset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, offset)
    return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)
}

@Composable
private fun StatItem(value: String, label: String) {
    val palette = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.text)
        Spacer(Modifier.height(3.dp))
        Text(text = label, fontSize = 12.sp, color = palette.hint)
    }
}

/** “我的”页入口白卡容器（对照 G7）。 */
@Composable
private fun MineEntryCard(content: @Composable () -> Unit) {
    val palette = LocalPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight)
    ) {
        content()
    }
}

@Composable
private fun MineEntryRow(
    icon: ImageVector? = null,
    iconContent: (@Composable () -> Unit)? = null,
    label: String,
    sub: String? = null,
    redDot: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconContent != null) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { iconContent() }
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = palette.icon, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 17.sp,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        if (redDot) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(XiaobuColors.Danger2)
            )
            Spacer(Modifier.width(8.dp))
        }
        if (sub != null) {
            Text(text = sub, fontSize = 12.sp, color = palette.hint)
            Spacer(Modifier.width(8.dp))
        }
        Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null, tint = palette.hint)
    }
}

/** 镂空五角星（1.5dp 细线自绘）：Material 的 Outlined.Star 在小尺寸下显实心，改自绘细线版。 */
@Composable
private fun StarOutlineGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.width * 0.425f
        val inner = size.width * 0.17f
        val path = Path()
        for (i in 0 until 5) {
            val outerAngle = (-90 + i * 72) * Math.PI / 180.0
            val innerAngle = (-54 + i * 72) * Math.PI / 180.0
            val ox = (cx + outer * cos(outerAngle)).toFloat()
            val oy = (cy + outer * sin(outerAngle)).toFloat()
            val ix = (cx + inner * cos(innerAngle)).toFloat()
            val iy = (cy + inner * sin(innerAngle)).toFloat()
            if (i == 0) path.moveTo(ox, oy) else path.lineTo(ox, oy)
            path.lineTo(ix, iy)
        }
        path.close()
        drawPath(
            path, tint,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** 极简细线翻开书（1.5dp 细线自绘）：Material 的 Outlined.MenuBook 在小尺寸下显实心，改自绘细线版。 */
@Composable
private fun BookOutlineGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val stroke = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        val outline = Path().apply {
            moveTo(w * 0.08f, h * 0.22f)
            cubicTo(w * 0.30f, h * 0.12f, w * 0.42f, h * 0.14f, w * 0.5f, h * 0.24f)
            cubicTo(w * 0.58f, h * 0.14f, w * 0.70f, h * 0.12f, w * 0.92f, h * 0.22f)
            lineTo(w * 0.92f, h * 0.78f)
            cubicTo(w * 0.70f, h * 0.68f, w * 0.58f, h * 0.70f, w * 0.5f, h * 0.80f)
            cubicTo(w * 0.42f, h * 0.70f, w * 0.30f, h * 0.68f, w * 0.08f, h * 0.78f)
            close()
        }
        drawPath(
            outline, tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.24f), Offset(w * 0.5f, h * 0.80f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.17f, h * 0.38f), Offset(w * 0.40f, h * 0.33f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.60f, h * 0.33f), Offset(w * 0.83f, h * 0.38f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.17f, h * 0.52f), Offset(w * 0.40f, h * 0.47f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.60f, h * 0.47f), Offset(w * 0.83f, h * 0.52f), strokeWidth = stroke, cap = StrokeCap.Round)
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

/** 镂空闪电（1.5dp 细线自绘）：Material 的 Outlined.FlashOn 画出来仍是实心，改自绘描边版。公开给 HomeComponents 的 DocRow 复用（快速访问标记）。 */
@Composable
fun FlashOutlineGlyph(tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier.size(size)) {
        drawPath(
            flashBoltPath(this.size.width, this.size.height), tint,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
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

/** 方屏 + 屏内加号 + 下方横线（1.5dp 细线自绘，添加到桌面）：Material 的 Outlined.AddToHomeScreen 在装出的包里会变成手机带箭头图标，改自绘保证效果。 */
@Composable
private fun AddToHomeGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val stroke = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawRoundRect(
            tint,
            Offset(w * 0.08f, h * 0.10f),
            Size(w * 0.84f, h * 0.56f),
            CornerRadius(2.dp.toPx()),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.27f), Offset(w * 0.5f, h * 0.49f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.39f, h * 0.38f), Offset(w * 0.61f, h * 0.38f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.86f), Offset(w * 0.80f, h * 0.86f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/** 安装日期（yyyy-MM-dd）至今的天数，至少 1 天；解析失败时返回 1。 */
private fun daysSinceInstall(installDate: String): Long {
    if (installDate.isBlank()) return 1
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val start = fmt.parse(installDate)?.time ?: return 1
        val days = (System.currentTimeMillis() - start) / (24L * 60 * 60 * 1000) + 1
        if (days < 1) 1 else days
    } catch (e: Exception) {
        1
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
                    SortPill(label = "自定义排序", selected = false, modifier = Modifier.weight(1f), onClick = onCustomSort)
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
