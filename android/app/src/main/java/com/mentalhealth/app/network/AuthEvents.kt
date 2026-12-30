package com.mentalhealth.app.network

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * 登录态失效事件。
 *
 * [ApiClient.safeCall] 判定令牌失效后调用 [notifyExpired]，
 * 各 BaseActivity 在 onCreate 中订阅 [expired]，收到事件即回到登录页。
 * 必须做成「一次性事件」：LiveData 会把最后一次的值重放给新订阅者，
 * 若用计数/布尔值，令牌失效过一次后，之后打开「注册」「忘记密码」等页面
 * 都会立刻被弹回登录页（新页面订阅时拿到的是旧事件）。
 */
object AuthEvents {
    class ExpiredEvent {
        @Volatile var consumed = false
    }

    private val _expired = MutableLiveData<ExpiredEvent?>(null)
    val expired: LiveData<ExpiredEvent?> get() = _expired

    fun notifyExpired() {
        _expired.postValue(ExpiredEvent())
    }
}
