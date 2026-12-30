package com.mentalhealth.app.model

/** 个性化推荐（对齐后端 Recommendation） */
data class Recommendation(
    val id: Long = 0,
    val userId: Long = 0,
    val resourceType: Int = 0,     // 1=心理健康知识 2=自助工具（对齐后端 Integer 类型）
    val resourceId: Long = 0,
    val reason: String = "",
    val createTime: String = ""
) {
    /** 资源类型的显示名；未知类型按知识处理 */
    val typeName: String get() = if (resourceType == 2) "自助工具" else "心理健康知识"
}

/** 推荐生成响应：推荐列表（可能带情绪上下文） */
data class RecommendResponse(
    val list: List<Recommendation> = emptyList(),
    val mood: Int = 0,
    val message: String = ""
)
