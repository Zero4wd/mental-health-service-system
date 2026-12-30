package com.mentalhealth.app.data.repository

import com.google.gson.Gson
import com.mentalhealth.app.data.local.AppDatabase
import com.mentalhealth.app.data.local.ScaleCacheEntity
import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult

class ScaleRepository {

    private val gson = Gson()

    suspend fun list(): ApiResult<List<Scale>> =
        ApiClient.safeCall { ApiClient.service.scaleList() }

    /** 加载量表详情：成功写入 scale_cache，失败时回退读取离线缓存（离线答题） */
    suspend fun detail(id: Long): ApiResult<ScaleDetail> {
        val result = ApiClient.safeCall { ApiClient.service.scaleDetail(id) }
        return when (result) {
            is ApiResult.Success -> {
                result.data.scale?.let { scale ->
                    val entity = ScaleCacheEntity(
                        id = scale.id,
                        name = scale.name,
                        type = scale.type.toString(),
                        description = scale.description,
                        questionsJson = gson.toJson(result.data.questions)
                    )
                    try {
                        AppDatabase.get().scaleCacheDao().upsert(entity)
                    } catch (_: Exception) {
                        // 缓存写入失败不影响主流程
                    }
                }
                result
            }
            is ApiResult.Failure -> {
                val cached = try {
                    AppDatabase.get().scaleCacheDao().byId(id)
                } catch (_: Exception) {
                    null
                }
                if (cached != null) {
                    val questions = try {
                        gson.fromJson(cached.questionsJson, Array<ScaleQuestion>::class.java).toList()
                    } catch (_: Exception) {
                        emptyList()
                    }
                    ApiResult.Success(
                        ScaleDetail(
                            scale = Scale(
                                id = cached.id,
                                name = cached.name,
                                type = cached.type.toIntOrNull() ?: 0,
                                description = cached.description
                            ),
                            questions = questions
                        )
                    )
                } else {
                    result
                }
            }
        }
    }

    suspend fun submit(scaleId: Long, answers: List<AssessmentAnswerDTO>): ApiResult<AssessmentRecord> =
        ApiClient.safeCall { ApiClient.service.scaleSubmit(AssessmentSubmitRequest(scaleId, answers)) }

    suspend fun records(page: Int, size: Int): ApiResult<PageResult<AssessmentRecord>> =
        ApiClient.safeCall { ApiClient.service.scaleRecords(page, size) }

    suspend fun recordDetail(id: Long): ApiResult<AssessmentRecordDetail> =
        ApiClient.safeCall { ApiClient.service.scaleRecordDetail(id) }

    suspend fun latest(): ApiResult<AssessmentRecord?> =
        ApiClient.safeCall { ApiClient.service.scaleLatest() }
}
