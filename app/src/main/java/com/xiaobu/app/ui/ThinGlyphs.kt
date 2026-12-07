package com.xiaobu.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 全应用细线图标：全部 1.5dp 描边镂空，不用实心图块。
 * Material 的 Filled 图标一律不用；能用 Outlined 版的用 Outlined 版，
 * Outlined 版不存在或画出来仍是实心的，在这里自绘。
 * 跨文件复用，所以函数都不加 private。
 */

@Composable
fun CloseGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), s, StrokeCap.Round)
    }
}

@Composable
fun CheckGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.54f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.80f, h * 0.28f)
        }
        drawPath(path, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun PlusGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), s, StrokeCap.Round)
    }
}

@Composable
fun ArrowBackGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.24f, h * 0.50f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.44f, h * 0.28f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.44f, h * 0.72f), s, StrokeCap.Round)
    }
}

@Composable
fun ArrowUpGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.24f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.28f, h * 0.44f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.72f, h * 0.44f), s, StrokeCap.Round)
    }
}

@Composable
fun ArrowDownGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.76f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.76f), Offset(w * 0.28f, h * 0.56f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.76f), Offset(w * 0.72f, h * 0.56f), s, StrokeCap.Round)
    }
}

@Composable
fun ChevronUpGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.24f, h * 0.68f), Offset(w * 0.50f, h * 0.40f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.40f), Offset(w * 0.76f, h * 0.68f), s, StrokeCap.Round)
    }
}

@Composable
fun RemoveCircleGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawCircle(
            color = tint,
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = s, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(w * 0.32f, h * 0.50f), Offset(w * 0.68f, h * 0.50f), s, StrokeCap.Round)
    }
}

@Composable
fun DragGripGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.dp.toPx()
        val w = size.width
        val h = size.height
        val r = w * 0.06f
        for (cx in floatArrayOf(0.36f, 0.64f)) {
            for (cy in floatArrayOf(0.22f, 0.50f, 0.78f)) {
                drawCircle(
                    color = tint,
                    radius = r,
                    center = Offset(w * cx, h * cy),
                    style = Stroke(width = s, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun FingerprintGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val cy = h * 0.56f
        for (r in floatArrayOf(0.09f, 0.17f, 0.25f, 0.33f)) {
            val rad = w * r
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - rad, cy - rad),
                size = Size(rad * 2, rad * 2),
                style = Stroke(width = s, cap = StrokeCap.Round)
            )
        }
        drawLine(tint, Offset(w * 0.17f, cy), Offset(w * 0.17f, h * 0.86f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.83f, cy), Offset(w * 0.83f, h * 0.86f), s, StrokeCap.Round)
    }
}
