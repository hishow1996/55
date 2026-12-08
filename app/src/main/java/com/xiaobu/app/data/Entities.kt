package com.xiaobu.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

/** 文档或文件夹。模板也是 Doc（isTemplate=true），其节点存在 nodes 表中，docId 指向模板自身。 */
@Entity(tableName = "docs")
data class Doc(
    @PrimaryKey val id: String = newId(),
    var title: String = "",
    var parentId: String? = null, // null=根目录；否则为文件夹 id
    var isFolder: Boolean = false,
    var isTemplate: Boolean = false,
    var isTrash: Boolean = false,
    var trashedAt: Long? = null,
    var coverColor: Int = 0, // 0=默认，否则 ARGB 整数（纯色封面）
    var coverPreset: Int = 0, // 0=无，否则渐变封面预设编号（1..N，见 CoverPresets；已被真实照片封面取代，仅作兼容保留）
    var coverImage: String? = null, // null=无，否则真实照片封面 key（如 fluid_1，见 res/raw/cover_<key>.txt）
    var isShortcut: Boolean = false, // 快速访问
    var isEncrypted: Boolean = false,
    var passwordHash: String? = null, // SHA-256 hex
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),
    var wordCount: Int = 0,
    var nodeCount: Int = 0,
    var lastNodeId: String? = null, // 记住上次浏览位置
    var isDailyNote: Boolean = false // 今日速记文档
)

/** 大纲节点。parentId=null 表示文档顶级节点；order 为同级排序。 */
@Entity(
    tableName = "nodes",
    foreignKeys = [ForeignKey(
        entity = Doc::class,
        parentColumns = ["id"],
        childColumns = ["docId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("docId")]
)
data class Node(
    @PrimaryKey val id: String = newId(),
    val docId: String,
    var parentId: String? = null,
    var order: Int = 0,
    var text: String = "",
    var desc: String = "",
    var collapsed: Boolean = false,
    var isTodo: Boolean = false,
    var todoDone: Boolean = false,
    var remindAt: Long? = null, // 待办提醒时间戳
    var bold: Boolean = false,
    var italic: Boolean = false,
    var underline: Boolean = false,
    var strike: Boolean = false,
    var highlight: Boolean = false,
    var textColor: Int = 0, // 0=默认，否则 ARGB
    var isTitle: Boolean = false, // 标题样式
    var imagePath: String? = null, // 应用私有目录相对路径，如 images/xxx.jpg
    var imageWidthDp: Float? = null, // 图片显示宽度（dp）；null=按大图/小图偏好默认
    var tableJson: String? = null, // 表格：{"rows":[[...]]} JSON
    var clozeHidden: Boolean = false, // 挖空
    var tag: String? = null,
    var linkUrl: String? = null,
    var icon: String? = null // 主题图标（emoji）
)

/** 历史版本快照：节点树序列化为 JSON。 */
@Entity(
    tableName = "versions",
    foreignKeys = [ForeignKey(
        entity = Doc::class,
        parentColumns = ["id"],
        childColumns = ["docId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("docId")]
)
data class DocVersion(
    @PrimaryKey val id: String = newId(),
    val docId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val title: String = "",
    val snapshotJson: String = "" // [{"id","parentId","order","text",...}] 由 Repo 序列化
)

/** 今日状态打卡：date 格式 yyyy-MM-dd。 */
@Entity(tableName = "day_status")
data class DayStatus(
    @PrimaryKey val date: String,
    var status: String = "",
    var note: String = ""
)
