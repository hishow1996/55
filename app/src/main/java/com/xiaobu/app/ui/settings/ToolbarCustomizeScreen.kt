package com.xiaobu.app.ui.settings

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FormatIndentDecrease
import androidx.compose.material.icons.outlined.FormatIndentIncrease
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.xiaobu.app.App
import com.xiaobu.app.data.Prefs
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors

// ============================================================================
// 自定义编辑工具栏页。
// 版面、尺寸、颜色量自官方同机截图；交互逻辑对照官方当前页面（官方 4.3.3 包里该页的行为）：
//  * 三个分组：二级菜单 / 一级菜单 / 不显示（页面里按这个顺序排）。
//  * 红色减号：把按钮移到“不显示”末尾，并记住它原来在哪个分组；绿色加号：放回原分组末尾
//    （原分组不再允许时放回一级菜单；重进页面后记忆丢失，按默认分组放回）。
//  * 长按整行拖动排序，可以跨分组（含拖进“不显示”）；“不显示”里的行不能拖，只能点加号。
//  * 只有 7 个样式按钮（粗体/斜体/下划线/删除线/荧光笔/文字颜色/标题）能放进二级菜单；
//    拖其他按钮到二级菜单上时，二级菜单区域盖一层半透明遮罩并提示“当前按钮不支持移入二级菜单”，不会移入。
//  * 分组为空时显示空卡片（拖动时显示“拖动到此分区”）。
//  * 所有改动立即保存；“恢复默认设置”回到默认布局。
// 编辑器按这份布局显示：一级菜单可以出现样式按钮，二级菜单（Aa 面板）按这里的顺序显示。
// ============================================================================

val ToolbarDefaultOrder: List<String> = listOf(
    "font", "desc", "image", "todo", "remind", "table", "cloze",
    "quote", "tag", "link", "icon", "delete", "copy", "undo", "redo",
    "marker" // 列表标记（官方 editor_list_marker_popupwindow）：排在滚动条末尾，可在本页调整顺序或隐藏
)

/** 编辑器工具条默认隐藏项：日期提醒默认不在条上（对照 G9/G27）。 */
val ToolbarDefaultHidden: List<String> = listOf("remind")

/** 二级菜单（点 Aa 触发）默认的 7 个样式按钮，也是唯一能放进二级菜单的按钮。 */
val ToolbarSecondaryDefault: List<String> = listOf(
    "b", "i", "u", "strike", "highlight", "textcolor", "heading"
)

val ToolbarLabels: Map<String, String> = mapOf(
    "font" to "字体样式",
    "desc" to "描述",
    "image" to "图片",
    "todo" to "待办",
    "remind" to "日期提醒",
    "table" to "表格",
    "cloze" to "挖空",
    "quote" to "引用文档",
    "tag" to "标签",
    "link" to "链接",
    "icon" to "添加图标",
    "marker" to "列表标记",
    "delete" to "删除",
    "copy" to "复制",
    "undo" to "撤销",
    "redo" to "重做",
    "indent" to "降级",
    "outdent" to "升级",
    // 样式按钮：默认在二级菜单，可以拖进一级菜单
    "b" to "粗体",
    "i" to "斜体",
    "u" to "下划线",
    "strike" to "删除线",
    "highlight" to "荧光笔",
    "textcolor" to "文字颜色",
    "heading" to "标题"
)

/** 把保存的逗号分隔顺序还原为完整顺序：缺失的补默认、未知的丢弃。 */
fun resolveToolbarOrder(saved: String): List<String> {
    val savedList = saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }
    return (savedList + ToolbarDefaultOrder).distinct()
}

/** 把保存的隐藏 key 还原为列表。 */
fun resolveToolbarHidden(saved: String): List<String> =
    saved.split(",").map { it.trim() }.filter { it in ToolbarLabels }

private const val SUB_ORDER_KEY = "toolbar_sub_order"
private const val SUB_HIDDEN_KEY = "toolbar_sub_hidden" // 旧版：二级菜单里被隐藏的按钮

/**
 * 编辑器的二级菜单（Aa 面板）要显示的按钮，按顺序。
 * 新版保存的是“当前在二级菜单里的按钮列表”；没保存过就按默认 7 个减去旧版的隐藏项。
 */
fun loadSecondaryToolbarKeys(sp: SharedPreferences): List<String> {
    val saved = sp.getString(SUB_ORDER_KEY, null)
    if (saved != null) {
        return saved.split(",").map { it.trim() }
            .filter { it in ToolbarSecondaryDefault }.distinct()
    }
    val oldHidden = sp.getStringSet(SUB_HIDDEN_KEY, emptySet()) ?: emptySet()
    return ToolbarSecondaryDefault.filter { it !in oldHidden }
}

// ---------------------------------------------------------------------------
// 布局模型
// ---------------------------------------------------------------------------

private enum class Sec { PRIMARY, SECONDARY, HIDDEN }

private data class Layout(
    val primary: List<String>,
    val secondary: List<String>,
    val hidden: List<String>
) {
    fun list(sec: Sec) = when (sec) {
        Sec.PRIMARY -> primary
        Sec.SECONDARY -> secondary
        Sec.HIDDEN -> hidden
    }

    fun with(sec: Sec, keys: List<String>) = when (sec) {
        Sec.PRIMARY -> copy(primary = keys)
        Sec.SECONDARY -> copy(secondary = keys)
        Sec.HIDDEN -> copy(hidden = keys)
    }

    fun secOf(key: String): Sec = when (key) {
        in primary -> Sec.PRIMARY
        in secondary -> Sec.SECONDARY
        else -> Sec.HIDDEN
    }
}

private fun defaultLayout() = Layout(
    primary = ToolbarDefaultOrder.filter { it !in ToolbarDefaultHidden },
    secondary = ToolbarSecondaryDefault,
    hidden = ToolbarDefaultHidden
)

/** 从偏好还原布局：一级顺序 + 隐藏项沿用旧键；二级菜单顺序存 toolbar_sub_order。 */
private fun loadLayout(prefs: Prefs, sp: SharedPreferences): Layout {
    val orderStr = prefs.toolbarOrder.value
    val hiddenStr = prefs.toolbarHidden.value
    val untouchedPrimary = orderStr.isBlank() && hiddenStr.isBlank()
    val savedSub = sp.getString(SUB_ORDER_KEY, null)
    val hidden = LinkedHashSet<String>()
    if (untouchedPrimary) hidden.addAll(ToolbarDefaultHidden)
    else hidden.addAll(resolveToolbarHidden(hiddenStr))
    if (savedSub == null) {
        // 旧版只有“二级菜单里隐藏了哪些”，并入隐藏区
        (sp.getStringSet(SUB_HIDDEN_KEY, emptySet()) ?: emptySet())
            .filter { it in ToolbarSecondaryDefault }
            .forEach { hidden.add(it) }
    }
    val ordered = orderStr.split(",").map { it.trim() }.filter { it in ToolbarLabels }
    val primary = (ordered + ToolbarDefaultOrder.filter { it !in ordered })
        .distinct().filter { it !in hidden }
    val secondary = if (savedSub != null) {
        val s = savedSub.split(",").map { it.trim() }.filter { it in ToolbarSecondaryDefault }
        (s + ToolbarSecondaryDefault.filter { it !in s })
            .distinct().filter { it !in primary && it !in hidden }
    } else {
        ToolbarSecondaryDefault.filter { it !in primary && it !in hidden }
    }
    return Layout(primary, secondary, hidden.toList())
}

private fun saveLayout(prefs: Prefs, sp: SharedPreferences, l: Layout) {
    prefs.setToolbarOrder(l.primary.joinToString(","))
    prefs.setToolbarHidden(l.hidden.joinToString(","))
    sp.edit()
        .putString(SUB_ORDER_KEY, l.secondary.joinToString(","))
        // 旧键：不在二级菜单里的样式按钮（兼容旧版读取）
        .putStringSet(SUB_HIDDEN_KEY, ToolbarSecondaryDefault.filter { it !in l.secondary }.toSet())
        .apply()
}

private fun resetLayout(prefs: Prefs, sp: SharedPreferences) {
    prefs.setToolbarOrder("")
    prefs.setToolbarHidden("")
    sp.edit().remove(SUB_ORDER_KEY).putStringSet(SUB_HIDDEN_KEY, emptySet()).apply()
}

// ---------------------------------------------------------------------------
// 列表行模型
// ---------------------------------------------------------------------------

private enum class Pos { SINGLE, TOP, MIDDLE, BOTTOM }

private sealed interface LRow {
    val key: String

    object Hint : LRow {
        override val key = "hint"
    }

    data class Header(val sec: Sec) : LRow {
        override val key get() = "hdr_${sec.name}"
    }

    data class Item(val id: String, val sec: Sec, val pos: Pos) : LRow {
        override val key get() = "item_$id"
    }

    data class Empty(val sec: Sec) : LRow {
        override val key get() = "empty_${sec.name}"
    }

    object Reset : LRow {
        override val key = "reset"
    }
}

private fun buildRows(l: Layout): List<LRow> = buildList {
    add(LRow.Hint)
    for (sec in listOf(Sec.SECONDARY, Sec.PRIMARY, Sec.HIDDEN)) {
        add(LRow.Header(sec))
        val keys = l.list(sec)
        if (keys.isEmpty()) {
            add(LRow.Empty(sec))
        } else {
            keys.forEachIndexed { i, k ->
                val pos = when {
                    keys.size == 1 -> Pos.SINGLE
                    i == 0 -> Pos.TOP
                    i == keys.size - 1 -> Pos.BOTTOM
                    else -> Pos.MIDDLE
                }
                add(LRow.Item(k, sec, pos))
            }
        }
    }
    add(LRow.Reset)
}

private fun posShape(pos: Pos): Shape = when (pos) {
    Pos.SINGLE -> RoundedCornerShape(12.dp)
    Pos.TOP -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    Pos.MIDDLE -> RectangleShape
    Pos.BOTTOM -> RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
}

private val HintText = "长按并拖动排序，二级菜单中的按钮可移入一级菜单；\n" +
    "二级菜单由 Aa 按钮触发，如果隐藏 Aa 按钮，则无法触发显示二级菜单；"

private fun secTitle(sec: Sec) = when (sec) {
    Sec.SECONDARY -> "二级菜单（通过点击 Aa 按钮触发显示/隐藏）"
    Sec.PRIMARY -> "一级菜单"
    Sec.HIDDEN -> "不显示"
}

// ---------------------------------------------------------------------------
// 页面
// ---------------------------------------------------------------------------

@Composable
fun ToolbarCustomizeScreen(nav: NavActions, onBack: (() -> Unit)? = null) {
    val palette = LocalPalette.current
    val prefs = App.repo.prefs
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val sp = remember { context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE) }

    var layout by remember { mutableStateOf(loadLayout(prefs, sp)) }
    val layoutState = rememberUpdatedState(layout)
    // 红减号隐藏时记住原分组（只在本次进入页面期间有效，同官方）
    val origin = remember { mutableMapOf<String, Sec>() }
    val listState = rememberLazyListState()

    var dragId by remember { mutableStateOf<String?>(null) }
    var dragStartTop by remember { mutableStateOf(0f) }
    var dragTotal by remember { mutableStateOf(0f) }
    var invalidHover by remember { mutableStateOf(false) }

    val pageBg = if (palette.isDark) palette.bg else Color(0xFFF7F7F7)
    val rows = remember(layout) { buildRows(layout) }

    fun defaultSec(key: String) =
        if (key in ToolbarSecondaryDefault) Sec.SECONDARY else Sec.PRIMARY

    fun hide(key: String) {
        val l = layoutState.value
        val from = l.secOf(key)
        if (from == Sec.HIDDEN) return
        origin[key] = from
        val nl = l.with(from, l.list(from) - key).let { it.copy(hidden = it.hidden + key) }
        layout = nl
        saveLayout(prefs, sp, nl)
    }

    fun restore(key: String) {
        val l = layoutState.value
        if (l.secOf(key) != Sec.HIDDEN) return
        var target = origin.remove(key) ?: defaultSec(key)
        if (target == Sec.SECONDARY && key !in ToolbarSecondaryDefault) target = Sec.PRIMARY
        val nl = l.copy(hidden = l.hidden - key).let { it.with(target, it.list(target) + key) }
        layout = nl
        saveLayout(prefs, sp, nl)
    }

    fun dragMove() {
        val id = dragId ?: return
        val li = listState.layoutInfo
        val info = li.visibleItemsInfo
        val me = info.firstOrNull { it.key == "item_$id" } ?: return
        val center = dragStartTop + dragTotal + me.size / 2f
        // 靠近上下边缘时自动滚动
        val edge = with(density) { 56.dp.toPx() }
        if (center < li.viewportStartOffset + edge) listState.dispatchRawDelta(-18f)
        else if (center > li.viewportEndOffset - edge) listState.dispatchRawDelta(18f)
        val hit = info.firstOrNull {
            it.key != me.key && center >= it.offset && center < it.offset + it.size
        } ?: return
        val l = layoutState.value
        val flat = buildRows(l)
        val target = flat.firstOrNull { it.key == hit.key }
        val toSec = when (target) {
            is LRow.Item -> target.sec
            is LRow.Empty -> target.sec
            else -> { invalidHover = false; return } // 分组标题 / 说明 / 按钮：不处理
        }
        // 只有样式按钮能进二级菜单；其他的拒绝并显示遮罩提示
        if (toSec == Sec.SECONDARY && id !in ToolbarSecondaryDefault) {
            invalidHover = true
            return
        }
        invalidHover = false
        val fromSec = l.secOf(id)
        val fromIdx = flat.indexOfFirst { it is LRow.Item && it.id == id }
        val tIdx = flat.indexOf(target)
        val src = l.list(fromSec) - id
        val dst = if (toSec == fromSec) src else l.list(toSec)
        val ins = when (target) {
            is LRow.Item -> {
                val i = dst.indexOf(target.id)
                if (i < 0) dst.size else if (tIdx > fromIdx) i + 1 else i
            }
            else -> 0
        }.coerceIn(0, dst.size)
        val newDst = dst.toMutableList().also { it.add(ins, id) }
        val nl = if (toSec == fromSec) l.with(fromSec, newDst)
        else l.with(fromSec, src).with(toSec, newDst)
        layout = nl
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        ToolbarTopBar(title = "自定义编辑工具栏", onBack = { onBack?.invoke() ?: nav.back() })
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 15.dp, bottom = 45.dp)
        ) {
            items(rows, key = { it.key }) { row ->
                when (row) {
                    is LRow.Hint -> DashedHintBox(HintText)
                    is LRow.Header -> Text(
                        text = secTitle(row.sec),
                        fontSize = 12.sp,
                        color = if (palette.isDark) palette.text else Color(0xFF1D1D1F),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 30.dp, end = 15.dp, top = 21.5.dp, bottom = 6.8.dp)
                    )
                    is LRow.Empty -> EmptyCard(showHint = dragId != null)
                    is LRow.Reset -> Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp, end = 15.dp, top = 15.3.dp)
                            .height(48.dp)
                            .background(XiaobuColors.Primary, RoundedCornerShape(100.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                resetLayout(prefs, sp)
                                origin.clear()
                                layout = defaultLayout()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "恢复默认设置", fontSize = 16.sp,
                            fontWeight = FontWeight.Medium, color = Color.White
                        )
                    }
                    is LRow.Item -> {
                        val isDragging = dragId == row.id
                        val overlay = invalidHover && row.sec == Sec.SECONDARY
                        val l = layoutState.value
                        val secKeys = l.list(row.sec)
                        ItemRow(
                            id = row.id,
                            sec = row.sec,
                            pos = row.pos,
                            isDragging = isDragging,
                            invalidOverlay = overlay,
                            showOverlayText = overlay && secKeys.size / 2 == secKeys.indexOf(row.id),
                            offsetY = {
                                if (isDragging) {
                                    val cur = listState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { it.key == row.key }?.offset
                                    if (cur != null) dragStartTop + dragTotal - cur else 0f
                                } else 0f
                            },
                            onToggle = { if (row.sec == Sec.HIDDEN) restore(row.id) else hide(row.id) },
                            onDragStart = {
                                val cur = listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.key == row.key }?.offset
                                if (cur != null) {
                                    dragId = row.id
                                    dragStartTop = cur.toFloat()
                                    dragTotal = 0f
                                    invalidHover = false
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            },
                            onDrag = { dy ->
                                if (dragId == row.id) {
                                    dragTotal += dy
                                    dragMove()
                                }
                            },
                            onDragEnd = {
                                if (dragId == row.id) {
                                    dragId = null
                                    invalidHover = false
                                    saveLayout(prefs, sp, layoutState.value)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 组件
// ---------------------------------------------------------------------------

/** 顶栏：标题 16sp 加粗居中，返回箭头墨迹 14dp、离左缘 22dp（官方实测；比通用设置顶栏小一号）。 */
@Composable
private fun ToolbarTopBar(title: String, onBack: () -> Unit) {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 5.dp)
                .size(48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            ArrowBackGlyph(tint = palette.icon, glyphSize = 17.5.dp)
        }
    }
}

/** 顶部虚线圆角说明框：0.5dp #DBDBDC 虚线（2dp 实 / 2dp 空）、圆角 12dp、内边距 15dp，文字 12sp 行高 21sp #797B7C。 */
@Composable
private fun DashedHintBox(text: String) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .drawBehind {
                drawRoundRect(
                    color = if (palette.isDark) palette.divider else Color(0xFFDBDBDC),
                    size = size,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = 0.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(2.dp.toPx(), 2.dp.toPx()), 0f
                        )
                    )
                )
            }
            .padding(15.dp)
    ) {
        Text(
            text = text, fontSize = 12.sp, lineHeight = 21.sp,
            color = if (palette.isDark) palette.hint else Color(0xFF797B7C)
        )
    }
}

/** 分组为空：一张 44dp 高的空白卡；拖动时显示“拖动到此分区”。 */
@Composable
private fun EmptyCard(showHint: Boolean) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(44.dp)
            .background(if (palette.isDark) palette.surface else Color.White, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (showHint) {
            Text("拖动到此分区", fontSize = 14.sp, color = if (palette.isDark) palette.hint else Color(0xFF797B7C))
        }
    }
}

/**
 * 一行：红色减号（隐藏区里是绿色加号）+ 图标 + 名称 + 拖动把手（隐藏区没有把手、不能拖）。
 * 行高 44dp；减号 / 把手中心离卡片左 / 右缘 25dp；名称起点离卡片左缘 73.7dp；名称 14sp。
 */
@Composable
private fun ItemRow(
    id: String,
    sec: Sec,
    pos: Pos,
    isDragging: Boolean,
    invalidOverlay: Boolean,
    showOverlayText: Boolean,
    offsetY: () -> Float,
    onToggle: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val palette = LocalPalette.current
    val shape = posShape(pos)
    val hiddenRow = sec == Sec.HIDDEN
    val cardColor = if (palette.isDark) palette.surface else Color.White
    val label = ToolbarLabels[id] ?: id
    val textColor = if (hiddenRow) {
        if (palette.isDark) palette.hint else Color(0xFF797B7C)
    } else if (palette.isDark) palette.text else Color(0xFF1D1D1F)
    val onDragStartS by rememberUpdatedState(onDragStart)
    val onDragS by rememberUpdatedState(onDrag)
    val onDragEndS by rememberUpdatedState(onDragEnd)
    val shadowPx = with(LocalDensity.current) { 8.dp.toPx() }

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer {
                this.translationY = offsetY()
                if (isDragging) {
                    shadowElevation = shadowPx
                    this.shape = RoundedCornerShape(12.dp)
                    clip = false
                }
            }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(cardColor, if (isDragging) RoundedCornerShape(12.dp) else shape)
                .then(
                    if (hiddenRow) Modifier
                    else Modifier.pointerInput(id) {
                        // 长按整行开始拖动（官方：长按并拖动排序）
                        detectDragGesturesAfterLongPress(
                            onDragStart = { onDragStartS() },
                            onDrag = { change, amount ->
                                change.consume()
                                onDragS(amount.y)
                            },
                            onDragEnd = { onDragEndS() },
                            onDragCancel = { onDragEndS() }
                        )
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .padding(start = 5.dp)
                    .size(40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggle
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (hiddenRow) PlusDot() else MinusDot()
            }
            Box(Modifier.width(23.4.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.wrapContentSize(Alignment.Center, unbounded = true)) {
                    KeyIcon(id, hiddenRow)
                }
            }
            Spacer(Modifier.width(5.3.dp))
            Text(
                text = label, fontSize = 14.sp, color = textColor,
                modifier = Modifier.weight(1f)
            )
            if (!hiddenRow) {
                Box(Modifier.padding(end = 5.dp).size(40.dp), contentAlignment = Alignment.Center) {
                    DragHandle()
                }
            } else {
                Spacer(Modifier.width(45.dp))
            }
        }
        if (invalidOverlay) {
            // 拖了不能进二级菜单的按钮：二级菜单区域盖半透明遮罩 + 居中提示（官方）
            Box(
                Modifier
                    .matchParentSizeCompat()
                    .background(Color(0xEBF7F7F7), shape),
                contentAlignment = Alignment.Center
            ) {
                if (showOverlayText) {
                    Text(
                        "当前按钮不支持移入二级菜单", fontSize = 16.sp,
                        fontWeight = FontWeight.Medium, color = Color(0xFF1D1D1F),
                        textAlign = TextAlign.Center, maxLines = 1,
                        modifier = Modifier.wrapContentSize(Alignment.Center, unbounded = true)
                    )
                }
            }
        }
    }
}

/** Box 内铺满父尺寸（不依赖 BoxScope 之外的 API）。 */
private fun Modifier.matchParentSizeCompat(): Modifier = this.then(Modifier.fillMaxWidth().height(44.dp))

/** 红色减号：16dp 红圆 #F4193C + 白色横杠（20dp 画布，同官方矢量图）。 */
@Composable
private fun MinusDot() {
    Canvas(Modifier.size(20.dp)) {
        drawCircle(Color(0xFFF4193C), radius = 8.dp.toPx(), center = center)
        drawRect(
            Color.White,
            topLeft = Offset(6.dp.toPx(), 9.25.dp.toPx()),
            size = Size(8.dp.toPx(), 1.5.dp.toPx())
        )
    }
}

/** 绿色加号：#4EB434 圆 + 白色十字（同官方矢量图）。 */
@Composable
private fun PlusDot() {
    Canvas(Modifier.size(20.dp)) {
        val green = Color(0xFF4EB434)
        drawCircle(green, radius = 8.33.dp.toPx(), center = center)
        val w = 1.25.dp.toPx()
        drawLine(Color.White, Offset(6.666.dp.toPx(), 10.dp.toPx()), Offset(13.333.dp.toPx(), 10.dp.toPx()), w, StrokeCap.Round)
        drawLine(Color.White, Offset(10.dp.toPx(), 6.667.dp.toPx()), Offset(10.dp.toPx(), 13.333.dp.toPx()), w, StrokeCap.Round)
    }
}

/** 拖动把手：三条横线（x 5-15、y 6/10/14、线宽 1.2、#C7C7CC，同官方矢量图）。 */
@Composable
private fun DragHandle() {
    Canvas(Modifier.size(20.dp)) {
        val c = Color(0xFFC7C7CC)
        val w = 1.2.dp.toPx()
        for (y in listOf(6f, 10f, 14f)) {
            drawLine(c, Offset(5.dp.toPx(), y.dp.toPx()), Offset(15.dp.toPx(), y.dp.toPx()), w, StrokeCap.Round)
        }
    }
}

/** 行图标：样式按钮用文字字形，其余用线框图标；隐藏区里整体变灰。 */
@Composable
private fun KeyIcon(key: String, dim: Boolean) {
    val palette = LocalPalette.current
    val ink = if (dim) (if (palette.isDark) palette.hint else Color(0xFF797B7C)) else palette.icon
    val size = Modifier.size(20.dp)
    when (key) {
        "font" -> Text("Aa", fontSize = 15.sp, color = ink)
        "desc" -> DescGlyphIcon(tint = ink)
        "image" -> Icon(Icons.Outlined.Image, null, tint = ink, modifier = size)
        "todo" -> Icon(Icons.Outlined.CheckBox, null, tint = ink, modifier = size)
        "remind" -> Icon(Icons.Outlined.AccessTime, null, tint = ink, modifier = size)
        "table" -> Icon(Icons.Outlined.GridOn, null, tint = ink, modifier = size)
        "cloze" -> Text("[…]", fontSize = 14.sp, color = ink)
        "quote" -> Icon(Icons.Outlined.AlternateEmail, null, tint = ink, modifier = size)
        "tag" -> Text("#", fontSize = 16.sp, color = ink)
        "link" -> Icon(Icons.Outlined.Link, null, tint = ink, modifier = size)
        "icon" -> Icon(Icons.Outlined.EmojiEmotions, null, tint = ink, modifier = size)
        "marker" -> Icon(Icons.Outlined.FormatListNumbered, null, tint = ink, modifier = size)
        "delete" -> Icon(Icons.Outlined.Delete, null, tint = ink, modifier = size)
        "copy" -> Icon(Icons.Outlined.ContentCopy, null, tint = ink, modifier = size)
        "indent" -> Icon(Icons.Outlined.FormatIndentIncrease, null, tint = ink, modifier = size)
        "outdent" -> Icon(Icons.Outlined.FormatIndentDecrease, null, tint = ink, modifier = size)
        "undo" -> Icon(Icons.Outlined.Undo, null, tint = ink, modifier = size)
        "redo" -> Icon(Icons.Outlined.Redo, null, tint = ink, modifier = size)
        "b" -> Text("B", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ink)
        "i" -> Text("I", fontSize = 16.sp, fontStyle = FontStyle.Italic, color = ink)
        "u" -> Text("U", fontSize = 16.sp, textDecoration = TextDecoration.Underline, color = ink)
        "strike" -> Text("S", fontSize = 17.sp, textDecoration = TextDecoration.LineThrough, color = ink)
        "highlight" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.Highlight, null, tint = ink, modifier = size)
            Box(Modifier.size(20.dp, 2.dp).background(Color(0xFFFFEB3B)))
        }
        "textcolor" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("A", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ink)
            Box(Modifier.size(16.dp, 2.dp).background(Color(0xFFEF042A)))
        }
        "heading" -> Text("H₁", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ink)
        else -> Icon(Icons.Outlined.FormatListBulleted, null, tint = ink, modifier = size)
    }
}

/** 描述图标：三横线，中间一行缩进（与编辑器同款）。 */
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
