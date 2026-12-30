package com.mentalhealth.app.model

/** 登录请求体 */
data class LoginRequest(
    val username: String,
    val password: String
)

/** 注册请求体 */
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String = "",
    val realName: String = "",
    val gender: Int = 0,      // 0=保密 1=男 2=女（后端为数字，传文字会 400）
    val phone: String = "",
    val email: String = "",
    val studentNo: String = "",
    val college: String = "",
    val grade: String = ""
)

/** 修改密码请求体 */
data class UpdatePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)

/** 找回密码-发送验证码请求体（FR-S03，type=1 手机 / 2 邮箱，后端兜底按手机处理） */
data class ForgotPasswordRequest(
    val account: String,
    val type: Int = 1
)

/** 找回密码-验证码发送结果 */
data class ForgotPasswordResult(
    val expireSeconds: Int = 600
)

/** 找回密码-重置密码请求体 */
data class ResetPasswordRequest(
    val account: String,
    val code: String,
    val newPassword: String,
    val type: Int = 1
)

/** 登录结果 */
data class LoginResult(
    val token: String = "",
    val role: String = "STUDENT",
    val user: UserInfo? = null
)

/** 用户信息（对齐后端 SysUser 返回字段） */
data class UserInfo(
    val id: Long = 0,
    val username: String = "",
    val nickname: String = "",
    val realName: String = "",
    val avatar: String? = null,   // 后端未上传头像时为 null
    val gender: String = "0",
    val phone: String = "",
    val email: String = "",
    val studentNo: String = "",
    val college: String = "",
    val grade: String = "",
    val status: Int = 1,
    val createTime: String = ""
)
