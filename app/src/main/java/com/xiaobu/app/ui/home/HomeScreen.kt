package com.xiaobu.app.ui.home

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.MainActivity
import com.xiaobu.app.R
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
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
    var selecting by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var menuDoc by remember { mutableStateOf<Doc?>(null) }
    var showNewSheet by remember { mutableStateOf(false) }
    var showCoverSheet by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Doc?>(null) }
    var encryptTarget by remember { mutableStateOf<Doc?>(null) }
    var decryptTarget by remember { mutableStateOf<Doc?>(null) }
    var unlockDoc by remember { mutableStateOf<Doc?>(null) }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }

    val currentParentId = folderStack.lastOrNull()?.id
    val docs by repo.docsIn(currentParentId).collectAsState(initial = emptyList())
    val shortcutDocs by repo.shortcutDocs().collectAsState(initial = emptyList())
    val recentDocs by repo.recentDocs(10).collectAsState(initial = emptyList())

    fun toast(msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    /** 打开文档：文件夹进栈；加密文档先验证密码；普通文档进编辑器。 */
    fun openDoc(doc: Doc) {
        if (doc.isFolder) {
            folderStack = folderStack + doc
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

    // 系统返回键：多选模式先退出多选，其次退文件夹。
    BackHandler(enabled = selecting || folderStack.isNotEmpty()) {
        if (selecting) exitSelecting()
        else if (folderStack.isNotEmpty()) folderStack = folderStack.dropLast(1)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (bottomTab == 0) {
                // ---- 顶部栏：全部 / 捷径 + 搜索 ----
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "全部",
                        fontSize = if (topTab == 0) 20.sp else 17.sp,
                        fontWeight = if (topTab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (topTab == 0) palette.text else palette.hint,
                        modifier = Modifier.clickable { topTab = 0 }
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = "捷径",
                        fontSize = if (topTab == 1) 20.sp else 17.sp,
                        fontWeight = if (topTab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (topTab == 1) palette.text else palette.hint,
                        modifier = Modifier.clickable { topTab = 1 }
                    )
                    Spacer(Modifier.weight(1f))
                    if (selecting) {
                        TextButton(onClick = { exitSelecting() }) {
                            Text(text = "完成", color = XiaobuColors.Primary, fontSize = 16.sp)
                        }
                    } else {
                        IconButton(onClick = { nav.openSearch() }) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "搜索",
                                tint = palette.text,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                if (topTab == 0) {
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
                                fontSize = 14.sp,
                                color = XiaobuColors.Primary,
                                modifier = Modifier.clickable { folderStack = emptyList() }
                            )
                            folderStack.forEachIndexed { index, folder ->
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.hint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = folder.title.ifBlank { "无标题" },
                                    fontSize = 14.sp,
                                    color = if (index == folderStack.lastIndex) palette.text else XiaobuColors.Primary,
                                    modifier = Modifier.clickable {
                                        folderStack = folderStack.take(index + 1)
                                    }
                                )
                            }
                        }
                    }
                    // ---- 文档列表 ----
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        if (docs.isEmpty()) {
                            item {
                                EmptyState(
                                    text = "暂无文档，点击 + 新建",
                                    icon = Icons.Filled.Description
                                )
                            }
                        }
                        items(docs, key = { it.id }) { doc ->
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
                                    if (!selecting) {
                                        selecting = true
                                        selectedIds = setOf(doc.id)
                                    }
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
                } else {
                    // ---- 捷径 tab ----
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = palette.hint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(text = "快速访问", fontSize = 14.sp, color = palette.hint)
                            }
                        }
                        if (shortcutDocs.isEmpty()) {
                            item {
                                Text(
                                    text = "暂无快速访问，可在文档菜单中开启",
                                    fontSize = 14.sp,
                                    color = palette.hint,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            items(shortcutDocs.chunked(2)) { rowDocs ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowDocs.forEach { doc ->
                                        ShortcutCard(
                                            doc = doc,
                                            modifier = Modifier.weight(1f),
                                            onClick = { openDoc(doc) }
                                        )
                                    }
                                    if (rowDocs.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarToday,
                                    contentDescription = null,
                                    tint = palette.hint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(text = "最近编辑", fontSize = 14.sp, color = palette.hint)
                            }
                        }
                        if (recentDocs.isEmpty()) {
                            item {
                                EmptyState(
                                    text = "暂无最近编辑的文档",
                                    icon = Icons.Filled.Description
                                )
                            }
                        }
                        items(recentDocs, key = { it.id }) { doc ->
                            DocRow(
                                doc = doc,
                                onClick = { openDoc(doc) },
                                onMoreClick = { menuDoc = doc }
                            )
                            RowDivider()
                        }
                    }
                }
            } else {
                // ---- 我的页 ----
                MineTab(nav = nav)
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

        // ---- 底部悬浮胶囊导航 ----
        if (!selecting) {
            BottomCapsuleNav(
                bottomTab = bottomTab,
                onHomeClick = { bottomTab = 0 },
                onMineClick = { bottomTab = 1 },
                onAddClick = { showNewSheet = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // ================= 弹窗与 BottomSheet =================

    // 新建 BottomSheet
    if (showNewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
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

    // 文档 … 菜单 BottomSheet
    menuDoc?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { menuDoc = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface
        ) {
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
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "关闭", tint = palette.hint)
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

/** 捷径 tab 的快速访问卡片（两列）。 */
@Composable
private fun ShortcutCard(doc: Doc, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        DocCover(doc, modifier = Modifier)
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (doc.title.isBlank()) "无标题" else doc.title,
            fontSize = 14.sp,
            color = palette.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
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
            .background(palette.surface)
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
                fontSize = 15.sp,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "取消选择", tint = palette.hint)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MultiSelectAction(icon = Icons.Filled.SwapHoriz, label = "移动", onClick = onMove)
            MultiSelectAction(icon = Icons.Filled.Delete, label = "删除", onClick = onDelete, danger = true)
            MultiSelectAction(icon = Icons.Filled.Description, label = "更换封面", onClick = onChangeCover)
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
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (danger) XiaobuColors.Danger else palette.text,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = if (danger) XiaobuColors.Danger else palette.text
        )
    }
}

/** 底部悬浮胶囊导航：首页 / 黑色圆形 + / 我的。 */
@Composable
private fun BottomCapsuleNav(
    bottomTab: Int,
    onHomeClick: () -> Unit,
    onMineClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .padding(bottom = 20.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(palette.capsuleBg)
            .padding(horizontal = 28.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        IconButton(onClick = onHomeClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = "首页",
                tint = if (bottomTab == 0) palette.text else palette.hint,
                modifier = Modifier.size(26.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "新建",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        IconButton(onClick = onMineClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Filled.Face,
                contentDescription = "我的",
                tint = if (bottomTab == 1) palette.text else palette.hint,
                modifier = Modifier.size(26.dp)
            )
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
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "关闭", tint = palette.hint)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NewSheetItem(icon = Icons.Filled.Description, label = "大纲笔记", tint = Color(0xFF3686FF), onClick = onOutline)
            NewSheetItem(icon = Icons.Filled.AccountTree, label = "思维导图", tint = Color(0xFF4EB434), onClick = onMindMap)
            NewSheetItem(icon = Icons.Filled.Folder, label = "文件夹", tint = Color(0xFFFFCC00), onClick = onFolder)
            NewSheetItem(icon = Icons.Filled.FileUpload, label = "导入", tint = XiaobuColors.Primary, onClick = { onUnsupported("导入") })
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NewSheetItem(icon = Icons.Filled.ContentPaste, label = "粘贴文字", tint = Color(0xFF00A6A6), onClick = onPaste)
            NewSheetItem(icon = Icons.Filled.PhotoCamera, label = "拍照扫描", tint = Color(0xFFFF9500), onClick = { onUnsupported("拍照扫描") })
            NewSheetItem(icon = Icons.Filled.PictureAsPdf, label = "文档提取", tint = Color(0xFFF54944), onClick = { onUnsupported("文档提取") })
            NewSheetItem(icon = Icons.Filled.Mic, label = "语音转大纲", tint = Color(0xFFAF52DE), onClick = { onUnsupported("语音转大纲") })
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTemplates() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "从模板创建",
                fontSize = 16.sp,
                color = palette.text,
                modifier = Modifier.weight(1f)
            )
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = palette.hint)
        }
    }
}

@Composable
private fun NewSheetItem(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(6.dp))
        Text(text = label, fontSize = 13.sp, color = palette.text)
    }
}

/** 文档 … 菜单 BottomSheet：重命名 / 移动 / 复制 + 快速访问 / 加密 / 添加到桌面 / 删除。 */
@Composable
private fun DocMenuSheet(
    doc: Doc,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleShortcut: () -> Unit,
    onEncrypt: () -> Unit,
    onAddToDesktop: () -> Unit,
    onDelete: () -> Unit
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
                text = if (doc.title.isBlank()) "无标题" else doc.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "关闭", tint = palette.hint)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NewSheetItem(icon = Icons.Filled.Edit, label = "重命名", tint = palette.text, onClick = onRename)
            NewSheetItem(icon = Icons.Filled.DriveFileMove, label = "移动", tint = palette.text, onClick = onMove)
            NewSheetItem(icon = Icons.Filled.ContentCopy, label = "复制", tint = palette.text, onClick = onDuplicate)
        }
        Spacer(Modifier.height(8.dp))
        MenuListRow(
            icon = Icons.Filled.Star,
            label = "快速访问",
            trailing = {
                Switch(checked = doc.isShortcut, onCheckedChange = { onToggleShortcut() })
            }
        )
        MenuListRow(
            icon = Icons.Filled.Lock,
            label = if (doc.isEncrypted) "已加密" else "加密",
            onClick = onEncrypt
        )
        MenuListRow(
            icon = Icons.Filled.Add,
            label = "添加到桌面",
            onClick = onAddToDesktop
        )
        MenuListRow(
            icon = Icons.Filled.Delete,
            label = "删除",
            danger = true,
            onClick = onDelete
        )
    }
}

@Composable
private fun MenuListRow(
    icon: ImageVector,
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
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (danger) XiaobuColors.Danger else palette.text,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            color = if (danger) XiaobuColors.Danger else palette.text,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
        if (trailing == null && onClick != null) {
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = palette.hint)
        }
    }
}

/** “我的”页 tab：头像、昵称、统计、本地存储、入口列表。 */
@Composable
private fun MineTab(nav: NavActions) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        // 头像占位圆圈
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) palette.capsuleBg else XiaobuColors.BgLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "头像",
                tint = palette.hint,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(text = "小布用户", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.text)
        Spacer(Modifier.height(20.dp))
        // 统计：使用天数 / 文档篇数 / 编辑字数
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(value = daysUsed.toString(), label = "使用天数")
            StatItem(value = docCount.toString(), label = "文档篇数")
            StatItem(value = wordsText, label = "编辑字数")
        }
        Spacer(Modifier.height(24.dp))
        // 本地存储
        MineEntryRow(
            icon = Icons.Filled.Storage,
            label = "本地存储",
            sub = "仅保存在本机",
            onClick = { nav.openBackup() }
        )
        Spacer(Modifier.height(12.dp))
        // 入口列表
        MineEntryRow(icon = Icons.Filled.Delete, label = "回收站", onClick = { nav.openTrash() })
        MineEntryRow(icon = Icons.Filled.Description, label = "模板中心", onClick = { nav.openTemplates() })
        MineEntryRow(icon = Icons.Filled.CalendarToday, label = "今日状态", onClick = { nav.openDayStatus() })
        MineEntryRow(icon = Icons.Filled.Backup, label = "备份与恢复", onClick = { nav.openBackup() })
        MineEntryRow(icon = Icons.Filled.Settings, label = "通用设置", onClick = { nav.openSettings() })
        MineEntryRow(
            icon = Icons.Filled.WorkspacePremium,
            label = "会员中心",
            sub = "已开通 · 本地解锁",
            onClick = { nav.openMembership() }
        )
        MineEntryRow(icon = Icons.Filled.Info, label = "关于", onClick = { nav.openAbout() })
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    val palette = LocalPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.text)
        Spacer(Modifier.height(4.dp))
        Text(text = label, fontSize = 13.sp, color = palette.hint)
    }
}

@Composable
private fun MineEntryRow(
    icon: ImageVector,
    label: String,
    sub: String? = null,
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
        Icon(imageVector = icon, contentDescription = null, tint = palette.text, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        if (sub != null) {
            Text(text = sub, fontSize = 13.sp, color = palette.hint)
            Spacer(Modifier.width(8.dp))
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = palette.hint)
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
