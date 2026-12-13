package com.xiaobu.app.ui.editor

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 图片标注编辑器。
 *
 * 调用方把它放在全屏 Dialog（黑底）里；返回 / 取消由调用方 Dialog 的
 * onDismissRequest 处理，本文件内部不加 BackHandler。
 *
 * 所有标注坐标一律存为图片归一化坐标（x、y 为 0..1 的图片宽高比例），
 * 与屏幕尺寸无关；导出时再按最终裁剪框重映射到裁剪后的图上。
 */

// ---------------------------------------------------------------------------
// 常量
// ---------------------------------------------------------------------------

/** 画笔默认颜色。 */
private val BrushRed = Color(0xFFFF3B30)

/** 画笔宽 4dp。 */
private val BrushWidthDp = 4.dp

/** 马赛克笔触宽约 24dp。 */
private val MosaicWidthDp = 24.dp

/** 文字大小约为图片宽度的 4.5%。 */
private const val TextSizeRatio = 0.045f

/** 马赛克戳印间隔约 6dp。 */
private val MosaicStampGapDp = 6.dp

/** 全图（归一化）。裁剪框默认就是全图：不动框直接点“完成”就不裁。 */
private val FullCropRect = Rect(0f, 0f, 1f, 1f)

/** 裁剪框最小边（归一化）。 */
private const val CropMinEdge = 0.06f

/** 图片四周留的空白，让贴边的裁剪手柄也能整个露出来、抓得到。 */
private val CropMargin = 20.dp

/** 手柄触摸半径。 */
private val CropTouchRadius = 26.dp

/** 裁剪比例预设：显示名 → 宽/高（null = 自由，0 = 原图比例）。 */
private val CropRatios = listOf(
    "自由" to null,
    "原图" to 0f,
    "1:1" to 1f,
    "4:3" to (4f / 3f),
    "3:4" to (3f / 4f),
    "16:9" to (16f / 9f),
    "9:16" to (9f / 16f),
)

/** 完成药丸紫色（官方实测 #5856D5，与品牌主色一致）。 */
private val PurplePill = Color(0xFF5856D5)

/** 选中工具的高亮色。 */
private val ToolSelected = Color(0xFFBB86FC)

/** 不可用按钮颜色：白色 38% 透明。 */
private val DisabledWhite = Color.White.copy(alpha = 0.38f)

/** 裁剪框边线蓝色。 */
private val CropBlue = Color(0xFF2196F3)

/** 解码时最长边上限。 */
private const val MaxDecodeEdge = 2048

/** 马赛克像素化中间宽度（约 40px）。 */
private const val PixelateWidth = 40

// ---------------------------------------------------------------------------
// 操作栈模型（画笔 / 文字 / 马赛克 / 裁剪共用一个栈，顺序即绘制顺序）
// ---------------------------------------------------------------------------

private sealed interface Op

/** 画笔笔画：points 为归一化坐标，widthRatio 为笔宽占图片宽度的比例。 */
private data class StrokeOp(
    val points: List<Offset>,
    val widthRatio: Float,
    val color: Color,
) : Op

/** 文字：(x, y) 为归一化落点（文字左上角），sizeRatio 为字号占图片宽度的比例。 */
private data class TextOp(
    val x: Float,
    val y: Float,
    val text: String,
    val sizeRatio: Float,
    val color: Color,
) : Op

/** 马赛克笔画：points 为归一化坐标，widthRatio 为笔触宽占图片宽度的比例。 */
private data class MosaicOp(
    val points: List<Offset>,
    val widthRatio: Float,
) : Op

/**
 * 裁剪操作：rect 为归一化裁剪框，prevRect 为本次裁剪之前的裁剪框
 *（null 表示之前是全图）。栈里最多保留一个裁剪操作；撤销一个裁剪
 * 操作时回到 prevRect（可能为 null，即全图）。
 */
private data class CropOp(
    val rect: Rect,
    val prevRect: Rect?,
) : Op

private enum class Tool { BRUSH, TEXT, MOSAIC, CROP }

// 裁剪手柄编号：0~7 为 4 角 + 4 边中点，8 为框内移动，-1 为未命中。
private const val HANDLE_NONE = -1
private const val HANDLE_MOVE = 8

// ---------------------------------------------------------------------------
// 公开接口
// ---------------------------------------------------------------------------

/**
 * 图片标注编辑器。
 *
 * @param sourceFile 待标注的图片文件（原图保留不删，完成后另存新文件）。
 * @param onCancel 取消：不写任何文件。
 * @param onDone 完成：回调参数为合成后的新文件。
 */
@Composable
fun ImageAnnotationEditor(
    sourceFile: File,
    onCancel: () -> Unit,
    onDone: (annotatedFile: File) -> Unit,
    topInset: Dp = 0.dp,
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    // ---- 解码（后台线程，inSampleSize 限制最长边 ≤ 2048） ----
    var bitmap by remember(sourceFile) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(sourceFile) { mutableStateOf(false) }
    LaunchedEffect(sourceFile) {
        val decoded = withContext(Dispatchers.Default) { decodeSampled(sourceFile) }
        if (decoded == null) loadFailed = true else bitmap = decoded
    }

    // ---- 操作栈 ----
    val ops = remember(sourceFile) { mutableStateListOf<Op>() }
    val redoStack = remember(sourceFile) { mutableStateListOf<Op>() }
    // 当前已提交的裁剪框（null = 全图）。与栈里的 CropOp 保持同步。
    var cropRect by remember(sourceFile) { mutableStateOf<Rect?>(null) }

    var tool by remember(sourceFile) { mutableStateOf(Tool.BRUSH) }
    var isSaving by remember(sourceFile) { mutableStateOf(false) }

    // 进行中的笔画（画笔 / 马赛克共用形态，松手后入栈）。
    var liveStroke by remember { mutableStateOf<StrokeOp?>(null) }
    var liveMosaic by remember { mutableStateOf<MosaicOp?>(null) }

    // 文字输入框状态。
    var textDialogPoint by remember { mutableStateOf<Offset?>(null) }
    var textInput by remember { mutableStateOf("") }

    // 裁剪拖拽状态（draft 只在拖动过程中存在，松手才提交入栈）。
    var cropDraft by remember { mutableStateOf<Rect?>(null) }
    // 当前锁定的裁剪比例（显示名，“自由”= 不锁）。
    var ratioLabel by remember(sourceFile) { mutableStateOf("自由") }

    fun pushOp(op: Op) {
        ops.add(op)
        redoStack.clear()
    }

    fun undo() {
        if (ops.isEmpty()) return
        val op = ops.removeAt(ops.lastIndex)
        redoStack.add(op)
        if (op is CropOp) cropRect = op.prevRect
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val op = redoStack.removeAt(redoStack.lastIndex)
        ops.add(op)
        if (op is CropOp) cropRect = op.rect
    }

    /**
     * 提交一次裁剪：栈里最多一个裁剪操作——先删掉旧的裁剪操作，
     * 再把新框（带上旧框作为 prevRect）追加到栈尾；同时清空重做栈。
     * 撤销时回到 prevRect，全图为初始态（prevRect == null）。
     */
    fun commitCrop(rect: Rect) {
        if (rect == cropRect) return
        val prev = cropRect
        val oldIndex = ops.indexOfLast { it is CropOp }
        if (oldIndex >= 0) ops.removeAt(oldIndex)
        ops.add(CropOp(rect, prev))
        cropRect = rect
        redoStack.clear()
    }

    /** 比例预设：选中后把框换成该比例下“最大的框”（以当前框中心为准，贴边时平移进图内）。 */
    fun applyRatio(label: String) {
        val b = bitmap ?: return
        ratioLabel = label
        val px = cropRatioPx(label, b) ?: return
        val rn = px * b.height / b.width
        val cur = cropDraft ?: cropRect ?: FullCropRect
        commitCrop(fitRatioRect(cur, rn))
    }

    val undoEnabled = ops.isNotEmpty()
    val redoEnabled = redoStack.isNotEmpty()

    fun doSave() {
        val src = bitmap ?: return
        if (isSaving) return
        isSaving = true
        scope.launch {
            val out = withContext(Dispatchers.Default) {
                composeAndSave(src, ops.toList(), cropRect, sourceFile)
            }
            isSaving = false
            if (out != null) {
                onDone(out)
            } else {
                Toast.makeText(context, "保存失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // ---- 顶部：左黑色药丸“取消”、右紫色药丸“完成”（避开状态栏） ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 12.dp, start = 20.dp, end = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PillButton(
                text = "取消",
                background = Color.Black,
                borderColor = Color.White.copy(alpha = 0.15f),
                onClick = onCancel,
            )
            if (!loadFailed) {
                PillButton(
                    text = if (isSaving) "保存中…" else "完成",
                    background = PurplePill,
                    borderColor = null,
                    onClick = { if (!isSaving) doSave() },
                )
            }
        }

        // ---- 中间：图片区（图片居中、等比适配，四周留 20dp 给裁剪手柄） ----
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            when {
                loadFailed -> {
                    Text(text = "图片不存在", color = Color.White, fontSize = 16.sp)
                }
                bitmap == null -> {
                    Text(text = "加载中…", color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp)
                }
                else -> {
                    val bmp = bitmap!!
                    val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                    val pixelated = remember(bmp) { pixelate(bmp).asImageBitmap() }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val boxW = constraints.maxWidth.toFloat()
                        val boxH = constraints.maxHeight.toFloat()
                        val marginPx = with(density) { CropMargin.toPx() }
                        val availW = (boxW - 2f * marginPx).coerceAtLeast(1f)
                        val availH = (boxH - 2f * marginPx).coerceAtLeast(1f)

                        // 裁剪模式显示全图 + 裁剪框；其它工具下已裁过的图只显示框内部分。
                        val view: Rect = if (tool == Tool.CROP) FullCropRect else (cropRect ?: FullCropRect)
                        val viewPxW = (bmp.width * view.width).coerceAtLeast(1f)
                        val viewPxH = (bmp.height * view.height).coerceAtLeast(1f)
                        val scale = min(availW / viewPxW, availH / viewPxH)
                        // 当前可见部分的显示尺寸与左上角（相对本区域，居中）。
                        val dispW = viewPxW * scale
                        val dispH = viewPxH * scale
                        val originX = (boxW - dispW) / 2f
                        val originY = (boxH - dispH) / 2f
                        // 整张原图按同一比例显示出来的尺寸（view 只是其中一块）。
                        val fullW = bmp.width * scale
                        val fullH = bmp.height * scale

                        /** 触点（本区域坐标）→ 整图归一化坐标，夹在可见范围内。 */
                        fun toNormalized(pos: Offset): Offset = Offset(
                            x = (view.left + (pos.x - originX) / fullW).coerceIn(view.left, view.right),
                            y = (view.top + (pos.y - originY) / fullH).coerceIn(view.top, view.bottom),
                        )

                        val shownCropRect: Rect? = if (tool == Tool.CROP) {
                            cropDraft ?: cropRect ?: FullCropRect
                        } else {
                            null
                        }

                        // 画笔 / 马赛克笔宽换算成“占图片宽度的比例”。
                        val brushRatio = remember(bmp, density) {
                            with(density) { BrushWidthDp.toPx() } / bmp.width.toFloat()
                        }
                        val mosaicRatio = remember(bmp, density) {
                            with(density) { MosaicWidthDp.toPx() } / bmp.width.toFloat()
                        }

                        // ---- 手势：按当前工具分别挂接（整块区域都能响应，手柄露在图外也抓得到） ----
                        val gestureModifier = when (tool) {
                            Tool.BRUSH -> Modifier.pointerInput(tool, originX, originY, fullW, fullH, view) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        liveStroke = StrokeOp(
                                            points = listOf(toNormalized(offset)),
                                            widthRatio = brushRatio,
                                            color = BrushRed,
                                        )
                                    },
                                    onDragEnd = {
                                        liveStroke?.let { pushOp(it) }
                                        liveStroke = null
                                    },
                                    onDragCancel = { liveStroke = null },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val p = toNormalized(change.position)
                                        liveStroke = liveStroke?.let { cur ->
                                            val last = cur.points.lastOrNull()
                                            if (last == null || (last - p).getDistance() > 0.001f) {
                                                cur.copy(points = cur.points + p)
                                            } else {
                                                cur
                                            }
                                        }
                                    },
                                )
                            }
                            Tool.MOSAIC -> Modifier.pointerInput(tool, originX, originY, fullW, fullH, view) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        liveMosaic = MosaicOp(
                                            points = listOf(toNormalized(offset)),
                                            widthRatio = mosaicRatio,
                                        )
                                    },
                                    onDragEnd = {
                                        liveMosaic?.let { pushOp(it) }
                                        liveMosaic = null
                                    },
                                    onDragCancel = { liveMosaic = null },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val p = toNormalized(change.position)
                                        liveMosaic = liveMosaic?.let { cur ->
                                            val last = cur.points.lastOrNull()
                                            if (last == null || (last - p).getDistance() > 0.001f) {
                                                cur.copy(points = cur.points + p)
                                            } else {
                                                cur
                                            }
                                        }
                                    },
                                )
                            }
                            Tool.TEXT -> Modifier.pointerInput(tool, originX, originY, fullW, fullH, view) {
                                detectTapGestures { offset ->
                                    textDialogPoint = toNormalized(offset)
                                    textInput = ""
                                }
                            }
                            // 裁剪：自己处理按下→拖动，按下那一刻就判定抓的是哪个手柄（不等滑动阈值，
                            // 所以不会“抓偏”或“头一段拖动被吞掉”），拖到哪框跟到哪。
                            Tool.CROP -> Modifier.pointerInput(tool, originX, originY, dispW, dispH) {
                                val touchPx = CropTouchRadius.toPx()
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startRect = cropDraft ?: cropRect ?: FullCropRect
                                    val handle = findCropHandle(
                                        pointPx = down.position - Offset(originX, originY),
                                        rect = startRect,
                                        dispW = dispW,
                                        dispH = dispH,
                                        touchPx = touchPx,
                                    )
                                    if (handle == HANDLE_NONE) return@awaitEachGesture
                                    down.consume()
                                    val rn = cropRatioPx(ratioLabel, bmp)?.let { it * bmp.height / bmp.width }
                                    var draft = startRect
                                    var changed = false
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) break
                                        val d = ch.positionChange()
                                        if (d != Offset.Zero) {
                                            val moved = moveCropRect(draft, handle, d.x / dispW, d.y / dispH, rn)
                                            if (moved != draft) {
                                                draft = moved
                                                cropDraft = moved
                                                changed = true
                                            }
                                            ch.consume()
                                        }
                                    }
                                    if (changed) commitCrop(draft)
                                    cropDraft = null
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(gestureModifier),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // 只画可见窗口：先裁到图片显示区，再把整图平移到“view 左上角对齐窗口左上角”。
                                clipRect(
                                    left = originX,
                                    top = originY,
                                    right = originX + dispW,
                                    bottom = originY + dispH,
                                ) {
                                    translate(
                                        left = originX - view.left * fullW,
                                        top = originY - view.top * fullH,
                                    ) {
                                        drawImage(
                                            image = imageBitmap,
                                            dstSize = IntSize(fullW.roundToInt(), fullH.roundToInt()),
                                        )
                                        for (op in ops) {
                                            when (op) {
                                                is StrokeOp -> drawStrokePreview(op, fullW, fullH)
                                                is TextOp -> drawTextPreview(
                                                    op = op,
                                                    canvasWidth = fullW,
                                                    canvasHeight = fullH,
                                                    measurer = textMeasurer,
                                                )
                                                is MosaicOp -> drawMosaicPreview(
                                                    op = op,
                                                    canvasWidth = fullW,
                                                    canvasHeight = fullH,
                                                    pixelated = pixelated,
                                                    density = density,
                                                )
                                                is CropOp -> Unit // 裁剪只影响显示窗口与导出
                                            }
                                        }
                                        liveStroke?.let { drawStrokePreview(it, fullW, fullH) }
                                        liveMosaic?.let {
                                            drawMosaicPreview(
                                                op = it,
                                                canvasWidth = fullW,
                                                canvasHeight = fullH,
                                                pixelated = pixelated,
                                                density = density,
                                            )
                                        }
                                    }
                                }

                                // 裁剪模式：框外暗色遮罩 + 三分线 + 蓝边 + 8 个手柄。
                                shownCropRect?.let { rect ->
                                    drawCropOverlay(
                                        rect = rect,
                                        originX = originX,
                                        originY = originY,
                                        dispW = dispW,
                                        dispH = dispH,
                                        density = density,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- 裁剪比例条（仅裁剪工具下显示） ----
        if (!loadFailed && bitmap != null && tool == Tool.CROP) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for ((label, _) in CropRatios) {
                    val on = label == ratioLabel
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f))
                            .clickable { applyRatio(label) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (on) ToolSelected else Color.White,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        // ---- 底部工具栏：左画笔/文字/马赛克/裁剪，右撤销/重做 ----
        if (!loadFailed && bitmap != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp + navBottom),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToolButton(
                        selected = tool == Tool.BRUSH,
                        onClick = { tool = Tool.BRUSH },
                        contentDescription = "画笔",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Brush,
                            contentDescription = null,
                            tint = if (tool == Tool.BRUSH) ToolSelected else Color.White,
                        )
                    }
                    ToolButton(
                        selected = tool == Tool.TEXT,
                        onClick = { tool = Tool.TEXT },
                        contentDescription = "文字",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TextFields,
                            contentDescription = null,
                            tint = if (tool == Tool.TEXT) ToolSelected else Color.White,
                        )
                    }
                    ToolButton(
                        selected = tool == Tool.MOSAIC,
                        onClick = { tool = Tool.MOSAIC },
                        contentDescription = "马赛克",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridOn,
                            contentDescription = null,
                            tint = if (tool == Tool.MOSAIC) ToolSelected else Color.White,
                        )
                    }
                    ToolButton(
                        selected = tool == Tool.CROP,
                        onClick = { tool = Tool.CROP },
                        contentDescription = "裁剪",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Crop,
                            contentDescription = null,
                            tint = if (tool == Tool.CROP) ToolSelected else Color.White,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToolButton(
                        selected = false,
                        enabled = undoEnabled,
                        onClick = { undo() },
                        contentDescription = "撤销",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Undo,
                            contentDescription = null,
                            tint = if (undoEnabled) Color.White else DisabledWhite,
                        )
                    }
                    ToolButton(
                        selected = false,
                        enabled = redoEnabled,
                        onClick = { redo() },
                        contentDescription = "重做",
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Redo,
                            contentDescription = null,
                            tint = if (redoEnabled) Color.White else DisabledWhite,
                        )
                    }
                }
            }
        }
    }

    // ---- 文字输入框 ----
    if (textDialogPoint != null) {
        val point = textDialogPoint!!
        AlertDialog(
            onDismissRequest = { textDialogPoint = null },
            title = { Text("添加文字") },
            text = {
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    singleLine = true,
                    placeholder = { Text("输入文字") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val text = textInput.trim()
                        if (text.isNotEmpty()) {
                            pushOp(
                                TextOp(
                                    x = point.x,
                                    y = point.y,
                                    text = text,
                                    sizeRatio = TextSizeRatio,
                                    color = BrushRed,
                                ),
                            )
                        }
                        textDialogPoint = null
                    },
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { textDialogPoint = null }) { Text("取消") }
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 小组件
// ---------------------------------------------------------------------------

/** 顶部药丸按钮（约 60×36dp，圆角 18dp）。 */
@Composable
private fun PillButton(
    text: String,
    background: Color,
    borderColor: Color?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 60.dp, height = 36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(18.dp))
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Text(text = text, color = Color.White, fontSize = 14.sp)
    }
}

/** 底部工具栏按钮（44dp 触摸区，选中时带浅色圆底）。 */
@Composable
private fun ToolButton(
    selected: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        content()
    }
}

// ---------------------------------------------------------------------------
// 预览绘制（Compose Canvas，坐标按显示尺寸换算）
// ---------------------------------------------------------------------------

private fun DrawScope.drawStrokePreview(op: StrokeOp, canvasWidth: Float, canvasHeight: Float) {
    if (op.points.isEmpty()) return
    val widthPx = op.widthRatio * canvasWidth
    if (op.points.size == 1) {
        val p = Offset(op.points[0].x * canvasWidth, op.points[0].y * canvasHeight)
        drawCircle(color = op.color, radius = widthPx / 2f, center = p)
        return
    }
    val path = ComposePath()
    op.points.forEachIndexed { index, p ->
        val px = Offset(p.x * canvasWidth, p.y * canvasHeight)
        if (index == 0) path.moveTo(px.x, px.y) else path.lineTo(px.x, px.y)
    }
    drawPath(
        path = path,
        color = op.color,
        style = Stroke(width = widthPx, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
    )
}

private fun DrawScope.drawTextPreview(
    op: TextOp,
    canvasWidth: Float,
    canvasHeight: Float,
    measurer: androidx.compose.ui.text.TextMeasurer,
) {
    val fontSizePx = op.sizeRatio * canvasWidth
    val style = TextStyle(color = op.color, fontSize = with(density) { fontSizePx.toSp() })
    val layout = measurer.measure(text = AnnotatedString(op.text), style = style)
    val x = (op.x * canvasWidth).coerceIn(0f, max(0f, canvasWidth - layout.size.width))
    val y = (op.y * canvasHeight).coerceIn(0f, max(0f, canvasHeight - layout.size.height))
    drawText(layout, topLeft = Offset(x, y))
}

/**
 * 马赛克预览：沿笔画每隔约 6dp 戳一个圆，圆内裁剪后画像素化图。
 * 圆半径 = 笔触宽的一半（按显示尺寸换算）。
 */
private fun DrawScope.drawMosaicPreview(
    op: MosaicOp,
    canvasWidth: Float,
    canvasHeight: Float,
    pixelated: androidx.compose.ui.graphics.ImageBitmap,
    density: androidx.compose.ui.unit.Density,
) {
    if (op.points.isEmpty()) return
    val radiusPx = op.widthRatio * canvasWidth / 2f
    val gapPx = with(density) { MosaicStampGapDp.toPx() }
    val pts = op.points.map { Offset(it.x * canvasWidth, it.y * canvasHeight) }
    stampAlongPath(
        points = pts,
        gapPx = gapPx,
        stamp = { center ->
            val clip = ComposePath().apply {
                addOval(
                    Rect(
                        left = center.x - radiusPx,
                        top = center.y - radiusPx,
                        right = center.x + radiusPx,
                        bottom = center.y + radiusPx,
                    ),
                )
            }
            clipPath(clip) {
                drawImage(
                    image = pixelated,
                    dstSize = IntSize(canvasWidth.toInt(), canvasHeight.toInt()),
                )
            }
        },
    )
}

/**
 * 沿折线每隔 gapPx 戳一个点（含起点）。实现：逐段走，累计到间隔就戳。
 */
private fun stampAlongPath(
    points: List<Offset>,
    gapPx: Float,
    stamp: (Offset) -> Unit,
) {
    if (points.isEmpty() || gapPx <= 0f) return
    stamp(points[0])
    var prev = points[0]
    var carry = 0f // 上一段走完后、距下一次戳印还差的已走距离
    for (i in 1 until points.size) {
        val cur = points[i]
        var segStart = prev
        var segLen = (cur - segStart).getDistance()
        if (segLen <= 0f) {
            prev = cur
            continue
        }
        val dir = (cur - segStart) / segLen
        var need = gapPx - carry
        while (segLen >= need) {
            segStart += dir * need
            stamp(segStart)
            segLen -= need
            need = gapPx
        }
        carry = segLen
        prev = cur
    }
}

/**
 * 裁剪模式覆盖层：图片区域内框外暗色遮罩、框内三分线、蓝边 2dp、8 个手柄（白底蓝边方块）。
 * origin 为图片显示区左上角（本区域坐标），dispW / dispH 为图片显示尺寸。
 */
private fun DrawScope.drawCropOverlay(
    rect: Rect,
    originX: Float,
    originY: Float,
    dispW: Float,
    dispH: Float,
    density: androidx.compose.ui.unit.Density,
) {
    val r = Rect(
        left = originX + rect.left * dispW,
        top = originY + rect.top * dispH,
        right = originX + rect.right * dispW,
        bottom = originY + rect.bottom * dispH,
    )
    // 框外遮罩（EvenOdd：整张图减去框内）。
    val mask = ComposePath().apply {
        addRect(Rect(originX, originY, originX + dispW, originY + dispH))
        addRect(r)
        fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
    }
    drawPath(mask, color = Color.Black.copy(alpha = 0.55f))
    // 三分线。
    val thin = with(density) { 1.dp.toPx() }
    val gridColor = Color.White.copy(alpha = 0.45f)
    for (i in 1..2) {
        val x = r.left + r.width * i / 3f
        val y = r.top + r.height * i / 3f
        drawLine(gridColor, Offset(x, r.top), Offset(x, r.bottom), strokeWidth = thin)
        drawLine(gridColor, Offset(r.left, y), Offset(r.right, y), strokeWidth = thin)
    }
    // 蓝边 2dp。
    val borderPx = with(density) { 2.dp.toPx() }
    drawRect(
        color = CropBlue,
        topLeft = Offset(r.left, r.top),
        size = Size(r.width, r.height),
        style = Stroke(width = borderPx),
    )
    // 8 个手柄：14dp 白底蓝边方块。
    val handlePx = with(density) { 14.dp.toPx() }
    val handleBorderPx = with(density) { 1.5.dp.toPx() }
    for (handle in 0..7) {
        val c = cropHandleCenter(rect, handle, dispW, dispH) + Offset(originX, originY)
        drawRect(
            color = Color.White,
            topLeft = Offset(c.x - handlePx / 2f, c.y - handlePx / 2f),
            size = Size(handlePx, handlePx),
        )
        drawRect(
            color = CropBlue,
            topLeft = Offset(c.x - handlePx / 2f, c.y - handlePx / 2f),
            size = Size(handlePx, handlePx),
            style = Stroke(width = handleBorderPx),
        )
    }
}

/** 手柄中心（画布像素坐标）。编号：0 左上、1 上中、2 右上、3 右中、4 右下、5 下中、6 左下、7 左中。 */
private fun cropHandleCenter(
    rect: Rect,
    handle: Int,
    canvasWidth: Float,
    canvasHeight: Float,
): Offset {
    val l = rect.left * canvasWidth
    val t = rect.top * canvasHeight
    val r = rect.right * canvasWidth
    val b = rect.bottom * canvasHeight
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f
    return when (handle) {
        0 -> Offset(l, t)
        1 -> Offset(cx, t)
        2 -> Offset(r, t)
        3 -> Offset(r, cy)
        4 -> Offset(r, b)
        5 -> Offset(cx, b)
        6 -> Offset(l, b)
        7 -> Offset(l, cy)
        else -> Offset(cx, cy)
    }
}

/**
 * 命中裁剪手柄（pointPx 为相对图片显示区左上角的像素坐标）：
 * ① 四角：半径 touchPx（框很小时自动收小，免得盖住整个框）；
 * ② 四边：沿整条边都能抓（不只是中点），范围 touchPx（同样随框大小收小）；
 * ③ 框内：整体移动；框外：不响应。
 */
private fun findCropHandle(
    pointPx: Offset,
    rect: Rect,
    dispW: Float,
    dispH: Float,
    touchPx: Float,
): Int {
    val l = rect.left * dispW
    val t = rect.top * dispH
    val r = rect.right * dispW
    val b = rect.bottom * dispH
    val bw = r - l
    val bh = b - t
    // 角。
    val cornerRadius = min(touchPx, min(bw, bh) / 2.2f)
    var best = HANDLE_NONE
    var bestDist = Float.MAX_VALUE
    for (handle in intArrayOf(0, 2, 4, 6)) {
        val c = cropHandleCenter(rect, handle, dispW, dispH)
        val d = (pointPx - c).getDistance()
        if (d < cornerRadius && d < bestDist) {
            bestDist = d
            best = handle
        }
    }
    if (best != HANDLE_NONE) return best
    // 边：到每条边（线段）的距离。
    val zoneX = min(touchPx, bw / 3f)
    val zoneY = min(touchPx, bh / 3f)
    val withinX = pointPx.x in (l - touchPx)..(r + touchPx)
    val withinY = pointPx.y in (t - touchPx)..(b + touchPx)
    var edge = HANDLE_NONE
    var edgeDist = Float.MAX_VALUE
    if (withinX) {
        val dTop = abs(pointPx.y - t)
        if (dTop < zoneY && dTop < edgeDist) { edgeDist = dTop; edge = 1 }
        val dBottom = abs(pointPx.y - b)
        if (dBottom < zoneY && dBottom < edgeDist) { edgeDist = dBottom; edge = 5 }
    }
    if (withinY) {
        val dLeft = abs(pointPx.x - l)
        if (dLeft < zoneX && dLeft < edgeDist) { edgeDist = dLeft; edge = 7 }
        val dRight = abs(pointPx.x - r)
        if (dRight < zoneX && dRight < edgeDist) { edgeDist = dRight; edge = 3 }
    }
    if (edge != HANDLE_NONE) return edge
    val inside = pointPx.x in l..r && pointPx.y in t..b
    return if (inside) HANDLE_MOVE else HANDLE_NONE
}

/** 比例预设 → 宽/高（像素比）；null = 自由。 */
private fun cropRatioPx(label: String, bmp: Bitmap): Float? {
    val v = CropRatios.firstOrNull { it.first == label }?.second ?: return null
    return if (v == 0f) bmp.width.toFloat() / bmp.height.toFloat() else v
}

/**
 * 选比例预设时用：以 [cur] 的中心为准，给出该比例（rn = 归一化宽高比）下整图里最大的框，
 * 靠边时平移进图内。
 */
private fun fitRatioRect(cur: Rect, rn: Float): Rect {
    var w = 1f
    var h = w / rn
    if (h > 1f) {
        h = 1f
        w = h * rn
    }
    val cx = ((cur.left + cur.right) / 2f).coerceIn(w / 2f, 1f - w / 2f)
    val cy = ((cur.top + cur.bottom) / 2f).coerceIn(h / 2f, 1f - h / 2f)
    return Rect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
}

/**
 * 按手柄拖动量移动裁剪框（dx、dy 为归一化增量），框始终在 [0,1] 内、最小边 [CropMinEdge]。
 * rn != null 时锁定归一化宽高比（w/h = rn）：
 *  - 角：对角固定，框跟着手指走，取“变化更大”的一边为准，再缩进图内；
 *  - 边：被拖的那条边带动另一个方向以中心为准等比变化。
 */
private fun moveCropRect(rect: Rect, handle: Int, dx: Float, dy: Float, rn: Float?): Rect {
    var l = rect.left
    var t = rect.top
    var r = rect.right
    var b = rect.bottom
    val minE = CropMinEdge
    when (handle) {
        HANDLE_MOVE -> {
            val w = r - l
            val h = b - t
            l = (l + dx).coerceIn(0f, 1f - w)
            t = (t + dy).coerceIn(0f, 1f - h)
            return Rect(l, t, l + w, t + h)
        }
        0, 2, 4, 6 -> {
            val movLeft = handle == 0 || handle == 6
            val movTop = handle == 0 || handle == 2
            val ax = if (movLeft) r else l
            val ay = if (movTop) b else t
            val mx = (if (movLeft) l else r) + dx
            val my = (if (movTop) t else b) + dy
            val maxW = if (movLeft) ax else 1f - ax
            val maxH = if (movTop) ay else 1f - ay
            var w = (if (movLeft) ax - mx else mx - ax).coerceAtLeast(0.0001f)
            var h = (if (movTop) ay - my else my - ay).coerceAtLeast(0.0001f)
            if (rn == null) {
                w = w.coerceIn(minE, maxW)
                h = h.coerceIn(minE, maxH)
            } else {
                if (w / rn > h) h = w / rn else w = h * rn
                val k = min(1f, min(maxW / w, maxH / h))
                w *= k
                h *= k
                if (w < minE || h < minE) {
                    val k2 = max(minE / w, minE / h)
                    w = min(w * k2, maxW)
                    h = w / rn
                }
            }
            l = if (movLeft) ax - w else ax
            r = if (movLeft) ax else ax + w
            t = if (movTop) ay - h else ay
            b = if (movTop) ay else ay + h
            return Rect(l, t, r, b)
        }
        3, 7 -> {
            if (handle == 3) r = (r + dx).coerceIn(l + minE, 1f) else l = (l + dx).coerceIn(0f, r - minE)
            if (rn != null) {
                val cy = (t + b) / 2f
                val maxH = 2f * min(cy, 1f - cy)
                var w = r - l
                var h = w / rn
                if (h > maxH) {
                    h = maxH
                    w = h * rn
                }
                if (h < minE) {
                    h = minE
                    w = h * rn
                }
                if (handle == 3) r = l + w else l = r - w
                t = cy - h / 2f
                b = cy + h / 2f
            }
            return Rect(l, t, r, b)
        }
        1, 5 -> {
            if (handle == 5) b = (b + dy).coerceIn(t + minE, 1f) else t = (t + dy).coerceIn(0f, b - minE)
            if (rn != null) {
                val cx = (l + r) / 2f
                val maxW = 2f * min(cx, 1f - cx)
                var h = b - t
                var w = h * rn
                if (w > maxW) {
                    w = maxW
                    h = w / rn
                }
                if (w < minE) {
                    w = minE
                    h = w / rn
                }
                if (handle == 5) b = t + h else t = b - h
                l = cx - w / 2f
                r = cx + w / 2f
            }
            return Rect(l, t, r, b)
        }
        else -> return rect
    }
}

// ---------------------------------------------------------------------------
// 解码与像素化
// ---------------------------------------------------------------------------

/** 用 BitmapFactory 解码 sourceFile，inSampleSize 限制最长边 ≤ 2048；失败返回 null。 */
private fun decodeSampled(file: File): Bitmap? {
    if (!file.exists()) return null
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        val longest = max(bounds.outWidth, bounds.outHeight)
        while (longest / sample > MaxDecodeEdge) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    } catch (e: Exception) {
        null
    }
}

/**
 * 像素化全图：先缩到约 40px 宽，再以 filter=false 放大回原尺寸
 *（马赛克预览与最终合成共用）。
 */
private fun pixelate(src: Bitmap): Bitmap {
    val smallH = max(1, (src.height * PixelateWidth.toFloat() / src.width).toInt())
    val small = Bitmap.createScaledBitmap(src, PixelateWidth, smallH, false)
    val big = Bitmap.createScaledBitmap(small, src.width, src.height, false)
    small.recycle()
    return big
}

// ---------------------------------------------------------------------------
// 最终合成（Dispatchers.Default 上执行）
// ---------------------------------------------------------------------------

/**
 * 合成并另存为 JPEG（quality 90）到 sourceFile 所在目录，
 * 文件名 `img_edit_<millis>_<0..9999随机>.jpg`；原图保留不删。
 * 失败返回 null。
 *
 * 步骤：① 按最终裁剪框裁剪原图（无裁剪则不裁）；② 全部标注坐标按
 * 裁剪框重映射到裁剪后的图上（框外丢弃）；③ 画笔画 / 文字 / 马赛克。
 *
 * 注意：笔宽与字号存的是“占原图宽度的比例”，裁剪不缩放像素，
 * 所以换算成位图像素时一律乘原图宽度（而非裁剪后宽度），
 * 这样同一标注在裁剪前后粗细不变。
 */
private fun composeAndSave(
    src: Bitmap,
    ops: List<Op>,
    crop: Rect?,
    sourceFile: File,
): File? {
    return try {
        // ① 裁剪。
        val cropped: Bitmap = if (crop != null) {
            val l = (crop.left * src.width).toInt().coerceIn(0, src.width - 1)
            val t = (crop.top * src.height).toInt().coerceIn(0, src.height - 1)
            val r = (crop.right * src.width).toInt().coerceIn(l + 1, src.width)
            val b = (crop.bottom * src.height).toInt().coerceIn(t + 1, src.height)
            Bitmap.createBitmap(src, l, t, r - l, b - t)
        } else {
            src
        }
        val base = if (cropped.isMutable) {
            cropped
        } else {
            cropped.copy(Bitmap.Config.ARGB_8888, true)
        }
        val canvas = Canvas(base)
        val cw = base.width.toFloat()
        val ch = base.height.toFloat()
        val origW = src.width.toFloat()
        val density = Resources.getSystem().displayMetrics.density

        // ② 归一化坐标 → 裁剪后图的归一化坐标（框外返回 null，即丢弃）。
        fun remap(p: Offset): Offset? {
            if (crop == null) return p
            val w = crop.right - crop.left
            val h = crop.bottom - crop.top
            if (w <= 0f || h <= 0f) return null
            val x = (p.x - crop.left) / w
            val y = (p.y - crop.top) / h
            if (x < 0f || x > 1f || y < 0f || y > 1f) return null
            return Offset(x, y)
        }

        // 马赛克用像素化图：对裁剪后的图做像素化。
        val pixelated = pixelate(base)

        // ③ 按栈顺序绘制全部标注。
        for (op in ops) {
            when (op) {
                is StrokeOp -> {
                    val pts = op.points.mapNotNull { remap(it) }
                    if (pts.isEmpty()) continue
                    val strokePx = op.widthRatio * origW
                    val paint = Paint().apply {
                        isAntiAlias = true
                        color = op.color.toArgb()
                        style = Paint.Style.STROKE
                        strokeWidth = strokePx
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                    }
                    if (pts.size == 1) {
                        val fill = Paint(paint).apply { style = Paint.Style.FILL }
                        canvas.drawCircle(
                            pts[0].x * cw,
                            pts[0].y * ch,
                            strokePx / 2f,
                            fill,
                        )
                    } else {
                        val path = Path()
                        pts.forEachIndexed { index, p ->
                            if (index == 0) path.moveTo(p.x * cw, p.y * ch)
                            else path.lineTo(p.x * cw, p.y * ch)
                        }
                        canvas.drawPath(path, paint)
                    }
                }
                is TextOp -> {
                    val p = remap(Offset(op.x, op.y)) ?: continue
                    val paint = Paint().apply {
                        isAntiAlias = true
                        color = op.color.toArgb()
                        textSize = op.sizeRatio * origW
                    }
                    // 让文字顶边落在落点处（baseline = 顶边 - ascent）。
                    val baseline = p.y * ch - paint.fontMetrics.ascent
                    canvas.drawText(op.text, p.x * cw, baseline, paint)
                }
                is MosaicOp -> {
                    val pts = op.points.mapNotNull { remap(it) }
                    if (pts.isEmpty()) continue
                    val radiusPx = op.widthRatio * origW / 2f
                    val gapPx = MosaicStampGapDp.value * density
                    val pxPts = pts.map { Offset(it.x * cw, it.y * ch) }
                    stampAlongPath(
                        points = pxPts,
                        gapPx = gapPx,
                        stamp = { center ->
                            val clip = Path().apply {
                                addCircle(
                                    center.x,
                                    center.y,
                                    radiusPx,
                                    Path.Direction.CW,
                                )
                            }
                            canvas.save()
                            canvas.clipPath(clip)
                            canvas.drawBitmap(pixelated, 0f, 0f, null)
                            canvas.restore()
                        },
                    )
                }
                is CropOp -> Unit // 裁剪已在第 ① 步完成
            }
        }

        val outFile = File(
            sourceFile.parentFile,
            "img_edit_${System.currentTimeMillis()}_${(0..9999).random()}.jpg",
        )
        FileOutputStream(outFile).use { out ->
            base.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        outFile
    } catch (e: Exception) {
        null
    }
}
