package com.mentalhealth.app

import android.app.Application
import com.mentalhealth.app.data.local.AppDatabase
import com.mentalhealth.app.ui.theme.ThemeManager

class MentalApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        // 初始化主题中心（读取已保存的配色偏好）
        ThemeManager.init(this)
        // 预热 Room 数据库
        AppDatabase.get(this)
    }

    companion object {
        lateinit var instance: MentalApp
            private set
    }
}
