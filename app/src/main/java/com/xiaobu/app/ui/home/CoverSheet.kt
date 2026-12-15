package com.xiaobu.app.ui.home

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.xiaobu.app.ui.CoverImages
import com.xiaobu.app.ui.CoverPresets
import com.xiaobu.app.ui.theme.LocalPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 官方“更换封面”（list_fragment_folder_cover + sf.d）：Material BottomSheetDialog。
 *
 * - 窗口：整屏对话框，背景压暗 20%（ListCoverBottomSheetDialog backgroundDimAmount=0.2），
 *   进出场是 design_bottom_sheet_slide_in/out（从下方 20% 滑入 + 淡入，150ms）。
 * - 面板：顶部 8dp 圆角白底；初始半屏——顶边在“状态栏下 + 屏宽 × 9/16”处（Material 默认 peek）；
 *   上拉到状态栏下沿即全屏；半屏时再往下拖 / 点灰色处 / 返回键 = 关闭。
 *   列表在半屏时往上滑，先把面板拉满再滚列表；列表在顶时往下拖，先把面板往下拉（BottomSheetBehavior 的嵌套滚动）。
 * - 内容：拖动横杠 40×4dp #4D000000 圆角 3dp（上边距 6dp）；标题 16sp #16181A（离横杠 12dp）；
 *   列表离标题 9dp，左右 14dp；4 列、列间距 5dp；每格宽高比 75:97，里面图片内缩 4dp、圆角 6dp；
 *   分组标题 14sp、高 20dp、左缩 4dp，非首组上方 21dp，下方 4dp；每格下方 5dp。
 *   选中格外圈 2dp #B2B3B4 圆环（list_folder_cover_selected_mask）；按下时图片盖 50% 黑（PressFilterImageView）。
 *   没有右上角关闭钮，也没有“恢复默认封面”按钮。
 * - 点任一封面：立即应用并关闭。
 */
@Composable
internal fun CoverBottomSheet(
    isSolidSelected: (Int) -> Boolean,
    isImageSelected: (String) -> Boolean,
    onDismiss: () -> Unit,
    onPickSolid: (Int) -> Unit,
    onPickImage: (String) -> Unit
) {
    val palette = LocalPalette.current
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val statusTopDp = remember {
        val id = ctx.resources.getIdentifier("status_bar_height", "dimen", "android")
        if (id > 0) ctx.resources.getDimension(id) / ctx.resources.displayMetrics.density else 29.7f
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val view = LocalView.current
        val animApplied = remember { booleanArrayOf(false) }
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            if (!animApplied[0]) {
                window.setWindowAnimations(com.xiaobu.app.R.style.CoverSheetAnim)
                animApplied[0] = true
            }
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
            // 官方 backgroundDimAmount = 0.2；用系统的 dim 层，它不跟着窗口的滑动位移，只跟着淡入淡出。
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window.setDimAmount(0.2f)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !palette.isDark
                isAppearanceLightNavigationBars = !palette.isDark
            }
        }
        val noRipple = remember { MutableInteractionSource() }
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = noRipple, indication = null) { onDismiss() }
        ) {
            val totalH = with(density) { maxHeight.toPx() }
            val expandedTop = with(density) { statusTopDp.dp.toPx() }
            // Material 默认 peek：父容器高 - 父容器宽 × 9/16（父容器 = 状态栏以下的区域）。
            val collapsedTop = expandedTop + with(density) { maxWidth.toPx() } * 9f / 16f
            val peek = totalH - collapsedTop

            var top by remember(collapsedTop) { mutableFloatStateOf(collapsedTop) }
            val scope = rememberCoroutineScope()
            val jobHolder = remember { arrayOfNulls<Job>(1) }

            fun settle(vy: Float) {
                jobHolder[0]?.cancel()
                val small = 200f
                val target: Float
                var hide = false
                if (vy < -small) {
                    target = expandedTop
                } else {
                    // BottomSheetBehavior.shouldHide：已拖过半屏线、且（加上 0.1 秒惯性后）超过 peek 的一半。
                    val shouldHide = top > collapsedTop &&
                        abs((top + vy * 0.1f) - collapsedTop) / peek > 0.5f
                    if (shouldHide) {
                        target = totalH
                        hide = true
                    } else if (vy > small) {
                        target = collapsedTop
                    } else {
                        target = if (abs(top - expandedTop) < abs(top - collapsedTop)) expandedTop else collapsedTop
                    }
                }
                jobHolder[0] = scope.launch {
                    // ViewDragHelper 的 settle 曲线：quintic ease-out。
                    animate(
                        initialValue = top,
                        targetValue = target,
                        animationSpec = tween(300, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    ) { v, _ -> top = v }
                    if (hide) onDismiss()
                }
            }

            fun dragBy(dy: Float) {
                jobHolder[0]?.cancel()
                top = (top + dy).coerceIn(expandedTop, totalH)
            }

            val connection = remember(expandedTop, totalH, collapsedTop) {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        val dy = available.y
                        if (dy < 0f && top > expandedTop) {
                            val before = top
                            dragBy(dy)
                            return Offset(0f, top - before)
                        }
                        return Offset.Zero
                    }

                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                        val dy = available.y
                        // 只响应手指拖动；列表自己的惯性滑到顶时不拉动面板（否则松手后没人来收尾）。
                        if (dy > 0f && source == NestedScrollSource.UserInput) {
                            val before = top
                            dragBy(dy)
                            return Offset(0f, top - before)
                        }
                        return Offset.Zero
                    }

                    override suspend fun onPreFling(available: Velocity): Velocity {
                        if (top > expandedTop) {
                            settle(available.y)
                            return available
                        }
                        return Velocity.Zero
                    }
                }
            }

            val bg = if (palette.isDark) palette.surface else Color.White
            val inkTitle = if (palette.isDark) palette.text else Color(0xFF16181A)
            Column(
                Modifier
                    .offset { IntOffset(0, top.roundToInt()) }
                    .fillMaxWidth()
                    .height(with(density) { (totalH - expandedTop).toDp() })
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(bg)
                    .clickable(interactionSource = noRipple, indication = null) { }
                    .nestedScroll(connection)
            ) {
                // 横杠 + 标题：可直接拖动面板。
                Column(
                    Modifier
                        .fillMaxWidth()
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { dy -> dragBy(dy) },
                            onDragStopped = { v -> settle(v) }
                        )
                ) {
                    Box(
                        Modifier
                            .padding(top = 6.dp)
                            .align(Alignment.CenterHorizontally)
                            .size(width = 40.dp, height = 4.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (palette.isDark) Color(0x4DFFFFFF) else Color(0x4D000000))
                    )
                    Text(
                        "更换封面",
                        fontSize = 16.sp,
                        color = inkTitle,
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 9.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(5.dp)
                ) {
                    // 纯色（官方同样是第一组，且它自己的分组标题叫“纯色”）。
                    item(span = { GridItemSpan(maxLineSpan) }) { CoverGroupTitle("纯色", first = true, color = inkTitle) }
                    items(CoverPresets.solidColors.size) { i ->
                        val c = CoverPresets.solidColors[i]
                        CoverCell(selected = isSolidSelected(c), onClick = { onPickSolid(c) }) {
                            Box(Modifier.fillMaxSize().background(Color(c)))
                        }
                    }
                    CoverImages.sections.forEach { section ->
                        item(span = { GridItemSpan(maxLineSpan) }) { CoverGroupTitle(section.title, first = false, color = inkTitle) }
                        items(section.keys.size) { i ->
                            val key = section.keys[i]
                            CoverCell(selected = isImageSelected(key), onClick = { onPickImage(key) }) {
                                val bmp = CoverImages.rememberBitmap(key)
                                if (bmp != null) {
                                    androidx.compose.foundation.Image(
                                        bitmap = bmp,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(Modifier.fillMaxSize().background(palette.capsuleBg))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 分组标题：14sp、高 20dp、左缩 4dp；非首组上方 21dp（26 - 格子下边距 5），下方 4dp。 */
@Composable
private fun CoverGroupTitle(title: String, first: Boolean, color: Color) {
    Text(
        text = title,
        fontSize = 14.sp,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = if (first) 0.dp else 21.dp, bottom = 4.dp)
            .height(20.dp)
    )
}

/** 一格封面：宽高比 75:97，下方 5dp；图片内缩 4dp、圆角 6dp，按下盖 50% 黑；选中画外圈灰环。 */
@Composable
private fun CoverCell(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(Modifier.padding(bottom = 5.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(75f / 97f)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(interactionSource = src, indication = null) { onClick() }
            ) {
                content()
                if (pressed) Box(Modifier.fillMaxSize().background(Color(0x80000000)))
            }
            if (selected) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .border(BorderStroke(2.dp, Color(0xFFB2B3B4)), RoundedCornerShape(9.dp))
                )
            }
        }
    }
}
