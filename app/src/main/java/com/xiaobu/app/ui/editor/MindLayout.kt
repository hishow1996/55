package com.xiaobu.app.ui.editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.xiaobu.app.data.Node
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** 导图中心主题（文档标题）的节点 id。 */
const val MIND_ROOT_ID = "__root__"

/** 一个主题框，坐标单位 px（布局空间，未缩放）。out：折叠标记 / 添加徽章所在的外侧 0右 1左 2下 3上。 */
class MBox(
    val id: String,
    val node: Node?,
    val level: Int,
    val text: String,
    val textLayout: TextLayoutResult,
    val fontPx: Float,
    val padX: Float,
    val padY: Float,
    val radius: Float,
    val w: Float,
    val h: Float
) {
    var x = 0f
    var y = 0f
    val kids = ArrayList<MBox>()
    var out = 0
    var hidden = 0
    var countLayout: TextLayoutResult? = null

    // ---- 富内容（样式 / 待办 / 描述 / 图片 / 表格），坐标均相对主题框左上角 ----
    var placeholder = false
    var titleDx = 0f
    var titleDy = 0f
    /** 标题区（不含待办框）可用宽度；行内编辑框按它摆放。 */
    var titleAvailW = 0f
    /** 标题区左边缘（含待办框占位）。 */
    var titleAreaDx = 0f
    var todo = 0            // 0 无 1 未完成 2 已完成
    var todoSize = 0f
    var todoDx = 0f
    var todoDy = 0f
    var descLayout: TextLayoutResult? = null
    var descDx = 0f
    var descDy = 0f
    var imgPath: String? = null
    var imgDx = 0f
    var imgDy = 0f
    var imgW = 0f
    var imgH = 0f
    var table: MTable? = null
    var tableDx = 0f
    var tableDy = 0f
    val cx: Float get() = x + w / 2f
    val cy: Float get() = y + h / 2f
    val right: Float get() = x + w
    val bottom: Float get() = y + h
}

/** 主题里的小表格：每格单行文字，列宽 / 行高取最大值。 */
class MTable(
    val colW: List<Float>,
    val rowH: List<Float>,
    val cells: List<List<TextLayoutResult>>,
    val w: Float,
    val h: Float,
    val pad: Float
)

class MSumBox(
    val summary: MSummary,
    val textLayout: TextLayoutResult,
    val fontPx: Float,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val radius: Float
)

class MLinkGeom(
    val link: MLink,
    val path: Path,
    val mid: Offset,
    val end: Offset,
    val dirX: Float,
    val dirY: Float
)

class MLayout(
    val boxes: List<MBox>,
    val lines: List<Path>,
    val sums: List<MSumBox>,
    val sumPaths: List<Path>,
    val links: List<MLinkGeom>,
    val bounds: Rect
)

/** 单层级度量，单位 dp（= 官方 css px × 0.45）。gap=父→子距离，cm=同级间距，radius=0 表示胶囊。 */
private class LM(
    val font: Float,
    val padX: Float,
    val padY: Float,
    val radius: Float,
    val gap: Float,
    val cm: Float
)

private fun metricOf(shape: Int, level: Int): LM {
    val l = if (level >= 2) 2 else level
    return when (shape) {
        1 -> when (l) {
            0 -> LM(9.9f, 10.8f, 5.4f, 3.6f, 35.1f, 7.2f)
            1 -> LM(8.1f, 8.1f, 3.6f, 3.6f, 15.3f, 4.5f)
            else -> LM(7.2f, 2.3f, 1.2f, 2.7f, 15.3f, 4.5f)
        }
        2 -> when (l) {
            0 -> LM(9.9f, 10.8f, 5.4f, 0f, 35.1f, 7.2f)
            1 -> LM(8.1f, 10.8f, 5.4f, 0f, 15.3f, 4.5f)
            else -> LM(7.2f, 10.8f, 5.4f, 0f, 15.3f, 4.5f)
        }
        else -> when (l) {
            0 -> LM(11.5f, 9.8f, 8.2f, 5.4f, 39.6f, 16.2f)
            1 -> LM(8.0f, 7.6f, 5.9f, 5.4f, 35.1f, 10.8f)
            else -> LM(6.5f, 6.8f, 4.1f, 4.1f, 21.6f, 8.1f)
        }
    }
}

/**
 * 按官方 9 种结构排布主题。所有尺寸先按 dp 写好再乘 density，输出 px。
 * 折叠的主题不展开子树（hidden=被收起的后代数）。
 */
fun buildMindLayout(
    density: Density,
    measurer: TextMeasurer,
    docTitle: String,
    all: List<Node>,
    style: MindStyle,
    extras: MindExtras,
    /** 图片相对路径 → 像素宽高（已解码过的），没有时按 4:3 占位。 */
    imageSize: (String) -> Pair<Int, Int>? = { null },
    /** 正在行内编辑描述的主题：即使还没有描述也给它留出一行（显示“添加描述”）。 */
    descEditId: String? = null,
    /** 显示设置：描述显示样式 0 第一行 / 1 全显示 / 2 全隐藏；图片显示 大图 / 缩略图；字体样式。 */
    descMode: Int = 1,
    bigImage: Boolean = true,
    family: androidx.compose.ui.text.font.FontFamily? = null
): MLayout {
    val d = density.density
    val shape = style.shape
    val byParent: Map<String?, List<Node>> =
        all.groupBy { it.parentId }.mapValues { e -> e.value.sortedBy { it.order } }
    val lines = ArrayList<Path>()
    val lineR = (if (shape == 0) 5.4f else 4.5f) * d
    val lineStyle = style.line

    fun countDesc(id: String): Int {
        var n = 0
        for (c in byParent[id].orEmpty()) n += 1 + countDesc(c.id)
        return n
    }

    fun measureText(text: AnnotatedString, level: Int, fontDp: Float, maxW: Float, scaleF: Float = 1f): TextLayoutResult {
        val sp = with(density) { (fontDp * scaleF).dp.toSp() }
        val ts = TextStyle(
            fontSize = sp,
            fontWeight = if (level == 0) FontWeight.Medium else FontWeight.Normal,
            fontFamily = family
        )
        return measurer.measure(
            text = text, style = ts,
            constraints = Constraints(maxWidth = maxW.toInt().coerceAtLeast(1))
        )
    }

    /** 主题文字：图标前缀 + 带样式正文 + 标签后缀。全空时显示占位文字。 */
    fun styledTitle(text: String, level: Int, node: Node?, fontDp: Float, forSummary: Boolean): Pair<AnnotatedString, Boolean> {
        val icon = node?.icon?.takeIf { it.isNotBlank() }
        val tag = node?.tag?.takeIf { it.isNotBlank() }
        val needPh = text.isEmpty() && icon == null && tag == null
        val placeholder = if (level == 0) "无标题" else if (forSummary) "概要" else "输入文字"
        val shown = if (needPh) placeholder else text
        val fontSp = with(density) { fontDp.dp.toSp() }
        val a = buildAnnotatedString {
            if (icon != null) append("$icon ")
            val s0 = length
            append(shown)
            val e0 = length
            if (node != null && !needPh && e0 > s0) {
                val decos = ArrayList<TextDecoration>()
                if (node.underline) decos.add(TextDecoration.Underline)
                if (node.strike || node.todoDone && node.isTodo) decos.add(TextDecoration.LineThrough)
                var color = Color.Unspecified
                if (node.textColor != 0) color = Color(node.textColor)
                if (!node.linkUrl.isNullOrBlank()) {
                    decos.add(TextDecoration.Underline)
                    if (color == Color.Unspecified) color = Color(0xFF3686FF)
                }
                if (node.isTodo && node.todoDone && color == Color.Unspecified) color = Color(0xFF9A9A9F)
                val f = when (node.sizeLevel) { 1 -> 1.5f; 2 -> 1.25f; 3 -> 1.1f; else -> 1f }
                addStyle(
                    SpanStyle(
                        fontWeight = if (node.bold || node.isTitle || node.sizeLevel in 1..3) FontWeight.Bold else null,
                        fontStyle = if (node.italic) FontStyle.Italic else null,
                        textDecoration = if (decos.isEmpty()) null else TextDecoration.combine(decos),
                        color = color,
                        background = if (node.highlight) highlightColorOf(node.hlColor) else Color.Unspecified,
                        fontSize = if (f != 1f) fontSp * f else androidx.compose.ui.unit.TextUnit.Unspecified
                    ),
                    s0, e0
                )
            }
            if (tag != null && !needPh) {
                val st = length
                append(if (tag.startsWith("#")) " $tag" else " #$tag")
                addStyle(SpanStyle(color = Color(0xFF3686FF)), st, length)
            }
        }
        return a to needPh
    }

    fun mk(id: String, node: Node?, text: String, level: Int, forSummary: Boolean = false): MBox {
        val m = metricOf(shape, level)
        val fontPx = m.font * d
        val padX = m.padX * d
        val padY = m.padY * d
        val rich = node != null && level >= 1
        val maxW = 170f * d
        val (title, ph) = styledTitle(text, level, if (rich) node else null, m.font, forSummary)
        val tl = measureText(title, level, m.font, maxW)
        val gap = fontPx * 0.35f

        val todo = if (rich && node!!.isTodo) (if (node.todoDone) 2 else 1) else 0
        val todoSize = if (todo > 0) fontPx * 1.15f else 0f
        val lead = if (todo > 0) todoSize + fontPx * 0.4f else 0f

        var descTl: TextLayoutResult? = null
        if (rich) {
            val editing = node!!.id == descEditId
            val ds = when {
                editing -> (node.desc ?: "").ifEmpty { "添加描述" }
                descMode == 2 -> null
                descMode == 0 -> node.desc?.lineSequence()?.firstOrNull { it.isNotBlank() }
                else -> node.desc
            }
            if (!ds.isNullOrBlank()) {
                descTl = measureText(AnnotatedString(if (node.id == descEditId) ds else ds.trim()), 1, m.font, maxW, 0.8f)
            }
        }
        var imgW = 0f
        var imgH = 0f
        var imgPath: String? = null
        if (rich && !node!!.imagePath.isNullOrBlank()) {
            imgPath = node.imagePath
            val sz = imageSize(imgPath!!)
            val iw = (sz?.first ?: 4).toFloat().coerceAtLeast(1f)
            val ih = (sz?.second ?: 3).toFloat().coerceAtLeast(1f)
            val lim = (if (bigImage) 42f else 28f) * d
            val k = min(lim / iw, lim / ih)
            imgW = iw * k
            imgH = ih * k
        }
        var tbl: MTable? = null
        if (rich && !node!!.tableJson.isNullOrBlank()) {
            val data = parseTable(node.tableJson)
            val rows = data.rows
            val cols = rows.maxOfOrNull { it.size } ?: 0
            if (rows.isNotEmpty() && cols > 0) {
                val tp = fontPx * 0.35f
                val cellLayouts = rows.map { r ->
                    List(cols) { c ->
                        measureText(AnnotatedString(r.getOrElse(c) { "" }.ifEmpty { " " }), 1, m.font, 40f * d, 0.8f)
                    }
                }
                val colW = List(cols) { c -> cellLayouts.maxOf { it[c].size.width } + 2 * tp }
                val rowH = cellLayouts.map { r -> r.maxOf { it.size.height } + tp }
                tbl = MTable(colW, rowH, cellLayouts, colW.sum(), rowH.sum(), tp)
            }
        }

        val titleBlockW = lead + tl.size.width
        val innerW = max(max(titleBlockW, descTl?.size?.width?.toFloat() ?: 0f), max(imgW, tbl?.w ?: 0f))
        var cursor = padY
        // 先算高度再建对象（radius 依赖 h）
        var imgDy = 0f
        if (imgPath != null) { imgDy = cursor; cursor += imgH + gap }
        val titleDy = cursor
        cursor += tl.size.height
        var descDy = 0f
        if (descTl != null) { cursor += gap; descDy = cursor; cursor += descTl.size.height }
        var tblDy = 0f
        if (tbl != null) { cursor += gap; tblDy = cursor; cursor += tbl.h }
        cursor += padY
        val w = innerW + 2f * padX
        val h = cursor
        val radius = if (m.radius == 0f) min(h, tl.size.height + 2f * padY) / 2f else m.radius * d
        val b = MBox(id, node, level, text, tl, fontPx, padX, padY, radius, w, h)
        b.placeholder = ph
        b.titleAreaDx = padX + lead
        b.titleAvailW = innerW - lead
        b.titleDy = titleDy
        b.titleDx = padX + lead + (innerW - titleBlockW) / 2f
        if (todo > 0) {
            b.todo = todo
            b.todoSize = todoSize
            b.todoDx = padX + (innerW - titleBlockW) / 2f
            b.todoDy = titleDy + (tl.getLineBottom(0) - todoSize) / 2f
        }
        if (descTl != null) {
            b.descLayout = descTl
            b.descDy = descDy
            b.descDx = padX + (innerW - descTl.size.width) / 2f
        }
        if (imgPath != null) {
            b.imgPath = imgPath; b.imgW = imgW; b.imgH = imgH
            b.imgDy = imgDy; b.imgDx = padX + (innerW - imgW) / 2f
        }
        if (tbl != null) {
            b.table = tbl
            b.tableDy = tblDy; b.tableDx = padX + (innerW - tbl.w) / 2f
        }
        return b
    }

    val root = mk(MIND_ROOT_ID, null, docTitle, 0)
    val countStyle = TextStyle(fontSize = with(density) { 6f.dp.toSp() }, fontWeight = FontWeight.Medium)

    fun addKids(p: MBox, pid: String?, level: Int) {
        for (n in byParent[pid].orEmpty()) {
            val b = mk(n.id, n, n.text, level)
            p.kids.add(b)
            val has = byParent[n.id].orEmpty().isNotEmpty()
            if (n.collapsed && has) {
                b.hidden = countDesc(n.id)
                b.countLayout = measurer.measure(text = b.hidden.toString(), style = countStyle)
            } else {
                addKids(b, n.id, level + 1)
            }
        }
    }
    addKids(root, null, 1)

    fun gapOf(b: MBox) = metricOf(shape, b.level).gap * d
    fun cmOf(b: MBox) = metricOf(shape, b.level).cm * d

    // ---------- 连线 ----------
    fun elbow(x1: Float, y1: Float, x2: Float, y2: Float, horizFirst: Boolean): Path {
        val p = Path()
        p.moveTo(x1, y1)
        val dx = x2 - x1
        val dy = y2 - y1
        val sx = if (dx >= 0f) 1f else -1f
        val sy = if (dy >= 0f) 1f else -1f
        if (horizFirst) {
            if (abs(dy) < 1f) { p.lineTo(x2, y2); return p }
            val mx = x1 + dx / 2f
            if (lineStyle == 3) { p.cubicTo(mx, y1, mx, y2, x2, y2); return p }
            val r = if (lineStyle == 2) min(lineR, min(abs(dy) / 2f, abs(dx) / 2f)) else 0f
            p.lineTo(mx - sx * r, y1)
            if (r > 0f) p.quadraticBezierTo(mx, y1, mx, y1 + sy * r)
            p.lineTo(mx, y2 - sy * r)
            if (r > 0f) p.quadraticBezierTo(mx, y2, mx + sx * r, y2)
            p.lineTo(x2, y2)
        } else {
            if (abs(dx) < 1f) { p.lineTo(x2, y2); return p }
            val my = y1 + dy / 2f
            if (lineStyle == 3) { p.cubicTo(x1, my, x2, my, x2, y2); return p }
            val r = if (lineStyle == 2) min(lineR, min(abs(dy) / 2f, abs(dx) / 2f)) else 0f
            p.lineTo(x1, my - sy * r)
            if (r > 0f) p.quadraticBezierTo(x1, my, x1 + sx * r, my)
            p.lineTo(x2 - sx * r, my)
            if (r > 0f) p.quadraticBezierTo(x2, my, x2, my + sy * r)
            p.lineTo(x2, y2)
        }
        return p
    }

    /** 树形：从父亲的竖脊线 (sx, y0) 拐向孩子左/右边缘中点 (ex, ey)。 */
    fun spineLine(sx: Float, y0: Float, ex: Float, ey: Float): Path {
        val p = Path()
        p.moveTo(sx, y0)
        val sgn = if (ex >= sx) 1f else -1f
        val vs = if (ey >= y0) 1f else -1f
        if (lineStyle == 3) { p.quadraticBezierTo(sx, ey, ex, ey); return p }
        val r = if (lineStyle == 2) min(lineR, min(abs(ex - sx), abs(ey - y0))) else 0f
        p.lineTo(sx, ey - vs * r)
        if (r > 0f) p.quadraticBezierTo(sx, ey, sx + sgn * r, ey)
        p.lineTo(ex, ey)
        return p
    }

    // ---------- 横向逻辑图 ----------
    val subHMap = HashMap<MBox, Float>()
    fun subH(b: MBox): Float {
        subHMap[b]?.let { return it }
        val v = if (b.kids.isEmpty()) b.h else {
            var sum = 0f
            for (k in b.kids) sum += subH(k)
            max(b.h, sum + cmOf(b) * (b.kids.size - 1))
        }
        subHMap[b] = v
        return v
    }

    fun placeLogic(b: MBox, dir: Int, kids: List<MBox>) {
        if (kids.isEmpty()) return
        val cm = cmOf(b)
        val g = gapOf(b)
        var total = cm * (kids.size - 1)
        for (k in kids) total += subH(k)
        var cy = b.cy - total / 2f
        for (k in kids) {
            val sh = subH(k)
            k.y = cy + sh / 2f - k.h / 2f
            k.x = if (dir > 0) b.right + g else b.x - g - k.w
            k.out = if (dir > 0) 0 else 1
            lines.add(
                elbow(
                    if (dir > 0) b.right else b.x, b.cy,
                    if (dir > 0) k.x else k.right, k.cy, true
                )
            )
            placeLogic(k, dir, k.kids)
            cy += sh + cm
        }
    }

    // ---------- 组织结构图 ----------
    val subWMap = HashMap<MBox, Float>()
    fun cmH(b: MBox) = max(cmOf(b), 6f * d)
    fun subW(b: MBox): Float {
        subWMap[b]?.let { return it }
        val v = if (b.kids.isEmpty()) b.w else {
            var sum = 0f
            for (k in b.kids) sum += subW(k)
            max(b.w, sum + cmH(b) * (b.kids.size - 1))
        }
        subWMap[b] = v
        return v
    }

    fun placeOrg(b: MBox, dy: Int) {
        if (b.kids.isEmpty()) return
        val g = gapOf(b)
        val cm = cmH(b)
        var total = cm * (b.kids.size - 1)
        for (k in b.kids) total += subW(k)
        var cx = b.cx - total / 2f
        for (k in b.kids) {
            val sw = subW(k)
            k.x = cx + sw / 2f - k.w / 2f
            k.y = if (dy > 0) b.bottom + g else b.y - g - k.h
            k.out = if (dy > 0) 2 else 3
            lines.add(
                elbow(
                    b.cx, if (dy > 0) b.bottom else b.y,
                    k.cx, if (dy > 0) k.y else k.bottom, false
                )
            )
            placeOrg(k, dy)
            cx += sw + cm
        }
    }

    // ---------- 树形图 ----------
    val subTMap = HashMap<MBox, Float>()
    fun tg(b: MBox) = max(cmOf(b), 4f * d)
    fun subT(b: MBox): Float {
        subTMap[b]?.let { return it }
        var v = b.h
        for (k in b.kids) v += tg(b) + subT(k)
        subTMap[b] = v
        return v
    }

    fun placeTree(b: MBox, dir: Int, vd: Int) {
        if (b.kids.isEmpty()) return
        val gap = tg(b)
        val off = min(b.w / 2f, 9f * d)
        val spineX = if (dir > 0) b.x + off else b.right - off
        val indent = 7f * d
        val y0 = if (vd > 0) b.bottom else b.y
        var y = if (vd > 0) b.bottom + gap else b.y - gap
        for (k in b.kids) {
            val st = subT(k)
            k.x = if (dir > 0) spineX + indent else spineX - indent - k.w
            k.y = if (vd > 0) y else y - k.h
            k.out = if (dir > 0) 0 else 1
            lines.add(spineLine(spineX, y0, if (dir > 0) k.x else k.right, k.cy))
            placeTree(k, dir, vd)
            y = if (vd > 0) y + st + gap else y - st - gap
        }
    }

    fun maxRightOf(b: MBox): Float {
        var m = b.right
        for (k in b.kids) m = max(m, maxRightOf(k))
        return m
    }

    when (style.struct) {
        MStruct.TIDY_MAP -> {
            root.x = -root.w / 2f; root.y = -root.h / 2f; root.out = 0
            val rightN = (root.kids.size + 1) / 2
            placeLogic(root, 1, root.kids.take(rightN))
            placeLogic(root, -1, root.kids.drop(rightN))
        }
        MStruct.TIDY_RIGHT -> {
            root.x = 0f; root.y = -root.h / 2f; root.out = 0
            placeLogic(root, 1, root.kids)
        }
        MStruct.TIDY_LEFT -> {
            root.x = -root.w; root.y = -root.h / 2f; root.out = 1
            placeLogic(root, -1, root.kids)
        }
        MStruct.ORG_DOWN -> {
            root.x = -root.w / 2f; root.y = 0f; root.out = 2
            placeOrg(root, 1)
        }
        MStruct.TIDY_UP -> {
            root.x = -root.w / 2f; root.y = -root.h; root.out = 3
            placeOrg(root, -1)
        }
        MStruct.TREE_RIGHT -> {
            root.x = 0f; root.y = 0f; root.out = 0
            placeTree(root, 1, 1)
        }
        MStruct.TREE_LEFT -> {
            root.x = -root.w; root.y = 0f; root.out = 1
            placeTree(root, -1, 1)
        }
        MStruct.TIMELINE_H -> {
            root.x = 0f; root.y = -root.h / 2f; root.out = 0
            val gA = 14f * d
            var cursor = root.right + 22f * d
            for ((i, m) in root.kids.withIndex()) {
                val above = i % 2 == 1
                m.x = cursor
                m.y = if (above) -gA - m.h else gA
                m.out = if (above) 3 else 2
                placeTree(m, 1, if (above) -1 else 1)
                val p = Path()
                p.moveTo(m.cx, 0f)
                p.lineTo(m.cx, if (above) m.bottom else m.y)
                lines.add(p)
                cursor = max(maxRightOf(m), m.right) + 14f * d
            }
            val axis = Path()
            axis.moveTo(root.right, 0f)
            axis.lineTo(max(cursor - 14f * d, root.right + 22f * d), 0f)
            lines.add(axis)
        }
        MStruct.TIMELINE_V -> {
            root.x = -root.w / 2f; root.y = 0f; root.out = 2
            val gA = 14f * d
            var cursor = root.bottom + 18f * d
            var lastCy = root.bottom
            for ((i, m) in root.kids.withIndex()) {
                val dir = if (i % 2 == 0) 1 else -1
                val sh = subH(m)
                m.y = cursor + sh / 2f - m.h / 2f
                m.x = if (dir > 0) gA else -gA - m.w
                m.out = if (dir > 0) 0 else 1
                placeLogic(m, dir, m.kids)
                val p = Path()
                p.moveTo(0f, m.cy)
                p.lineTo(if (dir > 0) m.x else m.right, m.cy)
                lines.add(p)
                lastCy = m.cy
                cursor += sh + 10f * d
            }
            val axis = Path()
            axis.moveTo(0f, root.bottom)
            axis.lineTo(0f, max(lastCy, root.bottom + 12f * d))
            lines.add(axis)
        }
    }

    // ---------- 收集 ----------
    val boxes = ArrayList<MBox>()
    fun collect(b: MBox) { boxes.add(b); for (k in b.kids) collect(k) }
    collect(root)
    val byId = boxes.associateBy { it.id }

    // ---------- 概要 ----------
    val sums = ArrayList<MSumBox>()
    val sumPaths = ArrayList<Path>()
    fun extent(b: MBox, r: FloatArray) {
        r[0] = min(r[0], b.x); r[1] = min(r[1], b.y); r[2] = max(r[2], b.right); r[3] = max(r[3], b.bottom)
        for (k in b.kids) extent(k, r)
    }
    for (s in extras.summaries) {
        val nb = byId[s.nodeId] ?: continue
        if (nb === root) continue
        val r = floatArrayOf(Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE)
        extent(nb, r)
        val out = nb.out
        val edge = when (out) { 0 -> r[2]; 1 -> r[0]; 2 -> r[3]; else -> r[1] }
        val a0 = if (out < 2) r[1] else r[0]
        val a1 = if (out < 2) r[3] else r[2]
        val d1 = 4f * d
        val base = if (out == 0 || out == 2) edge + 6f * d else edge - 6f * d
        fun pt(a: Float, b: Float): Offset = when (out) {
            0 -> Offset(base + b, a)
            1 -> Offset(base - b, a)
            2 -> Offset(a, base + b)
            else -> Offset(a, base - b)
        }
        val m = (a0 + a1) / 2f
        val rr = min(d1, (a1 - a0) / 4f)
        val bp = Path()
        val p0 = pt(a0, 0f); bp.moveTo(p0.x, p0.y)
        val c1 = pt(a0, d1); val e1 = pt(a0 + rr, d1); bp.quadraticBezierTo(c1.x, c1.y, e1.x, e1.y)
        val l1 = pt(m - rr, d1); bp.lineTo(l1.x, l1.y)
        val c2 = pt(m, d1); val tip = pt(m, 2f * d1); bp.quadraticBezierTo(c2.x, c2.y, tip.x, tip.y)
        val e2 = pt(m + rr, d1); bp.quadraticBezierTo(c2.x, c2.y, e2.x, e2.y)
        val l2 = pt(a1 - rr, d1); bp.lineTo(l2.x, l2.y)
        val c3 = pt(a1, d1); val e3 = pt(a1, 0f); bp.quadraticBezierTo(c3.x, c3.y, e3.x, e3.y)
        sumPaths.add(bp)
        val mm = metricOf(shape, 1)
        val fontPx = mm.font * d
        val tl = measureText(styledTitle(s.text, 1, null, mm.font, true).first, 1, mm.font, 170f * d)
        val sw = tl.size.width + 2f * mm.padX * d
        val sh = tl.size.height + 2f * mm.padY * d
        val away = 2f * d1 + 5f * d
        val bx: Float
        val by: Float
        when (out) {
            0 -> { bx = base + away; by = m - sh / 2f }
            1 -> { bx = base - away - sw; by = m - sh / 2f }
            2 -> { bx = m - sw / 2f; by = base + away }
            else -> { bx = m - sw / 2f; by = base - away - sh }
        }
        sums.add(MSumBox(s, tl, fontPx, bx, by, sw, sh, if (mm.radius == 0f) sh / 2f else mm.radius * d))
    }

    // ---------- 连接线 ----------
    val links = ArrayList<MLinkGeom>()
    for (l in extras.links) {
        val a = byId[l.from] ?: continue
        val b = byId[l.to] ?: continue
        if (a === b) continue
        val dx = b.cx - a.cx
        val dy = b.cy - a.cy
        val gap = 3f * d
        val p = Path()
        val sx: Float; val sy: Float; val ex: Float; val ey: Float
        val ux: Float; val uy: Float
        if (abs(dx) >= abs(dy)) {
            sx = if (dx >= 0f) a.right else a.x; sy = a.cy
            ex = if (dx >= 0f) b.x - gap else b.right + gap; ey = b.cy
            val mx = (sx + ex) / 2f
            p.moveTo(sx, sy); p.cubicTo(mx, sy, mx, ey, ex, ey)
            ux = if (dx >= 0f) 1f else -1f; uy = 0f
        } else {
            sx = a.cx; sy = if (dy >= 0f) a.bottom else a.y
            ex = b.cx; ey = if (dy >= 0f) b.y - gap else b.bottom + gap
            val my = (sy + ey) / 2f
            p.moveTo(sx, sy); p.cubicTo(sx, my, ex, my, ex, ey)
            ux = 0f; uy = if (dy >= 0f) 1f else -1f
        }
        links.add(MLinkGeom(l, p, Offset((sx + ex) / 2f, (sy + ey) / 2f), Offset(ex, ey), ux, uy))
    }

    // ---------- 范围 ----------
    var l = Float.MAX_VALUE; var t = Float.MAX_VALUE; var r = -Float.MAX_VALUE; var bt = -Float.MAX_VALUE
    for (b in boxes) { l = min(l, b.x); t = min(t, b.y); r = max(r, b.right); bt = max(bt, b.bottom) }
    for (s in sums) { l = min(l, s.x); t = min(t, s.y); r = max(r, s.x + s.w); bt = max(bt, s.y + s.h) }
    return MLayout(boxes, lines, sums, sumPaths, links, Rect(l, t, r, bt))
}

/** 解码导图里用的图片（长边缩到 ≤600px），失败返回 null。 */
internal fun decodeMindImage(context: android.content.Context, rel: String): androidx.compose.ui.graphics.ImageBitmap? {
    return try {
        val f = com.xiaobu.app.util.privateImageFile(context, rel)
        if (!f.exists()) return null
        val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(f.path, o)
        var ss = 1
        while (max(o.outWidth, o.outHeight) / ss > 600) ss *= 2
        val o2 = android.graphics.BitmapFactory.Options().apply { inSampleSize = ss }
        android.graphics.BitmapFactory.decodeFile(f.path, o2)?.asImageBitmap()
    } catch (e: Throwable) {
        null
    }
}
