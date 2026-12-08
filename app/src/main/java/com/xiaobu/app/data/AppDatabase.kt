package com.xiaobu.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Doc::class, Node::class, DocVersion::class, DayStatus::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun docDao(): DocDao
    abstract fun nodeDao(): NodeDao
    abstract fun versionDao(): VersionDao
    abstract fun dayStatusDao(): DayStatusDao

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

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "xiaobu.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
