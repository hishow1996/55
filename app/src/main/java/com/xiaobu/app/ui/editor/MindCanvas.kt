package com.xiaobu.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.sp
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.clipPath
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
    onBlankTap: () -> Unit,
    /** 已进入某个主题：画布的中心主题就是它，气泡里不再给“进入此主题”。 */
    drilled: Boolean = false,
    onDrill: (String) -> Unit = {},
    onToggleTodo: (Node) -> Unit = {},
    /** 行内编辑描述 / 表格（官方直接在主题里改）：id 非空表示正在编辑。 */
    descEditId: String? = null,
    tableEditId: String? = null,
    tableVersion: Int = 0,
    onDescEdit: (String?) -> Unit = {},
    onTableEdit: (String?) -> Unit = {},
    onDescCommit: (String, String) -> Unit = { _, _ -> },
    onTableChange: (String, TableData) -> Unit = { _, _ -> },
    onTableOp: (String, Boolean, Int) -> Unit = { _, _, _ -> },
    /** 显示/功能设置：描述显示样式、图片显示（大图）、字体样式。 */
    descMode: Int = 1,
    bigImage: Boolean = true,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null
) {
    val palette = LocalPalette.current
    val density = LocalDensity.current
    val d = density.density
    val measurer = rememberTextMeasurer()
    val context = androidx.compose.ui.platform.LocalContext.current
    // 主题里的图片：异步解码，解码好后触发重新布局（主题框按图片比例撑高）。
    val images = remember { androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.graphics.ImageBitmap>() }
    LaunchedEffect(nodes) {
        val need = nodes.mapNotNull { it.imagePath }.distinct().filter { it !in images }
        for (pth in need) {
            val bmp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { decodeMindImage(context, pth) }
            if (bmp != null) images[pth] = bmp
        }
    }
    val imageCount = images.size
    val layout = remember(nodes, docTitle, style.struct, style.shape, style.line, extras, density, imageCount, descEditId, descMode, bigImage, fontFamily) {
        buildMindLayout(density, measurer, docTitle, nodes, style, extras, { pth ->
            images[pth]?.let { it.width to it.height }
        }, descEditId, descMode, bigImage, fontFamily)
    }
    val auxState = rememberUpdatedState(Triple(descEditId, tableEditId, Pair(onDescEdit, onTableEdit)))
    val onDescCommitState = rememberUpdatedState(onDescCommit)
    val onTableChangeState = rememberUpdatedState(onTableChange)
    val onTableOpState = rememberUpdatedState(onTableOp)
    val layoutRef = rememberUpdatedState(layout)
    val onToggleTodoState = rememberUpdatedState(onToggleTodo)

    val sc0 = mindScheme(style.scheme)
    val sc = if (palette.isDark && sc0.name == "default") darkDefault(sc0, palette.bg) else sc0
    val canvasBg = if (style.canvasBg != 0) Color(style.canvasBg) else sc.canvasBg

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    // 官方点主题弹出的气泡（进入此主题 / 编辑 / ⋯）：点选时出现，换选中 / 点空白 / 平移缩放 / 开始编辑时消失。
    var bubbleId by remember { mutableStateOf<String?>(null) }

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

    fun anchor(b: MBox): Offset = mindAnchor(b, d)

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
                        if (bubbleId != null) bubbleId = null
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
                            val aux = auxState.value
                            if (c.editingId != null) {
                                c.onEdit(null)
                            } else if (aux.first != null || aux.second != null) {
                                // 正在行内改描述 / 表格：点别处先结束它
                                aux.third.first(null)
                                aux.third.second(null)
                            } else {
                                val h = hitAt(sp)
                                if (h == null || !h.startsWith("n:")) bubbleId = null
                                when {
                                    h == null -> { c.onSelect(null); c.onBlankTap() }
                                    h.startsWith("m:") -> {
                                        val id = h.substring(2)
                                        layoutRef.value.boxes.firstOrNull { it.id == id }?.node
                                            ?.let { c.onToggleCollapse(it) }
                                    }
                                    // 阅读模式：点主题也只选中并弹气泡（收缩 / 进入此主题 / ⋯），不能编辑。
                                    c.readOnly -> if (h.startsWith("n:")) { c.onSelect(h.substring(2)); bubbleId = h.substring(2) } else c.onBlankTap()
                                    h.startsWith("b:") -> c.onAddChild(h.substring(2))
                                    h.startsWith("l:") -> c.onSelect(h)
                                    h.startsWith("s:") -> if (c.selected == h) c.onEdit(h) else c.onSelect(h)
                                    h.startsWith("n:") -> {
                                        val id = h.substring(2)
                                        val tb = layoutRef.value.boxes.firstOrNull { it.id == id }
                                        val lx = (sp.x - offset.x) / scale
                                        val ly = (sp.y - offset.y) / scale
                                        val onTodo = tb != null && tb.todo > 0 && tb.node != null &&
                                            lx >= tb.x + tb.todoDx - 4f * d && lx <= tb.x + tb.todoDx + tb.todoSize + 4f * d &&
                                            ly >= tb.y + tb.todoDy - 4f * d && ly <= tb.y + tb.todoDy + tb.todoSize + 4f * d
                                        val inDesc = tb != null && tb.descLayout != null && c.selected == id &&
                                            lx >= tb.x && lx <= tb.right && ly >= tb.y + tb.descDy - 3f * d &&
                                            ly <= tb.y + tb.descDy + tb.descLayout!!.size.height + 3f * d
                                        val tbt = tb?.table
                                        val inTable = tb != null && tbt != null && c.selected == id &&
                                            lx >= tb.x + tb.tableDx && lx <= tb.x + tb.tableDx + tbt.w &&
                                            ly >= tb.y + tb.tableDy && ly <= tb.y + tb.tableDy + tbt.h
                                        if (onTodo) { c.onSelect(id); bubbleId = null; onToggleTodoState.value(tb!!.node!!) }
                                        else if (inDesc) { bubbleId = null; auxState.value.third.first(id) }
                                        else if (inTable) { bubbleId = null; auxState.value.third.second(id) }
                                        else if (c.linkPending) c.onLinkTarget(id)
                                        else if (c.selected == id) { bubbleId = null; c.onEdit(id) }
                                        else { c.onSelect(id); bubbleId = id }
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
                drawMindContent(layout, sc, canvasBg, d, selected, editingId, readOnly, images, descEditId, tableEditId)
            }
        }

        // ---- 官方气泡：点主题后在它上方浮出 [收缩/展开] 进入此主题 | 编辑 | ⋯（300ms 淡入淡出） ----
        val bubbleShown = bubbleId != null && editingId == null && selected == bubbleId && !linkPending
        var lastBubble by remember { mutableStateOf<String?>(null) }
        if (bubbleShown) lastBubble = bubbleId
        val lb = lastBubble
        val lbBox = if (lb != null) layout.boxes.firstOrNull { it.id == lb } else null
        if (lb != null && lbBox != null) {
            androidx.compose.animation.AnimatedVisibility(
                visible = bubbleShown,
                enter = androidx.compose.animation.fadeIn(
                    androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f))
                ),
                exit = androidx.compose.animation.fadeOut(
                    androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f))
                )
            ) {
                val topY = lbBox.y * scale + offset.y
                val bottomY = (lbBox.y + lbBox.h) * scale + offset.y
                val centerX = (lbBox.x + lbBox.w / 2f) * scale + offset.x
                val isRootBox = lb == MIND_ROOT_ID
                MindTopicBubble(
                    topY = topY, bottomY = bottomY, centerX = centerX,
                    collapseLabel = when {
                        isRootBox || lbBox.node == null -> null
                        lbBox.hidden > 0 -> "展开"
                        lbBox.kids.isNotEmpty() -> "收缩"
                        else -> null
                    },
                    canDrill = !isRootBox,
                    canEdit = !readOnly,
                    onCollapse = { bubbleId = null; lbBox.node?.let { cbs.value.onToggleCollapse(it) } },
                    onDrill = { bubbleId = null; onDrill(lb) },
                    onEdit = { bubbleId = null; cbs.value.onEdit(lb) },
                    onMore = { bubbleId = null; cbs.value.onMore(lb) }
                )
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
                val fg0 = when {
                    eb == null -> sc.mainFg
                    eb.level == 0 -> sc.rootFg
                    eb.level == 1 -> sc.mainFg
                    else -> sc.subFg
                }
                val fg = if (eb?.node != null && eb.node.textColor != 0) Color(eb.node.textColor) else fg0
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
                    // 官方光标：1dp 细线、高 1.2 倍字号、500ms 闪烁，色随文字（中心主题是白）；
                    // 光标手柄只在点按后 4 秒内显示，打字时不显示。
                    val oc = rememberOfficialCursor(tfv, with(density) { (fontPx * scale).toSp() }.value, fg)
                    // 输入框只盖在标题区（待办框 / 图片 / 描述 / 表格留在原处）。
                    val tx = if (eb != null) bx + eb.titleAreaDx else bx
                    val ty = if (eb != null) by + eb.titleDy else by
                    val tw = if (eb != null) eb.titleAvailW else bw
                    val th = if (eb != null) eb.textLayout.size.height.toFloat() else bh
                    val nd = eb?.node
                    Box(
                        Modifier
                            .offset { IntOffset((tx * scale + offset.x).roundToInt(), (ty * scale + offset.y).roundToInt()) }
                            .size(with(density) { (tw * scale).toDp() }, with(density) { (th * scale).toDp() }),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.foundation.text.selection.LocalTextSelectionColors provides oc.colors
                        ) {
                        BasicTextField(
                            value = tfv,
                            onValueChange = { tfv = it },
                            onTextLayout = oc.onLayout,
                            textStyle = TextStyle(
                                color = fg,
                                fontSize = with(density) { (fontPx * scale).toSp() },
                                textAlign = TextAlign.Center,
                                fontWeight = when {
                                    eb != null && eb.level == 0 -> FontWeight.Medium
                                    nd != null && (nd.bold || nd.isTitle || nd.sizeLevel in 1..3) -> FontWeight.Bold
                                    else -> FontWeight.Normal
                                },
                                fontStyle = if (nd?.italic == true) androidx.compose.ui.text.font.FontStyle.Italic else null,
                                textDecoration = run {
                                    val ds = ArrayList<androidx.compose.ui.text.style.TextDecoration>()
                                    if (nd?.underline == true || !nd?.linkUrl.isNullOrBlank()) ds.add(androidx.compose.ui.text.style.TextDecoration.Underline)
                                    if (nd?.strike == true) ds.add(androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    if (ds.isEmpty()) null else androidx.compose.ui.text.style.TextDecoration.combine(ds)
                                },
                                background = if (nd?.highlight == true) highlightColorOf(nd.hlColor) else Color.Unspecified
                            ),
                            cursorBrush = oc.brush,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { cbs.value.onEdit(null) }),
                            modifier = Modifier.fillMaxWidth().focusRequester(fr).then(oc.modifier)
                        )
                        }
                    }
                }
            }
        }

        // ---- 行内编辑描述：输入框盖在主题的描述行上（官方直接在主题里改）----
        val did = descEditId
        if (did != null && editingId == null) {
            val db = layout.boxes.firstOrNull { it.id == did }
            val dl = db?.descLayout
            if (db != null && dl != null) {
                key(did) {
                    val initial = db.node?.desc ?: ""
                    var tfv by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
                    val latest by rememberUpdatedState(tfv.text)
                    val fr = remember { FocusRequester() }
                    LaunchedEffect(Unit) { fr.requestFocus() }
                    DisposableEffect(Unit) {
                        onDispose { if (latest != initial) onDescCommitState.value(did, latest) }
                    }
                    val fg0 = when (db.level) { 0 -> sc.rootFg; 1 -> sc.mainFg; else -> sc.subFg }
                    val fg = fg0.copy(alpha = 0.75f)
                    val fontSp = with(density) { (db.fontPx * 0.8f * scale).toSp() }
                    val oc = rememberOfficialCursor(tfv, fontSp.value, fg)
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    ((db.x + db.padX) * scale + offset.x).roundToInt(),
                                    ((db.y + db.descDy) * scale + offset.y).roundToInt()
                                )
                            }
                            .size(
                                with(density) { ((db.w - 2f * db.padX) * scale).toDp() },
                                with(density) { (dl.size.height * scale).toDp() }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.foundation.text.selection.LocalTextSelectionColors provides oc.colors
                        ) {
                            BasicTextField(
                                value = tfv,
                                onValueChange = { tfv = it },
                                onTextLayout = oc.onLayout,
                                textStyle = TextStyle(color = fg, fontSize = fontSp, textAlign = TextAlign.Center),
                                cursorBrush = oc.brush,
                                modifier = Modifier.fillMaxWidth().focusRequester(fr).then(oc.modifier),
                                decorationBox = { inner ->
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        if (tfv.text.isEmpty()) {
                                            androidx.compose.material3.Text(
                                                "添加描述", color = fg.copy(alpha = 0.5f), fontSize = fontSp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // ---- 行内编辑表格：每个格子一个输入框；焦点格的行 / 列各有一个小把手，点它弹出官方“操作”菜单 ----
        val tid = tableEditId
        if (tid != null && editingId == null) {
            val tb = layout.boxes.firstOrNull { it.id == tid }
            val t = tb?.table
            if (tb != null && t != null) {
                key(tid, tableVersion) {
                    var data by remember { mutableStateOf(parseTable(tb.node?.tableJson)) }
                    var fRow by remember { mutableIntStateOf(0) }
                    var fCol by remember { mutableIntStateOf(0) }
                    val first = remember { FocusRequester() }
                    LaunchedEffect(Unit) { first.requestFocus() }
                    val ox = tb.x + tb.tableDx
                    val oy = tb.y + tb.tableDy
                    val fontSp = with(density) { (tb.fontPx * 0.8f * scale).toSp() }
                    val fg = when (tb.level) { 0 -> sc.rootFg; 1 -> sc.mainFg; else -> sc.subFg }
                    var yy = 0f
                    for (r in t.rowH.indices) {
                        var xx = 0f
                        for (c in t.colW.indices) {
                            val cw = t.colW[c]
                            val rh = t.rowH[r]
                            val cx0 = xx
                            val cy0 = yy
                            Box(
                                Modifier
                                    .offset {
                                        IntOffset(
                                            ((ox + cx0) * scale + offset.x).roundToInt(),
                                            ((oy + cy0) * scale + offset.y).roundToInt()
                                        )
                                    }
                                    .size(with(density) { (cw * scale).toDp() }, with(density) { (rh * scale).toDp() })
                                    .padding(horizontal = with(density) { (t.pad * scale).toDp() }),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = data.rows.getOrNull(r)?.getOrNull(c) ?: "",
                                    onValueChange = { v ->
                                        val cols = t.colW.size
                                        val next = TableData(data.rows.mapIndexed { ri, row ->
                                            if (ri != r) row
                                            else List(cols) { ci -> if (ci == c) v else row.getOrElse(ci) { "" } }
                                        })
                                        data = next
                                        onTableChangeState.value(tid, next)
                                    },
                                    textStyle = TextStyle(color = fg, fontSize = fontSp),
                                    cursorBrush = SolidColor(fg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (r == 0 && c == 0) Modifier.focusRequester(first) else Modifier)
                                        .onFocusChanged { st ->
                                            if (st.isFocused) { fRow = r; fCol = c }
                                        }
                                )
                            }
                            xx += cw
                        }
                        yy += t.rowH[r]
                    }
                    // 把手：行把手在表格左外侧，列把手在表格上外侧
                    val hRow = fRow.coerceIn(0, t.rowH.size - 1)
                    val hCol = fCol.coerceIn(0, t.colW.size - 1)
                    val rowTop = t.rowH.take(hRow).sum()
                    val colLeft = t.colW.take(hCol).sum()
                    val handleBg = Color(0xFFB4B4B4)
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    ((ox) * scale + offset.x - 9.dp.toPx()).roundToInt(),
                                    ((oy + rowTop) * scale + offset.y).roundToInt()
                                )
                            }
                            .size(width = 6.dp, height = with(density) { (t.rowH[hRow] * scale).toDp() })
                            .clip(RoundedCornerShape(3.dp))
                            .background(handleBg)
                            .clickable { onTableOpState.value(tid, true, hRow) }
                    )
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    ((ox + colLeft) * scale + offset.x).roundToInt(),
                                    ((oy) * scale + offset.y - 9.dp.toPx()).roundToInt()
                                )
                            }
                            .size(width = with(density) { (t.colW[hCol] * scale).toDp() }, height = 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(handleBg)
                            .clickable { onTableOpState.value(tid, false, hCol) }
                    )
                }
            }
        }
    }
}

/** 主题框里的待办框 / 描述 / 图片 / 表格（标题文字之外的内容）。 */
private fun DrawScope.drawMindRich(
    b: MBox,
    fg: Color,
    images: Map<String, androidx.compose.ui.graphics.ImageBitmap>,
    skipDesc: Boolean,
    skipTableText: Boolean
) {
    val u = b.fontPx
    if (b.todo > 0) {
        val sz = b.todoSize
        val tl = Offset(b.x + b.todoDx, b.y + b.todoDy)
        val r = CornerRadius(sz * 0.22f)
        if (b.todo == 2) {
            drawRoundRect(Color(0xFF7B5CFF), tl, Size(sz, sz), r)
            val p = Path()
            p.moveTo(tl.x + sz * 0.24f, tl.y + sz * 0.52f)
            p.lineTo(tl.x + sz * 0.43f, tl.y + sz * 0.72f)
            p.lineTo(tl.x + sz * 0.78f, tl.y + sz * 0.30f)
            drawPath(p, Color.White, style = Stroke(width = sz * 0.13f, cap = StrokeCap.Round))
        } else {
            val sw = sz * 0.10f
            drawRoundRect(
                fg.copy(alpha = 0.75f), Offset(tl.x + sw / 2f, tl.y + sw / 2f),
                Size(sz - sw, sz - sw), r, style = Stroke(width = sw)
            )
        }
    }
    b.descLayout?.takeIf { !skipDesc }?.let { dl ->
        drawText(dl, color = fg.copy(alpha = 0.6f), topLeft = Offset(b.x + b.descDx, b.y + b.descDy))
    }
    val ip = b.imgPath
    if (ip != null) {
        val ox = b.x + b.imgDx
        val oy = b.y + b.imgDy
        val bmp = images[ip]
        val clip = Path().apply {
            addRoundRect(androidx.compose.ui.geometry.RoundRect(ox, oy, ox + b.imgW, oy + b.imgH, CornerRadius(u * 0.25f)))
        }
        clipPath(clip) {
            if (bmp != null) {
                drawImage(
                    bmp,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(bmp.width, bmp.height),
                    dstOffset = IntOffset(ox.roundToInt(), oy.roundToInt()),
                    dstSize = IntSize(b.imgW.roundToInt().coerceAtLeast(1), b.imgH.roundToInt().coerceAtLeast(1))
                )
            } else {
                drawRect(fg.copy(alpha = 0.12f), Offset(ox, oy), Size(b.imgW, b.imgH))
            }
        }
    }
    b.table?.let { t ->
        val ox = b.x + b.tableDx
        val oy = b.y + b.tableDy
        val lc = fg.copy(alpha = 0.45f)
        val lw = (u * 0.06f).coerceAtLeast(0.6f)
        drawRect(lc, Offset(ox, oy), Size(t.w, t.h), style = Stroke(width = lw))
        var yy = oy
        for ((ri, row) in t.cells.withIndex()) {
            var xx = ox
            for ((ci, cl) in row.withIndex()) {
                if (!skipTableText) drawText(cl, color = fg, topLeft = Offset(xx + t.pad, yy + t.pad / 2f))
                xx += t.colW[ci]
                if (ci < t.colW.size - 1) drawLine(lc, Offset(xx, oy), Offset(xx, oy + t.h), lw)
            }
            yy += t.rowH[ri]
            if (ri < t.rowH.size - 1) drawLine(lc, Offset(ox, yy), Offset(ox + t.w, yy), lw)
        }
    }
}

/** 主题外侧「添加徽章 / 折叠标记」圆心。out：0右 1左 2下 3上。 */
internal fun mindAnchor(b: MBox, d: Float): Offset {
    val gap = 4f * d + 5f * d
    return when (b.out) {
        0 -> Offset(b.right + gap, b.cy)
        1 -> Offset(b.x - gap, b.cy)
        2 -> Offset(b.cx, b.bottom + gap)
        else -> Offset(b.cx, b.y - gap)
    }
}

/**
 * 把一份导图布局画出来（布局空间坐标，调用方先做平移缩放）。
 * 屏幕画布与导出图片共用，保证导出和看到的一模一样。selected / editingId 导出时传 null。
 */
internal fun DrawScope.drawMindContent(
    layout: MLayout,
    sc: MScheme,
    canvasBg: Color,
    d: Float,
    selected: String?,
    editingId: String?,
    readOnly: Boolean,
    images: Map<String, androidx.compose.ui.graphics.ImageBitmap> = emptyMap(),
    descEditId: String? = null,
    tableEditId: String? = null
) {
    val br = 5f * d
    val lineW = 1f * d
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
            val tc = if (b.placeholder) {
                if (b.level == 0) sc.rootPh else fg.copy(alpha = 0.35f)
            } else fg
            drawText(b.textLayout, color = tc, topLeft = Offset(b.x + b.titleDx, b.y + b.titleDy))
        }
        drawMindRich(b, fg, images, b.id == descEditId, b.id == tableEditId)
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
                val c = mindAnchor(b, d)
                drawCircle(Color(0xFFB4B4B4), br, c)
                val a = 2.4f * d
                drawLine(Color.White, Offset(c.x - a, c.y), Offset(c.x + a, c.y), 1.2f * d, StrokeCap.Round)
                drawLine(Color.White, Offset(c.x, c.y - a), Offset(c.x, c.y + a), 1.2f * d, StrokeCap.Round)
            }
        }
        if (b.hidden > 0) {
            val c = mindAnchor(b, d)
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


/**
 * 官方主题气泡（editor-ee7f6439.js 的 rh 组件 + editor.html 样式）：
 * 底 #51565D、圆角 4、字 12 #F4F4F5；项与项之间 0.5×16 的白 20% 分隔线，项间距 9，上下内边距 6（总高约 31dp）；
 * 离主题 10dp，上方放不下翻到下方；水平居中于主题并夹在画布内；三角在气泡中线上，指向主题。
 * 项：收缩/展开（有下级时）、进入此主题、编辑（可编辑时）、⋯（更多操作，常驻）。
 */
@Composable
private fun MindTopicBubble(
    topY: Float,
    bottomY: Float,
    centerX: Float,
    collapseLabel: String?,
    canDrill: Boolean,
    canEdit: Boolean,
    onCollapse: () -> Unit,
    onDrill: () -> Unit,
    onEdit: () -> Unit,
    onMore: () -> Unit
) {
    val density = LocalDensity.current
    val bg = Color(0xFF51565D)
    val fgc = Color(0xFFF4F4F5)
    val gapPx = with(density) { 10.dp.toPx() }
    var below = false
    androidx.compose.foundation.layout.Box(
        Modifier.layout { measurable, constraints ->
            val p = measurable.measure(androidx.compose.ui.unit.Constraints())
            val x = (centerX - p.width / 2f).roundToInt()
                .coerceIn(0, (constraints.maxWidth - p.width).coerceAtLeast(0))
            var y = (topY - gapPx - p.height).roundToInt()
            below = y < 0
            if (below) y = (bottomY + gapPx).roundToInt()
            layout(constraints.maxWidth, constraints.maxHeight) { p.place(x, y) }
        }
    ) {
        Row(
            Modifier
                .drawBehind {
                    // 三角：宽 8.5 高 5，在气泡水平中线（官方 left:50%），朝向主题
                    val w = 8.5.dp.toPx()
                    val h = 5.dp.toPx()
                    val cx = size.width / 2f
                    val path = androidx.compose.ui.graphics.Path().apply {
                        if (!below) {
                            moveTo(cx - w / 2f, size.height - 0.5f); lineTo(cx + w / 2f, size.height - 0.5f); lineTo(cx, size.height + h)
                        } else {
                            moveTo(cx - w / 2f, 0.5f); lineTo(cx + w / 2f, 0.5f); lineTo(cx, -h)
                        }
                        close()
                    }
                    drawPath(path, bg)
                }
                .clip(RoundedCornerShape(4.dp))
                .background(bg)
                .padding(horizontal = 4.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val entries = buildList<Pair<String?, () -> Unit>> {
                if (collapseLabel != null) add(collapseLabel to onCollapse)
                if (canDrill) add("进入此主题" to onDrill)
                if (canEdit) add("编辑" to onEdit)
                add(null to onMore)
            }
            entries.forEachIndexed { i, (label, act) ->
                if (i > 0) {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .width(0.5.dp)
                            .height(16.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )
                }
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .height(31.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = act
                        )
                        .padding(horizontal = 4.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (label != null) {
                        androidx.compose.material3.Text(label, color = fgc, fontSize = 12.sp, maxLines = 1)
                    } else {
                        androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
                            val k = size.width / 16f
                            listOf(3.5f, 8f, 12.5f).forEach { x ->
                                drawCircle(fgc, 1.17f * k, Offset(x * k, 8f * k))
                            }
                        }
                    }
                }
            }
        }
    }
}
