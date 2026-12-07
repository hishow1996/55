package com.xiaobu.app.ui.home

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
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
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // 输入防抖 300ms 后检索
    LaunchedEffect(query, filter) {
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
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        // 顶部搜索框（对照 G8：无返回箭头，搜索框 + 筛选图标 + 取消）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("搜索文档、文件夹", color = palette.hint) },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = palette.hint)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = "清除", tint = palette.hint)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    // 键盘收起由系统处理；检索已由防抖逻辑触发
                    val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                        as android.view.inputmethod.InputMethodManager
                    imm.hideSoftInputFromWindow(
                        (context as? android.app.Activity)?.currentFocus?.windowToken, 0
                    )
                }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
            // 筛选：全部 / 文档 / 文件夹
            Box {
                IconButton(onClick = { showFilterMenu = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "筛选",
                        tint = if (filter == 0) palette.hint else XiaobuColors.Primary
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
            Spacer(Modifier.width(4.dp))
            Text(
                text = "取消",
                fontSize = 15.sp,
                color = palette.hint,
                modifier = Modifier
                    .clickable { nav.back() }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }

        when {
            query.isBlank() -> {
                SearchEmptyState()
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
                                    fontSize = 16.sp,
                                    color = palette.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = hit.snippet,
                                    fontSize = 13.sp,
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

/** 搜索空态（对照 G8）：大号线框放大镜 + “搜索您的文档或文件夹”。 */
@Composable
private fun SearchEmptyState() {
    val palette = LocalPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(palette.capsuleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = palette.hint,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(text = "搜索您的文档或文件夹", fontSize = 15.sp, color = palette.hint)
    }
}
