package com.xiaobu.app.util

import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Node
import com.xiaobu.app.data.Repo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first

private const val PREFS = "xiaobu_prefs"
private const val KEY_TEMPLATE = "daily_note_template_id"

private fun todayKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

// 找到今天的今日速记文档（isDailyNote 且 updatedAt 是今天），否则新建一篇
// 标题为“今日速记 yyyy/MM/dd”的文档并返回。调用方应在 IO 线程调用。
// 新建时会套用用户在“设置模板”里选定的模板（官方 editor_dialog_daily_note_template）。
suspend fun getOrCreateTodayNote(repo: Repo): Doc {
    val key = todayKey()
    val existing = repo.rootDocs().first().firstOrNull { doc ->
        doc.isDailyNote && !doc.isTrash &&
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(doc.createdAt)) == key
    }
    if (existing != null) return existing
    val title = "今日速记 " + SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date())
    val tplId = repo.appContext.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
        .getString(KEY_TEMPLATE, null)
    val tpl = tplId?.takeIf { it.isNotBlank() }?.let { repo.getDoc(it) }
    val doc = if (tpl != null && tpl.isTemplate) {
        val created = repo.createFromTemplate(tpl, title)
        repo.updateDoc(created.copy(isDailyNote = true, title = title))
        created.copy(isDailyNote = true, title = title)
    } else {
        val created = repo.createDoc(title, isDailyNote = true)
        repo.addNode(created.id, null, 0, "")
        created
    }
    return doc
}

/**
 * 把模板内容套到一篇已有的今日速记上（替换它的全部节点）；tpl 为 null 表示清空为空白速记。
 * 保留文档 id 与标题，只换内容。
 */
suspend fun applyDailyNoteTemplate(repo: Repo, note: Doc, tpl: Doc?) {
    repo.nodes.deleteByDoc(note.id)
    val nodes: List<Node> = if (tpl == null) {
        listOf(Node(docId = note.id, parentId = null, order = 0, text = ""))
    } else {
        val src = repo.nodesOfNow(tpl.id)
        val idMap = mutableMapOf<String, String>()
        val copied = src.map { n ->
            val nid = com.xiaobu.app.data.newId()
            idMap[n.id] = nid
            n.copy(id = nid, docId = note.id)
        }
        copied.map { n ->
            val p = n.parentId
            if (p != null && idMap.containsKey(p)) n.copy(parentId = idMap[p]) else n.copy(parentId = null)
        }
    }
    repo.nodes.insertAll(nodes)
    repo.refreshDocStats(note.id)
}
