package com.mentalhealth.app.data.repository

import com.mentalhealth.app.data.local.AppDatabase
import com.mentalhealth.app.data.local.KnowledgeCacheEntity
import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.CancellationException

class KnowledgeRepository {

    suspend fun categories(): ApiResult<List<KnowledgeCategory>> =
        ApiClient.safeCall { ApiClient.service.knowledgeCategories() }

    suspend fun list(categoryId: Long?, page: Int, size: Int): ApiResult<PageResult<Knowledge>> =
        ApiClient.safeCall { ApiClient.service.knowledgeList(categoryId, page, size) }

    /** 收藏文章 */
    suspend fun favorite(id: Long): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.knowledgeFavorite(id) }

    /** 取消收藏 */
    suspend fun unfavorite(id: Long): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.knowledgeUnfavorite(id) }

    /** 我的收藏列表 */
    suspend fun myFavorites(): ApiResult<List<Knowledge>> =
        ApiClient.safeCall { ApiClient.service.knowledgeMyFavorites() }

    /** 我的浏览记录 */
    suspend fun myViews(limit: Int = 20): ApiResult<List<KnowledgeViewItem>> =
        ApiClient.safeCall { ApiClient.service.knowledgeMyViews(limit) }

    /** 知识详情：成功写入 knowledge_cache，失败时回退读取离线缓存 */
    suspend fun detail(id: Long): ApiResult<KnowledgeDetail> {
        val result = ApiClient.safeCall { ApiClient.service.knowledgeDetail(id) }
        return when (result) {
            is ApiResult.Success -> {
                result.data.knowledge?.let { k ->
                    val entity = KnowledgeCacheEntity(
                        id = k.id,
                        title = k.title,
                        categoryId = k.categoryId,
                        content = k.content.orEmpty(),
                        viewCount = k.viewCount
                    )
                    try {
                        AppDatabase.get().knowledgeCacheDao().upsert(entity)
                    } catch (_: Exception) {
                        // 缓存写入失败不影响主流程
                    }
                }
                result
            }
            is ApiResult.Failure -> {
                val cached = try {
                    AppDatabase.get().knowledgeCacheDao().byId(id)
                } catch (_: Exception) {
                    null
                }
                if (cached != null) {
                    ApiResult.Success(
                        KnowledgeDetail(
                            knowledge = Knowledge(
                                id = cached.id,
                                title = cached.title,
                                categoryId = cached.categoryId,
                                content = cached.content,
                                viewCount = cached.viewCount
                            )
                        )
                    )
                } else {
                    result
                }
            }
        }
    }
}

class ToolRepository {

    /** 自助工具列表：后端 /api/tool/list 返回全量数组（非分页），故此处按 List 接收 */
    suspend fun list(type: Int? = null): ApiResult<List<SelfHelpTool>> =
        ApiClient.safeCall { ApiClient.service.toolList(type) }

    /** Tool detail: the backend returns the tool object directly (no wrapper) */
    suspend fun detail(id: Long): ApiResult<SelfHelpTool> =
        ApiClient.safeCall { ApiClient.service.toolDetail(id) }

    /** Report a tool use; failure is ignored because it does not affect browsing */
    suspend fun recordUse(toolId: Long, duration: Int? = null) {
        try {
            ApiClient.service.toolUse(toolId, duration)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }
}

class RecommendRepository {

    suspend fun generate(count: Int): ApiResult<List<Recommendation>> =
        ApiClient.safeCall { ApiClient.service.recommendGenerate(count) }

    suspend fun my(): ApiResult<List<Recommendation>> =
        ApiClient.safeCall { ApiClient.service.recommendMy() }
}
