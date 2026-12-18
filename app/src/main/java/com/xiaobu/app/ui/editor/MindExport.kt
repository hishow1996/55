package com.xiaobu.app.ui.editor

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.xiaobu.app.data.Node
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.sqrt

/** 思维导图图片导出：用屏幕上同一套官方样式引擎（结构 / 配色 / 概要 / 连接线）画成 PNG。阻塞调用，请在 IO 线程执行。 */
object MindExport {
    fun exportImage(
        context: Context,
        docTitle: String,
        nodes: List<Node>,
        style: MindStyle,
        extras: MindExtras,
        hideWatermark: Boolean
    ): File {
        val density = Density(context)
        val d = density.density
        val measurer = TextMeasurer(createFontFamilyResolver(context), density, LayoutDirection.Ltr)
        val imgs = HashMap<String, androidx.compose.ui.graphics.ImageBitmap>()
        nodes.mapNotNull { it.imagePath }.distinct().forEach { pth ->
            decodeMindImage(context, pth)?.let { imgs[pth] = it }
        }
        val layout = buildMindLayout(density, measurer, docTitle, nodes, style, extras, { pth ->
            imgs[pth]?.let { it.width to it.height }
        })
        val sc = mindScheme(style.scheme)
        val bg = if (style.canvasBg != 0) Color(style.canvasBg) else sc.canvasBg
        val b = layout.bounds
        val pad = 28f * d
        val rawW = b.width + pad * 2f
        val rawH = b.height + pad * 2f
        // 超大导图按像素上限等比缩小，避免内存爆掉。
        val s = min(1f, sqrt(24_000_000f / (rawW * rawH)))
        val w = ceil(rawW * s).toInt().coerceAtLeast(200)
        val h = ceil(rawH * s).toInt().coerceAtLeast(200)
        val bmp = ImageBitmap(w, h)
        val canvas = Canvas(bmp)
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, canvas, Size(w.toFloat(), h.toFloat())) {
            drawRect(bg)
            withTransform({
                scale(s, s, Offset.Zero)
                translate(-b.left + pad, -b.top + pad)
            }) {
                drawMindContent(layout, sc, bg, d, null, null, true, imgs)
            }
            if (!hideWatermark) {
                val wm = measurer.measure(
                    text = "小布",
                    style = TextStyle(fontSize = with(density) { 11f.dp.toSp() })
                )
                drawText(
                    wm, color = Color(0xFFB4B4B4),
                    topLeft = Offset(w - wm.size.width - 12f * d, h - wm.size.height - 8f * d)
                )
            }
        }
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val name = docTitle.ifBlank { "无标题" }.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60)
        val file = File(dir, name + "_导图.png")
        FileOutputStream(file).use { bmp.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }
}
