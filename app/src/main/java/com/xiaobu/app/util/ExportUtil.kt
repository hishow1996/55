package com.xiaobu.app.util

import androidx.compose.ui.graphics.toArgb
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.xiaobu.app.App
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.editor.MindNodeBox
import com.xiaobu.app.ui.editor.MindTheme
import com.xiaobu.app.ui.editor.childrenOf
import com.xiaobu.app.ui.editor.layoutMindMap
import com.xiaobu.app.ui.editor.mindMapBounds
import com.xiaobu.app.ui.editor.parseTable
import java.io.File
import java.io.FileOutputStream

/**
 * 导出工具（供编辑器调用，全部为阻塞 IO，调用方须在 Dispatchers.IO 中执行）。
 * Markdown / PDF / Word / 长图 / 导图图片，文件写到 cacheDir/exports 下，
 * 分享用 Files.kt 的 shareFile（FileProvider）。
 */
object ExportUtil {

    private fun exportDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun safeName(title: String): String {
        val t = title.ifBlank { "无标题" }.replace(Regex("[\\\\/:*?\"<>|]"), "_")
        return t.take(60)
    }

    // ---------- Markdown ----------

    /** 大纲转 Markdown：标题 + 层级列表，待办/标签/链接/描述/表格一并写出。 */
    fun buildMarkdown(doc: Doc, nodes: List<Node>): String {
        val sb = StringBuilder()
        sb.append("# ").append(doc.title.ifBlank { "无标题" }).append("\n\n")
        fun walk(parentId: String?, depth: Int) {
            for (n in childrenOf(nodes, parentId)) {
                val indent = "  ".repeat(depth)
                val bullet = if (n.isTodo) {
                    if (n.todoDone) "- [x] " else "- [ ] "
                } else "- "
                val text = n.text.ifBlank { "（空主题）" }
                sb.append(indent).append(bullet).append(text)
                if (!n.tag.isNullOrBlank()) sb.append(" #").append(n.tag)
                if (!n.linkUrl.isNullOrBlank()) sb.append(" [链接](").append(n.linkUrl).append(")")
                if (n.remindAt != null) sb.append(" ⏰ ").append(formatDate(n.remindAt!!))
                sb.append("\n")
                if (n.desc.isNotBlank()) {
                    for (line in n.desc.lines()) {
                        sb.append(indent).append("  ").append(line).append("\n")
                    }
                }
                if (n.imagePath != null) sb.append(indent).append("  ![](").append(n.imagePath).append(")\n")
                for (a in Attachments.decode(n.attachments)) {
                    sb.append(indent).append("  📎 [").append(a.name).append("](").append(a.path).append(")\n")
                }
                if (!n.refDocId.isNullOrBlank()) sb.append(indent).append("  @").append(n.refDocId).append("\n")
                if (!n.tableJson.isNullOrBlank()) {
                    val table = parseTable(n.tableJson)
                    for ((ri, row) in table.rows.withIndex()) {
                        sb.append(indent).append("  | ").append(row.joinToString(" | ")).append(" |\n")
                        if (ri == 0) {
                            sb.append(indent).append("  | ").append(row.joinToString(" | ") { "---" }).append(" |\n")
                        }
                    }
                }
                walk(n.id, depth + 1)
            }
        }
        walk(null, 0)
        return sb.toString()
    }

    fun exportMarkdown(context: Context, doc: Doc, nodes: List<Node>): File {
        val file = File(exportDir(context), safeName(doc.title) + ".md")
        file.writeText(buildMarkdown(doc, nodes), Charsets.UTF_8)
        return file
    }

    fun exportWord(context: Context, doc: Doc, nodes: List<Node>): File =
        // 真 .docx（Word / WPS 直接打开，不弹格式告警）；旧版是把 Markdown 文本写进 .doc 的伪 Word。
        ExportMore.exportDocx(context, doc, nodes)

    // ---------- PDF ----------

    /** A4 纵向分页渲染大纲：标题 + 缩进圆点列表，自动换行、自动分页。 */
    fun exportPdf(context: Context, doc: Doc, nodes: List<Node>): File {
        val pageW = 595
        val pageH = 842
        val margin = 48
        val usableW = pageW - margin * 2
        val pdf = PdfDocument()
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, 1).create())
        var canvas = page.canvas
        var y = margin.toFloat()
        var pageNo = 1
        val titlePaint = TextPaint().apply {
            color = Color.BLACK; textSize = 20f; isFakeBoldText = true; isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.BLACK; textSize = 12f; isAntiAlias = true
        }
        val hintPaint = TextPaint().apply {
            color = Color.GRAY; textSize = 11f; isAntiAlias = true
        }

        fun newPage() {
            pdf.finishPage(page)
            pageNo++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
            canvas = page.canvas
            y = margin.toFloat()
        }

        fun drawWrapped(text: String, paint: TextPaint, indent: Float) {
            val layout = StaticLayout(
                text, paint, (usableW - indent).toInt(),
                Layout.Alignment.ALIGN_NORMAL, 1.25f, 0f, false
            )
            if (y + layout.height > pageH - margin) newPage()
            canvas.save()
            canvas.translate(margin + indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 4f
        }

        drawWrapped(doc.title.ifBlank { "无标题" }, titlePaint, 0f)
        y += 8f
        fun walk(parentId: String?, depth: Int) {
            for (n in childrenOf(nodes, parentId)) {
                val indent = depth * 18f
                val prefix = if (n.isTodo) (if (n.todoDone) "☑ " else "☐ ") else "• "
                drawWrapped(prefix + n.text.ifBlank { "（空主题）" }, bodyPaint, indent)
                if (n.desc.isNotBlank()) {
                    for (line in n.desc.lines()) drawWrapped(line, hintPaint, indent + 14f)
                }
                if (!n.tableJson.isNullOrBlank()) {
                    val table = parseTable(n.tableJson)
                    for (row in table.rows) {
                        drawWrapped(row.joinToString(" | "), hintPaint, indent + 14f)
                    }
                }
                walk(n.id, depth + 1)
            }
        }
        walk(null, 0)
        pdf.finishPage(page)
        val file = File(exportDir(context), safeName(doc.title) + ".pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    // ---------- 长图 ----------

    /** 把大纲画成一张竖长图 PNG（白底，标题 + 缩进圆点列表，自动换行）。 */
    fun exportLongImage(context: Context, doc: Doc, nodes: List<Node>): File {
        val scale = 2f
        val width = (540 * scale).toInt()
        val margin = (28 * scale).toInt()
        val usableW = width - margin * 2
        val titlePaint = TextPaint().apply {
            color = Color.BLACK; textSize = 22f * scale; isFakeBoldText = true; isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.BLACK; textSize = 15f * scale; isAntiAlias = true
        }
        val hintPaint = TextPaint().apply {
            color = Color.GRAY; textSize = 13f * scale; isAntiAlias = true
        }
        val dotPaint = Paint().apply { color = 0xFF5856D5.toInt(); isAntiAlias = true }

        data class Line(val text: String, val paint: TextPaint, val indent: Float, val bullet: Boolean)
        val lines = mutableListOf<Line>()
        lines += Line(doc.title.ifBlank { "无标题" }, titlePaint, 0f, false)
        lines += Line("", bodyPaint, 0f, false)
        fun walk(parentId: String?, depth: Int) {
            for (n in childrenOf(nodes, parentId)) {
                val prefix = if (n.isTodo) (if (n.todoDone) "☑ " else "☐ ") else ""
                lines += Line(prefix + n.text.ifBlank { "（空主题）" }, bodyPaint, depth * 20f * scale, true)
                if (n.desc.isNotBlank()) {
                    for (l in n.desc.lines()) lines += Line(l, hintPaint, depth * 20f * scale + 16f * scale, false)
                }
                if (!n.tableJson.isNullOrBlank()) {
                    val table = parseTable(n.tableJson)
                    for (row in table.rows) {
                        lines += Line(row.joinToString(" | "), hintPaint, depth * 20f * scale + 16f * scale, false)
                    }
                }
                walk(n.id, depth + 1)
            }
        }
        walk(null, 0)

        // 先量高度：每行用 StaticLayout 换行量高。
        var totalH = margin * 2
        val layouts = mutableListOf<Pair<Line, StaticLayout>>()
        for (line in lines) {
            val w = (usableW - line.indent).toInt().coerceAtLeast(10)
            val layout = StaticLayout(
                line.text.ifEmpty { " " }, line.paint, w,
                Layout.Alignment.ALIGN_NORMAL, 1.3f, 0f, false
            )
            layouts += line to layout
            totalH += layout.height + (6 * scale).toInt()
        }
        totalH = totalH.coerceAtLeast((300 * scale).toInt())
        val bmp = Bitmap.createBitmap(width, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        var y = margin.toFloat()
        for ((line, layout) in layouts) {
            canvas.save()
            canvas.translate(margin + line.indent, y)
            layout.draw(canvas)
            canvas.restore()
            if (line.bullet) {
                canvas.drawCircle(
                    margin + line.indent - 10f * scale, y + layout.height / 2f - 2f * scale,
                    3.5f * scale, dotPaint
                )
            }
            y += layout.height + 6f * scale
        }
        // 水印：hideWatermark 为 true（默认已解锁）时不画。
        val hideWatermark = try {
            App.repo.prefs.hideWatermark.value
        } catch (e: Exception) {
            true
        }
        if (!hideWatermark) {
            val wm = TextPaint().apply {
                color = Color.LTGRAY; textSize = 13f * scale; isAntiAlias = true
            }
            canvas.drawText("小布", (width - 90 * scale), (totalH - 16 * scale), wm)
        }
        val file = File(exportDir(context), safeName(doc.title) + "_长图.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        return file
    }

    // ---------- 导图图片 ----------

    /**
     * 导图导出图片：布局算法复用 layoutMindMap（与 MindMapScreen 同源），
     * 用原生 Canvas 画圆角框 + 贝塞尔连线 + 文字，输出 PNG。
     */
    fun exportMindMapImage(
        context: Context,
        nodes: List<Node>,
        style: MindTheme,
        horizontal: Boolean,
        fontSizeSp: Float,
        rootTitle: String
    ): File {
        val boxes = layoutMindMap(rootTitle, nodes, horizontal, fontSizeSp)
        val bounds = mindMapBounds(boxes)
        val pad = 48f
        val scale = 2f
        val w = ((bounds[2] - bounds[0] + pad * 2) * scale).toInt().coerceAtLeast(200)
        val h = ((bounds[3] - bounds[1] + pad * 2) * scale).toInt().coerceAtLeast(200)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val offX = (-bounds[0] + pad) * scale
        val offY = (-bounds[1] + pad) * scale
        val boxById = boxes.associateBy { it.id }
        val linePaint = Paint().apply {
            color = style.line.toArgb(); strokeWidth = 2.5f * scale
            this.style = Paint.Style.STROKE; isAntiAlias = true
        }
        val textPaint = TextPaint().apply {
            color = Color.WHITE; textSize = fontSizeSp * scale; isAntiAlias = true
        }
        val rootTextPaint = TextPaint().apply {
            color = Color.WHITE; textSize = (fontSizeSp + 2f) * scale
            isFakeBoldText = true; isAntiAlias = true
        }
        // 连线（贝塞尔）
        for (box in boxes) {
            val parent = box.parentId?.let { boxById[it] } ?: continue
            val path = Path()
            if (horizontal) {
                val x1 = (parent.x + parent.w) * scale + offX
                val y1 = (parent.y + parent.h / 2f) * scale + offY
                val x2 = box.x * scale + offX
                val y2 = (box.y + box.h / 2f) * scale + offY
                val mx = (x1 + x2) / 2f
                path.moveTo(x1, y1)
                path.cubicTo(mx, y1, mx, y2, x2, y2)
            } else {
                val x1 = (parent.x + parent.w / 2f) * scale + offX
                val y1 = (parent.y + parent.h) * scale + offY
                val x2 = (box.x + box.w / 2f) * scale + offX
                val y2 = box.y * scale + offY
                val my = (y1 + y2) / 2f
                path.moveTo(x1, y1)
                path.cubicTo(x1, my, x2, my, x2, y2)
            }
            canvas.drawPath(path, linePaint)
        }
        // 节点框 + 文字
        for (box in boxes) {
            val fill = Paint().apply {
                color = (if (box.isRoot) style.rootBg else style.nodeBg).toArgb()
                this.style = Paint.Style.FILL; isAntiAlias = true
            }
            val rect = RectF(
                box.x * scale + offX, box.y * scale + offY,
                (box.x + box.w) * scale + offX, (box.y + box.h) * scale + offY
            )
            canvas.drawRoundRect(rect, 10f * scale, 10f * scale, fill)
            val paint = if (box.isRoot) rootTextPaint else textPaint
            val label = ellipsize(box.title.ifBlank { "输入文字" }, paint, box.w * scale - 16f * scale)
            val tw = paint.measureText(label)
            val tx = rect.centerX() - tw / 2f
            val ty = rect.centerY() - (paint.descent() + paint.ascent()) / 2f
            canvas.drawText(label, tx, ty, paint)
            if (box.isImage) {
                val tagPaint = TextPaint().apply {
                    color = Color.WHITE; textSize = 10f * scale; isAntiAlias = true
                }
                canvas.drawText("图片", rect.right - 34f * scale, rect.top + 14f * scale, tagPaint)
            }
        }
        val file = File(exportDir(context), safeName(rootTitle) + "_思维导图.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        return file
    }

    private fun ellipsize(text: String, paint: TextPaint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth || text.length <= 1) return text
        var t = text
        while (t.length > 1 && paint.measureText("$t…") > maxWidth) t = t.dropLast(1)
        return "$t…"
    }
}
