package com.weeklyquest.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        WeeklyProgressEntity::class,
        CompletionEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun weeklyProgressDao(): WeeklyProgressDao
    abstract fun completionDao(): CompletionDao

    companion object {
        private const val DB_NAME = "weekly_quest.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration() // 自用 App：schema 变更直接重建（P6 前如无数据保留需求）
                .build()
    }
}
