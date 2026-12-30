package com.mentalhealth.app.model

/** 知识分类（对齐后端 KnowledgeCategory） */
data class KnowledgeCategory(
    val id: Long = 0,
    val name: String = "",
    val sort: Int = 1
)

/** 心理健康知识文章（对齐后端 Knowledge） */
data class Knowledge(
    val id: Long = 0,
    val categoryId: Long = 0,
    val title: String = "",
    val content: String? = null,  // 后端这几个字段允许为空，取值处统一用 orEmpty()/isNullOrBlank()
    val cover: String? = null,
    val author: String? = null,
    val tags: String? = null,
    val viewCount: Int = 0,
    val status: Int = 1,
    val createTime: String = ""
)

/** 知识详情（后端返回 {knowledge, favorited}） */
data class KnowledgeDetail(
    val knowledge: Knowledge? = null,
    val favorited: Boolean = false
)

/** 浏览行为记录（后端 knowledge/my/views） */
data class KnowledgeViewItem(
    val knowledgeId: Long = 0,
    val title: String = "",
    val tags: String? = null,
    val viewTime: String = ""
)
