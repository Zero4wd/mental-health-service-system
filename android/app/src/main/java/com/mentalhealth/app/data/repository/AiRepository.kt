package com.mentalhealth.app.data.repository

import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult

class AiChatRepository {

    /** 获取所有会话列表 */
    suspend fun sessions(): ApiResult<List<AiSession>> =
        ApiClient.safeCall { ApiClient.service.aiSessions() }

    /** 创建新会话 */
    suspend fun createSession(title: String = ""): ApiResult<AiSession> =
        ApiClient.safeCall { ApiClient.service.aiCreateSession(AiSessionRequest(title)) }

    /** 发送消息，返回 AI 回复 */
    suspend fun chat(sessionId: Long, content: String): ApiResult<AiMessage> =
        ApiClient.safeCall { ApiClient.service.aiChat(AiChatRequest(sessionId, content)) }

    /** 获取某会话的所有消息 */
    suspend fun messages(sessionId: Long): ApiResult<List<AiMessage>> =
        ApiClient.safeCall { ApiClient.service.aiMessages(sessionId) }

    /** 删除会话 */
    suspend fun deleteSession(sessionId: Long): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.aiDeleteSession(sessionId) }

    /** 获取今日已用配额 */
    suspend fun quota(): ApiResult<AiQuota> =
        ApiClient.safeCall { ApiClient.service.aiQuota() }
}

class AiPlanRepository {

    /** 获取我的成长计划 */
    suspend fun myPlan(): ApiResult<AiPlan> =
        ApiClient.safeCall { ApiClient.service.aiPlanMy() }

    /** 重新生成成长计划 */
    suspend fun regenerate(cycleDays: Int = 14): ApiResult<AiPlan> =
        ApiClient.safeCall { ApiClient.service.aiPlanRegenerate(PlanGenerateRequest(cycleDays)) }

    /** 标记任务完成 */
    suspend fun completeItem(itemId: Long): ApiResult<AiPlanItem> =
        ApiClient.safeCall { ApiClient.service.aiPlanCompleteItem(itemId) }
}
