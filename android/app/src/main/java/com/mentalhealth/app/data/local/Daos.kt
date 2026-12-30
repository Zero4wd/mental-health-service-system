package com.mentalhealth.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MoodCacheEntity)

    @Query("SELECT * FROM mood_cache ORDER BY checkinDate DESC LIMIT :limit")
    suspend fun recent(limit: Int = 30): List<MoodCacheEntity>

    @Query("SELECT * FROM mood_cache WHERE checkinDate = :date LIMIT 1")
    suspend fun byDate(date: String): MoodCacheEntity?

    @Query("DELETE FROM mood_cache WHERE userId = :userId")
    suspend fun clearByUser(userId: Long)

    @Query("DELETE FROM mood_cache")
    suspend fun clearAll()
}

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserCacheEntity)

    @Query("SELECT * FROM user_cache WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): UserCacheEntity?

    @Query("DELETE FROM user_cache")
    suspend fun clearAll()
}

/** 量表离线缓存 DAO */
@Dao
interface ScaleCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ScaleCacheEntity)

    @Query("SELECT * FROM scale_cache WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): ScaleCacheEntity?

    @Query("SELECT * FROM scale_cache")
    suspend fun all(): List<ScaleCacheEntity>

    @Query("DELETE FROM scale_cache")
    suspend fun clearAll()
}

/** 知识文章离线缓存 DAO */
@Dao
interface KnowledgeCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: KnowledgeCacheEntity)

    @Query("SELECT * FROM knowledge_cache WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): KnowledgeCacheEntity?

    @Query("SELECT * FROM knowledge_cache")
    suspend fun all(): List<KnowledgeCacheEntity>

    @Query("DELETE FROM knowledge_cache")
    suspend fun clearAll()
}
