package com.xiaobu.app.util

import com.xiaobu.app.data.Node
import java.security.MessageDigest

fun sha256(s: String): String {
    val d = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
    return d.joinToString("") { "%02x".format(it) }
}

/** 极简 JSON（无三方依赖）：节点列表 <-> JSON 字符串，用于历史版本快照。 */
object Json {
    private fun esc(s: String): String = s
        .replace("\\", "\\\\").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")

    private fun unesc(s: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    '\\' -> sb.append('\\')
                    '"' -> sb.append('"')
                    else -> sb.append(s[i + 1])
                }
                i += 2
            } else {
                sb.append(c); i++
            }
        }
        return sb.toString()
    }

    fun nodesToJson(list: List<Node>): String {
        val sb = StringBuilder("[")
        list.forEachIndexed { idx, n ->
            if (idx > 0) sb.append(",")
            sb.append("{")
            sb.append("\"id\":\"${esc(n.id)}\",")
            sb.append("\"parentId\":${n.parentId?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"order\":${n.order},")
            sb.append("\"text\":\"${esc(n.text)}\",")
            sb.append("\"desc\":\"${esc(n.desc)}\",")
            sb.append("\"collapsed\":${n.collapsed},")
            sb.append("\"isTodo\":${n.isTodo},\"todoDone\":${n.todoDone},")
            sb.append("\"bold\":${n.bold},\"italic\":${n.italic},\"underline\":${n.underline},\"strike\":${n.strike},")
            sb.append("\"highlight\":${n.highlight},\"textColor\":${n.textColor},\"isTitle\":${n.isTitle},")
            sb.append("\"imagePath\":${n.imagePath?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"tableJson\":${n.tableJson?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"clozeHidden\":${n.clozeHidden},")
            sb.append("\"tag\":${n.tag?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"linkUrl\":${n.linkUrl?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"icon\":${n.icon?.let { "\"${esc(it)}\"" } ?: "null"},")
            // v5：补上此前漏存的提醒时间 / 图片宽度，并加入全量复刻新增字段
            sb.append("\"remindAt\":${n.remindAt ?: "null"},")
            sb.append("\"imageWidthDp\":${n.imageWidthDp ?: "null"},")
            sb.append("\"attachments\":${n.attachments?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"refDocId\":${n.refDocId?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"marker\":${n.marker?.let { "\"${esc(it)}\"" } ?: "null"},")
            sb.append("\"sizeLevel\":${n.sizeLevel},\"hlColor\":${n.hlColor}")
            sb.append("}")
        }
        sb.append("]")
        return sb.toString()
    }

    /** 解析 nodesToJson 的输出；docId 覆盖为目标文档 id。 */
    fun nodesFromJson(json: String, docId: String): List<Node> {
        val out = mutableListOf<Node>()
        // 按顶层 {} 切分
        var depth = 0
        var start = -1
        var inStr = false
        var escFlag = false
        for (i in json.indices) {
            val c = json[i]
            if (inStr) {
                if (escFlag) escFlag = false
                else if (c == '\\') escFlag = true
                else if (c == '"') inStr = false
            } else {
                when (c) {
                    '"' -> inStr = true
                    '{' -> { if (depth == 1) start = i; depth++ }
                    '}' -> {
                        depth--
                        if (depth == 1 && start >= 0) {
                            parseNode(json.substring(start, i + 1), docId)?.let { out += it }
                            start = -1
                        }
                    }
                }
            }
        }
        return out
    }

    private fun strField(obj: String, key: String): String? {
        val m = Regex("\"$key\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(obj) ?: return null
        return unesc(m.groupValues[1])
    }

    private fun strOrNullField(obj: String, key: String): String? {
        if (Regex("\"$key\"\\s*:\\s*null").containsMatchIn(obj)) return null
        return strField(obj, key)
    }

    private fun boolField(obj: String, key: String): Boolean =
        Regex("\"$key\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1) == "true"

    private fun intField(obj: String, key: String): Int =
        Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: 0

    private fun longOrNullField(obj: String, key: String): Long? {
        if (Regex("\"$key\"\\s*:\\s*null").containsMatchIn(obj)) return null
        return Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun floatOrNullField(obj: String, key: String): Float? {
        if (Regex("\"$key\"\\s*:\\s*null").containsMatchIn(obj)) return null
        return Regex("\"$key\"\\s*:\\s*(-?[\\d.]+)").find(obj)?.groupValues?.get(1)?.toFloatOrNull()
    }

    private fun parseNode(obj: String, docId: String): Node? {
        val id = strField(obj, "id") ?: return null
        return Node(
            id = id,
            docId = docId,
            parentId = strOrNullField(obj, "parentId"),
            order = intField(obj, "order"),
            text = strField(obj, "text") ?: "",
            desc = strField(obj, "desc") ?: "",
            collapsed = boolField(obj, "collapsed"),
            isTodo = boolField(obj, "isTodo"),
            todoDone = boolField(obj, "todoDone"),
            bold = boolField(obj, "bold"),
            italic = boolField(obj, "italic"),
            underline = boolField(obj, "underline"),
            strike = boolField(obj, "strike"),
            highlight = boolField(obj, "highlight"),
            textColor = intField(obj, "textColor"),
            isTitle = boolField(obj, "isTitle"),
            imagePath = strOrNullField(obj, "imagePath"),
            tableJson = strOrNullField(obj, "tableJson"),
            clozeHidden = boolField(obj, "clozeHidden"),
            tag = strOrNullField(obj, "tag"),
            linkUrl = strOrNullField(obj, "linkUrl"),
            icon = strOrNullField(obj, "icon"),
            remindAt = longOrNullField(obj, "remindAt"),
            imageWidthDp = floatOrNullField(obj, "imageWidthDp"),
            attachments = strOrNullField(obj, "attachments"),
            refDocId = strOrNullField(obj, "refDocId"),
            marker = strOrNullField(obj, "marker"),
            sizeLevel = intField(obj, "sizeLevel"),
            hlColor = intField(obj, "hlColor")
        )
    }
}
