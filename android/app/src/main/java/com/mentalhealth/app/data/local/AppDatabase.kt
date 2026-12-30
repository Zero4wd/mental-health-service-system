package com.mentalhealth.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mentalhealth.app.MentalApp

/** Room 数据库：缓存打卡记录、用户资料、量表与知识文章，供离线/冷启动快速展示 */
@Database(
    entities = [
        MoodCacheEntity::class,
        UserCacheEntity::class,
        ScaleCacheEntity::class,
        KnowledgeCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    abstract fun userDao(): UserDao
    abstract fun scaleCacheDao(): ScaleCacheDao
    abstract fun knowledgeCacheDao(): KnowledgeCacheDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context = MentalApp.instance): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mental_health.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
        }
    }
}
