package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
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

/** 一条搜索结果：文档 + 匹配摘要（标题命中或首条命中节点内容）。 */
private data class SearchHit(val doc: Doc, val snippet: String)

/**
 * 搜索页：顶部搜索框自动聚焦，标题+内容全文检索（repo.searchAll），
 * 结果行显示标题+匹配摘要，点按进编辑器。
 */
@Composable
fun SearchScreen(nav: NavActions) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val repo = App.repo
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(0) } // 0=全部 1=文档 2=文件夹
    var showFilterMenu by remember { mutableStateOf(false) }
    var tagFilter by remember { mutableStateOf<String?>(null) } // 标签筛选（官方搜索页的“标签”）
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // 输入防抖 300ms 后检索
    LaunchedEffect(query, filter, tagFilter) {
        // 标签筛选：列出含该标签的全部文档（不区分文档/文件夹筛选）。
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
        if (query.isBlank()) {
            hits = emptyList()
            searching = false
            return@LaunchedEffect
        }
        searching = true
        delay(300)
        val docs = repo.searchAll(query).filter {
            when (filter) {
                1 -> !it.isFolder
                2 -> it.isFolder
                else -> true
            }
        }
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
        // 有结果的关键词记入“最近搜索”（最多 20 条）
        if (result.isNotEmpty()) repo.addSearchHistory(query.trim())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        // 顶部搜索框（对照 G8）：浅灰底圆角框（放大镜 + 占位 + 框内漏斗）+ 黑色“取消”。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .background(palette.capsuleBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search, contentDescription = null,
                    tint = palette.hint, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it; if (it.isNotEmpty()) tagFilter = null },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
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
                        if (query.isEmpty()) Text("搜索文档、文件夹", color = palette.hint, fontSize = 14.sp)
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(26.dp)) {
                        CloseGlyph(tint = palette.hint, glyphSize = 16.dp)
                    }
                }
                // 筛选：全部 / 文档 / 文件夹（框内右侧）
                Box {
                    IconButton(onClick = { showFilterMenu = true }, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "筛选",
                            tint = if (filter == 0) palette.hint else XiaobuColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showFilterMenu,
                        onDismissRequest = { showFilterMenu = false }
                    ) {
                        listOf("全部", "文档", "文件夹").forEachIndexed { index, name ->
                            DropdownMenuItem(
                                text = { Text(name, color = palette.text) },
                                trailingIcon = {
                                    if (filter == index) Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = XiaobuColors.Primary
                                    )
                                },
                                onClick = { filter = index; showFilterMenu = false }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "取消",
                fontSize = 15.sp,
                color = palette.text,
                modifier = Modifier
                    .clickable { nav.back() }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }

        // 已选标签条：点 ✕ 取消筛选
        tagFilter?.let { TagFilterBar(tag = "#$it", count = hits.size) { tagFilter = null } }

        when {
            query.isBlank() && tagFilter == null -> {
                SearchStartPanel(
                    onHistory = { query = it },
                    onTag = { tagFilter = it }
                )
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
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = hit.snippet,
                                    fontSize = 12.sp,
                                    color = palette.hint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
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

/** 搜索空态（对照 G8）：浅灰文档插画（折角纸 + 两横线）右下叠加大放大镜。 */
@Composable
private fun SearchEmptyState() {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.size(140.dp)) {
            val docColor = Color(0xFFEDEDEF)
            val lineColor = Color(0xFFC7C7CC)
            val magColor = Color(0xFF9AA0A6)
            // 文档：圆角矩形 + 右上折角
            drawRoundRect(
                color = docColor,
                topLeft = Offset(28.dp.toPx(), 8.dp.toPx()),
                size = Size(84.dp.toPx(), 116.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            val fold = Path().apply {
                moveTo(112.dp.toPx(), 8.dp.toPx())
                lineTo(112.dp.toPx(), 30.dp.toPx())
                lineTo(90.dp.toPx(), 8.dp.toPx())
                close()
            }
            drawPath(fold, color = lineColor)
            // 两横线
            drawLine(
                lineColor, Offset(40.dp.toPx(), 56.dp.toPx()), Offset(100.dp.toPx(), 56.dp.toPx()),
                strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
            )
            drawLine(
                lineColor, Offset(40.dp.toPx(), 74.dp.toPx()), Offset(100.dp.toPx(), 74.dp.toPx()),
                strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
            )
            // 放大镜：圆圈 + 手柄（右下叠加）
            drawCircle(
                magColor, radius = 24.dp.toPx(), center = Offset(104.dp.toPx(), 108.dp.toPx()),
                style = Stroke(width = 5.dp.toPx())
            )
            drawLine(
                magColor, Offset(121.dp.toPx(), 125.dp.toPx()), Offset(138.dp.toPx(), 142.dp.toPx()),
                strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(text = "搜索您的文档或文件夹", fontSize = 15.sp, color = palette.hint)
    }
}
