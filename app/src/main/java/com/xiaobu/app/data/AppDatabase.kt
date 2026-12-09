package com.xiaobu.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Doc::class, Node::class, DocVersion::class, DayStatus::class, SearchHistory::class, RecoveryArchive::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun docDao(): DocDao
    abstract fun nodeDao(): NodeDao
    abstract fun versionDao(): VersionDao
    abstract fun dayStatusDao(): DayStatusDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun recoveryDao(): RecoveryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // v1 -> v2：节点加图片显示宽度字段（null=按偏好默认），不丢数据。
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE nodes ADD COLUMN imageWidthDp REAL")
            }
        }

        // v2 -> v3：文档加渐变封面预设编号（0=无，1..N 见 CoverPresets），不丢数据。
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE docs ADD COLUMN coverPreset INTEGER NOT NULL DEFAULT 0")
            }
        }

        // v3 -> v4：文档加真实照片封面 key（null=无，如 fluid_1），不丢数据。
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE docs ADD COLUMN coverImage TEXT")
            }
        }

        // v4 -> v5（12-09 官方功能全量复刻）：文档加自定义排序序号、模板最近使用时间；
        // 节点加附件 / @文档引用 / 列表标记 / 字号 / 荧光笔颜色；新增搜索历史、恢复归档两张表。不丢数据。
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE docs ADD COLUMN manualOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE docs ADD COLUMN tplUsedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE nodes ADD COLUMN attachments TEXT")
                db.execSQL("ALTER TABLE nodes ADD COLUMN refDocId TEXT")
                db.execSQL("ALTER TABLE nodes ADD COLUMN marker TEXT")
                db.execSQL("ALTER TABLE nodes ADD COLUMN sizeLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE nodes ADD COLUMN hlColor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS `search_history` (`query` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`query`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `recovery_archive` (`docId` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, `title` TEXT NOT NULL, `snapshotJson` TEXT NOT NULL, PRIMARY KEY(`docId`))")
            }
        }

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "xiaobu.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
