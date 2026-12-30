package com.mentalhealth.app.data.repository

import com.mentalhealth.app.MentalApp
import com.mentalhealth.app.data.local.AppDatabase
import com.mentalhealth.app.data.local.MoodCacheEntity
import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult

class MoodRepository {

    /**
     * Submit a check-in. /api/mood/checkin returns no data (Result<Void>),
     * so today's record is re-read and written to the offline cache.
     */
    suspend fun checkin(body: MoodCheckinRequest): ApiResult<Unit> {
        val result = ApiClient.safeCall { ApiClient.service.moodCheckin(body) }
        if (result is ApiResult.Success) {
            try {
                val today = today()
                val r = (today as? ApiResult.Success)?.data ?: return result
                AppDatabase.get(MentalApp.instance).moodDao().upsert(
                    MoodCacheEntity(
                        id = r.id, userId = r.userId, mood = r.mood,
                        emotionTags = r.emotionTags, stressLevel = r.stressLevel,
                        sleepHours = r.sleepHours, studyStatus = r.studyStatus?.toString() ?: "",
                        description = r.description, checkinDate = r.checkinDate,
                        createTime = r.createTime
                    )
                )
            } catch (_: Exception) {
                // Cache write failure must not affect the main flow
            }
        }
        return result
    }

    suspend fun today(): ApiResult<MoodRecord?> = ApiClient.safeCall { ApiClient.service.moodToday() }

    suspend fun history(page: Int, size: Int): ApiResult<PageResult<MoodRecord>> =
        ApiClient.safeCall { ApiClient.service.moodHistory(page, size) }

    suspend fun trend(days: Int): ApiResult<List<MoodTrendItem>> =
        ApiClient.safeCall { ApiClient.service.moodTrend(days) }

    /** 情绪周期统计桶（FR-S08：按周/月/季度聚合） */
    suspend fun periodTrend(period: String, start: String, end: String): ApiResult<List<MoodPeriodItem>> =
        ApiClient.safeCall { ApiClient.service.moodPeriod(period, start, end) }

    /** 情绪周期统计汇总 */
    suspend fun periodSummary(start: String, end: String): ApiResult<MoodSummary> =
        ApiClient.safeCall { ApiClient.service.moodSummary(start, end) }

    /** 读取 Room 缓存的最近打卡记录（离线兜底） */
    suspend fun cachedRecent(limit: Int = 30): List<MoodCacheEntity> =
        AppDatabase.get(MentalApp.instance).moodDao().recent(limit)
}
