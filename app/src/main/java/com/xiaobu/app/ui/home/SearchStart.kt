package com.xiaobu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.ui.theme.LocalPalette
import kotlinx.coroutines.launch

/**
 * 搜索落地页（对照官方 list_fragment_search 的 searchLandingScrollView）：
 * “最近搜索”（右上“清除记录”）+ 标签胶囊；“标签”+ 标签胶囊 +“展开所有标签”。
 * 官方文字均为 14sp #75757D，标题行高 24dp、左右边距 15dp，列表左右边距 12dp。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchStartPanel(onHistory: (String) -> Unit, onTag: (String) -> Unit) {
    val palette = LocalPalette.current
    val repo = App.repo
    val scope = rememberCoroutineScope()
    val history by repo.recentSearches().collectAsState(initial = emptyList())
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    var expandAll by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { tags = repo.allTags() }
    val muted = if (palette.isDark) palette.hint else Color(0xFF75757D)
    val chipBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFF0)
    val shownTags = if (expandAll) tags else tags.take(10)

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        if (history.isNotEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("最近搜索", fontSize = 14.sp, color = muted, modifier = Modifier.weight(1f))
                Text(
                    "清除记录", fontSize = 14.sp, color = muted,
                    modifier = Modifier
                        .fillMaxHeight()
                        .clickable { scope.launch { repo.searchHistory.clear() } }
                        .padding(horizontal = 4.dp),
                    maxLines = 1
                )
            }
            FlowRow(Modifier.padding(horizontal = 12.dp)) {
                for (h in history) {
                    Text(
                        h.query, fontSize = 14.sp, color = muted, maxLines = 1,
                        modifier = Modifier
                            .padding(top = 5.dp, end = 8.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(chipBg)
                            .clickable { onHistory(h.query) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                "标签", fontSize = 14.sp, color = muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(horizontal = 15.dp)
            )
            FlowRow(Modifier.padding(horizontal = 12.dp)) {
                for (t in shownTags) {
                    Text(
                        "#$t", fontSize = 14.sp, color = muted, maxLines = 1,
                        modifier = Modifier
                            .padding(top = 5.dp, end = 8.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(chipBg)
                            .clickable { onTag(t) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
            if (tags.size > 10) {
                Text(
                    if (expandAll) "收起标签" else "展开所有标签",
                    fontSize = 14.sp, color = muted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .padding(horizontal = 15.dp)
                        .wrapContentWidth(Alignment.End)
                        .clickable { expandAll = !expandAll }
                )
            }
        }
        if (history.isEmpty() && tags.isEmpty()) {
            Text(
                "搜索文档、文件夹；也可以给主题加 #标签，在这里按标签快速找到它们。",
                fontSize = 13.sp, color = muted,
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp)
            )
        }
    }
}

/** 已选标签条（对照官方 list_item_search_folder_tag）：高 40dp，胶囊高 28dp，文字 13sp #51565D + 18dp 关闭。 */
@Composable
fun TagFilterBar(tag: String, count: Int, onClear: () -> Unit) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else Color(0xFF51565D)
    val chipBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFF0)
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier
                    .height(28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(chipBg)
                    .clickable(onClick = onClear)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tag, fontSize = 13.sp, color = ink, maxLines = 1)
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Outlined.Close, contentDescription = "取消标签筛选",
                    tint = ink, modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text("共 $count 篇", fontSize = 12.sp, color = if (palette.isDark) palette.hint else Color(0xFF75757D))
        }
    }
}
