package com.mentalhealth.app.model

import com.google.gson.annotations.SerializedName

/**
 * 与后端统一响应体 Result{code,message,data} 对齐。
 * HTTP 恒为 200，业务状态以 code 判断：200 成功，401 未登录/令牌过期。
 */
data class ApiResponse<T>(
    val code: Int = 0,
    val message: String = "",
    val data: T? = null
) {
    val isSuccess: Boolean get() = code == 200
    val isUnauthorized: Boolean get() = code == 401
}

/** 分页结果，与后端 PageResult 对齐。 */
data class PageResult<T>(
    val list: List<T> = emptyList(),
    val total: Long = 0,
    val page: Int = 1,
    val size: Int = 10
)
