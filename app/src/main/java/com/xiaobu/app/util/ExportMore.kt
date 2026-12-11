package com.xiaobu.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.ui.editor.MindMapThemes
import com.xiaobu.app.ui.editor.MindTheme
import com.xiaobu.app.ui.editor.childrenOf
import com.xiaobu.app.ui.editor.layoutMindMap
import com.xiaobu.app.ui.editor.mindMapBounds
import com.xiaobu.app.ui.editor.parseTable
import java.io.File
import java.io.FileOutputStream
import java.io.StringWriter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject

/**
 * 导出补全（对照官方导出面板）：真格式 Word(.docx) / HTML / OPML / FreeMind / XMind /
 * 思维导图 SVG / 多图。全部为阻塞 IO，调用方在 Dispatchers.IO 中执行。
 */
object ExportMore {

    private fun exportDir(context: Context): File = File(context.cacheDir, "exports").apply { mkdirs() }

    private fun safeName(title: String): String =
        title.ifBlank { "无标题" }.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60)

    private fun xmlEsc(s: String): String = s
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private fun htmlEsc(s: String): String = xmlEsc(s)

    // ---------- Word（真 .docx）----------

    /** 最小可用的 docx：标题居中加粗，大纲按层级缩进，待办带 ☐/☑，描述为灰色小字。 */
    fun exportDocx(context: Context, doc: Doc, nodes: List<Node>): File {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
        sb.append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>")
        val title = doc.title.ifBlank { "无标题" }
        sb.append("<w:p><w:pPr><w:spacing w:after=\"240\"/><w:jc w:val=\"center\"/></w:pPr>")
            .append("<w:r><w:rPr><w:b/><w:sz w:val=\"40\"/><w:szCs w:val=\"40\"/></w:rPr>")
            .append("<w:t xml:space=\"preserve\">").append(xmlEsc(title)).append("</w:t></w:r></w:p>")
        fun paragraph(text: String, indentTwips: Int, todo: String?, gray: Boolean, bold: Boolean, done: Boolean) {
            sb.append("<w:p><w:pPr><w:spacing w:after=\"60\" w:line=\"300\" w:lineRule=\"auto\"/>")
            if (indentTwips > 0) sb.append("<w:ind w:left=\"").append(indentTwips).append("\"/>")
            sb.append("</w:pPr>")
            if (todo != null) {
                sb.append("<w:r><w:rPr><w:sz w:val=\"22\"/></w:rPr><w:t>").append(todo).append("</w:t></w:r>")
                sb.append("<w:r><w:t xml:space=\"preserve\"> </w:t></w:r>")
            }
            sb.append("<w:r><w:rPr>")
            if (bold) sb.append("<w:b/>")
            if (done) sb.append("<w:strike/>")
            if (gray) sb.append("<w:color w:val=\"888888\"/><w:sz w:val=\"20\"/>") else sb.append("<w:sz w:val=\"24\"/>")
            sb.append("</w:rPr><w:t xml:space=\"preserve\">").append(xmlEsc(text)).append("</w:t></w:r>")
            sb.append("</w:p>")
        }
        fun walk(parentId: String?, depth: Int) {
            for (n in childrenOf(nodes, parentId)) {
                val indent = depth * 360
                val todo = if (n.isTodo) (if (n.todoDone) "☑" else "☐") else null
                val text = n.text.ifBlank { "" }
                paragraph(if (todo == null) (if (text.isBlank()) "" else text) else text, indent, todo, gray = false, bold = n.isTitle, done = n.todoDone)
                if (n.desc.isNotBlank()) n.desc.lines().forEach { paragraph(it, indent + 360, null, gray = true, bold = false, done = false) }
                if (!n.tableJson.isNullOrBlank()) {
                    val table = parseTable(n.tableJson)
                    for (row in table.rows) paragraph(row.joinToString(" | "), indent + 360, null, gray = true, bold = false, done = false)
                }
                walk(n.id, depth + 1)
            }
        }
        walk(null, 0)
        sb.append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/>")
            .append("<w:pgMar w:top=\"1440\" w:right=\"1440\" w:bottom=\"1440\" w:left=\"1440\"/></w:sectPr>")
        sb.append("</w:body></w:document>")

        val file = File(exportDir(context), safeName(doc.title) + ".docx")
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write((
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>" +
                "</Types>").toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write((
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>" +
                "</Relationships>").toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(sb.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return file
    }

    // ---------- HTML ----------

    fun exportHtml(context: Context, doc: Doc, nodes: List<Node>): File {
        val sb = StringBuilder()
        val title = doc.title.ifBlank { "无标题" }
        sb.append("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">")
        sb.append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
        sb.append("<title>").append(htmlEsc(title)).append("</title>")
        sb.append("<style>body{font-family:-apple-system,'PingFang SC','Microsoft YaHei',sans-serif;max-width:720px;margin:32px auto;padding:0 20px;color:#1c1c1e;line-height:1.7}")
        sb.append("h1{font-size:24px;margin-bottom:16px}ul{list-style:none;padding-left:22px;margin:4px 0}")
        sb.append("li{margin:2px 0}li::before{content:'•';color:#5856d5;margin-right:8px}li.todo::before{content:'';margin:0}")
        sb.append(".box{display:inline-block;width:14px;height:14px;border:1.5px solid #8e8e93;border-radius:3px;margin-right:8px;vertical-align:-2px}")
        sb.append(".done{text-decoration:line-through;color:#8e8e93}.desc{color:#8e8e93;font-size:13px}table{border-collapse:collapse}td{border:1px solid #d1d1d6;padding:4px 8px;font-size:13px}</style></head><body>")
        sb.append("<h1>").append(htmlEsc(title)).append("</h1>")
        fun walk(parentId: String?) {
            sb.append("<ul>")
            for (n in childrenOf(nodes, parentId)) {
                sb.append("<li").append(if (n.isTodo) " class=\"todo\"" else "").append(">")
                if (n.isTodo) {
                    sb.append("<span class=\"box\"").append(if (n.todoDone) " style=\"background:#5856d5;border-color:#5856d5\"" else "").append("></span>")
                    sb.append(if (n.isTitle) "<b>" else "").append("<span").append(if (n.todoDone) " class=\"done\"" else "").append(">")
                } else if (n.isTitle) sb.append("<b>")
                sb.append(htmlEsc(n.text.ifBlank { "（空主题）" }))
                if (n.isTodo) sb.append("</span>") else if (n.isTitle) sb.append("</b>")
                if (!n.tag.isNullOrBlank()) sb.append(" <span style=\"color:#5856d5\">#").append(htmlEsc(n.tag!!)).append("</span>")
                if (!n.linkUrl.isNullOrBlank()) sb.append(" <a href=\"").append(htmlEsc(n.linkUrl!!)).append("\">链接</a>")
                if (n.desc.isNotBlank()) sb.append("<div class=\"desc\">").append(htmlEsc(n.desc).replace("\n", "<br>")).append("</div>")
                if (!n.tableJson.isNullOrBlank()) {
                    val table = parseTable(n.tableJson)
                    sb.append("<table>")
                    for (row in table.rows) {
                        sb.append("<tr>")
                        for (c in row) sb.append("<td>").append(htmlEsc(c)).append("</td>")
                        sb.append("</tr>")
                    }
                    sb.append("</table>")
                }
                walk(n.id)
                sb.append("</li>")
            }
            sb.append("</ul>")
        }
        walk(null)
        sb.append("</body></html>")
        val file = File(exportDir(context), safeName(doc.title) + ".html")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // ---------- OPML ----------

    fun exportOpml(context: Context, doc: Doc, nodes: List<Node>): File {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<opml version=\"2.0\"><head><title>").append(xmlEsc(doc.title.ifBlank { "无标题" }))
            .append("</title></head><body>")
        fun walk(parentId: String?) {
            for (n in childrenOf(nodes, parentId)) {
                sb.append("<outline text=\"").append(xmlEsc(n.text.ifBlank { "无标题" })).append("\"")
                if (n.desc.isNotBlank()) sb.append(" _note=\"").append(xmlEsc(n.desc)).append("\"")
                if (n.isTodo) sb.append(" _status=\"").append(if (n.todoDone) "done" else "open").append("\"")
                if (!n.linkUrl.isNullOrBlank()) sb.append(" url=\"").append(xmlEsc(n.linkUrl!!)).append("\"")
                sb.append(">")
                walk(n.id)
                sb.append("</outline>")
            }
        }
        walk(null)
        sb.append("</body></opml>")
        val file = File(exportDir(context), safeName(doc.title) + ".opml")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // ---------- FreeMind (.mm) ----------

    fun exportFreeMind(context: Context, doc: Doc, nodes: List<Node>): File {
        val sb = StringBuilder()
        sb.append("<map version=\"1.0.1\">\n<node TEXT=\"").append(xmlEsc(doc.title.ifBlank { "无标题" })).append("\">\n")
        fun walk(parentId: String?, pad: String) {
            for (n in childrenOf(nodes, parentId)) {
                sb.append(pad).append("<node TEXT=\"").append(xmlEsc(n.text.ifBlank { "无标题" })).append("\"")
                if (n.desc.isNotBlank()) {
                    sb.append(">\n").append(pad).append("  <richcontent TYPE=\"NOTE\"><html><head></head><body><p>")
                        .append(xmlEsc(n.desc)).append("</p></body></html></richcontent>\n").append(pad).append("</node>\n")
                } else {
                    val kids = childrenOf(nodes, n.id)
                    if (kids.isEmpty()) sb.append("/>\n") else {
                        sb.append(">\n")
                        walk(n.id, "$pad  ")
                        sb.append(pad).append("</node>\n")
                    }
                }
            }
        }
        walk(null, "  ")
        sb.append("</node>\n</map>")
        val file = File(exportDir(context), safeName(doc.title) + ".mm")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // ---------- XMind（Zen 格式：content.json + metadata.json + manifest.json）----------

    fun exportXmind(context: Context, doc: Doc, nodes: List<Node>): File {
        fun topic(n: Node, idSeed: Int): JSONObject {
            val o = JSONObject()
            o.put("id", "t${idSeed}_${n.id.take(8)}")
            o.put("class", "topic")
            o.put("title", n.text.ifBlank { "无标题" })
            if (n.isTodo) o.put("labels", JSONArray().put(if (n.todoDone) "已完成" else "待办"))
            if (n.desc.isNotBlank()) {
                o.put("notes", JSONObject().put("plain", JSONObject().put("content", n.desc)))
            }
            val kids = childrenOf(nodes, n.id)
            if (kids.isNotEmpty()) {
                val arr = JSONArray()
                kids.forEachIndexed { i, c -> arr.put(topic(c, idSeed * 31 + i + 1)) }
                o.put("children", JSONObject().put("attached", arr))
            }
            if (n.collapsed) o.put("branch", "folded")
            return o
        }
        val root = JSONObject()
        root.put("id", "root")
        root.put("class", "topic")
        root.put("title", doc.title.ifBlank { "无标题" })
        root.put("structureClass", "org.xmind.ui.map.unbalanced")
        val top = childrenOf(nodes, null)
        if (top.isNotEmpty()) {
            val arr = JSONArray()
            top.forEachIndexed { i, c -> arr.put(topic(c, i + 1)) }
            root.put("children", JSONObject().put("attached", arr))
        }
        val sheet = JSONObject()
        sheet.put("id", "sheet1")
        sheet.put("class", "sheet")
        sheet.put("title", doc.title.ifBlank { "工作表 1" })
        sheet.put("rootTopic", root)
        val content = JSONArray().put(sheet)
        val meta = JSONObject().put("creator", JSONObject().put("name", "小布").put("version", "1.0.0"))
        val manifest = JSONObject().put("file-entries", JSONObject().put("content.json", JSONObject()).put("metadata.json", JSONObject()))

        val file = File(exportDir(context), safeName(doc.title) + ".xmind")
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            zip.putNextEntry(ZipEntry("content.json")); zip.write(content.toString().toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("metadata.json")); zip.write(meta.toString().toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("manifest.json")); zip.write(manifest.toString().toByteArray()); zip.closeEntry()
        }
        return file
    }

    // ---------- 思维导图 SVG ----------

    fun exportMindMapSvg(
        context: Context,
        nodes: List<Node>,
        style: MindTheme,
        horizontal: Boolean,
        fontSizeSp: Float,
        rootTitle: String
    ): File {
        val boxes = layoutMindMap(rootTitle, nodes, horizontal, fontSizeSp)
        val b = mindMapBounds(boxes)
        val pad = 48f
        val w = (b[2] - b[0] + pad * 2).coerceAtLeast(200f)
        val h = (b[3] - b[1] + pad * 2).coerceAtLeast(200f)
        val offX = -b[0] + pad
        val offY = -b[1] + pad
        fun hex(c: Int): String = "#%06X".format(c and 0xFFFFFF)
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(w.toInt()).append("\" height=\"").append(h.toInt())
            .append("\" viewBox=\"0 0 ").append(w.toInt()).append(" ").append(h.toInt()).append("\">")
        sb.append("<rect width=\"100%\" height=\"100%\" fill=\"#FFFFFF\"/>")
        val byId = boxes.associateBy { it.id }
        sb.append("<g fill=\"none\" stroke=\"").append(hex(style.line.toArgb())).append("\" stroke-width=\"2.5\">")
        for (box in boxes) {
            val parent = box.parentId?.let { byId[it] } ?: continue
            if (horizontal) {
                val x1 = parent.x + parent.w + offX; val y1 = parent.y + parent.h / 2f + offY
                val x2 = box.x + offX; val y2 = box.y + box.h / 2f + offY
                val mx = (x1 + x2) / 2f
                sb.append("<path d=\"M").append(f(x1)).append(' ').append(f(y1)).append(" C").append(f(mx)).append(' ').append(f(y1))
                    .append(' ').append(f(mx)).append(' ').append(f(y2)).append(' ').append(f(x2)).append(' ').append(f(y2)).append("\"/>")
            } else {
                val x1 = parent.x + parent.w / 2f + offX; val y1 = parent.y + parent.h + offY
                val x2 = box.x + box.w / 2f + offX; val y2 = box.y + offY
                val my = (y1 + y2) / 2f
                sb.append("<path d=\"M").append(f(x1)).append(' ').append(f(y1)).append(" C").append(f(x1)).append(' ').append(f(my))
                    .append(' ').append(f(x2)).append(' ').append(f(my)).append(' ').append(f(x2)).append(' ').append(f(y2)).append("\"/>")
            }
        }
        sb.append("</g>")
        for (box in boxes) {
            val fill = if (box.isRoot) style.rootBg else style.nodeBg
            sb.append("<rect x=\"").append(f(box.x + offX)).append("\" y=\"").append(f(box.y + offY)).append("\" width=\"").append(f(box.w))
                .append("\" height=\"").append(f(box.h)).append("\" rx=\"10\" fill=\"").append(hex(fill.toArgb())).append("\"/>")
            val label = box.title.ifBlank { "输入文字" }
            val fs = (if (box.isRoot) fontSizeSp + 2f else fontSizeSp)
            sb.append("<text x=\"").append(f(box.x + offX + box.w / 2f)).append("\" y=\"").append(f(box.y + offY + box.h / 2f))
                .append("\" text-anchor=\"middle\" dominant-baseline=\"central\" font-size=\"").append(f(fs)).append("\" fill=\"#FFFFFF\"")
                .append(" font-family=\"sans-serif\">").append(xmlEsc(ellipsize(label, box.w - 16f, fs))).append("</text>")
        }
        sb.append("</svg>")
        val file = File(exportDir(context), safeName(rootTitle) + "_思维导图.svg")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    private fun f(v: Float): String = if (v == v.toLong().toFloat()) v.toLong().toString() else String.format(java.util.Locale.US, "%.1f", v)

    private fun ellipsize(text: String, maxWidth: Float, fs: Float): String {
        // 中日韩全角按 1em、其余按 0.55em 估算宽度
        fun w(s: String): Float = s.sumOf { ch -> (if (ch.code > 0x2E7F) 1.0 else 0.55) * fs }.toFloat()
        if (w(text) <= maxWidth) return text
        var t = text
        while (t.length > 1 && w("$t…") > maxWidth) t = t.dropLast(1)
        return "$t…"
    }

    // ---------- 多图（长图按约 1.6 屏高切分，打成 zip）----------

    /** 多图：返回按页切好的 PNG 文件列表（预览页逐张显示）。 */
    fun exportMultiImageFiles(context: Context, doc: Doc, nodes: List<Node>): List<File> {
        val scale = 2f
        val width = (540 * scale).toInt()
        val margin = (28 * scale).toInt()
        val usableW = width - margin * 2
        val pageH = (880 * scale).toInt()
        val titlePaint = TextPaint().apply { color = Color.BLACK; textSize = 22f * scale; isFakeBoldText = true; isAntiAlias = true }
        val bodyPaint = TextPaint().apply { color = Color.BLACK; textSize = 15f * scale; isAntiAlias = true }
        val hintPaint = TextPaint().apply { color = Color.GRAY; textSize = 13f * scale; isAntiAlias = true }
        val dotPaint = Paint().apply { color = 0xFF5856D5.toInt(); isAntiAlias = true }

        data class Line(val text: String, val paint: TextPaint, val indent: Float, val bullet: Boolean)
        val lines = mutableListOf<Line>()
        lines += Line(doc.title.ifBlank { "无标题" }, titlePaint, 0f, false)
        lines += Line("", bodyPaint, 0f, false)
        fun walk(parentId: String?, depth: Int) {
            for (n in childrenOf(nodes, parentId)) {
                val prefix = if (n.isTodo) (if (n.todoDone) "☑ " else "☐ ") else ""
                lines += Line(prefix + n.text.ifBlank { "（空主题）" }, bodyPaint, depth * 20f * scale, true)
                if (n.desc.isNotBlank()) n.desc.lines().forEach { l -> lines += Line(l, hintPaint, depth * 20f * scale + 16f * scale, false) }
                if (!n.tableJson.isNullOrBlank()) parseTable(n.tableJson).rows.forEach { row ->
                    lines += Line(row.joinToString(" | "), hintPaint, depth * 20f * scale + 16f * scale, false)
                }
                walk(n.id, depth + 1)
            }
        }
        walk(null, 0)
        val laid = lines.map { line ->
            val w = (usableW - line.indent).toInt().coerceAtLeast(10)
            val layout = StaticLayout(line.text.ifEmpty { " " }, line.paint, w, Layout.Alignment.ALIGN_NORMAL, 1.3f, 0f, false)
            line to layout
        }
        // 按页高切块（块间留 12dp 空白）
        val pages = mutableListOf<List<Pair<Line, StaticLayout>>>()
        var cur = mutableListOf<Pair<Line, StaticLayout>>()
        var curH = margin * 2
        for (p in laid) {
            val lh = p.second.height + (6 * scale).toInt()
            if (curH + lh > pageH && cur.isNotEmpty()) {
                pages += cur; cur = mutableListOf(); curH = margin * 2
            }
            cur += p; curH += lh
        }
        if (cur.isNotEmpty()) pages += cur

        val files = mutableListOf<File>()
        pages.forEachIndexed { idx, page ->
            val totalH = (margin * 2 + page.sumOf { it.second.height + (6 * scale).toInt() }).coerceAtLeast((300 * scale).toInt())
            val bmp = Bitmap.createBitmap(width, totalH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            var y = margin.toFloat()
            for ((line, layout) in page) {
                canvas.save()
                canvas.translate(margin + line.indent, y)
                layout.draw(canvas)
                canvas.restore()
                if (line.bullet) canvas.drawCircle(margin + line.indent - 10f * scale, y + layout.height / 2f - 2f * scale, 3.5f * scale, dotPaint)
                y += layout.height + 6f * scale
            }
            val f = File(exportDir(context), "${safeName(doc.title)}_多图_${idx + 1}.png")
            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bmp.recycle()
            files += f
        }
        return files
    }

    fun exportMultiImages(context: Context, doc: Doc, nodes: List<Node>): File {
        val files = exportMultiImageFiles(context, doc, nodes)
        if (files.size == 1) return files[0]
        val zipFile = File(exportDir(context), safeName(doc.title) + "_多图.zip")
        ZipOutputStream(FileOutputStream(zipFile)).use { zip ->
            files.forEach { f ->
                zip.putNextEntry(ZipEntry(f.name))
                zip.write(f.readBytes())
                zip.closeEntry()
            }
        }
        return zipFile
    }
}
