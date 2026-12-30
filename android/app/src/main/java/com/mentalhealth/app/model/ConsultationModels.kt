package com.mentalhealth.app.model

/** 咨询记录（对齐后端 ConsultationRecord） */
data class ConsultationRecord(
    val id: Long = 0,
    val appointmentId: Long = 0,
    val userId: Long = 0,
    val counselorId: Long = 0,
    val serviceProcess: String = "",
    val summary: String = "",
    val createTime: String = ""
)

/** 咨询消息（对齐后端 ConsultationMessage） */
data class ConsultationMessage(
    val id: Long = 0,
    val consultationId: Long = 0,
    val userId: Long? = null,        // 学生留言时后端返回 null
    val counselorId: Long? = null,   // 咨询师回复时后端返回 null
    val content: String = "",
    val msgType: Int = 1,            // 1=学生留言 2=咨询师回复（后端为数字）
    val isRead: Int = 0,             // 0=未读 1=已读（后端为数字）
    val createTime: String = ""
) {
    /** 是否学生本人发出的留言 */
    val isMine: Boolean get() = msgType == 1
}

/** 发送消息体 */
data class MessageRequest(
    val consultationId: Long,
    val content: String
)

/** 咨询详情：记录 + 消息列表 */
data class ConsultationDetail(
    val record: ConsultationRecord? = null,
    val messages: List<ConsultationMessage> = emptyList()
)
