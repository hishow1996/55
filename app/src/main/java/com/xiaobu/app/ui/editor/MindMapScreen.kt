package com.xiaobu.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.nav.NavActions
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.ExportUtil
import com.xiaobu.app.util.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 思维导图：与编辑器同源（同一份 Room 节点），改大纲即改导图。
 * Canvas 绘制圆角节点框 + 贝塞尔连线；双指缩放/平移；点节点折叠/展开；
 * 样式 BottomSheet（横向/纵向、4 套颜色主题、节点字号）；导出 PNG 分享。
 * 布局算法见 EditorComponents.layoutMindMap，导出图片复用同一算法。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapScreen(nav: NavActions, docId: String) {
    val repo = App.repo
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val nodes by repo.nodesOf(docId).collectAsState(initial = emptyList())
    var docTitle by remember { mutableStateOf("") }
    androidx.compose.runtime.LaunchedEffect(docId) {
        docTitle = repo.getDoc(docId)?.title ?: ""
    }

    var horizontal by remember { mutableStateOf(true) }
    var themeIndex by remember { mutableStateOf(0) }
    var fontSizeSp by remember { mutableFloatStateOf(15f) }
    var showStyleSheet by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.3f, 3f)
        offset += panChange
    }
    val theme = MindMapThemes[themeIndex]
    val boxes = remember(nodes, horizontal, fontSizeSp, docTitle) {
        layoutMindMap(docTitle, nodes, horizontal, fontSizeSp)
    }
    val textMeasurer = rememberTextMeasurer()

    fun resetView() {
        scale = 1f
        offset = Offset.Zero
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        (docTitle.ifBlank { "无标题" }) + " · 思维导图",
                        color = palette.text, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { nav.back() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = palette.text)
                    }
                },
                actions = {
                    IconButton(onClick = { resetView() }) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "缩放复位", tint = palette.text)
                    }
                    IconButton(onClick = { showStyleSheet = true }) {
                        Icon(Icons.Filled.Tune, contentDescription = "导图样式", tint = palette.text)
                    }
                    IconButton(onClick = {
                        scope.launch {
                            val file = withContext(Dispatchers.IO) {
                                ExportUtil.exportMindMapImage(
                                    context, nodes, theme, horizontal, fontSizeSp, docTitle
                                )
                            }
                            shareFile(context, file, "image/png", "分享思维导图")
                        }
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "导出图片", tint = palette.text)
                    }
                }
            )
        },
        containerColor = palette.bg,
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { nav.openEditor(docId) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("在编辑器中打开")
                }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val file = withContext(Dispatchers.IO) {
                                ExportUtil.exportMindMapImage(
                                    context, nodes, theme, horizontal, fontSizeSp, docTitle
                                )
                            }
                            shareFile(context, file, "image/png", "分享思维导图")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("导出图片")
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(palette.bg)
        ) {
            if (nodes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无主题，先去编辑器添加节点", color = palette.hint, fontSize = 15.sp)
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale, scaleY = scale,
                            translationX = offset.x, translationY = offset.y
                        )
                        .transformable(transformState)
                        .pointerInput(boxes, scale, offset) {
                            detectTapGestures { tap ->
                                // 把屏幕坐标换算回布局坐标（dp），做命中检测。
                                val lx = (tap.x / density.density - offset.x / density.density) / scale
                                val ly = (tap.y / density.density - offset.y / density.density) / scale
                                val hit = boxes.firstOrNull {
                                    !it.isRoot && lx in it.x..(it.x + it.w) && ly in it.y..(it.y + it.h)
                                }
                                val node: Node? = hit?.node
                                if (node != null && hit.hasChildren) {
                                    scope.launch {
                                        repo.updateNode(node.copy(collapsed = !node.collapsed))
                                    }
                                }
                            }
                        }
                ) {
                    val boxById = boxes.associateBy { it.id }
                    // 贝塞尔连线
                    for (box in boxes) {
                        val parent = box.parentId?.let { boxById[it] } ?: continue
                        val path = Path()
                        if (horizontal) {
                            val x1 = (parent.x + parent.w).dp.toPx()
                            val y1 = (parent.y + parent.h / 2f).dp.toPx()
                            val x2 = box.x.dp.toPx()
                            val y2 = (box.y + box.h / 2f).dp.toPx()
                            val mx = (x1 + x2) / 2f
                            path.moveTo(x1, y1)
                            path.cubicTo(mx, y1, mx, y2, x2, y2)
                        } else {
                            val x1 = (parent.x + parent.w / 2f).dp.toPx()
                            val y1 = (parent.y + parent.h).dp.toPx()
                            val x2 = (box.x + box.w / 2f).dp.toPx()
                            val y2 = box.y.dp.toPx()
                            val my = (y1 + y2) / 2f
                            path.moveTo(x1, y1)
                            path.cubicTo(x1, my, x2, my, x2, y2)
                        }
                        drawPath(path, color = theme.line, style = Stroke(width = 2.dp.toPx()))
                    }
                    // 节点框 + 文字
                    for (box in boxes) {
                        val topLeft = Offset(box.x.dp.toPx(), box.y.dp.toPx())
                        val sizePx = androidx.compose.ui.geometry.Size(
                            box.w.dp.toPx(), box.h.dp.toPx()
                        )
                        drawRoundRect(
                            color = if (box.isRoot) theme.rootBg else theme.nodeBg,
                            topLeft = topLeft, size = sizePx,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
                        )
                        if (box.hasChildren) {
                            // 折叠指示：右下角小三角（收起为 ▶，展开为 ▼ 的简化标记）
                            val collapsed = box.node?.collapsed == true
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = 4.dp.toPx(),
                                center = Offset(
                                    topLeft.x + sizePx.width - 10.dp.toPx(),
                                    topLeft.y + sizePx.height - 10.dp.toPx()
                                )
                            )
                            if (collapsed) {
                                drawCircle(
                                    color = theme.nodeBg, radius = 2.dp.toPx(),
                                    center = Offset(
                                        topLeft.x + sizePx.width - 10.dp.toPx(),
                                        topLeft.y + sizePx.height - 10.dp.toPx()
                                    )
                                )
                            }
                        }
                        val label = box.title.ifBlank { "输入文字" }
                        val style = TextStyle(
                            color = theme.text,
                            fontSize = (if (box.isRoot) fontSizeSp + 2f else fontSizeSp).sp,
                            fontWeight = if (box.isRoot) FontWeight.Bold else FontWeight.Normal
                        )
                        val measured = textMeasurer.measure(
                            text = label, style = style,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            constraints = androidx.compose.ui.unit.Constraints(
                                maxWidth = (box.w.dp.toPx() - 16.dp.toPx()).toInt().coerceAtLeast(10)
                            )
                        )
                        val textTopLeft = Offset(
                            topLeft.x + (sizePx.width - measured.size.width) / 2f,
                            topLeft.y + (sizePx.height - measured.size.height) / 2f
                        )
                        drawText(measured, topLeft = textTopLeft)
                        if (box.isImage) {
                            drawText(
                                textMeasurer,
                                text = "图片",
                                topLeft = Offset(
                                    topLeft.x + sizePx.width - 34.dp.toPx(),
                                    topLeft.y + 4.dp.toPx()
                                ),
                                style = TextStyle(color = Color.White, fontSize = 10.sp)
                            )
                        }
                    }
                }
                // 缩放比例提示
                Text(
                    text = "${(scale * 100).toInt()}%",
                    color = palette.hint, fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(palette.capsuleBg, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }

    // 导图样式 BottomSheet
    if (showStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStyleSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = palette.surface
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("导图样式", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Text("结构", color = palette.textSecond, fontSize = 14.sp)
                Row(Modifier.padding(top = 8.dp)) {
                    OutlinedButton(
                        onClick = { horizontal = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("横向", color = if (horizontal) XiaobuColors.Primary else palette.text) }
                    Spacer(Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = { horizontal = false },
                        modifier = Modifier.weight(1f)
                    ) { Text("纵向", color = if (!horizontal) XiaobuColors.Primary else palette.text) }
                }
                Spacer(Modifier.height(16.dp))
                Text("颜色主题", color = palette.textSecond, fontSize = 14.sp)
                Row(Modifier.padding(top = 8.dp)) {
                    MindMapThemes.forEachIndexed { idx, t ->
                        val selected = idx == themeIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .height(44.dp)
                                .background(t.nodeBg, RoundedCornerShape(8.dp))
                                .then(
                                    if (selected) Modifier.background(
                                        Color.Transparent, RoundedCornerShape(8.dp)
                                    ) else Modifier
                                )
                                .padding(2.dp)
                        ) {
                            TextButton(
                                onClick = { themeIndex = idx },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    t.name, color = Color.White, fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("节点字号：${fontSizeSp.toInt()}sp", color = palette.textSecond, fontSize = 14.sp)
                Slider(
                    value = fontSizeSp,
                    onValueChange = { fontSizeSp = it },
                    valueRange = 12f..20f
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
