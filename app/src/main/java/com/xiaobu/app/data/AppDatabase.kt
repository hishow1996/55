package com.xiaobu.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Doc::class, Node::class, DocVersion::class, DayStatus::class],
    version = 1,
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

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "xiaobu.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
