package com.xiaobu.app.util

import com.xiaobu.app.data.Doc
import com.xiaobu.app.data.Repo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first

// 找到今天的今日速记文档（isDailyNote 且 updatedAt 是今天），否则新建一篇
// 标题为“今日速记 yyyy/MM/dd”的文档并返回。调用方应在 IO 线程调用。
suspend fun getOrCreateTodayNote(repo: Repo): Doc {
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val existing = repo.rootDocs().first().firstOrNull { doc ->
        doc.isDailyNote && !doc.isTrash &&
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(doc.updatedAt)) == todayKey
    }
    if (existing != null) return existing
    val title = "今日速记 " + SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date())
    val doc = repo.createDoc(title, isDailyNote = true)
    repo.addNode(doc.id, null, 0, "")
    return doc
}
