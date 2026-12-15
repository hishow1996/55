package com.xiaobu.app.data

import android.content.Context
import com.xiaobu.app.util.Json
import com.xiaobu.app.util.sha256
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 数据仓库：文档/节点/模板/版本/打卡的全部读写入口。 */
class Repo(context: Context) {
    private val db = AppDatabase.get(context)
    val docs = db.docDao()
    val nodes = db.nodeDao()
    val versions = db.versionDao()
    val dayStatus = db.dayStatusDao()
    val searchHistory = db.searchHistoryDao()
    val recovery = db.recoveryDao()
    val prefs = Prefs(context)
    val appContext: Context = context.applicationContext

    // ---------- 文档 ----------
    fun docsIn(parentId: String?): Flow<List<Doc>> = docs.docsIn(parentId)
    fun rootDocs(): Flow<List<Doc>> = docs.rootDocs()
    fun trashDocs(): Flow<List<Doc>> = docs.trashDocs()
    fun templates(): Flow<List<Doc>> = docs.templates()
    fun shortcutDocs(): Flow<List<Doc>> = docs.shortcutDocs()
    fun recentDocs(limit: Int = 10): Flow<List<Doc>> = docs.recentDocs(limit)
    suspend fun getDoc(id: String): Doc? = docs.getById(id)

    suspend fun createDoc(
        title: String,
        parentId: String? = null,
        isFolder: Boolean = false,
        isTemplate: Boolean = false,
        isDailyNote: Boolean = false
    ): Doc {
        val now = System.currentTimeMillis()
        val doc = Doc(
            title = title, parentId = parentId, isFolder = isFolder,
            isTemplate = isTemplate, isDailyNote = isDailyNote,
            createdAt = now, updatedAt = now
        )
        docs.insert(doc)
        return doc
    }

    suspend fun updateDoc(doc: Doc) {
        doc.updatedAt = System.currentTimeMillis()
        docs.update(doc)
    }

    suspend fun touchDoc(doc: Doc) {
        doc.updatedAt = System.currentTimeMillis()
        docs.update(doc)
    }

    /** 移入回收站（同时其子文档一并移入）。 */
    suspend fun trashDoc(doc: Doc) {
        val now = System.currentTimeMillis()
        val copy = doc.copy(isTrash = true, trashedAt = now, isShortcut = false)
        docs.update(copy)
        docs.docsIn(doc.id).first().forEach { trashDoc(it) }
    }

    /**
     * 从回收站恢复。原来所在的文件夹还在就回原位；文件夹已不在（或还在回收站里）就放到根目录。
     * 恢复文件夹时里面一起删掉的内容也一并恢复。返回 true 表示放到了根目录。
     */
    suspend fun restoreDoc(doc: Doc): Boolean {
        val parent = doc.parentId?.let { docs.getById(it) }
        val toRoot = doc.parentId != null && (parent == null || parent.isTrash)
        docs.update(doc.copy(isTrash = false, trashedAt = null, parentId = if (toRoot) null else doc.parentId))
        if (doc.isFolder) restoreChildren(doc.id)
        return toRoot
    }

    private suspend fun restoreChildren(folderId: String) {
        docs.trashedChildren(folderId).forEach { child ->
            docs.update(child.copy(isTrash = false, trashedAt = null))
            if (child.isFolder) restoreChildren(child.id)
        }
    }

    /** 清空回收站：里面的文档、文件夹连同内容全部物理删除。 */
    suspend fun emptyTrash() {
        docs.allTrashedNow().forEach { deleteForever(it) }
    }

    /** 回收站只保留 7 天，超过的自动彻底删除（对照官方“删除后可在7天内恢复”）。 */
    suspend fun purgeExpiredTrash(now: Long = System.currentTimeMillis()) {
        val cutoff = now - 7L * 24 * 60 * 60 * 1000
        docs.allTrashedNow().filter { (it.trashedAt ?: now) < cutoff }.forEach { deleteForever(it) }
    }

    suspend fun deleteForever(doc: Doc) {
        if (doc.isFolder) docs.trashedChildren(doc.id).forEach { deleteForever(it) }
        nodes.deleteByDoc(doc.id)
        docs.deleteById(doc.id)
    }

    suspend fun duplicateDoc(src: Doc, newTitle: String? = null): Doc {
        val now = System.currentTimeMillis()
        val copy = src.copy(
            id = newId(), title = newTitle ?: (src.title + " 副本"),
            createdAt = now, updatedAt = now, isShortcut = false, isTrash = false
        )
        docs.insert(copy)
        val srcNodes = nodes.nodesOfNow(src.id)
        val idMap = mutableMapOf<String, String>()
        val newNodes = srcNodes.map { n ->
            val nid = newId(); idMap[n.id] = nid
            n.copy(id = nid, docId = copy.id)
        }
        // 修正 parentId 映射
        val fixed = newNodes.map { n ->
            val p = n.parentId
            if (p != null && idMap.containsKey(p)) n.copy(parentId = idMap[p]) else n
        }
        nodes.insertAll(fixed)
        return copy
    }

    suspend fun moveDoc(doc: Doc, newParentId: String?) {
        docs.update(doc.copy(parentId = newParentId))
    }

    suspend fun setShortcut(doc: Doc, on: Boolean) {
        docs.update(doc.copy(isShortcut = on))
    }

    suspend fun setCover(doc: Doc, color: Int) {
        // 选纯色时清掉渐变预设与照片封面；三者互斥。
        docs.update(doc.copy(coverColor = color, coverPreset = 0, coverImage = null))
    }

    suspend fun setCoverPreset(doc: Doc, preset: Int) {
        docs.update(doc.copy(coverPreset = preset, coverColor = 0, coverImage = null))
    }

    suspend fun setCoverImage(doc: Doc, key: String?) {
        docs.update(doc.copy(coverImage = key, coverColor = 0, coverPreset = 0))
    }

    suspend fun setDocPassword(doc: Doc, password: String?) {
        if (password.isNullOrEmpty()) {
            docs.update(doc.copy(isEncrypted = false, passwordHash = null))
        } else {
            docs.update(doc.copy(isEncrypted = true, passwordHash = sha256(password)))
        }
    }

    fun checkDocPassword(doc: Doc, password: String): Boolean =
        doc.passwordHash == sha256(password)

    // ---------- 节点 ----------
    fun nodesOf(docId: String): Flow<List<Node>> = nodes.nodesOf(docId)
    suspend fun nodesOfNow(docId: String): List<Node> = nodes.nodesOfNow(docId)

    suspend fun addNode(
        docId: String, parentId: String?, order: Int, text: String = ""
    ): Node {
        val node = Node(docId = docId, parentId = parentId, order = order, text = text)
        nodes.insert(node)
        return node
    }

    suspend fun updateNode(node: Node) = nodes.update(node)
    suspend fun updateNodes(list: List<Node>) { if (list.isNotEmpty()) nodes.updateAll(list) }
    suspend fun deleteNode(node: Node) {
        // 级联删除子节点
        val all = nodes.nodesOfNow(node.docId)
        val toDelete = mutableListOf(node)
        var frontier = listOf(node.id)
        while (frontier.isNotEmpty()) {
            val children = all.filter { it.parentId in frontier }
            toDelete += children
            frontier = children.map { it.id }
        }
        toDelete.forEach { nodes.deleteById(it.id) }
    }

    suspend fun duplicateNode(docId: String, node: Node, newParentId: String?, order: Int): Node {
        val all = nodes.nodesOfNow(docId)
        val copyRoot = node.copy(id = newId(), parentId = newParentId, order = order)
        nodes.insert(copyRoot)
        // 复制子树
        val idMap = mutableMapOf(node.id to copyRoot.id)
        var frontier = listOf(node.id)
        while (frontier.isNotEmpty()) {
            val children = all.filter { it.parentId in frontier }
            for (c in children) {
                val nid = newId()
                idMap[c.id] = nid
                nodes.insert(c.copy(id = nid, parentId = idMap[c.parentId]))
            }
            frontier = children.map { it.id }
        }
        return copyRoot
    }

    /** 刷新文档统计（主题数、字数）。 */
    suspend fun refreshDocStats(docId: String) {
        val doc = docs.getById(docId) ?: return
        val all = nodes.nodesOfNow(docId)
        val words = all.sumOf { it.text.length + it.desc.length }
        docs.update(doc.copy(nodeCount = all.size, wordCount = words))
    }

    /** 全文检索：标题命中 + 内容命中（返回文档 id 集合）。 */
    suspend fun searchAll(q: String): List<Doc> {
        if (q.isBlank()) return emptyList()
        val byTitle = docs.searchByTitle(q).first()
        val contentDocIds = nodes.docIdsContaining(q)
        val byContent = contentDocIds.mapNotNull { docs.getById(it) }
            .filter { !it.isTrash && !it.isTemplate }
        return (byTitle + byContent).distinctBy { it.id }
            .sortedByDescending { it.updatedAt }
    }

    // ---------- 模板 ----------
    suspend fun saveAsTemplate(src: Doc, name: String): Doc {
        val tpl = createDoc(name, isTemplate = true)
        val srcNodes = nodes.nodesOfNow(src.id)
        val idMap = mutableMapOf<String, String>()
        val newNodes = srcNodes.map { n ->
            val nid = newId(); idMap[n.id] = nid
            n.copy(id = nid, docId = tpl.id)
        }
        val fixed = newNodes.map { n ->
            val p = n.parentId
            if (p != null && idMap.containsKey(p)) n.copy(parentId = idMap[p]) else n
        }
        nodes.insertAll(fixed)
        return tpl
    }

    suspend fun createFromTemplate(tpl: Doc, title: String? = null): Doc {
        val doc = createDoc(title ?: tpl.title)
        val tplNodes = nodes.nodesOfNow(tpl.id)
        val idMap = mutableMapOf<String, String>()
        val newNodes = tplNodes.map { n ->
            val nid = newId(); idMap[n.id] = nid
            n.copy(id = nid, docId = doc.id)
        }
        val fixed = newNodes.map { n ->
            val p = n.parentId
            if (p != null && idMap.containsKey(p)) n.copy(parentId = idMap[p]) else n
        }
        nodes.insertAll(fixed)
        // 模板最近使用时间（模板中心“最近使用”排序依据）
        docs.touchTemplate(tpl.id, System.currentTimeMillis())
        refreshDocStats(doc.id)
        return doc
    }

    // ---------- v5：标签 / 搜索历史 / 恢复归档 / 导入 ----------
    /** 全库出现过的标签（去重、字母序）。 */
    suspend fun allTags(): List<String> = nodes.allTags()

    /** 含某个标签的全部文档（不区分大小写匹配）。 */
    suspend fun docsByTag(tag: String): List<Doc> {
        val ids = nodes.docIdsWithTag(tag)
        return ids.mapNotNull { docs.getById(it) }
            .filter { !it.isTrash && !it.isTemplate }
    }

    suspend fun docsForPicker(keyword: String): List<Doc> =
        if (keyword.isBlank()) docs.allDocsNow() else docs.searchTitleNow(keyword)

    suspend fun addSearchHistory(keyword: String) {
        val q = keyword.trim()
        if (q.isEmpty()) return
        searchHistory.upsert(SearchHistory(q))
        // 最多保留 20 条
        searchHistory.recent(1000).first().drop(20).forEach { searchHistory.delete(it.query) }
    }

    fun recentSearches(): Flow<List<SearchHistory>> = searchHistory.recent(20)

    /** 恢复归档：编辑器防抖写入；正常退出时 clearRecovery。 */
    suspend fun saveRecovery(docId: String, title: String, snapshot: List<Node>) {
        recovery.upsert(RecoveryArchive(docId, System.currentTimeMillis(), title, Json.nodesToJson(snapshot)))
    }

    suspend fun recoveryOf(docId: String): RecoveryArchive? = recovery.get(docId)
    suspend fun clearRecovery(docId: String) = recovery.clear(docId)

    /**
     * 通用导入：按 (层级, 文本, 描述) 列表建节点树（层级只能比上一层深 1，深了按 +1 处理）。
     * 返回新建的文档。导入的文件成为一篇新文档（或模板）。
     */
    suspend fun createDocFromOutline(
        title: String,
        outline: List<OutlineRow>,
        parentId: String? = null,
        isTemplate: Boolean = false
    ): Doc {
        val doc = createDoc(title.ifBlank { "无标题" }, parentId = parentId, isTemplate = isTemplate)
        // 上一个层级为 depth 的节点 id，及每个父节点下已建的子节点数（避免逐个查库）
        val lastNodeByDepth = mutableMapOf<Int, String>()
        val childCount = mutableMapOf<String?, Int>()
        val built = mutableListOf<Node>()
        for (row in outline) {
            var depth = row.depth.coerceAtLeast(0)
            while (depth > 0 && !lastNodeByDepth.containsKey(depth - 1)) depth--
            val pid = if (depth == 0) null else lastNodeByDepth[depth - 1]
            val node = Node(
                docId = doc.id, parentId = pid,
                order = childCount[pid] ?: 0,
                text = row.text, desc = row.desc,
                isTodo = row.isTodo, todoDone = row.todoDone, linkUrl = row.linkUrl
            )
            built += node
            childCount[pid] = (childCount[pid] ?: 0) + 1
            lastNodeByDepth[depth] = node.id
            (depth + 1..40).forEach { lastNodeByDepth.remove(it) }
        }
        if (built.isNotEmpty()) nodes.insertAll(built)
        refreshDocStats(doc.id)
        return doc
    }

    // ---------- 历史版本 ----------
    suspend fun saveVersion(doc: Doc) {
        val all = nodes.nodesOfNow(doc.id)
        val json = Json.nodesToJson(all)
        versions.insert(DocVersion(docId = doc.id, title = doc.title, snapshotJson = json))
        versions.trimOld(doc.id)
    }

    suspend fun restoreVersion(version: DocVersion) {
        val all = Json.nodesFromJson(version.snapshotJson, version.docId)
        nodes.deleteByDoc(version.docId)
        nodes.insertAll(all)
        refreshDocStats(version.docId)
    }

    // ---------- 今日状态 ----------
    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    suspend fun getTodayStatus(): DayStatus? = dayStatus.get(todayKey())
    suspend fun setTodayStatus(status: String, note: String = "") {
        dayStatus.upsert(DayStatus(todayKey(), status, note))
    }

    fun statusesOfMonth(monthPrefix: String): Flow<List<DayStatus>> =
        dayStatus.ofMonth(monthPrefix)

    // ---------- 示例数据 ----------
    suspend fun seedIfEmpty() {
        if (docs.rootDocs().first().isNotEmpty()) return
        val now = System.currentTimeMillis()
        if (prefs.installDate.value.isEmpty()) {
            prefs.setInstallDate(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now)))
        }
        // 模板：会议纪要 / 读书笔记 / 旅行计划 / 学习计划 / 项目管理 / 周报
        seedTemplate("会议纪要", listOf(
            "会议主题" to listOf("时间", "地点", "参会人员"),
            "会议内容" to listOf("讨论要点", "决议事项"),
            "待办事项" to listOf("负责人", "截止时间")
        ))
        seedTemplate("读书笔记", listOf(
            "书名" to listOf("作者", "阅读日期"),
            "核心观点" to listOf("观点一", "观点二"),
            "金句摘抄" to listOf(),
            "我的思考" to listOf()
        ))
        seedTemplate("旅行计划", listOf(
            "目的地" to listOf("出行日期", "同行人", "预算"),
            "行程安排" to listOf("第一天", "第二天", "第三天"),
            "行李清单" to listOf("证件", "衣物", "洗漱用品"),
            "注意事项" to listOf()
        ))
        seedTemplate("学习计划", listOf(
            "学习目标" to listOf(),
            "本周计划" to listOf("周一", "周二", "周三", "周四", "周五"),
            "复习安排" to listOf(),
            "学习资源" to listOf()
        ))
        seedTemplate("项目管理", listOf(
            "项目目标" to listOf(),
            "里程碑" to listOf("第一阶段", "第二阶段", "第三阶段"),
            "任务清单" to listOf("待办", "进行中", "已完成"),
            "风险与问题" to listOf()
        ))
        seedTemplate("周报", listOf(
            "本周工作" to listOf("完成事项", "进行中事项"),
            "下周计划" to listOf(),
            "遇到的问题" to listOf(),
            "需要协助" to listOf()
        ))
        // 示例文档
        val welcome = createDoc("欢迎使用小布")
        insertNodes(welcome.id, listOf(
            "小布是什么" to listOf("小布是一款极简大纲笔记工具", "用树形结构记录想法，一键生成思维导图"),
            "快速上手" to listOf("点击节点文字即可编辑", "回车新建同级主题", "点圆点可以折叠或展开", "长按节点可以拖动排序"),
            "试试这些功能" to listOf("把任务变成待办打勾", "给重要内容加粗和高亮", "插入图片丰富笔记")
        ))
        val travel = createDoc("旅行计划")
        insertNodes(travel.id, listOf(
            "目的地" to listOf("杭州", "出行日期：待定", "预算：3000 元"),
            "行程安排" to listOf("第一天：西湖、断桥", "第二天：灵隐寺、龙井村", "第三天：西溪湿地"),
            "行李清单" to listOf("身份证", "充电宝", "雨伞")
        ))
        val reading = createDoc("读书笔记")
        insertNodes(reading.id, listOf(
            "书名" to listOf("作者：佚名", "开始阅读：今天"),
            "核心观点" to listOf("把网状的思想，用树状的结构表达出来"),
            "我的思考" to listOf("好记性不如烂笔头，先记下来再整理")
        ))
        prefs.setFirstLaunch(false)
    }

    private suspend fun seedTemplate(name: String, outline: List<Pair<String, List<String>>>) {
        val tpl = createDoc(name, isTemplate = true)
        insertNodes(tpl.id, outline)
    }

    private suspend fun insertNodes(docId: String, outline: List<Pair<String, List<String>>>) {
        var order = 0
        for ((text, children) in outline) {
            val parent = Node(docId = docId, parentId = null, order = order++, text = text)
            nodes.insert(parent)
            var co = 0
            for (c in children) {
                nodes.insert(Node(docId = docId, parentId = parent.id, order = co++, text = c))
            }
        }
        refreshDocStats(docId)
    }
}
