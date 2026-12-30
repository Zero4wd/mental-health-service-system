package com.mentalhealth.app.ui.common

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData

import com.mentalhealth.app.data.local.TokenStore
import com.mentalhealth.app.network.AuthEvents
import com.mentalhealth.app.ui.activity.LoginActivity
import com.mentalhealth.app.ui.theme.ThemeManager

/** 页面基类：Toast、消息订阅、登录态守卫、主题应用 */
abstract class BaseActivity : AppCompatActivity() {

    /**
     * 应用当前主题。
     *
     * 每套主题在 res/values/themes.xml 中预编译为一个 style，
     * 布局中的 ?attr/mhColorXxx 就会取到该主题对应的颜色。
     *
     * 之所以不采用运行时改写资源表的方式，是因为 Android 14(API 34) 起
     * Resources#updateValue 等内部接口已被移除，XML 中的 @color/xxx
     * 由 TypedArray 直接从 AssetManager 读取，无法在运行时替换。
     *
     * 注意：attachBaseContext 阶段只能影响 base context 的资源表，
     * Activity 自身的 theme 仍会被 AndroidManifest 中声明的样式覆盖，
     * 因此这里在 onCreate 中（super 之前）再显式 setTheme 一次，
     * 保证 setContentView 之前 theme 已经切换到用户所选主题。
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ContextThemeWrapper(newBase, ThemeManager.currentThemeRes()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 必须在 super.onCreate 与 setContentView 之前切换主题
        setTheme(ThemeManager.currentThemeRes())
        super.onCreate(savedInstanceState)
        ThemeManager.register(this)
        // 任意接口判定令牌失效（401）时统一回到登录页，而不是停留在无效页面反复提示
        AuthEvents.expired.observe(this) { event ->
            // 事件只能被消费一次：新页面订阅时不该被上一次失效事件弹走
            if (event != null && !event.consumed && !TokenStore.isLoggedIn) {
                event.consumed = true
                goLogin()
            }
        }
    }

    override fun onDestroy() {
        ThemeManager.unregister(this)
        super.onDestroy()
    }

    protected fun toast(msg: String?) {
        if (msg.isNullOrBlank()) return
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    /** 订阅 LiveData 消息，自动展示 Toast 并置空 */
    protected fun observeToast(message: LiveData<String?>) {
        message.observe(this) { msg ->
            if (!msg.isNullOrBlank()) {
                toast(msg)
            }
        }
    }

    /** 收到未授权事件后跳转登录 */
    protected fun observeUnauthorized(unauthorized: LiveData<Boolean>) {
        unauthorized.observe(this) { hit ->
            if (hit) goLogin()
        }
    }

    protected fun goLogin() {
        // 返回栈内可能同时有多个页面收到失效事件：1.5 秒内只允许跳转一次，避免登录页被重复启动
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastGoLoginAt < 1500) return
        lastGoLoginAt = now
        startActivity(android.content.Intent(this, LoginActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    protected fun ensureLoggedIn(onReady: () -> Unit) {
        if (com.mentalhealth.app.data.local.TokenStore.isLoggedIn) {
            onReady()
        } else {
            goLogin()
        }
    }

    companion object {
        @Volatile private var lastGoLoginAt = 0L
    }
}
