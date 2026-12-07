package com.xiaobu.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

// 自定义编辑工具栏页（对照官方截图 G27–G29）。
// 没有独立路由，由 SettingsScreen 用子页面状态切换进入；onBack 为空时才用 nav.back()。
// 排序说明：官方为长按拖动排序；Compose 内实现可靠的纵向拖拽需要大量手势代码，
// 这里用每行的上移/下移按钮实现同样的排序结果（见 CONTRACT 硬约束：拿不准时选最简单可用的实现）。
val ToolbarDefaultOrder: List<String> = listOf(
    "font", "desc", "image", "todo", "remind", "table", "cloze",
    "quote", "tag", "link", "icon", "delete", "copy", "undo", "redo"
)

val ToolbarLabels: Map<String, String> = mapOf(
    "font" to "字体样式",
    "desc" to "描述",
    "image" to "图片",
    "todo" to "待办",
    "remind" to "日期提醒",
    "table" to "表格",
    "cloze" to "挖空",
    "quote" to "引用",
    "tag" to "标签",
    "link" to "链接",
    "icon" to "主题图标",
    "delete" to "删除",
    "copy" to "复制",
    "undo" to "撤销",
    "redo" to "重做"
)

/** 把保存的逗号分隔顺序还原为完整顺序：缺失的补默认、未知的丢弃。 */
fun resolveToolbarOrder(saved: String): List<String> {
    val savedList = saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }
    return (savedList + ToolbarDefaultOrder).distinct()
}

/** 把保存的隐藏 key 还原为列表。 */
fun resolveToolbarHidden(saved: String): List<String> =
    saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }

@Composable
fun ToolbarCustomizeScreen(nav: NavActions, onBack: (() -> Unit)? = null) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    var order by remember { mutableStateOf(resolveToolbarOrder(prefs.toolbarOrder.value)) }
    var hidden by remember { mutableStateOf(resolveToolbarHidden(prefs.toolbarHidden.value)) }
    var resetMsg by remember { mutableStateOf("") }

    fun persist(newOrder: List<String>, newHidden: List<String>) {
        order = newOrder
        hidden = newHidden
        prefs.setToolbarOrder(newOrder.joinToString(","))
        prefs.setToolbarHidden(newHidden.joinToString(","))
    }

    val visible = order.filter { it !in hidden }
    val hiddenItems = order.filter { it in hidden }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        SettingsTopBar(title = "自定义编辑工具栏", onBack = { onBack?.invoke() ?: nav.back() })
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = "使用上移 / 下移按钮调整顺序；点红色 ⊖ 可隐藏该按钮，隐藏后编辑器里不再显示；点 ⊕ 可恢复显示。",
                fontSize = 13.sp,
                color = palette.hint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            SettingsSectionLabel("一级菜单")
            visible.forEachIndexed { index, key ->
                ToolbarRow(
                    label = ToolbarLabels[key] ?: key,
                    showUp = index > 0,
                    showDown = index < visible.size - 1,
                    onHide = { persist(order, hidden + key) },
                    onUp = {
                        val list = visible.toMutableList()
                        val item = list.removeAt(index)
                        list.add(index - 1, item)
                        // 保持隐藏项仍在原相对位置：按新可见顺序重建完整顺序
                        persist(mergeOrder(list, hiddenItems), hidden)
                    },
                    onDown = {
                        val list = visible.toMutableList()
                        val item = list.removeAt(index)
                        list.add(index + 1, item)
                        persist(mergeOrder(list, hiddenItems), hidden)
                    }
                )
            }
            if (hiddenItems.isNotEmpty()) {
                SettingsSectionLabel("不显示")
                hiddenItems.forEach { key ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { persist(order, hidden - key) }) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = "恢复显示",
                                tint = XiaobuColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = ToolbarLabels[key] ?: key,
                            fontSize = 16.sp,
                            color = palette.hint,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = "已隐藏", fontSize = 13.sp, color = palette.hint)
                    }
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(start = 16.dp)
                            .background(palette.divider)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    persist(ToolbarDefaultOrder, emptyList())
                    resetMsg = "已恢复默认设置"
                },
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
            ) {
                Text("恢复默认设置", fontSize = 16.sp, color = Color.White)
            }
            if (resetMsg.isNotEmpty()) {
                Text(
                    text = resetMsg,
                    fontSize = 13.sp,
                    color = palette.hint,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private fun mergeOrder(visibleInOrder: List<String>, hiddenInOrder: List<String>): List<String> =
    visibleInOrder + hiddenInOrder

@Composable
private fun ToolbarRow(
    label: String,
    showUp: Boolean,
    showDown: Boolean,
    onHide: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onHide) {
            Icon(
                Icons.Filled.RemoveCircle,
                contentDescription = "隐藏",
                tint = XiaobuColors.Danger,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            fontSize = 16.sp,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onUp, enabled = showUp) {
            Icon(
                Icons.Filled.ArrowUpward,
                contentDescription = "上移",
                tint = if (showUp) palette.hint else palette.divider
            )
        }
        IconButton(onClick = onDown, enabled = showDown) {
            Icon(
                Icons.Filled.ArrowDownward,
                contentDescription = "下移",
                tint = if (showDown) palette.hint else palette.divider
            )
        }
        Icon(
            Icons.Filled.DragHandle,
            contentDescription = null,
            tint = palette.hint,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(start = 16.dp)
            .background(palette.divider)
    )
}
