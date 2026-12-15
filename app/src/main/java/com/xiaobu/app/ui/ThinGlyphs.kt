package com.xiaobu.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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

/**
 * 回退箭头（对照官方图 061715 编辑器顶栏与 054909 快速访问全部页）：
 * 官方实测墨迹约 52×50px（17×17dp），箭头张角大、杆身长；
 * 旧版箭头过小（墨迹约 12×11dp）。新版：尖 (0.14,0.50)，杆到 (0.86,0.50)，
 * 两斜边到 (0.42,0.15)/(0.42,0.85)，线宽 1.7dp。
 */
@Composable
fun ArrowBackGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.7.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.86f, h * 0.50f), Offset(w * 0.14f, h * 0.50f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.42f, h * 0.15f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.42f, h * 0.85f), s, StrokeCap.Round)
    }
}

/**
 * 汉堡菜单（对照官方图 061715 编辑器顶栏）：三条细线、间距大。
 * 官方实测墨迹 55×50px（18×17dp），线约 1.7dp 粗、间距约 6.3dp；
 * Material Outlined.Menu 三线更密、整体更矮（墨迹约 15×10dp）。
 */
@Composable
fun MenuGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.7.dp.toPx()
        val w = size.width
        val h = size.height
        for (relY in listOf(0.18f, 0.50f, 0.82f)) {
            drawLine(tint, Offset(w * 0.12f, h * relY), Offset(w * 0.88f, h * relY), s, StrokeCap.Round)
        }
    }
}

/**
 * 大纲/思维导图切换图标（对照官方图 061715 编辑器顶栏右一）：
 * 左侧方括号 + 中间横线 + 右侧三条短横线（与三行同高，中间留约 2dp 缝）。
 * 官方实测墨迹 63×52px（21×17dp）；Material AccountTree 是方块树形，与官方不同。
 * 功能仍是打开思维导图，只换形状与大小。
 */
@Composable
fun OutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val u = size.width / 24f
        val s = 1.5f * u
        val bracket = Path().apply {
            moveTo(13.1f * u, 4.5f * u)
            lineTo(10.2f * u, 4.5f * u)
            quadraticBezierTo(5.7f * u, 4.5f * u, 5.7f * u, 9f * u)
            lineTo(5.7f * u, 15f * u)
            quadraticBezierTo(5.7f * u, 19.5f * u, 10.2f * u, 19.5f * u)
            lineTo(13.1f * u, 19.5f * u)
        }
        drawPath(bracket, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(2.25f * u, 12f * u), Offset(13.1f * u, 12f * u), s, StrokeCap.Round)
        for (y in listOf(4.5f, 12f, 19.5f)) {
            drawLine(tint, Offset(17.2f * u, y * u), Offset(21.5f * u, y * u), 2f * u, StrokeCap.Round)
        }
    }
}

/** 底部胶囊 ⊕：圆径 20dp、线宽 1.7dp。 */
@Composable
fun AddCircleGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        val d = 1.dp.toPx()
        val s = 1.7f * d
        val c = Offset(size.width / 2, size.height / 2)
        drawCircle(tint, radius = 9.15f * d, center = c, style = Stroke(width = s))
        drawLine(tint, Offset(c.x - 3.7f * d, c.y), Offset(c.x + 3.7f * d, c.y), s, StrokeCap.Round)
        drawLine(tint, Offset(c.x, c.y - 3.7f * d), Offset(c.x, c.y + 3.7f * d), s, StrokeCap.Round)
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

/**
 * 底部胶囊第 3 个图标：展开/折叠（对照官方图2）。
 * 左侧三横线，右侧上 ∨ 下 ∧，1.5dp 描边。
 */
@Composable
fun ExpandCollapseGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        // 墨迹宽约 19.3dp（对照官方图 170433）：横线左起 0.02，箭头右到 0.98。
        drawLine(tint, Offset(w * 0.02f, h * 0.27f), Offset(w * 0.48f, h * 0.27f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.02f, h * 0.50f), Offset(w * 0.48f, h * 0.50f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.02f, h * 0.73f), Offset(w * 0.48f, h * 0.73f), s, StrokeCap.Round)
        val down = Path().apply {
            moveTo(w * 0.63f, h * 0.17f)
            lineTo(w * 0.80f, h * 0.37f)
            lineTo(w * 0.98f, h * 0.17f)
        }
        drawPath(down, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val up = Path().apply {
            moveTo(w * 0.63f, h * 0.83f)
            lineTo(w * 0.80f, h * 0.63f)
            lineTo(w * 0.98f, h * 0.83f)
        }
        drawPath(up, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * 底部胶囊第 2 个图标：锁（阅读模式 / 闭锁）。
 * 对照官方同机截图逐像素重画（旧版 2dp 描边、锁体偏高偏粗）：
 * 1.5dp 描边；锁体外框 15.7x11.9dp、圆角小；锁环外宽 9dp、露出锁体 6.9dp 高；
 * 钥匙孔是居中的短竖线（约 3.9dp 长，含圆头）。以 24dp 画布为基准按比例缩放。
 */
@Composable
fun LockClosedGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 1.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // 锁体：描边中线矩形 x 4.95-19.15、y 10.25-20.65（外框 4.2-19.9 x 9.5-21.4）
        drawRoundRect(
            color = tint,
            topLeft = Offset(4.95f * u, 10.25f * u),
            size = Size(14.2f * u, 10.4f * u),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u),
            style = stroke
        )
        // 钥匙孔：居中短竖线
        drawLine(tint, Offset(12f * u, 14.25f * u), Offset(12f * u, 16.65f * u), 1.5f * u, StrokeCap.Round)
        // 锁环：完整 U 形，两腿接锁体顶；外宽 9dp -> 描边中线宽 7.5dp
        val shackle = Path().apply {
            moveTo(8.28f * u, 10.25f * u)
            lineTo(8.28f * u, 7.17f * u)
            arcTo(
                rect = Rect(Offset(8.28f * u, 3.42f * u), Size(7.5f * u, 7.5f * u)),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(15.78f * u, 10.25f * u)
        }
        drawPath(shackle, tint, style = stroke)
    }
}

/**
 * 底部胶囊第 2 个图标：开锁（对照官方图 164655）。
 * 与闭锁同一宽矩形锁体 + 中央竖线钥匙孔、同一短宽锁环；右臂只短短一截、
 * 微向外斜、末端离锁体有空隙（可编辑模式），不像之前那样斜出很远。
 */
@Composable
fun LockOpenGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // 锁体偏左，锁环从锁体右半部伸出、弯向右侧，右臂悬空。
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.4f * u, 10.2f * u),
            size = Size(14.25f * u, 10.5f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u),
            style = stroke
        )
        drawLine(tint, Offset(10.5f * u, 14.2f * u), Offset(10.5f * u, 16.6f * u), 1.6f * u, StrokeCap.Round)
        val shackle = Path().apply {
            moveTo(13.33f * u, 10.2f * u)
            lineTo(13.33f * u, 7f * u)
            arcTo(
                rect = Rect(Offset(13.33f * u, 3.3f * u), Size(7.37f * u, 7.37f * u)),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(20.7f * u, 9.1f * u)
        }
        drawPath(shackle, tint, style = stroke)
    }
}

/**
 * 底部胶囊第 4 个图标：查找（对照官方图2）。
 * 首行满宽横线，后两行半宽横线，右下放大镜（圆 + 手柄），1.5dp 描边。
 */
@Composable
fun SearchGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier.size(glyphSize)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        // 墨迹宽约 19.3dp、高约 15.3dp（对照官方图 170433）：首行左起 0.02，手柄右到 0.98。
        drawLine(tint, Offset(w * 0.02f, h * 0.14f), Offset(w * 0.97f, h * 0.14f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.02f, h * 0.49f), Offset(w * 0.48f, h * 0.49f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.02f, h * 0.83f), Offset(w * 0.48f, h * 0.83f), s, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.73f, h * 0.65f), style = Stroke(width = s))
        drawLine(tint, Offset(w * 0.85f, h * 0.77f), Offset(w * 0.98f, h * 0.89f), s, StrokeCap.Round)
    }
}

/**
 * 未选中房子（对照官方图二 152658 裁图）：与选中态 HouseFilledGlyph 同一套五边形轮廓
 * （屋顶 0.5,0.125 / 墙 0.875,0.4375 / 底 0.875,0.875 / 0.125,0.875 / 0.125,0.4375，
 * 圆角 2dp）与同一条门横线（x 0.36→0.64，y 0.75），只改描边 1.5dp 镂空、不填充。
 * Material 的 Outlined.Home 是尖檐 + 底部矩形门洞缺口，与官方的圆角轮廓 + 内部短横门线不同，故自绘。
 */
@Composable
fun HouseOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val pts = listOf(
            Offset(w * 0.5f, h * 0.125f),
            Offset(w * 0.875f, h * 0.4375f),
            Offset(w * 0.875f, h * 0.875f),
            Offset(w * 0.125f, h * 0.875f),
            Offset(w * 0.125f, h * 0.4375f)
        )
        val r = 2.dp.toPx()
        val path = Path()
        for (i in pts.indices) {
            val prev = pts[(i + pts.size - 1) % pts.size]
            val curr = pts[i]
            val next = pts[(i + 1) % pts.size]
            val d1 = (curr - prev).getDistance()
            val d2 = (next - curr).getDistance()
            val p1 = curr + (prev - curr) * (minOf(r, d1 / 2f) / d1)
            val p2 = curr + (next - curr) * (minOf(r, d2 / 2f) / d2)
            if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
            path.quadraticBezierTo(curr.x, curr.y, p2.x, p2.y)
        }
        path.close()
        drawPath(path, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            tint,
            Offset(w * 0.36f, h * 0.75f),
            Offset(w * 0.64f, h * 0.75f),
            strokeWidth = s,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun CollapseTriangleGlyph(expanded: Boolean, tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 18.dp) {
    // 官方 .sidebar-arrow：transition: transform .2s（默认 ease = cubic-bezier(.25,.1,.25,1)），
    // 展开 0°、折叠旋转 90°——所以折叠/展开时三角是转过去的，不是瞬间换图。
    // 这里把“展开（朝下）”的三角画一次，折叠时逆时针转 -90° 变成朝右。
    val angle by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 200,
            easing = androidx.compose.animation.core.CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
        ),
        label = "sidebarArrow"
    )
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.22f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.68f)
            close()
        }
        rotate(angle, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawPath(path, tint)
        }
    }
}

/**
 * 笑脸未选中态（对照官方图 152808 裁图，全部页，逐像素复核 2026-12-08）：
 * 2dp 近黑细线圆圈 + 两条近黑圆头竖条眼 + 右下小弧嘴。眼睛中心在盘的 (0.30, 0.37)
 * 与 (0.49, 0.37)，竖条约 1.7dp 宽、4.3dp 高；嘴不是一整条 U，只在右下：
 * 左端 (0.52, 0.68)，右端 (0.72, 0.52)，控制点 (0.70, 0.71)，线宽约 2dp。
 * 旧版把嘴画成横跨整张脸的 U，左端贴到左眼、看着像大嘴，是“显示有问题”的主因，
 * 2026-12-08 按 152658/152808 放大复核改回右下小弧。
 * Material 的 SentimentSatisfied 是圆点眼 + 对称小微笑，与官方不同，故自绘。
 * 选中态与未选中态同一张脸、只做填充与反色（用户 2026-12-07 选“跟官方”）。
 */
@Composable
fun SmileyOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 28.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 2.dp.toPx()
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = w * 0.44f
        drawCircle(tint, r, Offset(cx, cy), style = Stroke(width = s))
        drawSmileyFeatures(tint, cx, cy, r)
    }
}

/**
 * 笑脸选中态（对照官方图 152658 裁图，我的页）：实心黑圆盘 + 两条白色圆头竖条眼
 * + 白色右下小弧嘴，五官位置与未选中态相同，只做填充与反色，来回切换用。
 * featureColor 传胶囊底色（palette.capsuleBg），深色模式下也正常反色。
 */
@Composable
fun SmileyFilledGlyph(featureColor: Color, modifier: Modifier = Modifier, glyphSize: Dp = 28.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = w * 0.44f
        drawCircle(Color.Black, r, Offset(cx, cy))
        drawSmileyFeatures(featureColor, cx, cy, r)
    }
}

/** 笑脸五官：两条竖条眼 + 右下小弧嘴，位置按圆盘相对坐标（见 SmileyOutlineGlyph 注释）。 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmileyFeatures(
    color: Color,
    cx: Float,
    cy: Float,
    r: Float
) {
    val barW = 1.7.dp.toPx()
    val barHalf = 4.3.dp.toPx() / 2f
    for (relX in listOf(0.30f, 0.49f)) {
        val ex = cx + (relX - 0.5f) * 2f * r
        val ey = cy + (0.37f - 0.5f) * 2f * r
        drawLine(color, Offset(ex, ey - barHalf), Offset(ex, ey + barHalf), barW, StrokeCap.Round)
    }
    // 嘴：右下小弧（官方实测 152658/152808：只在右下，不是一整条 U；
    // 左端 (0.52, 0.68)，右端 (0.72, 0.52)，控制点 (0.70, 0.71) 使弧向右下鼓）。
    val path = Path().apply {
        val startX = cx + (0.52f - 0.5f) * 2f * r
        val startY = cy + (0.68f - 0.5f) * 2f * r
        val ctrlX = cx + (0.70f - 0.5f) * 2f * r
        val ctrlY = cy + (0.71f - 0.5f) * 2f * r
        val endX = cx + (0.72f - 0.5f) * 2f * r
        val endY = cy + (0.52f - 0.5f) * 2f * r
        moveTo(startX, startY)
        quadraticBezierTo(ctrlX, ctrlY, endX, endY)
    }
    drawPath(path, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
}

/**
 * 文档菜单卡片：重命名铅笔（对照官方图 153525）。1.5dp 描边镂空：斜向笔身平行四边形轮廓
 * + 笔尖两笔 + 底部短横线，不用 Material Outlined.Edit（实心笔身）。
 */
@Composable
fun PencilOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val stroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // 笔身：中心线 (0.30,0.70)→(0.68,0.32)，半宽 0.075（沿垂直方向）。
        val p0 = Offset(w * 0.30f, h * 0.70f)
        val p1 = Offset(w * 0.68f, h * 0.32f)
        val vx = w * 0.053f
        val vy = h * 0.053f
        val body = Path().apply {
            moveTo(p0.x + vx, p0.y + vy)
            lineTo(p1.x + vx, p1.y + vy)
            lineTo(p1.x - vx, p1.y - vy)
            lineTo(p0.x - vx, p0.y - vy)
            close()
        }
        drawPath(body, tint, style = stroke)
        // 笔尖：笔身下端两角收向 (0.17, 0.83)。
        val tip = Offset(w * 0.17f, h * 0.83f)
        drawLine(tint, Offset(p0.x + vx, p0.y + vy), tip, s, StrokeCap.Round)
        drawLine(tint, Offset(p0.x - vx, p0.y - vy), tip, s, StrokeCap.Round)
        // 底部短横线。
        drawLine(tint, Offset(w * 0.14f, h * 0.90f), Offset(w * 0.36f, h * 0.90f), s, StrokeCap.Round)
    }
}

/**
 * 文档菜单卡片：移动（文件夹 + 细线右箭头）。形状沿用原 DriveFileMove（用户说过移动图标不改），
 * 只把实心箭头改成 1.5dp 描边空心箭头，文件夹描边 1.5dp 镂空。
 */
@Composable
fun FolderMoveGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val stroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val folder = Path().apply {
            moveTo(w * 0.16f, h * 0.72f)
            lineTo(w * 0.16f, h * 0.32f)
            quadraticBezierTo(w * 0.16f, h * 0.26f, w * 0.22f, h * 0.26f)
            lineTo(w * 0.34f, h * 0.26f)
            lineTo(w * 0.40f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.34f)
            quadraticBezierTo(w * 0.84f, h * 0.34f, w * 0.84f, h * 0.40f)
            lineTo(w * 0.84f, h * 0.72f)
            quadraticBezierTo(w * 0.84f, h * 0.78f, w * 0.78f, h * 0.78f)
            lineTo(w * 0.22f, h * 0.78f)
            quadraticBezierTo(w * 0.16f, h * 0.78f, w * 0.16f, h * 0.72f)
            close()
        }
        drawPath(folder, tint, style = stroke)
        // 文件夹内的右箭头：横线 + 开口箭头，全部细线。
        drawLine(tint, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.66f, h * 0.56f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.56f), Offset(w * 0.56f, h * 0.46f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.56f), Offset(w * 0.56f, h * 0.66f), s, StrokeCap.Round)
    }
}

/**
 * 文档菜单卡片：复制（两张重叠圆角矩形，全部 1.5dp 描边镂空）。
 * 后框只画露在前框外的部分（顶边、左边、右上边、下边左段），不填色，避免前框内透出线条。
 */
@Composable
fun CopyOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val stroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = 1.5.dp.toPx()
        val back = Path().apply {
            moveTo(w * 0.64f, h * 0.40f)
            lineTo(w * 0.64f, h * 0.20f)
            quadraticBezierTo(w * 0.64f, h * 0.14f, w * 0.58f, h * 0.14f)
            lineTo(w * 0.24f, h * 0.14f)
            quadraticBezierTo(w * 0.18f, h * 0.14f, w * 0.18f, h * 0.20f)
            lineTo(w * 0.18f, h * 0.60f)
            lineTo(w * 0.36f, h * 0.60f)
        }
        drawPath(back, tint, style = stroke)
        val front = Path().apply {
            val left = w * 0.36f
            val top = h * 0.40f
            val right = w * 0.82f
            val bottom = h * 0.86f
            moveTo(left + r, top)
            lineTo(right - r, top)
            quadraticBezierTo(right, top, right, top + r)
            lineTo(right, bottom - r)
            quadraticBezierTo(right, bottom, right - r, bottom)
            lineTo(left + r, bottom)
            quadraticBezierTo(left, bottom, left, bottom - r)
            lineTo(left, top + r)
            quadraticBezierTo(left, top, left + r, top)
            close()
        }
        drawPath(front, tint, style = stroke)
    }
}

/**
 * 文档菜单卡片：分享与协作（三个镂空圆圈 + 两条连线，全部 1.5dp 描边）。
 * 形状沿用原 Share（三点连线），只把实心圆点改成镂空圆圈，连线两端收到圆圈边缘不穿进圈内。
 */
@Composable
fun ShareOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val cr = w * 0.11f
        val left = Offset(w * 0.28f, h * 0.50f)
        val topRight = Offset(w * 0.72f, h * 0.26f)
        val bottomRight = Offset(w * 0.72f, h * 0.74f)
        val gap = cr + 1.dp.toPx()
        for ((from, to) in listOf(left to topRight, left to bottomRight)) {
            val d = to - from
            val len = d.getDistance()
            val unit = d / len
            drawLine(tint, from + unit * gap, to - unit * gap, s, StrokeCap.Round)
        }
        val circleStroke = Stroke(width = s)
        drawCircle(tint, cr, left, style = circleStroke)
        drawCircle(tint, cr, topRight, style = circleStroke)
        drawCircle(tint, cr, bottomRight, style = circleStroke)
    }
}

/**
 * 文档行文件夹图标（对照官方图二 191124，逐像素复核 2026-12-07）：
 * 1.5dp 描边镂空文件夹，字形撑满 26×24dp 框（官方约 27×25dp）。
 * 旧版用 20dp Material Outlined.Folder，字形实际只占约 17×13dp，看着又小又偏上。
 * 保持灰色描边、不改实心（全应用细线风格）；顶部小舌 + 四角圆角。
 */
@Composable
fun FolderOutlineGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(26.dp, 24.dp)) {
        val w = size.width
        val h = size.height
        val s = 1.5.dp.toPx()
        val stroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val folder = Path().apply {
            moveTo(w * 0.06f, h * 0.80f)
            lineTo(w * 0.06f, h * 0.20f)
            quadraticBezierTo(w * 0.06f, h * 0.13f, w * 0.13f, h * 0.13f)
            lineTo(w * 0.36f, h * 0.13f)
            lineTo(w * 0.44f, h * 0.28f)
            lineTo(w * 0.87f, h * 0.28f)
            quadraticBezierTo(w * 0.94f, h * 0.28f, w * 0.94f, h * 0.35f)
            lineTo(w * 0.94f, h * 0.79f)
            quadraticBezierTo(w * 0.94f, h * 0.86f, w * 0.87f, h * 0.86f)
            lineTo(w * 0.13f, h * 0.86f)
            quadraticBezierTo(w * 0.06f, h * 0.86f, w * 0.06f, h * 0.79f)
            close()
        }
        drawPath(folder, tint, style = stroke)
    }
}

/** 列表图标底部的淡阴影：三层半透明圆角条，越往下越淡（对照官方图二 180333）。 */
private fun DrawScope.drawIconShadow(color: Color, left: Float, width: Float, bottom: Float) {
    val d = 1.dp.toPx()
    listOf(3f to 0.03f, 2f to 0.05f, 1f to 0.10f).forEach { (depth, alpha) ->
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(left + 2 * d, bottom - 3 * d + depth * d),
            size = Size(width - 4 * d, 3 * d),
            cornerRadius = CornerRadius(2 * d)
        )
    }
}

/** 文件夹后页签（左上凸起，高 3dp）。坐标按 26×24dp 画布。 */
fun DrawScope.folderTabPath(): Path {
    val d = 1.dp.toPx()
    return Path().apply {
        moveTo(0f, 4 * d)
        lineTo(0f, 3 * d)
        quadraticBezierTo(0f, 1 * d, 2 * d, 1 * d)
        lineTo(11.2f * d, 1 * d)
        lineTo(15 * d, 4 * d)
        close()
    }
}

/** 文件夹主体（26×19dp，左上直角接页签，其余圆角 2dp）。 */
fun DrawScope.folderBodyPath(): Path {
    val d = 1.dp.toPx()
    return Path().apply {
        moveTo(0f, 4 * d)
        lineTo(24 * d, 4 * d)
        quadraticBezierTo(26 * d, 4 * d, 26 * d, 6 * d)
        lineTo(26 * d, 21 * d)
        quadraticBezierTo(26 * d, 23 * d, 24 * d, 23 * d)
        lineTo(2 * d, 23 * d)
        quadraticBezierTo(0f, 23 * d, 0f, 21 * d)
        close()
    }
}

/**
 * 文档行文件夹图标（对照官方图二 180333 逐像素量）：整体 26×22dp，
 * 深色后页签 #38393B + 主体 #595A5C 两色，底部带淡阴影。
 */
@Composable
fun FolderSolidGlyph(
    bodyColor: Color = Color(0xFF595A5C),
    tabColor: Color = Color(0xFF38393B),
    gradientPreset: CoverPresets.Preset? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(26.dp, 24.dp)) {
        val d = 1.dp.toPx()
        if (gradientPreset != null) {
            val brush = CoverPresets.brush(gradientPreset, size)
            drawPath(folderTabPath(), brush)
            drawPath(folderTabPath(), Color.Black.copy(alpha = 0.3f))
            drawPath(folderBodyPath(), brush)
        } else {
            drawIconShadow(bodyColor, 0f, 26 * d, 23 * d)
            drawPath(folderTabPath(), tabColor)
            drawPath(folderBodyPath(), bodyColor)
        }
    }
}

/**
 * 文件夹菜单“移动”图标（对照官方图二 144852）：左右双向横箭头——上行箭头向左、
 * 下行箭头向右。文档菜单的移动是文件夹+箭头（FolderMoveGlyph），文件夹菜单用这个。
 */
@Composable
fun SwapHorizGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        // 上行：向左的箭头。
        drawLine(tint, Offset(w * 0.78f, h * 0.32f), Offset(w * 0.22f, h * 0.32f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.22f, h * 0.32f), Offset(w * 0.38f, h * 0.20f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.22f, h * 0.32f), Offset(w * 0.38f, h * 0.44f), s, StrokeCap.Round)
        // 下行：向右的箭头。
        drawLine(tint, Offset(w * 0.22f, h * 0.68f), Offset(w * 0.78f, h * 0.68f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.68f), Offset(w * 0.62f, h * 0.56f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.68f), Offset(w * 0.62f, h * 0.80f), s, StrokeCap.Round)
    }
}

/**
 * 文件夹菜单“更换封面”图标（对照官方图二 180110，2026-12-08 逐像素复核）：
 * 一件衣服（T 恤）轮廓，不是闪电。官方墨迹 66×60px（约 22×20dp，宽大于高 w/h≈1.10）：
 * 领口浅 U 微凹、两肩向外下斜到袖尖、衣身两侧垂直、底边平直，
 * 衣身内有两道居中短横线。1.5dp 描边。名字仍叫 CoverTagGlyph（调用处与红线引用不变）。
 */
@Composable
fun CoverTagGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(24.dp)) {
        val s = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        // T 恤轮廓：领口微凹 → 右肩 → 右袖尖 → 右腋 → 衣身右缘直下 →
        // 底边 → 衣身左缘直上 → 左腋 → 左袖尖 → 左肩 → 闭合。
        // 比例按官方墨迹 w/h≈1.10：袖尖推到画布 x 0.04/0.96，衣身两侧到 x 0.20/0.79。
        val shirt = Path().apply {
            moveTo(w * 0.26f, h * 0.08f)
            quadraticBezierTo(w * 0.485f, h * 0.28f, w * 0.71f, h * 0.08f)
            lineTo(w * 0.96f, h * 0.37f)
            lineTo(w * 0.79f, h * 0.52f)
            lineTo(w * 0.79f, h * 0.89f)
            lineTo(w * 0.20f, h * 0.89f)
            lineTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.04f, h * 0.37f)
            close()
        }
        drawPath(shirt, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // 衣身内两道居中短横线（官方图二 180110 实测：x 0.40–0.58，y 0.46 与 0.65）。
        drawLine(tint, Offset(w * 0.40f, h * 0.46f), Offset(w * 0.58f, h * 0.46f), s, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.40f, h * 0.65f), Offset(w * 0.58f, h * 0.65f), s, StrokeCap.Round)
    }
}

/**
 * 文档行默认图标（对照官方图二 180333 逐像素量）：20×24dp 白底圆角卡片，
 * 细灰边、底部淡阴影；内部 4 行“深灰圆点 + 浅灰横线”，第 2 行断成两段。
 */
@Composable
fun DocListGlyph(dark: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp, 24.dp)) {
        val d = 1.dp.toPx()
        val fill = if (dark) Color(0xFF2A2A2A) else Color.White
        val edge = if (dark) Color(0xFF55555A) else Color(0xFFB3B3B3)
        val edgeInner = if (dark) Color(0xFF3A3A3E) else Color(0xFFD9D9D9)
        val dot = if (dark) Color(0xFFB0B0B4) else Color(0xFF6A6B6D)
        val line = if (dark) Color(0xFF77777C) else Color(0xFFB3B4B6)

        drawIconShadow(Color(0xFF595A5C), 0f, size.width, size.height)
        // 边框两层：外深内浅，各 1/3dp。
        listOf(edge, edgeInner, fill).forEachIndexed { i, color ->
            val inset = i * d / 3
            drawRoundRect(
                color = color,
                topLeft = Offset(inset, inset),
                size = Size(size.width - 2 * inset, size.height - 2 * inset),
                cornerRadius = CornerRadius(2 * d - inset)
            )
        }

        fun bar(from: Float, to: Float, y: Float) = drawLine(
            line, Offset((from + 0.5f) * d, y * d), Offset((to - 0.5f) * d, y * d), d, StrokeCap.Round
        )
        for (i in 0 until 4) {
            val y = 7.5f + i * 3f
            drawCircle(dot, radius = 0.7f * d, center = Offset(4.4f * d, y * d))
            when (i) {
                1 -> {
                    bar(6.3f, 10f, y)
                    bar(11f, 16f, y)
                }
                2 -> bar(6.3f, 13.7f, y)
                else -> bar(6.3f, 16.7f, y)
            }
        }
    }
}

/**
 * 新建页“大纲笔记”：实心蓝文档（对照官方图 191855 第一行）。
 * 官方实测墨迹 50×64px（17×21dp），蓝 #5050D0；圆角矩形 + 右上白折角 + 白色行内线。
 * 白色细节固定白色（品牌色图标，深色模式亦然）。
 */
@Composable
fun DocFilledGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(2.5.dp.toPx())
        // 文档主体。
        drawRoundRect(tint, Offset(w * 0.16f, h * 0.06f), Size(w * 0.68f, h * 0.88f), r)
        // 右上白折角（白三角盖住蓝角，斜边即折痕）。
        val fold = Path().apply {
            moveTo(w * 0.62f, h * 0.06f)
            lineTo(w * 0.84f, h * 0.06f)
            lineTo(w * 0.84f, h * 0.28f)
            close()
        }
        drawPath(fold, Color.White)
        // 白色行内线：3 行圆点 + 横线。
        val lw = 1.6.dp.toPx()
        val dotR = 1.1.dp.toPx()
        val rows = listOf(0.38f to 0.70f, 0.54f to 0.70f, 0.70f to 0.60f)
        for ((ry, rxEnd) in rows) {
            drawCircle(Color.White, dotR, Offset(w * 0.30f, h * ry))
            drawLine(Color.White, Offset(w * 0.38f, h * ry), Offset(w * rxEnd, h * ry), lw, StrokeCap.Round)
        }
    }
}

/**
 * 新建页“思维导图”：实心绿树（对照官方图 191855 第一行）。
 * 官方实测墨迹 69×62px（23×21dp），绿 #40B030；顶部一方块 + 枝干 + 底部三方块，全实心。
 */
@Composable
fun MindMapFilledGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.8.dp.toPx()
        val sq = 0.17f
        val r = CornerRadius(1.dp.toPx())
        val half = sq * w / 2f
        // 枝干：竖干 + 横枝 + 三竖落，圆角连接。
        val branch = Path().apply {
            moveTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.50f, h * 0.48f)
            moveTo(w * 0.18f, h * 0.48f)
            lineTo(w * 0.82f, h * 0.48f)
            moveTo(w * 0.18f, h * 0.48f)
            lineTo(w * 0.18f, h * 0.70f)
            moveTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.70f)
            moveTo(w * 0.82f, h * 0.48f)
            lineTo(w * 0.82f, h * 0.70f)
        }
        drawPath(branch, tint, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // 四个实心方块：顶 1 + 底 3。
        drawRoundRect(tint, Offset(w * 0.50f - half, h * 0.08f), Size(sq * w, sq * w), r)
        drawRoundRect(tint, Offset(w * 0.18f - half, h * 0.72f), Size(sq * w, sq * w), r)
        drawRoundRect(tint, Offset(w * 0.50f - half, h * 0.72f), Size(sq * w, sq * w), r)
        drawRoundRect(tint, Offset(w * 0.82f - half, h * 0.72f), Size(sq * w, sq * w), r)
    }
}

/**
 * 新建页“文件夹”：实心紫灰文件夹（对照官方图 191855 第一行）。
 * 官方实测墨迹 64×60px（21×20dp），色 #787890；带顶左小翻页 + 中间白横线。
 */
@Composable
fun FolderFilledGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(2.dp.toPx())
        // 主体圆角矩形。
        drawRoundRect(tint, Offset(w * 0.08f, h * 0.30f), Size(w * 0.84f, h * 0.58f), r)
        // 顶左翻页（与主体同色，叠加成一体）。
        drawRoundRect(tint, Offset(w * 0.08f, h * 0.14f), Size(w * 0.38f, h * 0.20f), r)
        // 中间白横线（文件夹开口）。
        drawLine(Color.White, Offset(w * 0.22f, h * 0.58f), Offset(w * 0.78f, h * 0.58f), 2.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * 新建页“导入”：实心紫灰文档 + 白上箭头（对照官方图 191855 第一行）。
 * 官方实测墨迹 52×64px（17×21dp），色 #787890；文档形状同大纲笔记，内为白上箭头。
 */
@Composable
fun ImportFilledGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(2.5.dp.toPx())
        // 文档主体。
        drawRoundRect(tint, Offset(w * 0.16f, h * 0.06f), Size(w * 0.68f, h * 0.88f), r)
        // 右上白折角。
        val fold = Path().apply {
            moveTo(w * 0.62f, h * 0.06f)
            lineTo(w * 0.84f, h * 0.06f)
            lineTo(w * 0.84f, h * 0.28f)
            close()
        }
        drawPath(fold, Color.White)
        // 白上箭头。
        val s = 2.dp.toPx()
        val arrow = Path().apply {
            moveTo(w * 0.36f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.36f)
            lineTo(w * 0.64f, h * 0.52f)
        }
        drawPath(arrow, Color.White, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(Color.White, Offset(w * 0.50f, h * 0.38f), Offset(w * 0.50f, h * 0.72f), s, StrokeCap.Round)
    }
}

/**
 * 新建页“语音转大纲”：音频波形（对照官方图 191855 第二行）。
 * 官方不是麦克风，是 5 条不等高竖线；实测墨迹 64×58px（21×19dp）。
 */
@Composable
fun AudioWaveGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.8.dp.toPx()
        // 5 条竖线：x 与高度（相对画布，垂直居中）。
        val bars = listOf(
            0.12f to 0.34f,
            0.31f to 0.68f,
            0.50f to 0.44f,
            0.69f to 0.78f,
            0.88f to 0.40f
        )
        for ((rx, rh) in bars) {
            val top = (1f - rh) / 2f
            drawLine(tint, Offset(w * rx, h * top), Offset(w * rx, h * (top + rh)), s, StrokeCap.Round)
        }
    }
}

/**
 * 新建页“粘贴文字”：素面剪贴板（对照官方图 191855 第二行）。
 * 官方是无行内线的空剪贴板；Material ContentPaste 带横线，与官方不同，故自绘。
 */
@Composable
fun ClipboardOutlineGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 24.dp) {
    Canvas(modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val s = 1.7.dp.toPx()
        val r = CornerRadius(2.dp.toPx())
        // 板身圆角矩形描边。
        drawRoundRect(tint, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.72f), r, style = Stroke(width = s))
        // 顶部小夹：圆角矩形描边，压在板身上沿。
        drawRoundRect(tint, Offset(w * 0.38f, h * 0.06f), Size(w * 0.24f, h * 0.16f), CornerRadius(1.5.dp.toPx()), style = Stroke(width = s))
    }
}
