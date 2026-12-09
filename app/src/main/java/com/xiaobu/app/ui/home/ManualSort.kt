@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.xiaobu.app.ui.home

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.data.Doc
import com.xiaobu.app.ui.DocFilledGlyph
import com.xiaobu.app.ui.FolderFilledGlyph
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

/** 首页排序方式的持久化：0=按编辑时间 1=按标题 2=按创建时间 3=自定义排序。 */
object HomeSortPref {
    private const val KEY = "home_sort_mode"

    fun get(context: Context): Int =
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE).getInt(KEY, 0)

    fun set(context: Context, value: Int) {
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
            .edit().putInt(KEY, value).apply()
    }
}

/**
 * 自定义排序面板（对照官方排序菜单的“自定义排序”：底部面板 + 每条一行）。
 * 官方为长按拖动排序；这里用每行的上移 / 下移按钮实现同样的排序结果
 * （与“自定义编辑工具栏”页同一做法，见 CONTRACT 硬约束：拿不准时选最简单可用的实现）。
 * 文件夹与文档各排各的（首页始终文件夹在前）。
 */
@Composable
fun ManualSortSheet(initial: List<Doc>, onDismiss: () -> Unit, onSave: (List<Doc>) -> Unit) {
    val palette = LocalPalette.current
    val sheetBg = if (palette.isDark) palette.surface else Color(0xFFF7F7F7)
    var order by remember { mutableStateOf(initial) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            MenuSheetHeader(title = "自定义排序", onDismiss = onDismiss)
            Text(
                "文件夹和文档分别排序。点上下箭头调整位置，保存后首页按此顺序显示。",
                fontSize = 12.sp, color = palette.hint,
                modifier = Modifier.padding(horizontal = 18.dp).padding(bottom = 12.dp)
            )
            Column(
                Modifier
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface)
                    .heightIn(max = 420.dp)
            ) {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    itemsIndexed(order, key = { _, d -> d.id }) { idx, d ->
                        val prevSame = idx > 0 && order[idx - 1].isFolder == d.isFolder
                        val nextSame = idx < order.lastIndex && order[idx + 1].isFolder == d.isFolder
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (d.isFolder) FolderFilledGlyph(tint = XiaobuColors.Primary)
                            else DocFilledGlyph(tint = palette.icon)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                d.title.ifBlank { if (d.isFolder) "文件夹" else "无标题" },
                                fontSize = 15.sp, color = palette.text, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.Outlined.KeyboardArrowUp, contentDescription = "上移",
                                tint = if (prevSame) palette.icon else palette.hint.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = prevSame) {
                                        order = order.toMutableList().apply {
                                            val o = removeAt(idx); add(idx - 1, o)
                                        }
                                    }
                                    .padding(8.dp)
                            )
                            Icon(
                                Icons.Outlined.KeyboardArrowDown, contentDescription = "下移",
                                tint = if (nextSame) palette.icon else palette.hint.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = nextSame) {
                                        order = order.toMutableList().apply {
                                            val o = removeAt(idx); add(idx + 1, o)
                                        }
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) { Text("取消", color = palette.hint, fontSize = 15.sp) }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { onSave(order) },
                    colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                    shape = RoundedCornerShape(23.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("保存排序", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
