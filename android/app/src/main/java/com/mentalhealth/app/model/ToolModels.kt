package com.mentalhealth.app.model

/**
 * 自助工具（对齐后端 SelfHelpTool）。
 * 后端 /api/tool/{id} 直接返回工具对象本身（不是 {tool: ...} 包裹），所以详情页直接用本类接收。
 */
data class SelfHelpTool(
    val id: Long = 0,
    val name: String = "",
    val type: Int = 0,            // 1=放松训练 2=呼吸训练 3=白噪音 4=减压文章
    val content: String = "",
    val audioUrl: String? = null, // 后端未配置音频时为 null
    val duration: Int = 0,        // 时长（秒）
    val tags: String? = null,
    val status: Int = 1
) {
    val typeText: String
        get() = when (type) {
            1 -> "放松训练"
            2 -> "呼吸训练"
            3 -> "白噪音"
            4 -> "减压文章"
            else -> "自助工具"
        }

    /** 把秒数转成「10 分钟」「45 秒」这种给人看的时长 */
    val durationText: String
        get() = when {
            duration <= 0 -> ""
            duration % 60 == 0 && duration >= 60 -> "${duration / 60} 分钟"
            duration < 60 -> "$duration 秒"
            else -> "${duration / 60} 分 ${duration % 60} 秒"
        }
}
