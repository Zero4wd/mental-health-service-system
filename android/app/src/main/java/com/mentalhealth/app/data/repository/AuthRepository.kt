package com.mentalhealth.app.data.repository

import com.mentalhealth.app.data.local.TokenStore
import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult

class AuthRepository {

    suspend fun login(username: String, password: String): ApiResult<LoginResult> {
        return ApiClient.safeCall {
            ApiClient.service.login(LoginRequest(username, password))
        }.also { result ->
            if (result is ApiResult.Success) {
                val data = result.data
                TokenStore.saveLogin(
                    token = data.token,
                    uid = data.user?.id ?: 0L,
                    role = data.role,
                    user = data.user
                )
            }
        }
    }

    /**
     * Register. /api/auth/register returns no data (Result<Void>); the backend does not issue a token,
     * so nothing is saved locally and the user logs in on the login page with the new account.
     */
    suspend fun register(body: RegisterRequest): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.register(body) }

    suspend fun logout(): ApiResult<Unit> {
        return ApiClient.safeCall { ApiClient.service.logout() }.also { TokenStore.clear() }
    }

    suspend fun updatePassword(oldPassword: String, newPassword: String): ApiResult<Unit> {
        return ApiClient.safeCall {
            ApiClient.service.updatePassword(UpdatePasswordRequest(oldPassword, newPassword))
        }
    }

    /** 找回密码-发送验证码（FR-S03） */
    suspend fun forgotPassword(account: String): ApiResult<ForgotPasswordResult> {
        return ApiClient.safeCall { ApiClient.service.forgotPassword(ForgotPasswordRequest(account)) }
    }

    /** 找回密码-重置密码（FR-S03） */
    suspend fun resetPassword(account: String, code: String, newPassword: String): ApiResult<Unit> {
        return ApiClient.safeCall {
            ApiClient.service.resetPassword(ResetPasswordRequest(account, code, newPassword))
        }
    }

    suspend fun me(): ApiResult<UserInfo> {
        return ApiClient.safeCall { ApiClient.service.me() }.also { result ->
            if (result is ApiResult.Success) {
                TokenStore.user = result.data
            }
        }
    }

    fun currentUser(): UserInfo? = TokenStore.user
}
