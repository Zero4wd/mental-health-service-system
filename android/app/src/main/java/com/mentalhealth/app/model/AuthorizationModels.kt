package com.mentalhealth.app.model

/** 数据授权（对齐后端 DataAuthorization） */
data class DataAuthorization(
    val id: Long = 0,
    val userId: Long = 0,
    val counselorId: Long = 0,
    val dataType: Int = 0,       // 1=测评数据 2=打卡数据 3=心理健康档案
    val authorized: Int = 0,     // 0=未授权 1=已授权
    val authorizeTime: String = ""
) {
    val authorizedBool: Boolean get() = authorized == 1
}

/** 授权设置体 */
data class AuthorizationRequest(
    val counselorId: Long,
    val dataType: Int,
    val authorized: Int
)
