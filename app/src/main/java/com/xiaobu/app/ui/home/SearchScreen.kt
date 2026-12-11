@file:OptIn(ExperimentalMaterial3Api::class)

package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.CloseGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.formatEditTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** 一条搜索结果：文档 + 匹配摘要（标题命中或首条命中节点内容）。 */
private data class SearchHit(val doc: Doc, val snippet: String)

/** 已指定的文件夹（官方 SelectedSearchFolder：id + 名称）。 */
private data class FolderPick(val id: String, val name: String)

/** “指定文件夹”面板里的一行：文件夹 + 深度 + 是否有子文件夹（先序展开）。 */
private data class FolderEntry(val doc: Doc, val depth: Int, val hasChildren: Boolean)

/** 递归取全部文件夹（先序），用于“指定文件夹”面板。 */
private suspend fun loadFolders(
    docsIn: (String?) -> Flow<List<Doc>>,
    parentId: String?,
    depth: Int
): List<FolderEntry> {
    val out = ArrayList<FolderEntry>()
    for (d in docsIn(parentId).first().filter { it.isFolder }) {
        val kids = loadFolders(docsIn, d.id, depth + 1)
        out.add(FolderEntry(d, depth, kids.isNotEmpty()))
        out.addAll(kids)
    }
    return out
}

/** 指定文件夹下（含子文件夹）的全部文档与文件夹。 */
private suspend fun loadSubtree(docsIn: (String?) -> Flow<List<Doc>>, folderId: String): List<Doc> {
    val kids = docsIn(folderId).first()
    return kids + kids.filter { it.isFolder }.flatMap { loadSubtree(docsIn, it.id) }
}

/**
 * 搜索页（对照官方 11:41–11:42 截图逐像素复刻，屏宽 1080px、密度 3.0）：
 * 页面底 #F9F9F9；搜索框 287×36dp、圆角 7dp、底 #EFF0F2、左距 15dp、顶距状态栏 14.3dp；
 * 框内右侧是“三条递减横线”的漏斗，点开“指定文件夹”面板（可多选，重置 / 确定）；
 * 确定后漏斗变紫、框下出现横向文件夹标签条（每个 ✕ 单独取消）和结果数，
 * 只在选中的文件夹（含子文件夹）内搜索；空查询且已指定文件夹时列出这些文件夹下的全部内容。
 * 无历史无标签时中间是“放大镜 + 文档”插画。
 * 面板逻辑（对照官方 SearchFolderFilter 对话框）：选中集有序多选；展开集初始为空；
 * 重置 = 清空选中 + 清空展开 + 清空面板内搜索词；确定 = 按“整棵树先序”回传选中项。
 */
@Composable
fun SearchScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val view = LocalView.current
    val repo = App.repo
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var folderFilter by remember { mutableStateOf<List<FolderPick>>(emptyList()) }
    var showFolderSheet by remember { mutableStateOf(false) }
    var tagFilter by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val history by repo.recentSearches().collectAsState(initial = emptyList())
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }

    val pageBg = if (palette.isDark) palette.bg else Color(0xFFF9F9F9)
    // 状态栏 / 导航栏与页面同色（官方整页 #F9F9F9）；离开时还原成白色，与首页保持一致。
    DisposableEffect(pageBg) {
        val window = (view.context as? android.app.Activity)?.window
        if (!palette.isDark) {
            window?.statusBarColor = pageBg.toArgb()
            window?.navigationBarColor = pageBg.toArgb()
        }
        onDispose {
            if (!palette.isDark) {
                window?.statusBarColor = android.graphics.Color.WHITE
                window?.navigationBarColor = android.graphics.Color.WHITE
            }
        }
    }

    LaunchedEffect(Unit) {
        tags = repo.allTags()
        focusRequester.requestFocus()
    }

    // 输入防抖 300ms 后检索
    LaunchedEffect(query, folderFilter, tagFilter) {
        // 标签筛选：列出含该标签的全部文档。
        val tf = tagFilter
        if (tf != null) {
            searching = true
            hits = repo.docsByTag(tf).map { d ->
                val n = repo.nodesOfNow(d.id).count { it.tag == tf }
                SearchHit(d, "含标签 #$tf · $n 条主题")
            }
            searching = false
            return@LaunchedEffect
        }
        val ff = folderFilter
        val docsIn: (String?) -> Flow<List<Doc>> = { repo.docsIn(it) }
        if (query.isBlank()) {
            if (ff.isEmpty()) {
                hits = emptyList()
                searching = false
                return@LaunchedEffect
            }
            // 只指定了文件夹、没输关键词：列出这些文件夹下的全部内容（最近编辑在前）。
            searching = true
            hits = ff.flatMap { loadSubtree(docsIn, it.id) }
                .distinctBy { it.id }
                .sortedByDescending { it.updatedAt }
                .map { SearchHit(it, "") }
            searching = false
            return@LaunchedEffect
        }
        searching = true
        delay(300)
        val allowed: Set<String>? = if (ff.isEmpty()) null
        else ff.flatMap { loadSubtree(docsIn, it.id) }.map { it.id }.toSet()
        val docs = repo.searchAll(query).filter { allowed == null || it.id in allowed }
        val result = docs.map { doc ->
            val snippet = if (doc.title.contains(query, ignoreCase = true)) {
                "标题匹配"
            } else {
                val nodes = repo.nodesOfNow(doc.id)
                val hit = nodes.firstOrNull {
                    it.text.contains(query, ignoreCase = true) ||
                        it.desc.contains(query, ignoreCase = true)
                }
                val text = (hit?.text?.ifBlank { hit.desc }) ?: ""
                snippetAround(text, query)
            }
            SearchHit(doc, snippet)
        }
        hits = result
        searching = false
        if (result.isNotEmpty()) repo.addSearchHistory(query.trim())
    }

    val barBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFF0F2)
    val hintColor = if (palette.isDark) palette.hint else Color(0xFF939594)
    val iconGray = if (palette.isDark) palette.hint else Color(0xFF64696F)
    val funnelGray = if (palette.isDark) palette.hint else Color(0xFF797A7C)
    val ink = if (palette.isDark) palette.text else Color(0xFF313131)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        // 顶部搜索框：左距 15dp、右距 16dp、顶距状态栏 14.3dp；框高 36dp；框与“取消”间距 15.7dp。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 16.dp, top = 14.3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(barBg)
                    .padding(start = 11.7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchPx(39f, 41f, Modifier.padding(top = 0.dp)) { searchGlyph(iconGray) }
                Spacer(Modifier.width(6.7.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it; if (it.isNotEmpty()) tagFilter = null },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp, letterSpacing = (-0.65).sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                            as android.view.inputmethod.InputMethodManager
                        imm.hideSoftInputFromWindow(
                            (context as? android.app.Activity)?.currentFocus?.windowToken, 0
                        )
                    }),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    "搜索文档、文件夹", color = hintColor,
                                    fontSize = 14.sp, letterSpacing = (-0.65).sp, maxLines = 1
                                )
                            }
                            inner()
                        }
                    }
                )
                if (query.isNotEmpty()) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { query = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseGlyph(tint = hintColor, glyphSize = 16.dp)
                    }
                }
                // 漏斗（三条递减横线）：点开“指定文件夹”；已指定文件夹时变紫。图标中心距框右缘 23.8dp。
                Box(
                    Modifier
                        .width(47.6.dp)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showFolderSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    SearchPx(44f, 31f) {
                        funnelGlyph(if (folderFilter.isNotEmpty()) XiaobuColors.Primary else funnelGray)
                    }
                }
            }
            Spacer(Modifier.width(15.7.dp))
            Text(
                text = "取消",
                fontSize = 14.sp,
                letterSpacing = (-0.65).sp,
                color = ink,
                maxLines = 1,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { nav.back() }
                    .padding(vertical = 8.dp)
            )
        }

        // 已选标签条 / 已指定的文件夹标签条（官方 selectedSearchFolderRv：横向列表，高 40dp，两侧 12dp）。
        val tf = tagFilter
        if (tf != null) {
            TagFilterBar(tag = "#$tf", count = hits.size) { tagFilter = null }
        } else if (folderFilter.isNotEmpty()) {
            FolderChipsRow(folderFilter) { gone -> folderFilter = folderFilter.filter { it.id != gone.id } }
            if (!searching) {
                Text(
                    "共 ${hits.size} 篇",
                    fontSize = 12.sp, color = if (palette.isDark) palette.hint else Color(0xFF75757D),
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)
                )
            }
        }

        when {
            query.isBlank() && tagFilter == null && folderFilter.isEmpty() -> {
                if (history.isEmpty() && tags.isEmpty()) {
                    SearchEmptyState()
                } else {
                    SearchStartPanel(
                        onHistory = { query = it },
                        onTag = { tagFilter = it }
                    )
                }
            }
            searching -> {
                Text(
                    text = "搜索中…",
                    fontSize = 14.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }
            hits.isEmpty() -> {
                EmptyState(text = "没有找到相关内容", icon = Icons.Outlined.Search)
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(hits, key = { it.doc.id }) { hit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (hit.doc.isFolder) {
                                        // 搜索结果中的文件夹：打开后回到首页查看
                                        nav.back()
                                    } else {
                                        nav.openEditor(hit.doc.id)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DocCover(hit.doc)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hit.doc.title.isBlank()) "无标题" else hit.doc.title,
                                    fontSize = 15.sp,
                                    color = palette.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (hit.snippet.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = hit.snippet,
                                        fontSize = 12.sp,
                                        color = palette.hint,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "编辑于 ${formatEditTime(hit.doc.updatedAt)}",
                                    fontSize = 12.sp,
                                    color = palette.hint,
                                    maxLines = 1
                                )
                            }
                        }
                        RowDivider()
                    }
                }
            }
        }
    }

    // “指定文件夹”面板（对照官方图三）：底 #F7F7F7、顶圆角 12dp、遮罩 20%、无拖动横杠、高 434dp。
    if (showFolderSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFolderSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) palette.surface else Color(0xFFF7F7F7),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.5f else 0.2f),
            dragHandle = null
        ) {
            FolderFilterSheet(
                initial = folderFilter,
                onDismiss = { showFolderSheet = false },
                onConfirm = { picked ->
                    folderFilter = picked
                    if (picked.isNotEmpty()) tagFilter = null
                    showFolderSheet = false
                }
            )
        }
    }
}

/** 取命中关键词前后各约 20 字的摘要。 */
private fun snippetAround(text: String, query: String): String {
    if (text.isBlank()) return ""
    val idx = text.indexOf(query, ignoreCase = true)
    if (idx < 0) return text.take(60)
    val start = (idx - 20).coerceAtLeast(0)
    val end = (idx + query.length + 20).coerceAtMost(text.length)
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < text.length) "…" else ""
    return prefix + text.substring(start, end) + suffix
}

// ---------------------------------------------------------------------------------------------
// 指定文件夹面板
// ---------------------------------------------------------------------------------------------

@Composable
private fun FolderFilterSheet(
    initial: List<FolderPick>,
    onDismiss: () -> Unit,
    onConfirm: (List<FolderPick>) -> Unit
) {
    val palette = LocalPalette.current
    val repo = App.repo
    val ink = if (palette.isDark) palette.text else Color(0xFF1C1C1C)
    val closeBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFEF)
    val closeInk = if (palette.isDark) palette.hint else Color(0xFF9C9C9C)
    val boxBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFF0F2)
    val listBg = if (palette.isDark) palette.surface else Color.White
    val line = if (palette.isDark) palette.divider else Color(0xFFF0EFED)

    var all by remember { mutableStateOf<List<FolderEntry>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(setOf<String>()) }
    var picked by remember { mutableStateOf(initial.map { it.id }.toSet()) }
    var q by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        all = loadFolders({ repo.docsIn(it) }, null, 0)
        loaded = true
    }

    val shown = remember(all, expanded, q) {
        if (q.isNotBlank()) {
            all.filter { it.doc.title.contains(q.trim(), ignoreCase = true) }
        } else {
            val open = HashSet<String>()
            val out = ArrayList<FolderEntry>()
            for (e in all) {
                val pid = e.doc.parentId
                if (pid == null || pid in open) {
                    out.add(e)
                    if (e.doc.id in expanded) open.add(e.doc.id)
                }
            }
            out
        }
    }

    Column(Modifier.fillMaxWidth().height(434.dp)) {
        // 标题行：距面板顶 18dp，高 32dp，两侧 18dp（与“新建”面板同尺寸）。
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp).height(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "指定文件夹", fontSize = 18.sp, fontWeight = FontWeight.Normal,
                letterSpacing = (-0.65).sp, color = ink, modifier = Modifier.weight(1f)
            )
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(closeBg).clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(10.dp)) {
                    val s = 2.3.dp.toPx()
                    val a = s / 2f
                    drawLine(closeInk, Offset(a, a), Offset(size.width - a, size.height - a), s, StrokeCap.Round)
                    drawLine(closeInk, Offset(size.width - a, a), Offset(a, size.height - a), s, StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        // 面板内搜索框：高 36dp、边距 18dp、底 #EFF0F2。
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(boxBg)
                .padding(start = 16.3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchPx(39f, 41f) { searchGlyph(if (palette.isDark) palette.hint else Color(0xFF64696F)) }
            Spacer(Modifier.width(11.dp))
            BasicTextField(
                value = q,
                onValueChange = { q = it },
                singleLine = true,
                textStyle = TextStyle(color = palette.text, fontSize = 14.sp, letterSpacing = (-0.65).sp),
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (q.isEmpty()) {
                            Text(
                                "搜索文件夹", fontSize = 14.sp, letterSpacing = (-0.65).sp,
                                color = if (palette.isDark) palette.hint else Color(0xFF797A7C), maxLines = 1
                            )
                        }
                        inner()
                    }
                }
            )
        }
        Spacer(Modifier.height(12.3.dp))
        // 文件夹列表：白底块、行高 56dp、行间 0.67dp 分隔线；有子文件夹的左侧有 ›（点它展开），右侧单选圆。
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Column(Modifier.padding(horizontal = 18.dp).fillMaxWidth().background(listBg)) {
                if (loaded && shown.isEmpty()) {
                    Text(
                        if (q.isBlank()) "还没有文件夹" else "没有找到相关文件夹",
                        fontSize = 14.sp, color = palette.hint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                    )
                }
                shown.forEachIndexed { i, e ->
                    val isPicked = e.doc.id in picked
                    val open = e.doc.id in expanded
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable { picked = if (isPicked) picked - e.doc.id else picked + e.doc.id }
                            .padding(start = 17.dp + (if (q.isBlank()) (e.depth * 20).dp else 0.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(24.dp)
                                .clickable(
                                    enabled = e.hasChildren && q.isBlank(),
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    expanded = if (open) expanded - e.doc.id else expanded + e.doc.id
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (e.hasChildren && q.isBlank()) {
                                SearchPx(20f, 36f, Modifier.offset(x = if (open) 0.dp else 0.dp)) {
                                    chevronGlyph(ink, open)
                                }
                            }
                        }
                        Spacer(Modifier.width(1.7.dp))
                        Text(
                            e.doc.title.ifBlank { "无标题" },
                            fontSize = 16.sp, letterSpacing = (-0.65).sp, color = ink,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(Modifier.padding(start = 12.dp, end = 18.5.dp)) {
                            CheckDot(isPicked)
                        }
                    }
                    if (i < shown.size - 1) {
                        Box(Modifier.fillMaxWidth().height(0.67.dp).background(line))
                    }
                }
            }
        }
        // 底部按钮：重置（白）/ 确定（紫），高 48dp，两侧 18dp，间距 14.3dp，距底 20.3dp。
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 20.3.dp),
            horizontalArrangement = Arrangement.spacedBy(14.3.dp)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (palette.isDark) palette.capsuleBg else Color.White)
                    .clickable { picked = emptySet(); expanded = emptySet(); q = "" },
                contentAlignment = Alignment.Center
            ) {
                Text("重置", fontSize = 14.sp, letterSpacing = (-0.65).sp, color = ink)
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(XiaobuColors.Primary)
                    .clickable {
                        onConfirm(
                            all.filter { it.doc.id in picked }
                                .map { FolderPick(it.doc.id, it.doc.title.ifBlank { "无标题" }) }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("确定", fontSize = 14.sp, letterSpacing = (-0.65).sp, color = Color.White)
            }
        }
    }
}

/** 多选圆：未选 = 1dp 灰环 #BEC0BF；选中 = 紫色实心圆 + 白色对勾。直径 21dp。 */
@Composable
private fun CheckDot(checked: Boolean) {
    val palette = LocalPalette.current
    val idle = if (palette.isDark) palette.hint else Color(0xFFBEC0BF)
    Canvas(Modifier.size(21.dp)) {
        val stroke = 1.dp.toPx()
        if (checked) {
            drawCircle(XiaobuColors.Primary, radius = size.minDimension / 2)
            val c = size.minDimension / 2
            val tick = Path().apply {
                moveTo(c - 4.8.dp.toPx(), c + 0.2.dp.toPx())
                lineTo(c - 1.4.dp.toPx(), c + 3.4.dp.toPx())
                lineTo(c + 4.8.dp.toPx(), c - 3.4.dp.toPx())
            }
            drawPath(
                tick, Color.White,
                style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            drawCircle(idle, radius = size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
        }
    }
}

/** 已指定文件夹的标签条（官方 list_item_search_folder_tag）：胶囊高 28dp，左内边 10dp、右 8dp，文字 13sp + 18dp 关闭，间距 8dp。 */
@Composable
private fun FolderChipsRow(folders: List<FolderPick>, onRemove: (FolderPick) -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else Color(0xFF51565D)
    val chipBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFF0)
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (f in folders) {
            Row(
                Modifier
                    .padding(end = 8.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(chipBg)
                    .padding(start = 10.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    f.name, fontSize = 13.sp, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp)
                )
                Box(
                    Modifier
                        .padding(start = 4.dp)
                        .size(18.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onRemove(f) },
                    contentAlignment = Alignment.Center
                ) {
                    CloseGlyph(tint = ink, glyphSize = 10.dp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 以官方截图像素为单位的小图形（密度 3.0：px/3 = dp）
// ---------------------------------------------------------------------------------------------

@Composable
private fun SearchPx(w: Float, h: Float, modifier: Modifier = Modifier, draw: DrawScope.() -> Unit) {
    Canvas(modifier.size((w / 3f).dp, (h / 3f).dp)) {
        val k = size.width / w
        scale(k, Offset.Zero) { draw() }
    }
}

/** 放大镜：圆环 + 右下手柄，39×41px。 */
private fun DrawScope.searchGlyph(tint: Color) {
    drawCircle(tint, radius = 14.5f, center = Offset(16.5f, 16.5f), style = Stroke(4f))
    drawLine(tint, Offset(27.5f, 28.5f), Offset(36.5f, 38.5f), 4f, StrokeCap.Round)
}

/** 漏斗：三条递减横线（长 44 / 中 27 / 短 15px，线粗 4px，圆头），44×31px。 */
private fun DrawScope.funnelGlyph(tint: Color) {
    drawLine(tint, Offset(2f, 2f), Offset(42f, 2f), 4f, StrokeCap.Round)
    drawLine(tint, Offset(10f, 16f), Offset(34f, 16f), 4f, StrokeCap.Round)
    drawLine(tint, Offset(16f, 29f), Offset(28f, 29f), 4f, StrokeCap.Round)
}

/** 折叠箭头 ›（展开时转 90° 朝下），20×36px。 */
private fun DrawScope.chevronGlyph(tint: Color, open: Boolean) {
    val p = Path().apply {
        if (open) {
            moveTo(2f, 11f); lineTo(10f, 25f); lineTo(18f, 11f)
        } else {
            moveTo(5f, 3f); lineTo(16f, 18f); lineTo(5f, 33f)
        }
    }
    drawPath(p, tint, style = Stroke(3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** 搜索空态（对照官方图二）：渐变文档（左下折角、一点两线）+ 右下大放大镜 + “搜索您的文档或文件夹”。 */
@Composable
private fun SearchEmptyState() {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 133.7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 插画包围盒 239×237px，官方因放大镜右伸，整体比屏幕中线靠右 8.5dp。
        Box(Modifier.offset(x = 8.5.dp)) {
            SearchPx(239f, 237f) {
                val top = if (palette.isDark) Color(0xFF3A3A3C) else Color(0xFFEDEEF0)
                val bottom = if (palette.isDark) Color(0xFF2C2C2E) else Color(0xFFD6D9DE)
                val doc = Path().apply {
                    moveTo(0f, 0f); lineTo(181f, 0f); lineTo(181f, 237f); lineTo(40f, 237f)
                    lineTo(0f, 197f); close()
                }
                drawPath(doc, Brush.verticalGradient(listOf(top, bottom), startY = 0f, endY = 237f))
                val fold = Path().apply { moveTo(0f, 197f); lineTo(40f, 237f); lineTo(40f, 197f); close() }
                drawPath(fold, if (palette.isDark) Color(0xFF48484A) else Color.White.copy(alpha = 0.75f))
                val ink = if (palette.isDark) Color(0xFF636366) else Color(0xFFCDD0D4)
                drawCircle(ink, 8f, Offset(37f, 53f))
                drawLine(ink, Offset(64f, 53f), Offset(127f, 53f), 7f, StrokeCap.Round)
                drawLine(ink, Offset(64f, 79f), Offset(150f, 79f), 7f, StrokeCap.Round)
                val ring = if (palette.isDark) Color(0xFF8E8E93) else Color(0xFFB9BEC1)
                drawCircle(ring, radius = 63.5f, center = Offset(170f, 147f), style = Stroke(9f))
                drawLine(ring, Offset(216f, 193f), Offset(235f, 228f), 9f, StrokeCap.Round)
            }
        }
        Spacer(Modifier.height(26.7.dp))
        Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
            Text(
                "搜索您的文档或文件夹",
                fontSize = 14.sp, letterSpacing = (-0.65).sp,
                color = if (palette.isDark) palette.hint else Color(0xFF989898),
                maxLines = 1
            )
        }
    }
}
