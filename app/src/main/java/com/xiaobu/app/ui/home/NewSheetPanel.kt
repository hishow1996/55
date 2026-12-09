package com.xiaobu.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.ui.theme.LocalPalette

/*
 * “新建”底部面板（对照官方截图逐像素实测复刻，屏宽 1080px、密度 3.0）。
 * 面板：底色 #F7F7F7、顶部圆角 12dp、遮罩 15%（在 HomeScreen 的 ModalBottomSheet 里设置）。
 * 标题 18sp 常规；右上关闭钮 32dp 浅灰圆 + 10dp 灰 ✕；两行各 4 个入口，
 * 第一行列宽 84.17dp、第二行 81dp（官方两行列距不同），图标中心距面板顶 93.5dp / 185.5dp，
 * 标签 14sp、字距 -0.65sp；分隔线距面板顶 252.7dp；“从模板创建”行高 52dp。
 * 8 个图标全部用 Canvas 按官方形状重绘（坐标单位=官方截图像素）。
 */

private val DocBlue = Color(0xFF5856D5)
private val MindGreen = Color(0xFF4EB435)
private val FolderGray = Color(0xFF7D7A95)

/** 以官方截图像素为单位的画布：宽高(px)/3 即 dp，内部坐标按 px 画。 */
@Composable
private fun PxCanvas(w: Float, h: Float, draw: DrawScope.() -> Unit) {
    Canvas(Modifier.size((w / 3f).dp, (h / 3f).dp)) {
        val k = size.width / w
        scale(k, Offset.Zero) { draw() }
    }
}

/** 大纲笔记：蓝色文档，右上角折角（L 形缝）+ 三行白色列表。cut=面板底色。 */
@Composable
private fun NewDocGlyph(tint: Color, cut: Color) {
    PxCanvas(51f, 64f) {
        val body = Path().apply {
            moveTo(6f, 0f); lineTo(35f, 0f); lineTo(51f, 17f); lineTo(51f, 58f)
            quadraticBezierTo(51f, 64f, 45f, 64f); lineTo(6f, 64f)
            quadraticBezierTo(0f, 64f, 0f, 58f); lineTo(0f, 6f)
            quadraticBezierTo(0f, 0f, 6f, 0f); close()
        }
        drawPath(body, tint)
        val seam = Path().apply { moveTo(31.5f, 3.5f); lineTo(31.5f, 19.5f); lineTo(47.5f, 19.5f) }
        drawPath(seam, cut, style = Stroke(3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val w = Color.White
        drawRoundRect(w, Offset(13f, 19.7f), Size(8.5f, 3.6f), CornerRadius(1.8f))
        drawRoundRect(w, Offset(20f, 32.1f), Size(21f, 3.8f), CornerRadius(1.9f))
        drawCircle(w, 1.9f, Offset(14.5f, 34f))
        drawRoundRect(w, Offset(20f, 43.6f), Size(21f, 3.8f), CornerRadius(1.9f))
        drawCircle(w, 1.9f, Offset(14.5f, 45.5f))
    }
}

/** 思维导图：绿色树形——顶部方块、竖干、圆角横枝、底部三方块。 */
@Composable
private fun NewMindMapGlyph(tint: Color) {
    PxCanvas(70f, 62f) {
        val r = CornerRadius(3.5f)
        val s = Size(17.5f, 17.5f)
        drawRoundRect(tint, Offset(25.75f, 0f), s, r)
        drawRoundRect(tint, Offset(0f, 44.5f), s, r)
        drawRoundRect(tint, Offset(25.75f, 44.5f), s, r)
        drawRoundRect(tint, Offset(52.5f, 44.5f), s, r)
        drawRect(tint, Offset(32f, 20f), Size(5f, 25f))
        val branch = Path().apply {
            moveTo(8.75f, 45f); lineTo(8.75f, 37f)
            quadraticBezierTo(8.75f, 28.5f, 17.25f, 28.5f)
            lineTo(52.75f, 28.5f)
            quadraticBezierTo(61.25f, 28.5f, 61.25f, 37f)
            lineTo(61.25f, 45f)
        }
        drawPath(branch, tint, style = Stroke(5f, join = StrokeJoin.Round))
    }
}

/** 文件夹：灰紫色，左上小标签，中间一条白横线。 */
@Composable
private fun NewFolderGlyph(tint: Color) {
    PxCanvas(66f, 60f) {
        val p = Path().apply {
            moveTo(9f, 0f); lineTo(25f, 0f); lineTo(30f, 10f); lineTo(60f, 10f)
            quadraticBezierTo(66f, 10f, 66f, 16f); lineTo(66f, 52f)
            quadraticBezierTo(66f, 60f, 58f, 60f); lineTo(8f, 60f)
            quadraticBezierTo(0f, 60f, 0f, 52f); lineTo(0f, 9f)
            quadraticBezierTo(0f, 0f, 9f, 0f); close()
        }
        drawPath(p, tint)
        drawRoundRect(Color.White, Offset(9f, 23.9f), Size(47.5f, 3.9f), CornerRadius(1.95f))
    }
}

/** 导入：灰紫色文档，右上角折角三角与主体分离，中间白色向上箭头。 */
@Composable
private fun NewImportGlyph(tint: Color) {
    PxCanvas(54f, 65f) {
        val body = Path().apply {
            moveTo(7f, 0f); lineTo(30.5f, 0f); lineTo(30.5f, 23.5f); lineTo(54f, 23.5f)
            lineTo(54f, 58f); quadraticBezierTo(54f, 65f, 47f, 65f); lineTo(7f, 65f)
            quadraticBezierTo(0f, 65f, 0f, 58f); lineTo(0f, 7f)
            quadraticBezierTo(0f, 0f, 7f, 0f); close()
        }
        drawPath(body, tint)
        val flap = Path().apply { moveTo(35f, 0f); lineTo(54f, 19.5f); lineTo(35f, 19.5f); close() }
        drawPath(flap, tint)
        val arrow = Path().apply {
            moveTo(17.5f, 41f); lineTo(26.5f, 31.5f); lineTo(35.5f, 41f)
            moveTo(26.5f, 31.5f); lineTo(26.5f, 49.5f)
        }
        drawPath(arrow, Color.White, style = Stroke(4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** 粘贴文字：剪贴板描边——圆角主体 + 顶部夹子。 */
@Composable
private fun NewClipboardGlyph(ink: Color) {
    PxCanvas(54f, 66f) {
        val body = Path().apply {
            moveTo(15f, 10f); lineTo(11.5f, 10f)
            quadraticBezierTo(2.5f, 10f, 2.5f, 19f); lineTo(2.5f, 53.5f)
            quadraticBezierTo(2.5f, 62.5f, 11.5f, 62.5f); lineTo(42.5f, 62.5f)
            quadraticBezierTo(51.5f, 62.5f, 51.5f, 53.5f); lineTo(51.5f, 19f)
            quadraticBezierTo(51.5f, 10f, 42.5f, 10f); lineTo(39f, 10f)
        }
        drawPath(body, ink, style = Stroke(5f, join = StrokeJoin.Round))
        drawRoundRect(ink, Offset(15.25f, 4.25f), Size(23.5f, 10.5f), CornerRadius(4f), style = Stroke(4.5f))
    }
}

/** 拍照扫描：相机描边——带圆顶的机身 + 镜头圆环。 */
@Composable
private fun NewCameraGlyph(ink: Color) {
    PxCanvas(66f, 66f) {
        val p = Path().apply {
            moveTo(16.5f, 18f); lineTo(11f, 18f)
            quadraticBezierTo(2.5f, 18f, 2.5f, 26.5f); lineTo(2.5f, 50.5f)
            quadraticBezierTo(2.5f, 59f, 11f, 59f); lineTo(55f, 59f)
            quadraticBezierTo(63.5f, 59f, 63.5f, 50.5f); lineTo(63.5f, 26.5f)
            quadraticBezierTo(63.5f, 18f, 55f, 18f); lineTo(49.5f, 18f)
            lineTo(45f, 12f); quadraticBezierTo(42.5f, 9.5f, 38f, 9.5f)
            lineTo(28f, 9.5f); quadraticBezierTo(23.5f, 9.5f, 21f, 12f)
            lineTo(16.5f, 18f); close()
        }
        drawPath(p, ink, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(ink, 9.5f, Offset(33f, 35.5f), style = Stroke(5f))
    }
}

/** 文档提取：描边文档，右上折角，内部 “PDF” 三个粗体字母（路径绘制）。 */
@Composable
private fun NewPdfGlyph(ink: Color) {
    PxCanvas(54f, 66f) {
        val round = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val outline = Path().apply {
            moveTo(11.5f, 3.5f); lineTo(33f, 3.5f); lineTo(51f, 20.5f); lineTo(51f, 53f)
            quadraticBezierTo(51f, 62.5f, 41.5f, 62.5f); lineTo(11.5f, 62.5f)
            quadraticBezierTo(2.5f, 62.5f, 2.5f, 53f); lineTo(2.5f, 12.5f)
            quadraticBezierTo(2.5f, 3.5f, 11.5f, 3.5f); close()
        }
        drawPath(outline, ink, style = round)
        val fold = Path().apply { moveTo(33f, 3.5f); lineTo(33f, 20.5f); lineTo(51f, 20.5f) }
        drawPath(fold, ink, style = Stroke(4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val letter = Stroke(3.4f, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(10.8f, 38f); lineTo(10.8f, 51.5f)
            moveTo(10.8f, 39.7f); lineTo(15.5f, 39.7f)
            quadraticBezierTo(19f, 39.7f, 19f, 42.1f); quadraticBezierTo(19f, 44.5f, 15.5f, 44.5f)
            lineTo(10.8f, 44.5f)
        }
        drawPath(p, ink, style = letter)
        val d = Path().apply {
            moveTo(23.8f, 38f); lineTo(23.8f, 51.5f)
            moveTo(23.8f, 39.7f); lineTo(26.5f, 39.7f)
            quadraticBezierTo(32f, 39.7f, 32f, 44.8f); quadraticBezierTo(32f, 49.8f, 26.5f, 49.8f)
            lineTo(23.8f, 49.8f)
        }
        drawPath(d, ink, style = letter)
        val f = Path().apply {
            moveTo(37.7f, 38f); lineTo(37.7f, 51.5f)
            moveTo(37.7f, 39.7f); lineTo(45.5f, 39.7f)
            moveTo(37.7f, 44.5f); lineTo(43.5f, 44.5f)
        }
        drawPath(f, ink, style = letter)
    }
}

/** 语音转大纲：六根高低不一的圆头竖线（官方是这个波形）。 */
@Composable
private fun NewWaveGlyph(ink: Color) {
    PxCanvas(66f, 66f) {
        val bars = listOf(
            floatArrayOf(3f, 26f, 38f), floatArrayOf(15f, 14f, 50f), floatArrayOf(27f, 4f, 61f),
            floatArrayOf(39f, 20f, 44f), floatArrayOf(51f, 10f, 54f), floatArrayOf(63f, 26f, 38f)
        )
        bars.forEach { b ->
            drawLine(ink, Offset(b[0], b[1] + 2.65f), Offset(b[0], b[2] - 2.65f), 5.3f, StrokeCap.Round)
        }
    }
}

/** 一个入口：32dp 高的图标区（图标居中）+ 20dp 高的标签区。 */
@Composable
private fun NewSheetCell(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    ink: Color,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 14.sp,
                letterSpacing = (-0.65).sp,
                color = ink,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/** “新建”面板内容（替换旧的 NewDocSheet，参数同名）。 */
@Composable
internal fun NewSheetContent(
    onDismiss: () -> Unit,
    onOutline: () -> Unit,
    onMindMap: () -> Unit,
    onFolder: () -> Unit,
    onPaste: () -> Unit,
    onTemplates: () -> Unit,
    onUnsupported: (String) -> Unit,
    onImport: () -> Unit = { onUnsupported("导入") }
) {
    val palette = LocalPalette.current
    val ink = if (palette.isDark) palette.text else Color(0xFF1C1C1C)
    val sheetBg = if (palette.isDark) palette.surface else Color(0xFFF7F7F7)
    val closeBg = if (palette.isDark) palette.capsuleBg else Color(0xFFEFEFEF)
    val closeInk = if (palette.isDark) palette.hint else Color(0xFF9C9C9C)
    val dividerColor = if (palette.isDark) palette.divider else Color(0xFFEFEFED)
    val rowOneW = 84.17.dp
    val rowTwoW = 81.dp
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        // 标题行：距面板顶 18dp，高 32dp，两侧 18dp。
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp).height(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "新建",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.65).sp,
                color = ink,
                modifier = Modifier.weight(1f)
            )
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(closeBg).clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(10.dp)) {
                    val s = 2.3.dp.toPx()
                    val a = s / 2f
                    drawLine(closeInk, Offset(a, a), Offset(size.width - a, size.height - a), s, StrokeCap.Round)
                    drawLine(closeInk, Offset(size.width - a, a), Offset(a, size.height - a), s, StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(27.5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            NewSheetCell("大纲笔记", onOutline, Modifier.width(rowOneW), ink) { NewDocGlyph(DocBlue, sheetBg) }
            NewSheetCell("思维导图", onMindMap, Modifier.width(rowOneW), ink) { NewMindMapGlyph(MindGreen) }
            NewSheetCell("文件夹", onFolder, Modifier.width(rowOneW), ink) { NewFolderGlyph(FolderGray) }
            NewSheetCell("导入", onImport, Modifier.width(rowOneW), ink) { NewImportGlyph(FolderGray) }
        }
        Spacer(Modifier.height(40.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            NewSheetCell("粘贴文字", onPaste, Modifier.width(rowTwoW), ink) { NewClipboardGlyph(ink) }
            NewSheetCell("拍照扫描", { onUnsupported("拍照扫描") }, Modifier.width(rowTwoW), ink) { NewCameraGlyph(ink) }
            NewSheetCell("文档提取", { onUnsupported("文档提取") }, Modifier.width(rowTwoW), ink) { NewPdfGlyph(ink) }
            NewSheetCell("语音转大纲", { onUnsupported("语音转大纲") }, Modifier.width(rowTwoW), ink) { NewWaveGlyph(ink) }
        }
        Spacer(Modifier.height(30.8.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.dp).background(dividerColor))
        Row(
            Modifier.fillMaxWidth().height(52.dp).clickable { onTemplates() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "从模板创建",
                fontSize = 14.sp,
                letterSpacing = (-0.65).sp,
                color = ink
            )
            Spacer(Modifier.width(7.7.dp))
            PxCanvas(20f, 34f) {
                val chevron = Path().apply { moveTo(2f, 2f); lineTo(18f, 17f); lineTo(2f, 32f) }
                drawPath(chevron, ink, style = Stroke(3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}