package com.mentalhealth.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 心情打卡缓存表 */
@Entity(tableName = "mood_cache")
data class MoodCacheEntity(
    @PrimaryKey val id: Long = 0,
    val userId: Long = 0,
    val mood: Int = 1,
    val emotionTags: String = "",
    val stressLevel: Int = 1,
    val sleepHours: Float = 7f,
    val studyStatus: String = "",
    val description: String = "",
    val checkinDate: String = "",
    val createTime: String = ""
)

/** 用户资料缓存表（token 走 SharedPreferences） */
@Entity(tableName = "user_cache")
data class UserCacheEntity(
    @PrimaryKey val id: Long = 0,
    val username: String = "",
    val nickname: String = "",
    val realName: String = "",
    val avatar: String = "",
    val gender: String = "保密",
    val phone: String = "",
    val email: String = "",
    val studentNo: String = "",
    val college: String = "",
    val grade: String = ""
)

/** 量表离线缓存表（离线答题：保存量表信息 + 题目 JSON） */
@Entity(tableName = "scale_cache")
data class ScaleCacheEntity(
    @PrimaryKey val id: Long = 0,
    val name: String = "",
    val type: String = "",
    val description: String = "",
    val questionsJson: String = ""
)

/** 知识文章离线缓存表 */
@Entity(tableName = "knowledge_cache")
data class KnowledgeCacheEntity(
    @PrimaryKey val id: Long = 0,
    val title: String = "",
    val categoryId: Long = 0,
    val content: String = "",
    val viewCount: Int = 0
)
