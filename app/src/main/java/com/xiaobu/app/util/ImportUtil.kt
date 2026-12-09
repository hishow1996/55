package com.xiaobu.app.util

import android.util.Xml
import com.xiaobu.app.data.OutlineRow
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

/**
 * 导入解析器（全量复刻官方“导入”：Word / OPML / XMind / FreeMind / Markdown / 纯文本大纲）。
 * 各格式统一解析为 OutlineRow 列表，再由 Repo.createDocFromOutline 建成文档。
 * 全部为阻塞 CPU/IO，调用方须在 Dispatchers.IO 中执行。
 */
object ImportUtil {

    data class Result(val title: String, val rows: List<OutlineRow>)

    /** 按文件名与内容识别格式并解析；无法识别时按纯文本大纲处理。 */
    fun parse(fileName: String, bytes: ByteArray): Result {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val title = fileName.substringBeforeLast('.').ifBlank { "导入文档" }
        val isZip = bytes.size > 3 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
        return try {
            when {
                (ext == "docx" || ext == "doc" || ext == "xlsx" || ext == "pptx") && isZip -> parseDocx(bytes, title)
                (ext == "xmind" || ext == "zip") && isZip -> parseXmind(bytes, title)
                ext == "opml" -> parseOpml(String(bytes), title)
                ext == "mm" -> parseFreeMind(String(bytes), title)
                ext == "md" || ext == "markdown" || ext == "txt" || ext == "text" ->
                    parseMarkdown(String(bytes), title)
                ext == "html" || ext == "htm" -> parseHtml(String(bytes), title)
                else -> parseMarkdown(String(bytes), title)
            }
        } catch (e: Exception) {
            // 解析失败：退回为单节点保存原文，不丢用户文件
            Result(title, listOf(OutlineRow(0, "文件解析失败（${e.javaClass.simpleName}），已按原文导入", String(bytes).take(4000))))
        }
    }

    // ---------- Markdown / 纯文本大纲 ----------

    private val headingRe = Regex("^(#{1,6})\\s+(.*?)\\s*#*\\s*$")
    private val listRe = Regex("^(\\s*)([-*+]|\\d+[.)])\\s+(.*)$")
    private val taskRe = Regex("^\\[([ xX])]\\s+(.*)$")
    private val linkRe = Regex("\\[([^\\]]+)]\\(([^)\\s]+)\\)")
    private val boldRe = Regex("\\*\\*([^*]+)\\*\\*")
    private val emphRe = Regex("(?<!\\*)\\*([^*]+)\\*(?!\\*)")
    private val strikeRe = Regex("~~([^~]+)~~")
    private val codeRe = Regex("`([^`]+)`")
    private val imgRe = Regex("!\\[[^\\]]*]\\(([^)\\s]+)\\)")

    /** 去掉行内 Markdown 标记，保留纯文本；行内 [文字](链接) 取第一个链接为节点链接。 */
    private fun clean(text: String): Pair<String, String?> {
        var t = text
        val links = linkRe.findAll(t).toList()
        var link: String? = null
        for (m in links) {
            if (link == null) link = m.groupValues[2]
            t = t.replace(m.value, m.groupValues[1])
        }
        for (m in imgRe.findAll(t)) t = t.replace(m.value, "")
        t = boldRe.replace(t, "$1")
        t = emphRe.replace(t, "$1")
        t = strikeRe.replace(t, "$1")
        t = codeRe.replace(t, "$1")
        return t.trim() to link
    }

    fun parseMarkdown(text: String, fallbackTitle: String): Result {
        val rows = mutableListOf<OutlineRow>()
        var title = fallbackTitle
        // 列表缩进栈：遇到新缩进就压栈，层级 = 栈下标
        val indents = mutableListOf(0)
        var inCodeBlock = false
        val codeBuf = StringBuilder()
        var headingDepth = -1
        var paraDepth = 0
        for (raw in text.lineSequence()) {
            val line = raw.replace("\r", "").replace("\t", "    ")
            if (line.trim().startsWith("```")) {
                if (inCodeBlock) {
                    rows += OutlineRow((paraDepth + 1).coerceAtMost(20), "代码", codeBuf.toString().trim())
                    codeBuf.setLength(0)
                }
                inCodeBlock = !inCodeBlock
                continue
            }
            if (inCodeBlock) {
                codeBuf.append(line).append('\n')
                continue
            }
            if (line.isBlank()) continue
            val h = headingRe.find(line)
            if (h != null) {
                val level = h.groupValues[1].length
                val (txt, link) = clean(h.groupValues[2])
                if (title.isBlank() && level == 1 && rows.isEmpty()) {
                    title = txt
                } else {
                    // 标题层级映射：文档内最高标题为 0 级
                    if (headingDepth < 0) headingDepth = level
                    rows += OutlineRow((level - headingDepth).coerceIn(0, 20), txt, linkUrl = link)
                    paraDepth = (level - headingDepth).coerceIn(0, 20)
                }
                indents.clear(); indents += 0
                continue
            }
            val li = listRe.find(line)
            if (li != null) {
                val indent = li.groupValues[1].length
                val (txt0, link0) = clean(li.groupValues[3])
                val task = taskRe.find(txt0)
                var txt = txt0
                var isTodo = false
                var done = false
                var link = link0
                if (task != null) {
                    isTodo = true
                    done = task.groupValues[1] != " "
                    val (t2, l2) = clean(task.groupValues[2])
                    txt = t2
                    if (link == null) link = l2
                }
                while (indents.size > 1 && indent < indents.last()) indents.removeAt(indents.size - 1)
                if (indent > indents.last()) indents += indent
                val depth = indents.indexOf(indent).let { if (it < 0) indents.size - 1 else it }
                rows += OutlineRow(depth.coerceAtMost(20), txt, isTodo = isTodo, todoDone = done, linkUrl = link)
                paraDepth = depth
                continue
            }
            // 普通段落：作为上一个列表项的子内容；没有列表项时作为顶层主题
            val (txt, link) = clean(line.trim())
            if (txt.isNotEmpty()) {
                rows += OutlineRow((paraDepth + 1).coerceAtMost(20), txt, linkUrl = link)
            }
        }
        if (codeBuf.isNotEmpty()) rows += OutlineRow((paraDepth + 1).coerceAtMost(20), "代码", codeBuf.toString().trim())
        return Result(title, rows)
    }

    // ---------- HTML（官方支持导入 HTML 大纲）----------

    private val brRe = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
    private val tagRe = Regex("<[^>]+>")
    private val aRe = Regex("<a\\b[^>]*href=\"([^\"]*)\"[^>]*>(.*?)</a>", RegexOption.IGNORE_CASE)

    private fun parseHtml(html: String, fallbackTitle: String): Result {
        val body = html.substringAfter("<body", html)
        var title = Regex("<title[^>]*>(.*?)</title>", RegexOption.IGNORE_CASE).find(html)?.groupValues?.get(1)
            ?.trim()?.take(60) ?: fallbackTitle
        if (title.isBlank()) title = fallbackTitle
        val rows = mutableListOf<OutlineRow>()
        var depth = 0
        var headingBase = -1
        // 顺序扫描：遇到 ul/ol 开标签深度 +1，闭标签 -1，li/hN/p/dt/dd 取文本
        val tokenRe = Regex("<(ul|ol)\\b[^>]*>|</(ul|ol)>|<(h[1-6]|li|p|dt|dd)\\b[^>]*>(.*?)</\\3>", RegexOption.IGNORE_CASE)
        var pendingLi = false
        for (m in tokenRe.findAll(body)) {
            val g = m.groupValues
            when {
                g[1].isNotEmpty() -> if (pendingLi) depth++ else pendingLi = true // 第一个列表的深度为当前层
                g[2].isNotEmpty() -> if (depth > 0) depth-- else pendingLi = false
                g[3].isNotEmpty() -> {
                    val tag = g[3].lowercase()
                    var link: String? = null
                    var inner = g[4]
                    aRe.find(inner)?.let { a -> link = a.groupValues[1]; }
                    var text = inner.replace(brRe, "\n").replace("</p>", "\n").replace(tagRe, "")
                    text = unescapeHtml(text).trim()
                    if (text.isNotEmpty()) {
                        val d = if (tag.startsWith("h")) {
                            val lvl = tag.drop(1).toInt()
                            if (headingBase < 0) headingBase = lvl
                            (lvl - headingBase).coerceIn(0, 20)
                        } else depth
                        rows += OutlineRow(d, text.take(2000), linkUrl = link)
                    }
                }
            }
        }
        return Result(title, rows)
    }

    private fun unescapeHtml(s: String): String = s
        .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&")

    // ---------- OPML ----------

    fun parseOpml(xml: String, fallbackTitle: String): Result {
        val rows = mutableListOf<OutlineRow>()
        var title = fallbackTitle
        try {
            val p = Xml.newPullParser()
            p.setInput(ByteArrayInputStream(xml.toByteArray()), "utf-8")
            var depth = -1
            var sawRoot = false
            var event = p.eventType
            var titleDone = false
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (p.local().lowercase()) {
                        "title" -> if (!titleDone) {
                            titleDone = true
                            val t = p.nextText().trim()
                            if (t.isNotEmpty()) title = t.take(60)
                        }
                        "outline" -> {
                            depth++
                            val text = p.getAttributeValue(null, "text")?.trim() ?: ""
                            val note = p.getAttributeValue(null, "_note")?.trim() ?: ""
                            if (sawRoot) rows += OutlineRow((depth - 1).coerceAtLeast(0), text.ifBlank { "无标题" }, note)
                            sawRoot = true
                        }
                    }
                    XmlPullParser.END_TAG -> if (p.local().equals("outline", ignoreCase = true)) depth--
                }
                event = p.next()
            }
        } catch (e: Exception) {
            throw e
        }
        // 官方 OPML 的根 outline 即文档标题：只有一个根时它不作为节点
        return Result(title, rows)
    }

    // ---------- FreeMind (.mm) ----------

    fun parseFreeMind(xml: String, fallbackTitle: String): Result {
        val rows = mutableListOf<OutlineRow>()
        var title = fallbackTitle
        val p = Xml.newPullParser()
        p.setInput(ByteArrayInputStream(xml.toByteArray()), "utf-8")
        var depth = -1
        var sawRoot = false
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && p.local().equals("node", ignoreCase = true)) {
                val text = (p.getAttributeValue(null, "TEXT") ?: "").trim()
                depth++
                if (!sawRoot) {
                    sawRoot = true
                    if (text.isNotEmpty()) title = text.take(60)
                } else {
                    rows += OutlineRow((depth - 1).coerceAtLeast(0), text.ifBlank { "无标题" })
                }
            } else if (event == XmlPullParser.END_TAG && p.local().equals("node", ignoreCase = true)) {
                depth--
            }
            event = p.next()
        }
        return Result(title, rows)
    }

    // ---------- XMind（Zen 的 content.json；旧版 8 的 content.xml）----------

    fun parseXmind(bytes: ByteArray, fallbackTitle: String): Result {
        var contentJson: String? = null
        var contentXml: String? = null
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                when (e.name) {
                    "content.json" -> contentJson = zip.readBytes().toString(Charsets.UTF_8)
                    "content.xml" -> contentXml = zip.readBytes().toString(Charsets.UTF_8)
                }
                zip.closeEntry()
                e = zip.nextEntry
            }
        }
        if (contentJson != null) {
            val rows = mutableListOf<OutlineRow>()
            var title = fallbackTitle
            val sheets = JSONArray(contentJson)
            if (sheets.length() > 0) {
                val root = sheets.optJSONObject(0)?.optJSONObject("rootTopic")
                if (root != null) {
                    title = root.optString("title").trim().ifBlank { fallbackTitle }.take(60)
                    walkXmindTopic(root, 0, rows, HashSet())
                }
            }
            return Result(title, rows)
        }
        if (contentXml != null) {
            val rows = mutableListOf<OutlineRow>()
            var title = fallbackTitle
            val p = Xml.newPullParser()
            p.setInput(ByteArrayInputStream(contentXml.toByteArray()), "utf-8")
            var depth = -1
            var sawRoot = false
            var inTitle = false
            var titleBuf: StringBuilder? = null
            var curTitle: String? = null
            var curDepth = 0
            var event = p.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    when (p.local()) {
                        "topic" -> {
                            depth++
                            curDepth = depth
                            curTitle = ""
                            if (sawRoot) {/* 等取到标题再写入 */}
                            sawRoot = true
                        }
                        "title" -> { inTitle = true; titleBuf = StringBuilder() }
                        // 只沿 attached 分支下钻；detached（自由主题）也照常导入
                    }
                } else if (event == XmlPullParser.TEXT && inTitle) {
                    titleBuf?.append(p.text)
                } else if (event == XmlPullParser.END_TAG) {
                    when (p.local()) {
                        "title" -> {
                            inTitle = false
                            val t = titleBuf?.toString()?.trim() ?: ""
                            curTitle = t
                            if (curDepth == 0) {
                                if (t.isNotEmpty()) title = t.take(60)
                            } else {
                                rows += OutlineRow((curDepth - 1).coerceAtLeast(0), t.ifBlank { "无标题" })
                            }
                        }
                        "topic" -> depth--
                    }
                }
                event = p.next()
            }
            return Result(title, rows)
        }
        throw IllegalStateException("不是有效的 XMind 文件")
    }

    private fun walkXmindTopic(topic: JSONObject, depth: Int, out: MutableList<OutlineRow>, guard: MutableSet<String>) {
        val children = topic.optJSONObject("children") ?: return
        val arr = children.optJSONArray("attached") ?: children.optJSONArray("detached") ?: return
        for (i in 0 until arr.length()) {
            val c = arr.optJSONObject(i) ?: continue
            val id = c.optString("id")
            if (id.isNotEmpty() && !guard.add(id)) continue
            val title = c.optString("title").trim()
            val note = c.optJSONObject("notes")?.optJSONObject("plain")?.optJSONObject("content")?.toString()
            out += OutlineRow(depth.coerceAtMost(20), title.ifBlank { "无标题" }, note ?: "")
            walkXmindTopic(c, depth + 1, out, guard)
        }
    }

    // ---------- Word (.docx)：标题样式 → 层级，编号列表 ilvl → 层级，表格行合并为文本 ----------

    fun parseDocx(bytes: ByteArray, fallbackTitle: String): Result {
        var documentXml: String? = null
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                if (e.name == "word/document.xml") {
                    documentXml = zip.readBytes().toString(Charsets.UTF_8)
                    break
                }
                zip.closeEntry()
                e = zip.nextEntry
            }
        }
        val xml = documentXml ?: throw IllegalStateException("不是有效的 Word 文档")
        val rows = mutableListOf<OutlineRow>()
        var title = fallbackTitle
        val p = Xml.newPullParser()
        p.setInput(ByteArrayInputStream(xml.toByteArray()), "utf-8")
        var inParagraph = false
        var inTableCell = false
        var styleDepth = -1
        var listDepth = -1
        var text = StringBuilder()
        var tableRow = mutableListOf<String>()
        var headingBase = -1
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (p.local()) {
                    "p" -> { inParagraph = true; styleDepth = -1; listDepth = -1; text = StringBuilder() }
                    "pStyle" -> {
                        val v = (p.getAttributeValue(null, "val") ?: "").lowercase()
                        val m = Regex("(?:heading|标题)[\\s_-]?(\\d)").find(v)
                        if (m != null) styleDepth = m.groupValues[1].toInt()
                    }
                    "ilvl" -> listDepth = (p.getAttributeValue(null, "val") ?: "0").toIntOrNull() ?: 0
                    "tc" -> { inTableCell = true; text = StringBuilder() }
                }
            } else if (event == XmlPullParser.END_TAG) {
                when (p.local()) {
                    "tc" -> {
                        inTableCell = false
                        tableRow += text.toString().trim()
                    }
                    "p" -> if (inParagraph) {
                        inParagraph = false
                        val t = text.toString().trim()
                        if (!inTableCell && t.isNotEmpty()) {
                            when {
                                styleDepth > 0 -> {
                                    if (headingBase < 0) headingBase = styleDepth
                                    if (title == fallbackTitle && headingBase == styleDepth && rows.isEmpty()) {
                                        title = t.take(60)
                                    } else {
                                        rows += OutlineRow((styleDepth - headingBase).coerceIn(0, 20), t)
                                    }
                                }
                                listDepth >= 0 -> rows += OutlineRow(listDepth.coerceIn(0, 20), t)
                                else -> rows += OutlineRow(0, t)
                            }
                        }
                    }
                    "tr" -> if (tableRow.isNotEmpty()) {
                        rows += OutlineRow(0, tableRow.joinToString(" | "))
                        tableRow = mutableListOf()
                    }
                }
            } else if (event == XmlPullParser.TEXT) {
                // w:t 的文字：段内追加（表格格子里也照常收集，格子在 tc 结束时取走）
                if (inParagraph) text.append(p.text ?: "")
            }
            event = p.next()
        }
        return Result(title, rows)
    }

    /** 标签名去掉命名空间前缀（docx 的 w:p / w:t 等；非命名空间感知解析器会带前缀）。 */
    private fun XmlPullParser.local(): String = name.substringAfter(':')
}
