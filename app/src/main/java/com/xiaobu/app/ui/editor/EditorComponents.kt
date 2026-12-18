package com.xiaobu.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.CheckGlyph
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 编辑器共用组件与树/导图布局算法。
// 约定：导图布局以 dp 为单位（Float），Compose 画布与 ExportUtil 的原生 Canvas
// 各自换算；节点宽按字数估算（中文约 0.85 em），上限 260dp，文字过长截断显示。

// ---------- 字体 / 行距映射（CONTRACT.md） ----------

/**
 * 官方字体大小（editor.html 的 outliner / outliner_medium / outliner_big）：
 * 默认 / 中号 / 大号 -> 节点正文 16 / 18 / 20sp。
 */
fun bodyFontSizeSp(fontSizePref: Int): Float = when (fontSizePref) {
    1 -> 18f
    2 -> 20f
    else -> 16f
}

/** 文档标题：默认 / 中号 / 大号 -> 24 / 26 / 28sp。 */
fun titleFontSizeSp(fontSizePref: Int): Float = when (fontSizePref) {
    1 -> 26f
    2 -> 28f
    else -> 24f
}

/** 行间距：默认 / 宽松（官方 spacing_normal 1.6em / spacing_large 1.8em，同比例换算到本地行高）。 */
fun lineHeightMultiplier(lineSpacingPref: Int): Float = when (lineSpacingPref) {
    1 -> 1.4f
    else -> 1.25f
}

/** 字体样式：0 跟随系统 1 衬线 2 等宽 3 手写。 */
fun fontFamilyOf(pref: Int): androidx.compose.ui.text.font.FontFamily? = when (pref) {
    1 -> androidx.compose.ui.text.font.FontFamily.Serif
    2 -> androidx.compose.ui.text.font.FontFamily.Monospace
    3 -> androidx.compose.ui.text.font.FontFamily.Cursive
    else -> null
}

/** 当前文档用的字体族（由「显示/功能设置」的字体样式决定）；null = 系统默认。 */
val LocalOutlineFontFamily = androidx.compose.runtime.compositionLocalOf<androidx.compose.ui.text.font.FontFamily?> { null }

fun formatRemindTime(ts: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(ts))

// ---------- 大纲树工具 ----------

/** 展平后的可见行：node + 层级 + 是否有子节点。 */
data class FlatNode(val node: Node, val depth: Int, val hasChildren: Boolean)

/** 同级子节点，按 order 排序。 */
fun childrenOf(all: List<Node>, parentId: String?): List<Node> =
    all.filter { it.parentId == parentId }.sortedBy { it.order }

/** 把节点树展平成可见行：折叠节点隐藏其子树；focusRootId 非空时只显示该主题子树。 */
fun flattenNodes(all: List<Node>, focusRootId: String?): List<FlatNode> {
    val out = mutableListOf<FlatNode>()
    // 一次按父节点分好组（原来每个节点都要把全部节点过滤 / 扫描一遍，节点一多就是 O(n²)）。
    val byParent = all.groupBy { it.parentId }.mapValues { (_, v) -> v.sortedBy { it.order } }
    fun walk(parentId: String?, depth: Int) {
        for (child in byParent[parentId].orEmpty()) {
            val hasChildren = byParent[child.id]?.isNotEmpty() == true
            out += FlatNode(child, depth, hasChildren)
            if (!child.collapsed) walk(child.id, depth + 1)
        }
    }
    if (focusRootId == null) {
        walk(null, 0)
    } else {
        val root = all.firstOrNull { it.id == focusRootId } ?: return out
        val hasChildren = byParent[root.id]?.isNotEmpty() == true
        out += FlatNode(root, 0, hasChildren)
        if (!root.collapsed) walk(root.id, 1)
    }
    return out
}

/** 从根到 focusId 的面包屑路径（含自身）。 */
fun breadcrumbOf(all: List<Node>, focusId: String): List<Node> {
    val path = mutableListOf<Node>()
    var cur = all.firstOrNull { it.id == focusId }
    while (cur != null) {
        path.add(0, cur)
        cur = all.firstOrNull { it.id == cur?.parentId }
    }
    return path
}

/** 某节点（含自身）的全部后代。 */
fun descendantsOf(all: List<Node>, id: String): List<Node> {
    val out = mutableListOf<Node>()
    var frontier = listOf(id)
    while (frontier.isNotEmpty()) {
        val children = all.filter { it.parentId in frontier }
        out += children
        frontier = children.map { it.id }
    }
    return out
}

// ---------- 表格 ----------

/** 表格数据：tableJson 格式 {"rows":[[...],[...]]}。 */
data class TableData(val rows: List<List<String>>) {
    companion object {
        val EMPTY = TableData(listOf(listOf("", ""), listOf("", "")))
    }
}

fun parseTable(json: String?): TableData {
    if (json.isNullOrBlank()) return TableData.EMPTY
    return try {
        val obj = org.json.JSONObject(json)
        val arr = obj.optJSONArray("rows") ?: return TableData.EMPTY
        val rows = mutableListOf<List<String>>()
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            val cells = mutableListOf<String>()
            for (j in 0 until row.length()) cells += row.optString(j, "")
            rows += cells
        }
        if (rows.isEmpty()) TableData.EMPTY else TableData(rows)
    } catch (e: Exception) {
        TableData.EMPTY
    }
}

fun tableToJson(data: TableData): String {
    val obj = org.json.JSONObject()
    val arr = org.json.JSONArray()
    for (row in data.rows) {
        val r = org.json.JSONArray()
        for (cell in row) r.put(cell)
        arr.put(r)
    }
    obj.put("rows", arr)
    return obj.toString()
}

// ---------- 导图布局 ----------

/** 导图主题（4 套）。nodeBg 为节点底色，line 为连线色，text 为节点文字色。 */
data class MindTheme(
    val name: String,
    val nodeBg: Color,
    val line: Color,
    val text: Color,
    val rootBg: Color
)

val MindMapThemes = listOf(
    MindTheme("默认紫", Color(0xFF5856D5), Color(0xFF5856D5), Color.White, Color(0xFF5856D5)),
    MindTheme("蓝", Color(0xFF3686FF), Color(0xFF3686FF), Color.White, Color(0xFF2B6CB0)),
    MindTheme("绿", Color(0xFF4EB434), Color(0xFF4EB434), Color.White, Color(0xFF2F7D32)),
    MindTheme("深色", Color(0xFF26282A), Color(0xFF75757D), Color.White, Color(0xFF16181A))
)

/** 导图中的一个节点框（dp 单位），isRoot 为文档标题中心节点。 */
data class MindNodeBox(
    val id: String,
    val node: Node?,
    val title: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val depth: Int,
    val parentId: String?,
    val hasChildren: Boolean,
    val isRoot: Boolean = false,
    val isImage: Boolean = false
)

private fun estimateNodeWidth(text: String, fontSizeSp: Float): Float {
    val len = text.length.coerceAtMost(18)
    return (26f + len * fontSizeSp * 0.85f).coerceIn(72f, 260f)
}

private fun estimateNodeHeight(node: Node?): Float =
    if (node?.imagePath != null) 64f else 46f

/**
 * 树形导图布局：horizontal=true 为横向（根在左，子向右展开），
 * false 为纵向（根在上，子向下展开）。折叠节点不展开其子树。
 * 返回全部可见框（含 id="__root__" 的文档标题中心节点）。
 */
fun layoutMindMap(
    rootTitle: String,
    all: List<Node>,
    horizontal: Boolean,
    fontSizeSp: Float,
    collapsedIds: Set<String> = emptySet()
): List<MindNodeBox> {
    val boxes = mutableListOf<MindNodeBox>()
    val rootW = estimateNodeWidth(rootTitle.ifBlank { "无标题" }, fontSizeSp + 2f)
    val rootH = 52f
    val gapMain = 64f // 父子间距
    val gapCross = 14f // 同级间距

    // 子树在交叉轴上占的尺寸（横向=高，纵向=宽）。
    fun subtreeCross(node: Node): Float {
        val kids = childrenOf(all, node.id)
        if (kids.isEmpty() || node.collapsed || collapsedIds.contains(node.id)) {
            return estimateNodeHeight(node)
        }
        var sum = 0f
        for (k in kids) sum += subtreeCross(k)
        return (sum + gapCross * (kids.size - 1)).coerceAtLeast(estimateNodeHeight(node))
    }

    fun layoutNode(node: Node, mainPos: Float, crossPos: Float, depth: Int, parentId: String?) {
        val w = estimateNodeWidth(node.text.ifBlank { "输入文字" }, fontSizeSp)
        val h = estimateNodeHeight(node)
        val kids = childrenOf(all, node.id)
        val expanded = kids.isNotEmpty() && !node.collapsed && !collapsedIds.contains(node.id)
        val (x, y) = if (horizontal) mainPos to crossPos else crossPos to mainPos
        boxes += MindNodeBox(
            id = node.id, node = node, title = node.text, x = x, y = y, w = w, h = h,
            depth = depth, parentId = parentId, hasChildren = kids.isNotEmpty(),
            isImage = node.imagePath != null
        )
        if (!expanded) return
        var childCross = crossPos + h / 2f -
            (kids.sumOf { subtreeCross(it).toDouble() }.toFloat() + gapCross * (kids.size - 1)) / 2f
        // 交叉轴居中：子树的中心对齐父节点中心
        val totalCross = kids.sumOf { subtreeCross(it).toDouble() }.toFloat() + gapCross * (kids.size - 1)
        childCross = crossPos + h / 2f - totalCross / 2f
        for (k in kids) {
            val kc = subtreeCross(k)
            val childMain = mainPos + (if (horizontal) w else h) + gapMain
            layoutNode(k, childMain, childCross, depth + 1, node.id)
            childCross += kc + gapCross
        }
    }

    // 根节点放在原点；顶级节点作为根的子节点布局。
    boxes += MindNodeBox(
        id = "__root__", node = null, title = rootTitle.ifBlank { "无标题" },
        x = 0f, y = 0f, w = rootW, h = rootH, depth = 0, parentId = null,
        hasChildren = childrenOf(all, null).isNotEmpty(), isRoot = true
    )
    val tops = childrenOf(all, null)
    if (tops.isNotEmpty()) {
        val totalCross = tops.sumOf { subtreeCross(it).toDouble() }.toFloat() + gapCross * (tops.size - 1)
        var cross = rootH / 2f - totalCross / 2f
        val main0 = (if (horizontal) rootW else rootH) + gapMain
        for (t in tops) {
            val tc = subtreeCross(t)
            layoutNode(t, main0, cross, 1, "__root__")
            cross += tc + gapCross
        }
    }
    return boxes
}

/** 导图全部框的外接矩形（dp），用于导出图片定尺寸。 */
fun mindMapBounds(boxes: List<MindNodeBox>): FloatArray {
    if (boxes.isEmpty()) return floatArrayOf(0f, 0f, 100f, 100f)
    val minX = boxes.minOf { it.x }
    val minY = boxes.minOf { it.y }
    val maxX = boxes.maxOf { it.x + it.w }
    val maxY = boxes.maxOf { it.y + it.h }
    return floatArrayOf(minX, minY, maxX, maxY)
}

// ---------- 共用小组件 ----------

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "确定",
    dismissText: String = "取消",
    danger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = palette.textSecond, fontSize = 15.sp) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmText,
                    color = if (danger) XiaobuColors.Danger else XiaobuColors.Primary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissText, color = palette.hint, fontSize = 15.sp) }
        },
        containerColor = palette.surface
    )
}

/**
 * 输入弹窗（对照 G19/090332 新建模板）：
 * 居中标题 + 下划线输入框 + 下方取消（黑）| 确认（紫）左右各半、中间竖分隔线。
 */
@Composable
fun TextInputDialog(
    title: String,
    initial: String = "",
    placeholder: String = "",
    singleLine: Boolean = true,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPalette.current
    var value by remember { mutableStateOf(initial) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .padding(top = 20.dp)
        ) {
            Text(
                title, color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            BasicTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = singleLine,
                textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                decorationBox = { inner ->
                    Column {
                        Box {
                            if (value.isEmpty()) Text(placeholder, color = palette.hint, fontSize = 16.sp)
                            inner()
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.divider))
                    }
                }
            )
            Spacer(Modifier.height(20.dp))
            Divider(color = palette.divider)
            Row(Modifier.fillMaxWidth().height(52.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("取消", color = palette.text, fontSize = 16.sp)
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(palette.divider))
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onConfirm(value.trim()) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("确定", color = XiaobuColors.Primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** 大纲圆点（幕布样式）：展开/无子节点为 8dp 小实心圆点；
 * 折叠且有子节点时，外有一圈 28dp 浅灰圆盘（对照 G9/G12）。 */
@Composable
fun NodeBullet(
    filled: Boolean,
    color: Color = XiaobuColors.TitleBlack,
    modifier: Modifier = Modifier,
    collapsed: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalPalette.current
    val m = if (onClick != null) modifier.clickable { onClick() } else modifier
    if (collapsed && filled) {
        Box(
            modifier = m.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(palette.capsuleBg)
            )
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    } else {
        Box(
            modifier = m
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/** 待办复选框（幕布样式）：方形描边框；勾选后填充品牌紫 + 白色对勾。 */
@Composable
fun TodoCheckbox(
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (checked) XiaobuColors.Primary else Color.Transparent)
            .border(
                1.5.dp,
                if (checked) XiaobuColors.Primary else palette.text,
                RoundedCornerShape(4.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            CheckGlyph(tint = Color.White, glyphSize = 16.dp)
        }
    }
}

/** 表格编辑器（弹窗内使用）：可编辑每个单元格，增删行列。 */
/**
 * 表格结构设置（对话框内，瘦身版）：只读预览网格 + 加减行列。
 * 单元格内容不在这里改（图一表格里直接输入）；预览只显示当前内容与形状（单行截断），
 * 点 +行/+列/−行/−列时预览立即跟着变，点保存后才写库、点取消恢复原样。
 * 格子单行，行高统一（旧版格子是无行数限制的输入框，字多换行会把一行撑高）。
 */
@Composable
fun TableEditor(
    initial: TableData,
    onChange: (TableData) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    var data by remember(initial) { mutableStateOf(initial) }
    fun commit(next: TableData) {
        data = next
        onChange(next)
    }
    Column(modifier = modifier) {
        // 只读预览：显示当前内容与形状，单行截断、行高统一。
        data.rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { cell ->
                    Box(
                        Modifier
                            .weight(1f)
                            .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(
                            cell.ifBlank { " " }, color = palette.text,
                            fontSize = 14.sp, maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = {
                val cols = data.rows.firstOrNull()?.size ?: 1
                commit(TableData(data.rows + listOf(List(cols) { "" })))
            }) { Text("+ 行", color = XiaobuColors.Primary) }
            TextButton(onClick = {
                commit(TableData(data.rows.map { it + "" }))
            }) { Text("+ 列", color = XiaobuColors.Primary) }
            TextButton(onClick = {
                if (data.rows.size > 1) commit(TableData(data.rows.dropLast(1)))
            }) { Text("− 行", color = palette.hint) }
            TextButton(onClick = {
                if ((data.rows.firstOrNull()?.size ?: 0) > 1) {
                    commit(TableData(data.rows.map { it.dropLast(1) }))
                }
            }) { Text("− 列", color = palette.hint) }
            Spacer(Modifier.width(4.dp))
        }
    }
}
