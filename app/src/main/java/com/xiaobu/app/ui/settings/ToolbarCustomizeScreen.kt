package com.xiaobu.app.ui.settings

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.FormatIndentDecrease
import androidx.compose.material.icons.outlined.FormatIndentIncrease
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Undo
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
    "quote", "tag", "link", "icon", "delete", "copy", "outdent", "indent"
)

/** 编辑器工具条默认隐藏项：日期提醒默认不在条上（对照 G9/G27）。 */
val ToolbarDefaultHidden: List<String> = listOf("remind")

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
    "indent" to "降级",
    "outdent" to "升级"
)

/** 把保存的逗号分隔顺序还原为完整顺序：缺失的补默认、未知的丢弃。 */
fun resolveToolbarOrder(saved: String): List<String> {
    val savedList = saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }
    return (savedList + ToolbarDefaultOrder).distinct()
}

/** 把保存的隐藏 key 还原为列表。 */
fun resolveToolbarHidden(saved: String): List<String> =
    saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }

/** 二级菜单（点 Aa 触发显示/隐藏）的 7 个按钮（对照 G27）。隐藏状态单独存
 *  SharedPreferences 键 toolbar_sub_hidden，不动 data/ 包。 */
private val SubMenuItems: List<Pair<String, String>> = listOf(
    "b" to "粗体",
    "i" to "斜体",
    "u" to "下划线",
    "strike" to "删除线",
    "highlight" to "荧光笔",
    "textcolor" to "文字颜色",
    "heading" to "标题"
)

@Composable
fun ToolbarCustomizeScreen(nav: NavActions, onBack: (() -> Unit)? = null) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    val context = LocalContext.current
    var order by remember { mutableStateOf(resolveToolbarOrder(prefs.toolbarOrder.value)) }
    var hidden by remember {
        mutableStateOf(
            if (prefs.toolbarOrder.value.isBlank() && prefs.toolbarHidden.value.isBlank()) {
                ToolbarDefaultHidden
            } else {
                resolveToolbarHidden(prefs.toolbarHidden.value)
            }
        )
    }
    var resetMsg by remember { mutableStateOf("") }
    // 二级菜单隐藏项（直接读 SharedPreferences，不改 Prefs.kt）
    val subPrefs = remember {
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
    }
    var subHidden by remember {
        mutableStateOf(
            subPrefs.getStringSet("toolbar_sub_hidden", emptySet())?.toList() ?: emptyList()
        )
    }

    fun persist(newOrder: List<String>, newHidden: List<String>) {
        order = newOrder
        hidden = newHidden
        prefs.setToolbarOrder(newOrder.joinToString(","))
        prefs.setToolbarHidden(newHidden.joinToString(","))
    }

    fun persistSub(newHidden: List<String>) {
        subHidden = newHidden
        subPrefs.edit().putStringSet("toolbar_sub_hidden", newHidden.toSet()).apply()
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
            DashedHintBox(
                text = "长按并拖动排序，二级菜单中的按钮可移入一级菜单，二级菜单中 Aa 按钮触发显示/隐藏；如果隐藏 Aa 按钮，则无法触发显示二级菜单。\n（本机版用每行右侧的上移 / 下移按钮调整顺序，效果相同；点红色 ⊖ 隐藏该按钮，点 ⊕ 恢复显示。）"
            )
            // ---- 二级菜单（通过点击 Aa 按钮触发显示/隐藏） ----
            SettingsSectionLabel("二级菜单（通过点击 Aa 按钮触发显示/隐藏）")
            SubMenuItems.forEach { (key, label) ->
                val isHidden = key in subHidden
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        persistSub(if (isHidden) subHidden - key else subHidden + key)
                    }) {
                        Icon(
                            if (isHidden) Icons.Filled.Add else Icons.Filled.RemoveCircle,
                            contentDescription = if (isHidden) "恢复显示" else "隐藏",
                            tint = if (isHidden) XiaobuColors.Primary else XiaobuColors.Danger,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    SubItemIcon(key)
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = label,
                        fontSize = 17.sp,
                        color = if (isHidden) palette.hint else palette.text,
                        modifier = Modifier.weight(1f)
                    )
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
            SettingsSectionLabel("一级菜单")
            visible.forEachIndexed { index, key ->
                ToolbarRow(
                    label = ToolbarLabels[key] ?: key,
                    iconKey = key,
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
            SettingsSectionLabel("不显示")
            if (hiddenItems.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .height(56.dp)
                )
            } else {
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
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = ToolbarLabels[key] ?: key,
                            fontSize = 15.sp,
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
                    persist(ToolbarDefaultOrder, ToolbarDefaultHidden)
                    persistSub(emptyList())
                    resetMsg = "已恢复默认设置"
                },
                colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("恢复默认设置", fontSize = 17.sp, color = Color.White)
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
    iconKey: String,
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
                modifier = Modifier.size(26.dp)
            )
        }
        ToolbarItemIcon(iconKey)
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = label,
            fontSize = 17.sp,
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

/** 一级菜单每行的图标（对照 G27/G28：Aa 用文字，其余用线框图标）。 */
@Composable
private fun ToolbarItemIcon(key: String) {
    val palette = LocalPalette.current
    val size = Modifier.size(20.dp)
    when (key) {
        "font" -> Text(
            text = "Aa", fontSize = 15.sp, fontWeight = FontWeight.Normal, color = palette.icon
        )
        "desc" -> DescGlyphIcon(tint = palette.icon)
        "image" -> Icon(Icons.Outlined.Image, null, tint = palette.icon, modifier = size)
        "todo" -> Icon(Icons.Outlined.CheckBox, null, tint = palette.icon, modifier = size)
        "remind" -> Icon(Icons.Outlined.AccessTime, null, tint = palette.icon, modifier = size)
        "table" -> Icon(Icons.Outlined.GridOn, null, tint = palette.icon, modifier = size)
        "cloze" -> Text(
            text = "[…]", fontSize = 14.sp, fontWeight = FontWeight.Normal, color = palette.icon
        )
        "quote" -> Text(
            text = "@", fontSize = 16.sp, fontWeight = FontWeight.Normal, color = palette.icon
        )
        "tag" -> Text(
            text = "#", fontSize = 16.sp, fontWeight = FontWeight.Normal, color = palette.icon
        )
        "link" -> Icon(Icons.Outlined.Link, null, tint = palette.icon, modifier = size)
        "icon" -> Icon(Icons.Outlined.EmojiEmotions, null, tint = palette.icon, modifier = size)
        "delete" -> Icon(Icons.Outlined.Delete, null, tint = palette.icon, modifier = size)
        "copy" -> Icon(Icons.Outlined.ContentCopy, null, tint = palette.icon, modifier = size)
        "indent" -> Icon(Icons.Outlined.FormatIndentIncrease, null, tint = palette.icon, modifier = size)
        "outdent" -> Icon(Icons.Outlined.FormatIndentDecrease, null, tint = palette.icon, modifier = size)
        "undo" -> Icon(Icons.Outlined.Undo, null, tint = palette.icon, modifier = size)
        "redo" -> Icon(Icons.Outlined.Redo, null, tint = palette.icon, modifier = size)
        else -> Icon(Icons.Outlined.FormatListBulleted, null, tint = palette.icon, modifier = size)
    }
}

/** 二级菜单每行的图标：样式类用文字字形（B/I/U/S/H1），荧光笔和文字颜色用图标/字母。 */
@Composable
private fun SubItemIcon(key: String) {
    val palette = LocalPalette.current
    when (key) {
        "b" -> Text(
            text = "B", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text
        )
        "i" -> Text(
            text = "I", fontSize = 16.sp, fontStyle = FontStyle.Italic, color = palette.text
        )
        "u" -> Text(
            text = "U", fontSize = 16.sp,
            textDecoration = TextDecoration.Underline, color = palette.text
        )
        "strike" -> Text(
            text = "S", fontSize = 17.sp,
            textDecoration = TextDecoration.LineThrough, color = palette.text
        )
        "highlight" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.Highlight, null, tint = palette.icon, modifier = Modifier.size(20.dp))
            Box(Modifier.size(20.dp, 2.dp).background(Color(0xFFFFEB3B)))
        }
        "textcolor" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "A", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.text)
            Box(Modifier.size(16.dp, 2.dp).background(Color(0xFFEF042A)))
        }
        "heading" -> Text(
            text = "H₁", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text
        )
        else -> Text(text = "Aa", fontSize = 16.sp, color = palette.text)
    }
}

/** 顶部虚线圆角提示框（对照 G27/G28）。 */
@Composable
private fun DashedHintBox(text: String) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawRoundRect(
                    color = palette.hint,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = stroke,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )
            }
            .padding(12.dp)
    ) {
        Text(text = text, fontSize = 13.sp, color = palette.hint)
    }
}

/** 描述图标：三横线，中间一行缩进（对照 G27；与编辑器同款）。 */
@Composable
private fun DescGlyphIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val stroke = 1.5.dp.toPx()
        drawLine(
            tint, Offset(size.width * 0.08f, size.height * 0.25f),
            Offset(size.width * 0.92f, size.height * 0.25f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        drawLine(
            tint, Offset(size.width * 0.35f, size.height * 0.5f),
            Offset(size.width * 0.92f, size.height * 0.5f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
        drawLine(
            tint, Offset(size.width * 0.08f, size.height * 0.75f),
            Offset(size.width * 0.92f, size.height * 0.75f),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
    }
}
