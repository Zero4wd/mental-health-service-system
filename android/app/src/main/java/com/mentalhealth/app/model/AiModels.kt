package com.mentalhealth.app.model

// ===== AI Chat =====
data class AiSession(
    val id: Long = 0,
    val title: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    /** 最后一条消息摘要（服务端填充），用于在列表中直接展示聊天内容 */
    val lastMessage: String = ""
)

data class AiMessage(
    val id: Long = 0,
    val sessionId: Long = 0,
    val role: String = "",       // "user" 或 "assistant"
    val content: String = "",
    val createdAt: String = ""
)

data class AiQuota(
    val used: Int = 0,
    val limit: Int = 20,
    /** AI 模型是否已配置（后端 ai.api-key 存在且启用）；false 表示当前返回的是预设建议 */
    val modelReady: Boolean = false
)

data class AiChatRequest(
    val sessionId: Long,
    val content: String
)

data class AiSessionRequest(
    val title: String = ""
)

// ===== AI Growth Plan =====
data class AiPlan(
    val id: Long = 0,
    val userId: Long = 0,
    val riskLevel: Int = 0,
    val goal: String = "",
    val cycleDays: Int = 14,
    val status: Int = 0,        // 0=进行中 1=已完成 2=已归档
    val createdAt: String = "",
    val items: List<AiPlanItem> = emptyList()
)

data class AiPlanItem(
    val id: Long = 0,
    val planId: Long = 0,
    val dayNum: Int = 0,
    val phase: String = "",
    val action: String = "",
    val recommendKnowledgeId: Long? = null,
    val recommendToolId: Long? = null,
    val isCompleted: Int = 0,   // 0=未完成 1=已完成
    val completedAt: String? = null
)

data class PlanGenerateRequest(
    val cycleDays: Int = 14
)
