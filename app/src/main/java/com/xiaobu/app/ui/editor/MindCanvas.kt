package com.xiaobu.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.theme.LocalPalette
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** 画布回调与只读状态打包，手势里通过 rememberUpdatedState 取最新值，避免闭包过期。 */
private class MindCb(
    val readOnly: Boolean,
    val selected: String?,
    val editingId: String?,
    val linkPending: Boolean,
    val onSelect: (String?) -> Unit,
    val onEdit: (String?) -> Unit,
    val onToggleCollapse: (Node) -> Unit,
    val onAddChild: (String) -> Unit,
    val onCommit: (String, String) -> Unit,
    val onMore: (String) -> Unit,
    val onLinkTarget: (String) -> Unit,
    val onBlankTap: () -> Unit
)

private fun lum(c: Color) = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue

/** 选中环颜色：与画布背景太接近时改用黑/白，保证看得见。 */
private fun ringColor(sel: Color, canvas: Color): Color =
    if (abs(lum(sel) - lum(canvas)) < 0.25f) {
        if (lum(canvas) > 0.5f) Color(0xFF0A0A0A) else Color.White
    } else sel

/** 深色模式下的默认配色：画布跟随应用背景。 */
private fun darkDefault(sc: MScheme, canvas: Color): MScheme = sc.copy(
    canvasBg = canvas,
    rootBg = Color(0xFF3A3A3C),
    mainBg = Color(0x33FFFFFF),
    mainFg = Color(0xFFEDEDED),
    subFg = Color(0xFFEDEDED),
    line = Color(0xFF6B6B70),
    rootSel = Color.White,
    mainSel = Color.White,
    collapseBg = Color(0xFF6B6B70),
    collapseStroke = Color(0xFF6B6B70)
)

/**
 * 导图画布：按官方样式绘制 + 平移缩放 + 点选 / 行内编辑。
 * selected 取值：主题 id / MIND_ROOT_ID / "s:概要id" / "l:连线id"。
 */
@Composable
fun MindCanvas(
    modifier: Modifier,
    docTitle: String,
    nodes: List<Node>,
    style: MindStyle,
    extras: MindExtras,
    readOnly: Boolean,
    selected: String?,
    linkPending: Boolean,
    editingId: String?,
    reservePx: Float,
    fitKey: Any,
    onSelect: (String?) -> Unit,
    onEdit: (String?) -> Unit,
    onToggleCollapse: (Node) -> Unit,
    onAddChild: (String) -> Unit,
    onCommit: (String, String) -> Unit,
    onMore: (String) -> Unit,
    onLinkTarget: (String) -> Unit,
    onBlankTap: () -> Unit
) {
    val palette = LocalPalette.current
    val density = LocalDensity.current
    val d = density.density
    val measurer = rememberTextMeasurer()
    val layout = remember(nodes, docTitle, style.struct, style.shape, style.line, extras, density) {
        buildMindLayout(density, measurer, docTitle, nodes, style, extras)
    }
    val layoutRef = rememberUpdatedState(layout)

    val sc0 = mindScheme(style.scheme)
    val sc = if (palette.isDark && sc0.name == "default") darkDefault(sc0, palette.bg) else sc0
    val canvasBg = if (style.canvasBg != 0) Color(style.canvasBg) else sc.canvasBg

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    // 初始视图：内容包围盒居中到（视口去掉底部面板占用后的）中心；内容太大时缩小到放得下。
    LaunchedEffect(fitKey, size) {
        if (size.width == 0 || size.height == 0) return@LaunchedEffect
        val b = layoutRef.value.bounds
        val vw = size.width.toFloat()
        val vh = (size.height - reservePx).coerceAtLeast(160f * d)
        val s = min(1f, min(vw * 0.92f / b.width.coerceAtLeast(1f), vh * 0.92f / b.height.coerceAtLeast(1f)))
            .coerceAtLeast(0.3f)
        scale = s
        offset = Offset(vw / 2f - b.center.x * s, vh / 2f - b.center.y * s)
    }

    val cbs = rememberUpdatedState(
        MindCb(
            readOnly, selected, editingId, linkPending, onSelect, onEdit, onToggleCollapse,
            onAddChild, onCommit, onMore, onLinkTarget, onBlankTap
        )
    )

    val br = 5f * d       // 徽章 / 折叠标记半径
    val bg = 4f * d       // 与主题框的间隙

    fun anchor(b: MBox): Offset = when (b.out) {
        0 -> Offset(b.right + bg + br, b.cy)
        1 -> Offset(b.x - bg - br, b.cy)
        2 -> Offset(b.cx, b.bottom + bg + br)
        else -> Offset(b.cx, b.y - bg - br)
    }

    fun hitAt(sp: Offset): String? {
        val L = layoutRef.value
        val c = cbs.value
        val lx = (sp.x - offset.x) / scale
        val ly = (sp.y - offset.y) / scale
        val tol = 6f * d / scale
        fun near(o: Offset, r: Float): Boolean {
            val dx = lx - o.x
            val dy = ly - o.y
            return sqrt(dx * dx + dy * dy) <= r
        }
        val sel = c.selected
        if (!c.readOnly && sel != null) {
            val sb = L.boxes.firstOrNull { it.id == sel }
            if (sb != null && sb.hidden == 0 && near(anchor(sb), br + tol)) return "b:" + sb.id
        }
        for (b in L.boxes) {
            if (b.hidden > 0 && near(anchor(b), br + tol)) return "m:" + b.id
        }
        if (!c.readOnly) {
            for (l in L.links) if (near(l.mid, 6f * d / scale + tol)) return "l:" + l.link.id
            for (s in L.sums) {
                if (lx >= s.x - tol && lx <= s.x + s.w + tol && ly >= s.y - tol && ly <= s.y + s.h + tol) {
                    return "s:" + s.summary.id
                }
            }
        }
        for (b in L.boxes.asReversed()) {
            if (lx >= b.x - tol && lx <= b.right + tol && ly >= b.y - tol && ly <= b.bottom + tol) {
                return "n:" + b.id
            }
        }
        return null
    }

    Box(
        modifier
            .onSizeChanged { size = it }
            .background(canvasBg)
            .clipToBounds()
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val ns = (scale * zoom).coerceIn(0.3f, 3f)
                        val f = ns / scale
                        offset = centroid - (centroid - offset) * f + pan
                        scale = ns
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { sp ->
                            val c = cbs.value
                            if (c.editingId != null) {
                                c.onEdit(null)
                            } else {
                                val h = hitAt(sp)
                                when {
                                    h == null -> { c.onSelect(null); c.onBlankTap() }
                                    h.startsWith("m:") -> {
                                        val id = h.substring(2)
                                        layoutRef.value.boxes.firstOrNull { it.id == id }?.node
                                            ?.let { c.onToggleCollapse(it) }
                                    }
                                    c.readOnly -> c.onBlankTap()
                                    h.startsWith("b:") -> c.onAddChild(h.substring(2))
                                    h.startsWith("l:") -> c.onSelect(h)
                                    h.startsWith("s:") -> if (c.selected == h) c.onEdit(h) else c.onSelect(h)
                                    h.startsWith("n:") -> {
                                        val id = h.substring(2)
                                        if (c.linkPending) c.onLinkTarget(id)
                                        else if (c.selected == id) c.onEdit(id)
                                        else c.onSelect(id)
                                    }
                                }
                            }
                        },
                        onDoubleTap = { sp ->
                            val c = cbs.value
                            val h = hitAt(sp)
                            if (c.editingId == null && h != null && h.startsWith("n:")) {
                                val id = h.substring(2)
                                val b = layoutRef.value.boxes.firstOrNull { it.id == id }
                                val n = b?.node
                                if (b != null && n != null && (b.kids.isNotEmpty() || b.hidden > 0)) {
                                    c.onToggleCollapse(n)
                                }
                            }
                        },
                        onLongPress = { sp ->
                            val c = cbs.value
                            val h = hitAt(sp)
                            if (!c.readOnly && c.editingId == null && h != null && h.startsWith("n:") &&
                                h != "n:$MIND_ROOT_ID"
                            ) {
                                c.onMore(h.substring(2))
                            }
                        }
                    )
                }
        ) {
            val lineW = 1f * d
            withTransform({
                translate(offset.x, offset.y)
                scale(scale, scale, Offset.Zero)
            }) {
                val lineStroke = Stroke(width = lineW, cap = StrokeCap.Round)
                for (p in layout.lines) drawPath(p, sc.line, style = lineStroke)
                for (p in layout.sumPaths) drawPath(p, sc.line, style = lineStroke)

                // ---- 主题框 ----
                for (b in layout.boxes) {
                    val tl = Offset(b.x, b.y)
                    val sz = Size(b.w, b.h)
                    val cr = CornerRadius(b.radius)
                    val bgc: Color
                    val fg: Color
                    var bw = 0f
                    var bc = Color.Transparent
                    when (b.level) {
                        0 -> {
                            bgc = sc.rootBg; fg = sc.rootFg
                            if (sc.rootBorderW > 0) { bw = sc.rootBorderW * 0.45f * d; bc = sc.rootBorder }
                        }
                        1 -> {
                            bgc = sc.mainBg; fg = sc.mainFg
                            if (sc.mainBorderW > 0) { bw = sc.mainBorderW * 0.45f * d; bc = sc.mainBorder }
                        }
                        else -> { bgc = sc.subBg; fg = sc.subFg }
                    }
                    if (bgc.alpha > 0f) drawRoundRect(bgc, tl, sz, cr)
                    if (bw > 0f && bc.alpha > 0f) {
                        val h = bw / 2f
                        drawRoundRect(
                            bc, Offset(tl.x + h, tl.y + h), Size(sz.width - bw, sz.height - bw),
                            cr, style = Stroke(width = bw)
                        )
                    }
                    if (b.id != editingId) {
                        val empty = b.text.isEmpty()
                        val tc = if (empty) {
                            if (b.level == 0) sc.rootPh else fg.copy(alpha = 0.35f)
                        } else fg
                        drawText(b.textLayout, color = tc, topLeft = Offset(b.x + b.padX, b.y + b.padY))
                    }
                }

                // ---- 概要框 ----
                for (s in layout.sums) {
                    if (sc.mainBg.alpha > 0f) {
                        drawRoundRect(sc.mainBg, Offset(s.x, s.y), Size(s.w, s.h), CornerRadius(s.radius))
                    }
                    if (("s:" + s.summary.id) != editingId) {
                        val tc = if (s.summary.text.isEmpty()) sc.mainFg.copy(alpha = 0.35f) else sc.mainFg
                        drawText(s.textLayout, color = tc, topLeft = Offset(s.x + (s.w - s.textLayout.size.width) / 2f, s.y + (s.h - s.textLayout.size.height) / 2f))
                    }
                }

                // ---- 连接线（虚线 + 箭头）----
                for (l in layout.links) {
                    drawPath(
                        l.path, sc.line,
                        style = Stroke(
                            width = lineW * 1.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * d, 3f * d))
                        )
                    )
                    val tip = l.end
                    val back = 5f * d
                    val half = 3f * d
                    val ap = Path()
                    ap.moveTo(tip.x, tip.y)
                    ap.lineTo(tip.x - l.dirX * back - l.dirY * half, tip.y - l.dirY * back + l.dirX * half)
                    ap.lineTo(tip.x - l.dirX * back + l.dirY * half, tip.y - l.dirY * back - l.dirX * half)
                    ap.close()
                    drawPath(ap, sc.line)
                    if (selected == "l:" + l.link.id) {
                        drawCircle(sc.line, 4f * d, l.mid)
                        drawCircle(ringColor(sc.mainSel, canvasBg), 6f * d, l.mid, style = Stroke(width = 1.2f * d))
                    }
                }

                // ---- 选中环 + 添加徽章 / 折叠标记 ----
                for (b in layout.boxes) {
                    if (!readOnly && selected == b.id) {
                        val rc = ringColor(if (b.level == 0) sc.rootSel else sc.mainSel, canvasBg)
                        val o = 2f * d
                        drawRoundRect(
                            rc, Offset(b.x - o, b.y - o), Size(b.w + 2f * o, b.h + 2f * o),
                            CornerRadius(b.radius + o), style = Stroke(width = 1.5f * d)
                        )
                        if (b.hidden == 0) {
                            val c = anchor(b)
                            drawCircle(Color(0xFFB4B4B4), br, c)
                            val a = 2.4f * d
                            drawLine(Color.White, Offset(c.x - a, c.y), Offset(c.x + a, c.y), 1.2f * d, StrokeCap.Round)
                            drawLine(Color.White, Offset(c.x, c.y - a), Offset(c.x, c.y + a), 1.2f * d, StrokeCap.Round)
                        }
                    }
                    if (b.hidden > 0) {
                        val c = anchor(b)
                        drawCircle(sc.collapseBg, br, c)
                        drawCircle(sc.collapseStroke, br, c, style = Stroke(width = 0.8f * d))
                        val cl = b.countLayout
                        if (cl != null) {
                            val tc = if (lum(sc.collapseBg) > 0.6f) Color(0xFF3A3A3A) else Color.White
                            drawText(cl, color = tc, topLeft = Offset(c.x - cl.size.width / 2f, c.y - cl.size.height / 2f))
                        }
                    }
                }
                for (s in layout.sums) {
                    if (!readOnly && selected == "s:" + s.summary.id) {
                        val o = 2f * d
                        drawRoundRect(
                            ringColor(sc.mainSel, canvasBg), Offset(s.x - o, s.y - o),
                            Size(s.w + 2f * o, s.h + 2f * o), CornerRadius(s.radius + o),
                            style = Stroke(width = 1.5f * d)
                        )
                    }
                }
            }
        }

        // ---- 行内编辑：把输入框盖在主题框上 ----
        val eid = editingId
        if (eid != null) {
            val eb = layout.boxes.firstOrNull { it.id == eid }
            val es = layout.sums.firstOrNull { "s:" + it.summary.id == eid }
            if (eb != null || es != null) {
                val bx = eb?.x ?: es!!.x
                val by = eb?.y ?: es!!.y
                val bw = eb?.w ?: es!!.w
                val bh = eb?.h ?: es!!.h
                val fontPx = eb?.fontPx ?: es!!.fontPx
                val fg = when {
                    eb == null -> sc.mainFg
                    eb.level == 0 -> sc.rootFg
                    eb.level == 1 -> sc.mainFg
                    else -> sc.subFg
                }
                val initial = when {
                    eid == MIND_ROOT_ID -> docTitle
                    eb != null -> eb.node?.text ?: ""
                    else -> es!!.summary.text
                }
                key(eid) {
                    var tfv by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
                    val latest by rememberUpdatedState(tfv.text)
                    val fr = remember { FocusRequester() }
                    LaunchedEffect(Unit) { fr.requestFocus() }
                    DisposableEffect(Unit) {
                        onDispose { if (latest != initial) cbs.value.onCommit(eid, latest) }
                    }
                    val wDp = with(density) { (bw * scale).toDp() }
                    val hDp = with(density) { (bh * scale).toDp() }
                    Box(
                        Modifier
                            .offset { IntOffset((bx * scale + offset.x).roundToInt(), (by * scale + offset.y).roundToInt()) }
                            .size(wDp, hDp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = tfv,
                            onValueChange = { tfv = it },
                            textStyle = TextStyle(
                                color = fg,
                                fontSize = with(density) { (fontPx * scale).toSp() },
                                textAlign = TextAlign.Center,
                                fontWeight = if (eb != null && eb.level == 0) FontWeight.Medium else FontWeight.Normal
                            ),
                            cursorBrush = SolidColor(fg),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { cbs.value.onEdit(null) }),
                            modifier = Modifier.fillMaxWidth().focusRequester(fr)
                        )
                    }
                }
            }
        }
    }
}
