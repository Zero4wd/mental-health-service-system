package com.mentalhealth.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.mentalhealth.app.MentalApp
import com.mentalhealth.app.model.UserInfo

/**
 * 令牌与登录态本地缓存（SharedPreferences）。
 * 供 OkHttp 拦截器与各页面即时读取；Room 侧缓存用户资料与打卡记录。
 */
object TokenStore {
    private const val PREFS = "mental_health_session"
    private const val KEY_TOKEN = "token"
    private const val KEY_UID = "uid"
    private const val KEY_ROLE = "role"
    private const val KEY_USER = "user_json"

    private val prefs by lazy {
        MentalApp.instance.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
    private val gson = Gson()

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) {
            prefs.edit().putString(KEY_TOKEN, value).apply()
        }

    var uid: Long
        get() = prefs.getLong(KEY_UID, 0L)
        set(value) {
            prefs.edit().putLong(KEY_UID, value).apply()
        }

    var role: String?
        get() = prefs.getString(KEY_ROLE, "STUDENT")
        set(value) {
            prefs.edit().putString(KEY_ROLE, value ?: "STUDENT").apply()
        }

    var user: UserInfo?
        get() {
            val json = prefs.getString(KEY_USER, null) ?: return null
            return runCatching { gson.fromJson(json, UserInfo::class.java) }.getOrNull()
        }
        set(value) {
            prefs.edit().putString(KEY_USER, if (value == null) null else gson.toJson(value)).apply()
        }

    val isLoggedIn: Boolean get() = !token.isNullOrEmpty()

    fun saveLogin(token: String, uid: Long, role: String?, user: UserInfo?) {
        this.token = token
        this.uid = uid
        this.role = role
        this.user = user
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
