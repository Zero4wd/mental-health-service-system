package com.mentalhealth.app.model

/**
 * 预约提交体。
 * counselorId 可由可预约列表（GET /api/appointment/counselors）选择获得，
 * 列表不可用时降级为手动输入。
 */
data class AppointmentRequest(
    val counselorId: Long,
    val appointmentTime: String, // 格式 yyyy-MM-dd HH:mm
    val reason: String
)

/** 咨询预约记录（对齐后端 Appointment） */
data class Appointment(
    val id: Long = 0,
    val userId: Long = 0,
    val counselorId: Long = 0,
    val appointmentTime: String = "",
    val reason: String = "",
    val status: Int = 0,     // 0待确认 1已确认 2已完成 3已取消
    val cancelReason: String = "",
    val createTime: String = ""
) {
    val statusText: String
        get() = when (status) {
            0 -> "待确认"
            1 -> "已确认"
            2 -> "已完成"
            3 -> "已取消"
            else -> status.toString()
        }
}

/** 可预约咨询师信息（对齐后端 /api/appointment/counselors 返回的 SysUser 列表） */
data class CounselorInfo(
    val id: Long = 0,
    val realName: String = "",
    val nickname: String = "",
    val avatar: String = "",
    val title: String = "",
    val introduction: String = ""
) {
    /** 展示名：优先真实姓名，其次昵称，兜底账号占位 */
    val displayName: String
        get() = realName.ifBlank { nickname.ifBlank { "咨询师#${id}" } }
}
