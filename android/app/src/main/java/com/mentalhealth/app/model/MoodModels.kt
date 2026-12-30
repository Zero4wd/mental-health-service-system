package com.mentalhealth.app.model

/** 心情打卡提交体 */
data class MoodCheckinRequest(
    val mood: Int,               // 1开心 2平静 3低落 4焦虑 5愤怒
    val emotionTags: String = "", // 英文逗号分隔
    val stressLevel: Int = 1,     // 1-5
    val sleepHours: Float = 7f,
    val studyStatus: Int? = null,   // 学习状态 1-5（数值越大越好），可不填
    val description: String = ""
)

/** 心情打卡记录（对齐后端 MoodCheckin） */
data class MoodRecord(
    val id: Long = 0,
    val userId: Long = 0,
    val mood: Int = 1,
    val emotionTags: String = "",
    val stressLevel: Int = 1,
    val sleepHours: Float = 7f,
    val studyStatus: Int? = null,   // 后端为 1-5 数字，可能为空
    val description: String = "",
    val checkinDate: String = "",
    val createTime: String = ""
) {
    val moodText: String
        get() = when (mood) {
            1 -> "开心"; 2 -> "平静"; 3 -> "低落"; 4 -> "焦虑"; else -> "愤怒"
        }
}

/** 情绪趋势点（后端 trend 返回 List<Map{date,mood}>） */
data class MoodTrendItem(
    val date: String = "",
    val mood: Int = 1
)

/** 情绪周期统计桶（后端 trend/period 返回 {period, count, mood}） */
data class MoodPeriodItem(
    val period: String = "",
    val count: Int = 0,
    val mood: Double = 0.0
)

/** 情绪周期统计汇总（后端 trend/summary 返回） */
data class MoodSummary(
    val checkinCount: Int = 0,
    val avgMood: Double = 0.0,
    val maxMood: Int = 0,
    val minMood: Int = 0,
    val startDate: String = "",
    val endDate: String = ""
)
