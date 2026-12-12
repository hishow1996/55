package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.formatEditTime
import kotlinx.coroutines.delay

/** 一次行内联想请求：在哪个节点、用哪个触发符（'@' 引用文档 / '#' 标签）。token 每次递增，触发协程用。 */
data class MentionReq(val nodeId: String, val kind: Char, val token: Int)

/** 选中联想项后的提交：行内编辑框据此删掉“@查询词”，再把结果写到节点。 */
data class MentionCommit(val nodeId: String, val kind: Char, val value: String, val token: Int)

/**
 * 官方行内联想面板（editor_at_tag_panel_layout）：贴在键盘上方，白底、上圆角 8dp，
 * 顶部 40×4dp 灰色拖动条，内容左右 13dp、顶部 5dp；列表随正文里 @ / # 之后打的字实时过滤。
 * 与官方的区别：官方把联想结果插成正文里的行内片段，我们的引用 / 标签是节点级字段，
 * 所以选中后写到该节点，并把 “@查询词” 从正文里删掉。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InlineMentionPanel(
    kind: Char,
    query: String,
    excludeDocId: String,
    onPickDoc: (String) -> Unit,
    onPickTag: (String) -> Unit
) {
    val palette = LocalPalette.current
    val repo = App.repo
    val q = query.trim()
    var docs by remember { mutableStateOf<List<Doc>>(emptyList()) }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(kind, q) {
        delay(80)
        if (kind == '@') docs = repo.docsForPicker(q).filter { it.id != excludeDocId }
        else tags = repo.allTags()
    }
    val bg = if (palette.isDark) palette.surface else Color.White
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(bg)
    ) {
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 6.dp)
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (palette.isDark) palette.divider else Color(0xFFD1D1D6))
        )
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 13.dp, end = 13.dp, top = 5.dp)
                .heightIn(max = 220.dp)
        ) {
            if (kind == '@') {
                if (docs.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
                        Text("没有找到相关文档", fontSize = 12.sp, color = OfficialColors.Hint2)
                    }
                } else {
                    LazyColumn(Modifier.fillMaxWidth()) {
                        items(docs, key = { it.id }) { d ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onPickDoc(d.id) }
                                    .padding(start = 2.dp, top = 6.dp, bottom = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Description, contentDescription = null,
                                        tint = palette.icon, modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        d.title.ifBlank { "无标题" }, fontSize = 14.sp,
                                        color = if (palette.isDark) palette.text else OfficialColors.Ref,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(end = 49.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 32.dp, end = 10.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Description, contentDescription = null,
                                        tint = if (palette.isDark) palette.hint else Color(0xFFB2B3B4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        "编辑于 ${formatEditTime(d.updatedAt)}", fontSize = 12.sp,
                                        color = if (palette.isDark) palette.hint else Color(0xFFB2B3B4), maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val shown = tags.filter { q.isEmpty() || it.contains(q, ignoreCase = true) }
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        for (t in shown) {
                            Box(
                                Modifier
                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                                    .height(29.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg)
                                    .clickable { onPickTag(t) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "#$t", fontSize = 12.sp, maxLines = 1,
                                    color = if (palette.isDark) palette.text else Color(0xFF47494B)
                                )
                            }
                        }
                        if (q.isNotEmpty() && tags.none { it.equals(q, ignoreCase = true) }) {
                            Box(
                                Modifier
                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                                    .height(29.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(if (palette.isDark) palette.capsuleBg else OfficialColors.ChipBg)
                                    .clickable { onPickTag(q) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("新建 #$q", fontSize = 12.sp, color = XiaobuColors.Primary, maxLines = 1)
                            }
                        }
                    }
                    if (shown.isEmpty() && q.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
                            Text("还没有标签，直接输入即可新建", fontSize = 12.sp, color = OfficialColors.Hint2)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
