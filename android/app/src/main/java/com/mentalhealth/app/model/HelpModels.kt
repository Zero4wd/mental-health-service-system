package com.mentalhealth.app.model

/** 求助提交体 */
data class HelpSubmitRequest(
    val content: String,
    val contact: String = "",
    val type: Int = 1   // 1紧急求助 2意见反馈
)

/** 求助记录（对齐后端 HelpRequest） */
data class HelpRequest(
    val id: Long = 0,
    val userId: Long = 0,
    val type: Int = 1,
    val content: String = "",
    val contact: String = "",
    val status: Int = 0,       // 0=待处理 1=处理中 2=已处理（后端为数字）
    val handlerId: Long? = null,
    val createTime: String = ""
) {
    val statusText: String
        get() = when (status) {
            0 -> "待处理"
            1 -> "处理中"
            2 -> "已处理"
            else -> status.toString()
        }

    /** 类型文案：1紧急求助 2意见反馈 */
    val typeText: String
        get() = if (type == 2) "意见反馈" else "紧急求助"
}
