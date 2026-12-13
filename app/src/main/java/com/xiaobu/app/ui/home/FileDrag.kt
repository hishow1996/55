package com.xiaobu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.ui.ArrowBackGlyph
import com.xiaobu.app.ui.theme.LocalPalette
import kotlin.math.max

/**
 * 首页文件拖动（对照官方 rf.d / CustomMoveStateLayout / DragCancelButtonLayout）：
 *  1. 长按文件：行变成白色悬浮卡（官方“选中”样式）；
 *  2. 不动直接松手：弹出文件设置菜单（和以前长按一致）；
 *  3. 长按后手指移动超过 max(触摸阈值, 24px)：进入拖动——被拖文件从列表里“抽走”，
 *     顶栏换成“← 标题 + 拖到这里取消”，手指处跟着 0.7 倍的文件卡片；
 *  4. 列表模式：行上 1/4 / 下 1/4 → 调整顺序（紫色插入线，仅“自定义排序”时可用），中间一半 → 移动到该文件夹
 *     （文件夹高亮成白卡，标题“移动至“xx””）；宫格模式同理，按左 1/4 / 右 1/4 分；
 *  5. 手指靠近列表上下 200px 内自动滚动（最大 40px/帧）；
 *  6. 松手：命中文件夹→移动，命中插入线→调整顺序，其余（含拖到“取消”上）→ 文件恢复原位。
 */
class FileDragState {
    /** 长按后、还没开始拖时高亮的那一行。 */
    var pressedId by mutableStateOf<String?>(null)
    var active by mutableStateOf(false)
    var dragIds by mutableStateOf<Set<String>>(emptySet())
    var dragDoc by mutableStateOf<com.xiaobu.app.data.Doc?>(null)

    /** 手指在列表容器内的位置（本地坐标，px）。 */
    var pointer by mutableStateOf(Offset.Zero)

    /** 拖动开始时手指的位置：松手没被接收时，卡片飞回这里（系统拖拽的“原位”）。 */
    var origin by mutableStateOf(Offset.Zero)

    /** 插入线（本地坐标），null=不显示。 */
    var lineRect by mutableStateOf<Rect?>(null)
    var lineVertical by mutableStateOf(false)

    /** 当前悬停的条目下标（拖动后的列表里），-1=无。 */
    var hoverIndex by mutableIntStateOf(-1)

    /** 官方 k：松手后插到这个下标之后（-1=最前）。 */
    var insertAfter by mutableIntStateOf(-1)

    /** 官方 l / m：松手执行调整顺序 / 移动。 */
    var wantReorder by mutableStateOf(false)
    var wantMove by mutableStateOf(false)

    /** 被高亮成“移入目标”的文件夹 id。 */
    var moveTargetId by mutableStateOf<String?>(null)
    var overCancel by mutableStateOf(false)

    /** 顶栏标题；null=用默认标题。 */
    var title by mutableStateOf<String?>(null)

    fun clearHover() {
        hoverIndex = -1
        insertAfter = -1
        wantReorder = false
        wantMove = false
        moveTargetId = null
        lineRect = null
    }

    fun reset() {
        pressedId = null
        active = false
        dragIds = emptySet()
        dragDoc = null
        overCancel = false
        title = null
        clearHover()
    }
}

/** 触点下的条目（容器本地坐标）。 */
data class DragHit(val index: Int, val rect: Rect)

/**
 * 长按 → 拖动手势。观察 Initial 通道，不抢答：长按成功后才消费事件（挡住列表滚动 / 行点击）。
 * 行自己的 onLongClick 要置空，由 onReleaseWithoutDrag 统一弹菜单。
 */
@Composable
fun Modifier.fileDragGesture(
    enabled: Boolean,
    hitTest: (Offset) -> DragHit?,
    onLongPress: (DragHit) -> Boolean,
    onDragStart: (DragHit, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset, Boolean) -> Unit,
    onReleaseWithoutDrag: (DragHit) -> Unit,
    onPressCancel: () -> Unit
): Modifier {
    val hit = rememberUpdatedState(hitTest)
    val lp = rememberUpdatedState(onLongPress)
    val ds = rememberUpdatedState(onDragStart)
    val dm = rememberUpdatedState(onDragMove)
    val de = rememberUpdatedState(onDragEnd)
    val rel = rememberUpdatedState(onReleaseWithoutDrag)
    val pc = rememberUpdatedState(onPressCancel)
    val vc = LocalViewConfiguration.current
    return this.pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val slop = vc.touchSlop
            val dragSlop = max(slop, 24f)
            // 等长按：期间手指抬起 / 移动超过阈值 / 多指 → 不是长按，放行给列表自己处理。
            val early = withTimeoutOrNull(vc.longPressTimeoutMillis) {
                while (true) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    val c = ev.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull true
                    if (!c.pressed) return@withTimeoutOrNull true
                    if ((c.position - down.position).getDistance() > slop) return@withTimeoutOrNull true
                }
            }
            if (early != null) return@awaitEachGesture

            val target = hit.value(down.position) ?: return@awaitEachGesture
            if (!lp.value(target)) return@awaitEachGesture

            var dragging = false
            var last = down.position
            var finished = false
            try {
                while (true) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    val c = ev.changes.firstOrNull { it.id == down.id }
                    if (c == null) {
                        finished = true
                        if (dragging) de.value(last, true) else pc.value()
                        break
                    }
                    last = c.position
                    if (c.changedToUpIgnoreConsumed()) {
                        c.consume()
                        finished = true
                        if (dragging) de.value(last, false) else rel.value(target)
                        break
                    }
                    if (!dragging && (last - down.position).getDistance() >= dragSlop) {
                        dragging = true
                        ds.value(target, last)
                    }
                    if (dragging) dm.value(last)
                    c.consume()
                }
            } finally {
                // 协程被取消（页面销毁 / 参数变化）时也要收尾，不然列表会一直停在“拖动中”。
                if (!finished) {
                    if (dragging) de.value(last, true) else pc.value()
                }
            }
        }
    }
}

/** 拖动中的顶栏：← 标题（16sp 中粗）+ 右侧“拖到这里取消”（官方 #5755D3，悬停时变白色胶囊 + 阴影）。 */
@Composable
fun DragHeaderBar(
    title: String,
    overCancel: Boolean,
    pageBg: Color,
    ink: Color,
    onCancelBounds: (Rect) -> Unit
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(pageBg)
            .height(48.dp)
            .padding(start = 9.8.dp, end = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 9.dp)
                .size(40.dp)
                .clip(CircleShape)
                .semantics { contentDescription = "返回" },
            contentAlignment = Alignment.Center
        ) {
            ArrowBackGlyph(tint = ink, glyphSize = 16.dp)
        }
        Box(
            modifier = Modifier
                .padding(top = 9.dp)
                .height(40.dp)
                .weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = ink,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 18.dp, end = 19.dp)
                .height(30.dp)
                .onGloballyPositioned { onCancelBounds(it.boundsInRoot()) }
                .then(
                    if (overCancel) Modifier
                        .shadow(10.dp, RoundedCornerShape(15.dp), ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                        .background(if (palette.isDark) palette.surface else Color.White, RoundedCornerShape(15.dp))
                    else Modifier
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "拖到这里取消",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF5755D3)
            )
        }
    }
}

/**
 * 跟手的文件卡片。官方拖动图是“被长按那一行（白色悬浮卡）”的截图，整体缩到约 0.63 倍、透明度约 0.7，
 * 圆角 8dp，带阴影（按官方截图实测：卡片 224×40dp = 356×63.6dp 的悬浮卡 × 0.629，字号 16→约 10sp）。
 * 手指在卡片正中间，卡片中心跟着手指走。
 *
 * @param rowWidth / rowHeight 缩放前的卡片尺寸（悬浮卡：屏宽 - 4dp，高 63.6dp）
 * @param contentWidth 里面行内容的真实宽度（整行宽，比悬浮卡左右各多 2dp，所以要左移 2dp 对齐）
 * @param contentShiftX / contentShiftY 行内容在卡片里的偏移（悬浮卡比整行上下略矮，向上提）
 */
@Composable
fun DragShadowCard(
    rowWidth: Dp,
    rowHeight: Dp,
    modifier: Modifier = Modifier,
    scale: Float = 0.629f,
    contentWidth: Dp = rowWidth,
    contentShiftX: Dp = 0.dp,
    contentShiftY: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val palette = LocalPalette.current
    Box(
        modifier = modifier
            .size(rowWidth * scale, rowHeight * scale)
            .shadow(8.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(if (palette.isDark) palette.surface else Color.White)
            .alpha(0.7f)
    ) {
        Box(
            Modifier
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .size(rowWidth, rowHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
        ) {
            // 内容按真实宽度、自然高度排版（不被卡片高度压扁，日期那一行才不会被切掉）。
            Box(
                Modifier
                    .requiredWidth(contentWidth)
                    .wrapContentHeight(Alignment.Top, unbounded = true)
                    .offset(contentShiftX, contentShiftY)
            ) {
                content()
            }
        }
    }
}

/** 松手没被接收时飞回起点的“残影”卡片。 */
class DragGhost(
    val doc: com.xiaobu.app.data.Doc,
    val from: Offset,
    val to: Offset,
    val durationMs: Int
)

/**
 * 拖动卡片（跟手 / 飞回共用）：官方实测 = “白色悬浮卡”（屏宽 - 4dp × 63.6dp）× 0.629，透明度 0.7，
 * 手指（center）在卡片正中间。宫格模式无官方实测，沿用 157×138dp × 0.7。
 */
@Composable
fun DragCardOverlay(
    doc: com.xiaobu.app.data.Doc,
    viewMode: Int,
    boxWidthPx: Int,
    density: Density,
    center: () -> Offset,
    alpha: () -> Float
) {
    val boxWDp = with(density) { boxWidthPx.toDp() }
    val cardScale = if (viewMode == 0) 0.629f else 0.7f
    val cardWDp = if (viewMode == 0) (boxWDp - 4.dp).coerceAtLeast(0.dp) else 157.dp
    val cardHDp = if (viewMode == 0) 63.6.dp else 138.dp
    val cwPx = with(density) { cardWDp.toPx() } * cardScale
    val chPx = with(density) { cardHDp.toPx() } * cardScale
    DragShadowCard(
        rowWidth = cardWDp,
        rowHeight = cardHDp,
        scale = cardScale,
        // 列表：行内容用整行宽，左移 2dp、上提 2.5dp 与悬浮卡对齐；宫格原样。
        contentWidth = if (viewMode == 0) boxWDp else cardWDp,
        contentShiftX = if (viewMode == 0) (-2).dp else 0.dp,
        contentShiftY = if (viewMode == 0) (-2.5).dp else 0.dp,
        modifier = Modifier
            .offset {
                val c = center()
                IntOffset((c.x - cwPx * 0.5f).toInt(), (c.y - chPx * 0.5f).toInt())
            }
            .graphicsLayer { this.alpha = alpha() }
    ) {
        if (viewMode == 0) DocRow(doc = doc)
        else DocGridCard(
            doc = doc, selecting = false, selected = false,
            onClick = {}, onLongClick = {}, onMoreClick = {}
        )
    }
}

/** 官方插入线颜色 base_color_b650。 */
val DragLineColor = Color(0xFF5856D5)
