package com.xiaobu.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DocDao {
    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND parentId IS :parentId ORDER BY isFolder DESC, updatedAt DESC")
    fun docsIn(parentId: String?): Flow<List<Doc>>

    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND parentId IS NULL ORDER BY isFolder DESC, updatedAt DESC")
    fun rootDocs(): Flow<List<Doc>>

    @Query("SELECT * FROM docs WHERE isTrash=1 AND isTemplate=0 ORDER BY trashedAt DESC")
    fun trashDocs(): Flow<List<Doc>>

    @Query("SELECT * FROM docs WHERE isTrash=1 AND isTemplate=0 AND parentId=:parentId")
    suspend fun trashedChildren(parentId: String): List<Doc>

    @Query("SELECT * FROM docs WHERE isTrash=1 AND isTemplate=0")
    suspend fun allTrashedNow(): List<Doc>

    @Query("SELECT * FROM docs WHERE isTemplate=1 ORDER BY createdAt DESC")
    fun templates(): Flow<List<Doc>>

    // 官方捷径页只显示文档、不显示文件夹；不按 parentId 过滤，所以文件夹里的文档也会出现。
    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND isFolder=0 AND isShortcut=1 ORDER BY updatedAt DESC")
    fun shortcutDocs(): Flow<List<Doc>>

    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND isFolder=0 ORDER BY updatedAt DESC LIMIT :limit")
    fun recentDocs(limit: Int): Flow<List<Doc>>

    @Query("SELECT * FROM docs WHERE id=:id")
    suspend fun getById(id: String): Doc?

    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND (title LIKE '%'||:q||'%') ORDER BY updatedAt DESC")
    fun searchByTitle(q: String): Flow<List<Doc>>

    @Query("SELECT COUNT(*) FROM docs WHERE isTrash=0 AND isTemplate=0 AND isFolder=0")
    fun docCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(wordCount),0) FROM docs WHERE isTrash=0 AND isTemplate=0")
    fun totalWords(): Flow<Int>

    // ---- v5：全量复刻新增 ----
    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND isFolder=0 ORDER BY updatedAt DESC")
    suspend fun allDocsNow(): List<Doc>

    @Query("SELECT * FROM docs WHERE isTrash=0 AND isTemplate=0 AND isFolder=0 AND (title LIKE '%'||:q||'%') ORDER BY updatedAt DESC")
    suspend fun searchTitleNow(q: String): List<Doc>

    @Query("UPDATE docs SET tplUsedAt=:at WHERE id=:id")
    suspend fun touchTemplate(id: String, at: Long)

    @Query("UPDATE docs SET manualOrder=:order WHERE id=:id")
    suspend fun setManualOrder(id: String, order: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: Doc)

    @Update
    suspend fun update(doc: Doc)

    @Delete
    suspend fun delete(doc: Doc)

    @Query("DELETE FROM docs WHERE id=:id")
    suspend fun deleteById(id: String)
}

@Dao
interface NodeDao {
    @Query("SELECT * FROM nodes WHERE docId=:docId ORDER BY `order` ASC")
    fun nodesOf(docId: String): Flow<List<Node>>

    @Query("SELECT * FROM nodes WHERE docId=:docId ORDER BY `order` ASC")
    suspend fun nodesOfNow(docId: String): List<Node>

    @Query("SELECT * FROM nodes WHERE id=:id")
    suspend fun getById(id: String): Node?

    @Query("SELECT * FROM nodes WHERE docId=:docId AND (text LIKE '%'||:q||'%' OR `desc` LIKE '%'||:q||'%')")
    suspend fun searchInDoc(docId: String, q: String): List<Node>

    @Query("SELECT DISTINCT docId FROM nodes WHERE text LIKE '%'||:q||'%' OR `desc` LIKE '%'||:q||'%'")
    suspend fun docIdsContaining(q: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(node: Node)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(nodes: List<Node>)

    @Update
    suspend fun update(node: Node)

    /** 一次事务批量更新：只触发一次 Flow 刷新（缩进 / 升级 / 移动用，避免中间状态闪烁）。 */
    @Update
    suspend fun updateAll(nodes: List<Node>)

    @Query("DELETE FROM nodes WHERE id=:id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM nodes WHERE docId=:docId")
    suspend fun deleteByDoc(docId: String)

    @Query("SELECT COUNT(*) FROM nodes WHERE docId=:docId")
    suspend fun countOf(docId: String): Int

    // ---- v5：全量复刻新增 ----
    @Query("SELECT DISTINCT tag FROM nodes WHERE tag IS NOT NULL AND tag<>'' ORDER BY tag ASC")
    suspend fun allTags(): List<String>

    @Query("SELECT DISTINCT docId FROM nodes WHERE tag=:tag")
    suspend fun docIdsWithTag(tag: String): List<String>

    @Query("SELECT * FROM nodes WHERE remindAt IS NOT NULL AND remindAt>:now ORDER BY remindAt ASC")
    fun upcomingReminders(now: Long): Flow<List<Node>>
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY updatedAt DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<SearchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(h: SearchHistory)

    @Query("DELETE FROM search_history WHERE `query`=:q")
    suspend fun delete(q: String)

    @Query("DELETE FROM search_history")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM search_history")
    suspend fun count(): Int
}

@Dao
interface RecoveryDao {
    @Query("SELECT * FROM recovery_archive WHERE docId=:docId")
    suspend fun get(docId: String): RecoveryArchive?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(a: RecoveryArchive)

    @Query("DELETE FROM recovery_archive WHERE docId=:docId")
    suspend fun clear(docId: String)
}

@Dao
interface VersionDao {
    @Query("SELECT * FROM versions WHERE docId=:docId ORDER BY createdAt DESC")
    fun versionsOf(docId: String): Flow<List<DocVersion>>

    @Query("SELECT * FROM versions WHERE id=:id")
    suspend fun getById(id: String): DocVersion?

    @Insert
    suspend fun insert(v: DocVersion)

    @Query("DELETE FROM versions WHERE docId=:docId AND id NOT IN (SELECT id FROM versions WHERE docId=:docId ORDER BY createdAt DESC LIMIT 20)")
    suspend fun trimOld(docId: String)

    @Query("DELETE FROM versions WHERE id=:id")
    suspend fun deleteById(id: String)
}

@Dao
interface DayStatusDao {
    @Query("SELECT * FROM day_status WHERE date=:date")
    suspend fun get(date: String): DayStatus?

    @Query("SELECT * FROM day_status WHERE date LIKE :monthPrefix || '%' ORDER BY date ASC")
    fun ofMonth(monthPrefix: String): Flow<List<DayStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(s: DayStatus)
}
