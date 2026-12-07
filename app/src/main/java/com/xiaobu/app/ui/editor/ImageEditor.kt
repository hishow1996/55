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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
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
import kotlin.math.min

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

/** 裁剪框初始内缩 5%。 */
private const val CropInitialInset = 0.05f

/** 裁剪框最小边（归一化）。 */
private const val CropMinEdge = 0.05f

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
    var cropHandle by remember { mutableStateOf(HANDLE_NONE) }
    var cropDraftChanged by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // ---- 顶部：左黑色药丸“取消”、右紫色药丸“完成” ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 56.dp, start = 20.dp, end = 20.dp),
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

        // ---- 中间：图片区 ----
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            when {
                loadFailed -> {
                    Text(
                        text = "图片不存在",
                        color = Color.White,
                        fontSize = 16.sp,
                    )
                }
                bitmap == null -> {
                    Text(
                        text = "加载中…",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 16.sp,
                    )
                }
                else -> {
                    val bmp = bitmap!!
                    val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                    val pixelated = remember(bmp) { pixelate(bmp).asImageBitmap() }

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        val availW = constraints.maxWidth.toFloat()
                        val availH = constraints.maxHeight.toFloat()
                        val scale = min(
                            availW / bmp.width.toFloat(),
                            availH / bmp.height.toFloat(),
                        )
                        // ContentScale.Fit 居中后的图片实际显示矩形。
                        val dispW = bmp.width * scale
                        val dispH = bmp.height * scale
                        val dispX = (availW - dispW) / 2f
                        val dispY = (availH - dispH) / 2f

                        fun toNormalized(px: Offset): Offset = Offset(
                            x = (px.x / dispW).coerceIn(0f, 1f),
                            y = (px.y / dispH).coerceIn(0f, 1f),
                        )

                        fun toDisplayPx(normalized: Offset): Offset = Offset(
                            x = normalized.x * dispW,
                            y = normalized.y * dispH,
                        )

                        // 当前裁剪模式下显示的框：拖拽中的 draft > 已提交的框 > 初始内缩 5%。
                        val shownCropRect: Rect? = if (tool == Tool.CROP) {
                            cropDraft ?: cropRect
                                ?: Rect(
                                    CropInitialInset,
                                    CropInitialInset,
                                    1f - CropInitialInset,
                                    1f - CropInitialInset,
                                )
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

                        // ---- 手势：按当前工具分别挂接 ----
                        val gestureModifier = when (tool) {
                            Tool.BRUSH -> Modifier.pointerInput(tool, dispW, dispH) {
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
                            Tool.MOSAIC -> Modifier.pointerInput(tool, dispW, dispH) {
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
                            Tool.TEXT -> Modifier.pointerInput(tool, dispW, dispH) {
                                detectTapGestures { offset ->
                                    textDialogPoint = toNormalized(offset)
                                    textInput = ""
                                }
                            }
                            Tool.CROP -> Modifier.pointerInput(tool, dispW, dispH) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val rect = shownCropRect ?: return@detectDragGestures
                                        val touchPx = 14.dp.toPx()
                                        val handle = findCropHandle(
                                            pointPx = offset,
                                            rect = rect,
                                            dispW = dispW,
                                            dispH = dispH,
                                            touchPx = touchPx,
                                        )
                                        cropHandle = handle
                                        if (handle != HANDLE_NONE) {
                                            cropDraft = rect
                                            cropDraftChanged = false
                                        }
                                    },
                                    onDragEnd = {
                                        if (cropHandle != HANDLE_NONE && cropDraftChanged) {
                                            cropDraft?.let { commitCrop(it) }
                                        }
                                        cropDraft = null
                                        cropHandle = HANDLE_NONE
                                        cropDraftChanged = false
                                    },
                                    onDragCancel = {
                                        cropDraft = null
                                        cropHandle = HANDLE_NONE
                                        cropDraftChanged = false
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val draft = cropDraft ?: return@detectDragGestures
                                        if (cropHandle == HANDLE_NONE) return@detectDragGestures
                                        val dx = dragAmount.x / dispW
                                        val dy = dragAmount.y / dispH
                                        val moved = moveCropRect(draft, cropHandle, dx, dy)
                                        if (moved != draft) {
                                            cropDraft = moved
                                            cropDraftChanged = true
                                        }
                                    },
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(
                                    width = with(density) { dispW.toDp() },
                                    height = with(density) { dispH.toDp() },
                                )
                                .padding(0.dp)
                                .then(gestureModifier),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // 底图（Fit 铺满本 Canvas）。
                                drawImage(
                                    image = imageBitmap,
                                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                )

                                // 已提交的操作（按栈顺序绘制）。
                                for (op in ops) {
                                    when (op) {
                                        is StrokeOp -> drawStrokePreview(op, size.width)
                                        is TextOp -> drawTextPreview(
                                            op = op,
                                            canvasWidth = size.width,
                                            canvasHeight = size.height,
                                            measurer = textMeasurer,
                                        )
                                        is MosaicOp -> drawMosaicPreview(
                                            op = op,
                                            canvasWidth = size.width,
                                            canvasHeight = size.height,
                                            pixelated = pixelated,
                                            density = density,
                                        )
                                        is CropOp -> Unit // 裁剪只在导出时生效，预览不裁图
                                    }
                                }
                                // 进行中的笔画实时预览。
                                liveStroke?.let { drawStrokePreview(it, size.width) }
                                liveMosaic?.let {
                                    drawMosaicPreview(
                                        op = it,
                                        canvasWidth = size.width,
                                        canvasHeight = size.height,
                                        pixelated = pixelated,
                                        density = density,
                                    )
                                }

                                // 裁剪模式：框外暗色遮罩 + 蓝边 + 8 个手柄。
                                shownCropRect?.let { rect ->
                                    drawCropOverlay(
                                        rect = rect,
                                        canvasWidth = size.width,
                                        canvasHeight = size.height,
                                        density = density,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- 底部工具栏：左画笔/文字/马赛克/裁剪，右撤销/重做 ----
        if (!loadFailed && bitmap != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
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
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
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

private fun DrawScope.drawStrokePreview(op: StrokeOp, canvasWidth: Float) {
    if (op.points.isEmpty()) return
    val widthPx = op.widthRatio * canvasWidth
    if (op.points.size == 1) {
        val p = Offset(op.points[0].x * size.width, op.points[0].y * size.height)
        drawCircle(color = op.color, radius = widthPx / 2f, center = p)
        return
    }
    val path = ComposePath()
    op.points.forEachIndexed { index, p ->
        val px = Offset(p.x * size.width, p.y * size.height)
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

/** 裁剪模式覆盖层：框外暗色遮罩、蓝边 2dp、8 个手柄（12dp 白底蓝边方块）。 */
private fun DrawScope.drawCropOverlay(
    rect: Rect,
    canvasWidth: Float,
    canvasHeight: Float,
    density: androidx.compose.ui.unit.Density,
) {
    val r = Rect(
        left = rect.left * canvasWidth,
        top = rect.top * canvasHeight,
        right = rect.right * canvasWidth,
        bottom = rect.bottom * canvasHeight,
    )
    // 框外遮罩（EvenOdd：全画布减去框内）。
    val mask = ComposePath().apply {
        addRect(Rect(0f, 0f, canvasWidth, canvasHeight))
        addRect(r)
        fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
    }
    drawPath(mask, color = Color.Black.copy(alpha = 0.5f))
    // 蓝边 2dp。
    val borderPx = with(density) { 2.dp.toPx() }
    drawRect(
        color = CropBlue,
        topLeft = Offset(r.left, r.top),
        size = Size(r.width, r.height),
        style = Stroke(width = borderPx),
    )
    // 8 个手柄：12dp 白底蓝边方块。
    val handlePx = with(density) { 12.dp.toPx() }
    val handleBorderPx = with(density) { 1.5.dp.toPx() }
    for (handle in 0..7) {
        val c = cropHandleCenter(rect, handle, canvasWidth, canvasHeight)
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
 * 命中裁剪手柄：8 个手柄触摸区约 28dp（半径 14dp）；未命中手柄但点在框内
 * 返回 [HANDLE_MOVE]（拖动移动整个框），否则返回 [HANDLE_NONE]。
 */
private fun findCropHandle(
    pointPx: Offset,
    rect: Rect,
    dispW: Float,
    dispH: Float,
    touchPx: Float,
): Int {
    var best = HANDLE_NONE
    var bestDist = Float.MAX_VALUE
    for (handle in 0..7) {
        val c = cropHandleCenter(rect, handle, dispW, dispH)
        val d = (pointPx - c).getDistance()
        if (d < touchPx && d < bestDist) {
            bestDist = d
            best = handle
        }
    }
    if (best != HANDLE_NONE) return best
    val inside = pointPx.x in (rect.left * dispW)..(rect.right * dispW) &&
        pointPx.y in (rect.top * dispH)..(rect.bottom * dispH)
    return if (inside) HANDLE_MOVE else HANDLE_NONE
}

/**
 * 按手柄拖动量移动裁剪框（dx、dy 为归一化增量），保证框在 [0,1] 内、
 * 最小边 0.05。
 */
private fun moveCropRect(rect: Rect, handle: Int, dx: Float, dy: Float): Rect {
    var l = rect.left
    var t = rect.top
    var r = rect.right
    var b = rect.bottom
    when (handle) {
        0 -> { l += dx; t += dy }
        1 -> { t += dy }
        2 -> { r += dx; t += dy }
        3 -> { r += dx }
        4 -> { r += dx; b += dy }
        5 -> { b += dy }
        6 -> { l += dx; b += dy }
        7 -> { l += dx }
        HANDLE_MOVE -> {
            val w = r - l
            val h = b - t
            l = (l + dx).coerceIn(0f, 1f - w)
            t = (t + dy).coerceIn(0f, 1f - h)
            return Rect(l, t, l + w, t + h)
        }
        else -> return rect
    }
    // 逐边夹取：不出界、最小边 0.05。
    l = l.coerceIn(0f, 1f - CropMinEdge)
    r = r.coerceIn(l + CropMinEdge, 1f)
    t = t.coerceIn(0f, 1f - CropMinEdge)
    b = b.coerceIn(t + CropMinEdge, 1f)
    return Rect(l, t, r, b)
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
